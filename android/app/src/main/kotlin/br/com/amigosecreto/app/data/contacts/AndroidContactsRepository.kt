package br.com.amigosecreto.app.data.contacts

import android.content.ContentResolver
import android.net.Uri
import android.provider.ContactsContract
import br.com.amigosecreto.app.domain.model.ContactItem
import br.com.amigosecreto.app.domain.model.OrganizerProfile
import br.com.amigosecreto.app.domain.repository.ContactsRepository
import br.com.amigosecreto.app.domain.util.LocalizedMessages
import br.com.amigosecreto.app.domain.util.PhoneCheckResult
import br.com.amigosecreto.app.domain.util.PhoneKeyUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Lê contatos da agenda nativa do Android e o cartão "Meu perfil"
 * (`ContactsContract.Profile.CONTENT_URI`) em memória (Dispatchers.IO),
 * validando contra o padrão do país do aparelho via libphonenumber.
 */
class AndroidContactsRepository(
    private val contentResolver: ContentResolver
) : ContactsRepository {

    override suspend fun loadPhoneContacts(): List<ContactItem> = withContext(Dispatchers.IO) {
        val defaultRegion = PhoneKeyUtils.defaultRegionCode()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone._ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )

        val sortOrder = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} ASC"
        val uniqueByPhone = LinkedHashMap<String, ContactItem>()

        contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone._ID)
            val nameIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
            val numberIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)

            while (cursor.moveToNext()) {
                val id = cursor.getString(idIdx) ?: continue
                val name = cursor.getString(nameIdx)?.trim().orEmpty()
                val rawPhone = cursor.getString(numberIdx)?.trim().orEmpty()
                val digits = PhoneKeyUtils.digitsOnly(rawPhone)

                if (name.isBlank() || digits.length < 7) continue

                val check = PhoneKeyUtils.analyzePhone(rawPhone, defaultRegion)
                val canonicalDigits = when (check) {
                    is PhoneCheckResult.ValidLocal -> PhoneKeyUtils.digitsOnly(check.e164)
                    is PhoneCheckResult.DifferentCountry -> PhoneKeyUtils.digitsOnly(check.e164)
                    PhoneCheckResult.NeedsReview -> digits
                }

                val key = PhoneKeyUtils.comparisonKey(canonicalDigits) ?: continue
                if (!uniqueByPhone.containsKey(key)) {
                    val (needsReview, notice) = when (check) {
                        is PhoneCheckResult.ValidLocal -> false to null
                        is PhoneCheckResult.DifferentCountry -> true to LocalizedMessages.differentCountryLabel(check.countryCode, check.regionCode)
                        PhoneCheckResult.NeedsReview -> {
                            val label = if (defaultRegion == "BR" && digits.length in 8..9 && !rawPhone.startsWith("+")) {
                                LocalizedMessages.missingAreaCode()
                            } else {
                                LocalizedMessages.outsideRegionFormatLabel(defaultRegion)
                            }
                            true to label
                        }
                    }

                    uniqueByPhone[key] = ContactItem(
                        id = id,
                        name = name,
                        phoneDisplay = rawPhone,
                        normalizedDigits = canonicalDigits,
                        needsPhoneReview = needsReview,
                        phoneNotice = notice
                    )
                }
            }
        }

        uniqueByPhone.values.toList()
    }

    override suspend fun loadOwnerProfile(): OrganizerProfile? = withContext(Dispatchers.IO) {
        runCatching {
            val defaultRegion = PhoneKeyUtils.defaultRegionCode()
            var ownerName: String? = null
            var rawPhone: String? = null

            // 1. Tenta ler o nome exibido diretamente em ContactsContract.Profile.CONTENT_URI
            contentResolver.query(
                ContactsContract.Profile.CONTENT_URI,
                arrayOf(ContactsContract.Profile.DISPLAY_NAME_PRIMARY),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(ContactsContract.Profile.DISPLAY_NAME_PRIMARY)
                    if (nameIdx >= 0) {
                        ownerName = cursor.getString(nameIdx)?.trim()?.takeIf { it.isNotBlank() }
                    }
                }
            }

            // 2. Consulta o diretório de dados do perfil do dono para obter o número principal
            val profileDataUri = Uri.withAppendedPath(
                ContactsContract.Profile.CONTENT_URI,
                ContactsContract.Contacts.Data.CONTENT_DIRECTORY
            )
            contentResolver.query(
                profileDataUri,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                "${ContactsContract.Data.MIMETYPE} = ?",
                arrayOf(ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE),
                "${ContactsContract.Data.IS_SUPER_PRIMARY} DESC, ${ContactsContract.Data.IS_PRIMARY} DESC"
            )?.use { cursor ->
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
                val numberIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (cursor.moveToNext()) {
                    if (ownerName.isNullOrBlank() && nameIdx >= 0) {
                        ownerName = cursor.getString(nameIdx)?.trim()?.takeIf { it.isNotBlank() }
                    }
                    if (rawPhone.isNullOrBlank() && numberIdx >= 0) {
                        val candidate = cursor.getString(numberIdx)?.trim().orEmpty()
                        if (PhoneKeyUtils.digitsOnly(candidate).length >= 7) {
                            rawPhone = candidate
                        }
                    }
                    if (!ownerName.isNullOrBlank() && !rawPhone.isNullOrBlank()) break
                }
            }

            val resolvedName = ownerName ?: return@runCatching null
            val candidatePhone = rawPhone
            if (candidatePhone.isNullOrBlank()) {
                return@runCatching OrganizerProfile(
                    name = resolvedName,
                    phone = null,
                    isPhoneValid = false
                )
            }

            when (val check = PhoneKeyUtils.analyzePhone(candidatePhone, defaultRegion)) {
                is PhoneCheckResult.ValidLocal -> OrganizerProfile(
                    name = resolvedName,
                    phone = check.e164,
                    isPhoneValid = true
                )
                is PhoneCheckResult.DifferentCountry -> OrganizerProfile(
                    name = resolvedName,
                    phone = check.e164,
                    isPhoneValid = true
                )
                PhoneCheckResult.NeedsReview -> OrganizerProfile(
                    name = resolvedName,
                    phone = candidatePhone,
                    isPhoneValid = false
                )
            }
        }.getOrNull()
    }
}
