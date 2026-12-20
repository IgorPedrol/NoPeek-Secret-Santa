import { ShieldCheck } from 'lucide-react';
import { useState } from 'react';
import { detectLanguage, type SupportedLang } from '../i18n/messages';

interface PrivacySection {
  heading: string;
  body: string;
}

interface PrivacyContent {
  title: string;
  updated: string;
  intro: string;
  sections: PrivacySection[];
  contactLabel: string;
}

const PRIVACY_TEXTS: Record<SupportedLang, PrivacyContent> = {
  en: {
    title: 'Privacy Policy — NoPeek - Secret Santa',
    updated: 'Last updated: December 2026',
    intro:
      'NoPeek - Secret Santa is designed with Privacy by Design and a 100% stateless architecture. We do not require accounts, do not maintain a database, and never sell or share user data.',
    sections: [
      {
        heading: '1. Contacts Permission (READ_CONTACTS)',
        body: 'In the Android app, access to your phone contacts is completely optional and used solely in device memory so you can select participants for your Secret Santa draw. You can also add participants manually without granting contacts access.',
      },
      {
        heading: '2. Ephemeral Processing & Zero Storage',
        body: 'When you tap "Draw", only the selected participants\' names and optional phone numbers are transmitted over encrypted HTTPS to our stateless API to run the draw and generate AES-256-GCM encrypted reveal links. No names, phone numbers, or draw results are stored in any database, file, cookie, or server log. All data is discarded from RAM immediately after the response is returned.',
      },
      {
        heading: '3. Local Preferences',
        body: 'The Android app stores only a single non-personal boolean flag on your device indicating whether the welcome guide has already been shown. Android cloud backup is explicitly disabled (allowBackup="false").',
      },
      {
        heading: '4. Third-Party Services & Links',
        body: 'Invites are shared directly by the organizer through WhatsApp or the system share sheet. Reveal links contain encrypted tokens that expire automatically after 30 days.',
      },
      {
        heading: '5. Children\'s Privacy',
        body: 'Because NoPeek collects and retains no personal data, no personal information from children or adults is stored on our servers.',
      },
    ],
    contactLabel: 'Questions or privacy requests: open an issue at github.com/IgorPedrol/NoPeek-Secret-Santa',
  },
  pt: {
    title: 'Política de Privacidade — NoPeek - Secret Santa',
    updated: 'Última atualização: Dezembro de 2026',
    intro:
      'O NoPeek - Secret Santa foi projetado com Privacidade by Design e arquitetura 100% stateless (sem banco de dados). Não exigimos cadastro, não armazenamos dados pessoais e nunca vendemos ou compartilhamos informações.',
    sections: [
      {
        heading: '1. Permissão de Contatos (READ_CONTACTS)',
        body: 'No app Android, o acesso à agenda de contatos é totalmente opcional e usado exclusivamente na memória do aparelho para selecionar participantes do sorteio. Também é possível adicionar participantes manualmente sem conceder essa permissão.',
      },
      {
        heading: '2. Processamento Efêmero e Zero Armazenamento',
        body: 'Ao tocar em "Sortear", apenas os nomes e telefones opcionais selecionados são enviados via HTTPS criptografado para nossa API stateless gerar o sorteio e os links criptografados em AES-256-GCM. Nenhum nome, telefone ou resultado é gravado em banco de dados, arquivo, cookie ou log. Tudo é descartado da memória RAM imediatamente após a resposta.',
      },
      {
        heading: '3. Preferências Locais',
        body: 'O app Android grava apenas uma flag booleana local (sem dados pessoais) indicando se o guia inicial "Como funciona?" já foi exibido. O backup em nuvem do Android é desativado explicitamente (allowBackup="false").',
      },
      {
        heading: '4. Serviços de Terceiros e Links',
        body: 'Os convites são enviados diretamente pelo próprio organizador via WhatsApp ou compartilhamento do sistema. Os links de revelação contêm tokens criptografados que expiram automaticamente após 30 dias.',
      },
      {
        heading: '5. Privacidade de Menores',
        body: 'Como o NoPeek não coleta nem retém dados pessoais, nenhuma informação pessoal de crianças ou adultos é armazenada em servidores.',
      },
    ],
    contactLabel: 'Dúvidas ou solicitações de privacidade: github.com/IgorPedrol/NoPeek-Secret-Santa',
  },
  es: {
    title: 'Política de Privacidad — NoPeek - Secret Santa',
    updated: 'Última actualización: Diciembre de 2026',
    intro:
      'NoPeek - Secret Santa está diseñado con Privacidad desde el Diseño y una arquitectura 100 % stateless (sin base de datos). No pedimos registro, no almacenamos datos personales y nunca vendemos ni compartimos información.',
    sections: [
      {
        heading: '1. Permiso de Contactos (READ_CONTACTS)',
        body: 'En la app Android, el acceso a tus contactos es totalmente opcional y se usa solo en la memoria del dispositivo para elegir participantes del sorteo. También puedes agregar participantes manualmente sin otorgar este permiso.',
      },
      {
        heading: '2. Procesamiento Efímero y Cero Almacenamiento',
        body: 'Al tocar "Sortear", solo los nombres y teléfonos opcionales elegidos se envían por HTTPS cifrado a nuestra API stateless para realizar el sorteo y generar enlaces cifrados con AES-256-GCM. Ningún nombre, teléfono ni resultado se guarda en bases de datos, archivos, cookies o registros. Todo se descarta de la memoria RAM al instante.',
      },
      {
        heading: '3. Preferencias Locales',
        body: 'La app Android guarda únicamente un indicador booleano local (sin datos personales) para saber si la guía inicial ya fue mostrada. El respaldo en la nube de Android está desactivado (allowBackup="false").',
      },
      {
        heading: '4. Servicios de Terceros y Enlaces',
        body: 'Las invitaciones son enviadas directamente por el organizador mediante WhatsApp o el menú de compartir del sistema. Los enlaces contienen tokens cifrados que vencen automáticamente a los 30 días.',
      },
      {
        heading: '5. Privacidad de Menores',
        body: 'Dado que NoPeek no recopila ni conserva datos personales, ninguna información personal de menores ni adultos se almacena en servidores.',
      },
    ],
    contactLabel: 'Consultas de privacidad: github.com/IgorPedrol/NoPeek-Secret-Santa',
  },
  fr: {
    title: 'Politique de Confidentialité — NoPeek - Secret Santa',
    updated: 'Dernière mise à jour : Décembre 2026',
    intro:
      'NoPeek - Secret Santa est conçu selon le principe de confidentialité dès la conception et une architecture 100 % stateless (sans base de données). Aucun compte n’est requis et aucune donnée personnelle n’est conservée ni partagée.',
    sections: [
      {
        heading: '1. Autorisation Contacts (READ_CONTACTS)',
        body: 'Dans l’application Android, l’accès aux contacts est entièrement facultatif et utilisé uniquement en mémoire locale pour sélectionner les participants. Vous pouvez aussi ajouter des participants manuellement sans accorder cette autorisation.',
      },
      {
        heading: '2. Traitement Éphémère et Zéro Stockage',
        body: 'Lors du tirage, seuls les noms et numéros facultatifs sélectionnés sont transmis via HTTPS chiffré à notre API stateless afin de générer les liens chiffrés AES-256-GCM. Aucun nom, numéro ni résultat n’est enregistré en base de données, fichier, cookie ou journal serveur.',
      },
      {
        heading: '3. Préférences Locales',
        body: 'L’application Android stocke uniquement un booléen local non personnel indiquant si le guide de bienvenue a déjà été affiché. La sauvegarde cloud Android est désactivée (allowBackup="false").',
      },
      {
        heading: '4. Services Tiers et Liens',
        body: 'Les invitations sont partagées directement par l’organisateur via WhatsApp ou le menu de partage du système. Les liens chiffrés expirent automatiquement après 30 jours.',
      },
      {
        heading: '5. Protection des Mineurs',
        body: 'NoPeek ne collectant ni ne conservant aucune donnée personnelle, aucune information concernant des mineurs ou des adultes n’est stockée sur nos serveurs.',
      },
    ],
    contactLabel: 'Questions sur la confidentialité : github.com/IgorPedrol/NoPeek-Secret-Santa',
  },
};

export function PrivacyPage() {
  const [lang, setLang] = useState<SupportedLang>(() => detectLanguage());
  const content = PRIVACY_TEXTS[lang];

  return (
    <main
      style={{
        minHeight: '100vh',
        background: '#F7F8F5',
        color: '#1C2B20',
        padding: '32px 16px 56px',
        fontFamily: 'system-ui, -apple-system, Segoe UI, Roboto, sans-serif',
      }}
    >
      <article
        style={{
          maxWidth: '720px',
          margin: '0 auto',
          background: '#FFFFFF',
          borderRadius: '20px',
          padding: '28px 24px',
          border: '1px solid #DDE5DE',
          boxShadow: '0 10px 28px rgba(28, 43, 32, 0.06)',
        }}
      >
        <div
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            flexWrap: 'wrap',
            gap: '12px',
            marginBottom: '20px',
          }}
        >
          <span
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: '8px',
              background: '#ECFDF5',
              color: '#065F46',
              padding: '6px 12px',
              borderRadius: '999px',
              fontSize: '13px',
              fontWeight: 700,
            }}
          >
            <ShieldCheck size={16} aria-hidden="true" />
            NoPeek · Secret Santa
          </span>

          <div style={{ display: 'flex', gap: '6px' }}>
            {(['en', 'pt', 'es', 'fr'] as SupportedLang[]).map((code) => (
              <button
                key={code}
                type="button"
                onClick={() => setLang(code)}
                style={{
                  border: lang === code ? '1.5px solid #386641' : '1px solid #D8E0D4',
                  background: lang === code ? '#386641' : '#FFFFFF',
                  color: lang === code ? '#FFFFFF' : '#386641',
                  borderRadius: '8px',
                  padding: '4px 10px',
                  fontSize: '12px',
                  fontWeight: 700,
                  cursor: 'pointer',
                  textTransform: 'uppercase',
                }}
              >
                {code}
              </button>
            ))}
          </div>
        </div>

        <h1 style={{ fontSize: '24px', color: '#386641', marginBottom: '6px' }}>{content.title}</h1>
        <p style={{ fontSize: '13px', color: '#5C6F60', marginBottom: '18px' }}>{content.updated}</p>
        <p style={{ fontSize: '15px', lineHeight: 1.65, marginBottom: '22px' }}>{content.intro}</p>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '18px' }}>
          {content.sections.map((section) => (
            <section key={section.heading}>
              <h2 style={{ fontSize: '16px', color: '#1C2B20', marginBottom: '6px' }}>{section.heading}</h2>
              <p style={{ fontSize: '14.5px', lineHeight: 1.6, color: '#394B3E' }}>{section.body}</p>
            </section>
          ))}
        </div>

        <hr style={{ border: 'none', borderTop: '1px solid #E7ECE4', margin: '24px 0 16px' }} />
        <p style={{ fontSize: '13px', color: '#5C6F60' }}>{content.contactLabel}</p>
      </article>
    </main>
  );
}
