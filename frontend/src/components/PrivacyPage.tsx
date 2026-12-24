import { ShieldCheck } from 'lucide-react';
import { useState } from 'react';
import { detectLanguage, type SupportedLang } from '../i18n/messages';
import { ThemeToggleButton } from './ThemeToggleButton';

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
        heading: '2. Ephemeral Processing & Encrypted Short Links',
        body: 'When you tap "Draw", only the selected participants\' names and optional phone numbers are transmitted over encrypted HTTPS to our stateless API to run the draw and generate AES-256-GCM encrypted tokens. No plaintext names, phone numbers, or draw results are ever stored in any database, file, cookie, or server log. To keep invite links short, only the opaque AES-256-GCM encrypted token is mapped to a 6-character code in Cloudflare KV with automatic self-deletion after 30 days.',
      },
      {
        heading: '3. Local Preferences & Quick Self-Inclusion',
        body: 'The Android app stores only local preferences on your device (welcome guide status, light/dark theme choice, and—if you use the "Include me" shortcut—your own name and optional phone number so you can join future draws in one tap). This information never leaves your device unless you actively run a draw, and Android cloud backup is explicitly disabled (allowBackup="false").',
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
        body: 'No app Android, o acesso à lista de contatos é totalmente opcional e usado exclusivamente na memória do aparelho para selecionar participantes do sorteio. Também é possível adicionar participantes manualmente sem conceder essa permissão.',
      },
      {
        heading: '2. Processamento Efêmero e Links Curtos Criptografados',
        body: 'Ao tocar em "Sortear", apenas os nomes e telefones opcionais selecionados são enviados via HTTPS criptografado para nossa API gerar o sorteio e os tokens criptografados em AES-256-GCM. Nenhum nome, telefone ou resultado legível é gravado em banco de dados, arquivo, cookie ou log. Para manter o link curto, apenas o token opaco já criptografado em AES-256-GCM é associado a um código aleatório de 6 caracteres no Cloudflare KV com autodestruição automática em 30 dias.',
      },
      {
        heading: '3. Preferências Locais e Inclusão Rápida',
        body: 'O app Android grava apenas preferências locais no próprio aparelho (se o guia inicial já foi exibido, a escolha de tema claro/escuro e — caso você use o atalho "Me incluir" — o seu próprio nome e telefone opcional para entrar em 1 toque nos próximos sorteios). Esses dados ficam somente no seu celular e o backup em nuvem do Android é desativado explicitamente (allowBackup="false").',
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
        heading: '2. Procesamiento Efímero y Enlaces Cortos Cifrados',
        body: 'Al tocar "Sortear", solo los nombres y teléfonos opcionales elegidos se envían por HTTPS cifrado a nuestra API para realizar el sorteo y generar tokens cifrados con AES-256-GCM. Ningún nombre, teléfono ni resultado legible se guarda en bases de datos, archivos, cookies o registros. Para ofrecer enlaces cortos, únicamente el token cifrado opaco se asocia a un código de 6 caracteres en Cloudflare KV con autodestrucción automática a los 30 días.',
      },
      {
        heading: '3. Preferencias Locales e Inclusión Rápida',
        body: 'La app Android guarda únicamente preferencias locales en tu dispositivo (si la guía inicial ya fue mostrada, el tema claro/oscuro y —si usas el acceso rápido "Incluirme"— tu propio nombre y teléfono opcional para sumarte en 1 toque a futuros sorteos). Estos datos nunca salen de tu teléfono salvo al ejecutar un sorteo y el respaldo en la nube de Android está desactivado (allowBackup="false").',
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
        heading: '2. Traitement Éphémère et Liens Courts Chiffrés',
        body: 'Lors du tirage, seuls les noms et numéros facultatifs sélectionnés sont transmis via HTTPS chiffré à notre API afin de générer les jetons chiffrés AES-256-GCM. Aucun nom, numéro ni résultat lisible n’est enregistré en base de données, fichier, cookie ou journal serveur. Pour raccourcir les liens, seul le jeton chiffré opaque est associé à un code de 6 caractères dans Cloudflare KV avec suppression automatique après 30 jours.',
      },
      {
        heading: '3. Préférences Locales et Inscription Rapide',
        body: 'L’application Android stocke uniquement des préférences locales sur votre appareil (affichage du guide de bienvenue, thème clair/sombre et — si vous utilisez le raccourci « M’inclure » — votre propre nom et numéro facultatif pour rejoindre les prochains tirages en un geste). Ces données restent sur votre téléphone et la sauvegarde cloud Android est désactivée (allowBackup="false").',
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

interface PrivacyPageProps {
  isDark?: boolean;
  onToggleTheme?: () => void;
}

export function PrivacyPage({ isDark = false, onToggleTheme }: PrivacyPageProps) {
  const [lang, setLang] = useState<SupportedLang>(() => detectLanguage());
  const content = PRIVACY_TEXTS[lang];

  return (
    <main className="privacy-page">
      <header className="privacy-hero">
        <div className="privacy-hero-inner">
          <div className="privacy-brand-row">
            <span className="privacy-brand-name">NoPeek</span>
            <span className="privacy-brand-pill">
              <ShieldCheck size={15} aria-hidden="true" />
              Secret Santa
            </span>
          </div>

          <div className="privacy-controls">
            <div className="privacy-lang-group" role="group" aria-label="Language">
              {(['en', 'pt', 'es', 'fr'] as SupportedLang[]).map((code) => (
                <button
                  key={code}
                  type="button"
                  onClick={() => setLang(code)}
                  className={`privacy-lang-btn ${lang === code ? 'is-active' : ''}`}
                >
                  {code}
                </button>
              ))}
            </div>
            {onToggleTheme && (
              <ThemeToggleButton isDark={isDark} onToggle={onToggleTheme} />
            )}
          </div>
        </div>
      </header>

      <div className="privacy-sheet-wrap">
        <article className="privacy-card">
          <h1 className="privacy-title">{content.title}</h1>
          <p className="privacy-updated">{content.updated}</p>
          <p className="privacy-intro">{content.intro}</p>

          <div className="privacy-sections">
            {content.sections.map((section) => (
              <section key={section.heading} className="privacy-section-item">
                <h2 className="privacy-section-heading">{section.heading}</h2>
                <p className="privacy-section-body">{section.body}</p>
              </section>
            ))}
          </div>

          <hr className="privacy-divider" />
          <p className="privacy-contact">{content.contactLabel}</p>
        </article>
      </div>
    </main>
  );
}
