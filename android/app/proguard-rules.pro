# ==============================================================================
# Regras R8 / ProGuard para build de produção (Play Store release)
# ==============================================================================

# 1. DTOs e modelos de rede (Gson + Retrofit)
-keep class br.com.amigosecreto.app.data.remote.** { *; }
-keepclassmembers class br.com.amigosecreto.app.data.remote.** { *; }

# 2. Gson — preserva tipos genéricos, anotações @SerializedName e TypeToken
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# 3. Retrofit 2 + Coroutines
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>

# 4. OkHttp / Okio — silencia avisos de dependências opcionais de JVM desktop
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# 5. Google libphonenumber — preserva classes de metadados carregadas por reflexão
-keep class com.google.i18n.phonenumbers.** { *; }
-dontwarn com.google.i18n.phonenumbers.**
