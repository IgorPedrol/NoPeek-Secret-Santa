export type SupportedLang = 'pt' | 'es' | 'en' | 'fr';

export interface WebMessages {
  footer: string;
  privacyLinkLabel: string;
  toggleThemeAriaLabel: string;
  stockingAriaLabel: string;
  hiddenTitle: string;
  revealTitle: string;
  hiddenSubtitle: string;
  revealSubtitle: string;
  privacyNotice: string;
  wakingServer: string;
  rummaging: string;
  showAgain: string;
  revealButton: string;
  greeting: (name: string) => string;
  revealLabel: string;
  suggestedBudget: string;
  footnote: string;
  hideResult: string;
  retryButton: string;
  missingTokenTitle: string;
  missingTokenMessage: string;
  unexpectedErrorTitle: string;
  unexpectedErrorMessage: string;
  noConnectionTitle: string;
  noConnectionMessage: string;
  expiredTitle: string;
  expiredMessage: string;
  invalidTitle: string;
  invalidMessage: string;
  genericErrorTitle: string;
  genericErrorMessage: string;
}

const PT: WebMessages = {
  footer: 'NoPeek - Secret Santa · Sorteio 100% Seguro.',
  privacyLinkLabel: 'Política de Privacidade',
  toggleThemeAriaLabel: 'Alternar entre modo claro e escuro',
  stockingAriaLabel: 'Vasculhar meia de Natal do amigo secreto',
  hiddenTitle: 'Amigo Escondido',
  revealTitle: 'Hora da Revelação!',
  hiddenSubtitle: 'Toque na meia quando estiver em um lugar seguro para ver novamente.',
  revealSubtitle: 'Toque na meia de Natal ou no botão abaixo para descobrir quem você tirou neste sorteio.',
  privacyNotice: 'Olhe ao redor antes de abrir para evitar spoilers!',
  wakingServer: 'Acordando servidor natalino...',
  rummaging: 'Vasculhando a meia...',
  showAgain: 'Mostrar novamente',
  revealButton: 'Revelar amigo secreto',
  greeting: (name) => `Olá, ${name}!`,
  revealLabel: 'Seu amigo secreto é:',
  suggestedBudget: 'Valor sugerido:',
  footnote: 'Guarde bem esse segredo! Nenhum dado deste sorteio fica salvo em servidores.',
  hideResult: 'Esconder resultado',
  retryButton: 'Tentar novamente',
  missingTokenTitle: 'Nenhum convite encontrado',
  missingTokenMessage: 'Abra o link exclusivo que você recebeu no WhatsApp para descobrir quem é o seu amigo secreto.',
  unexpectedErrorTitle: 'Erro inesperado',
  unexpectedErrorMessage: 'Não foi possível abrir o convite. Tente novamente em instantes.',
  noConnectionTitle: 'Sem conexão com o servidor',
  noConnectionMessage: 'Não conseguimos abrir seu presente agora. Verifique sua internet e tente novamente.',
  expiredTitle: 'Convite expirado',
  expiredMessage: 'Este link de amigo secreto já passou da data de validade.',
  invalidTitle: 'Convite inválido',
  invalidMessage: 'Este link parece estar incompleto ou foi alterado. Peça ao organizador para reenviar.',
  genericErrorTitle: 'Ops, algo deu errado',
  genericErrorMessage: 'Não foi possível revelar seu amigo secreto agora. Tente novamente.',
};

const ES: WebMessages = {
  footer: 'NoPeek - Secret Santa · Sorteo 100% Seguro.',
  privacyLinkLabel: 'Política de Privacidad',
  toggleThemeAriaLabel: 'Cambiar entre modo claro y oscuro',
  stockingAriaLabel: 'Abrir media navideña del amigo invisible',
  hiddenTitle: 'Resultado Oculto',
  revealTitle: '¡Hora de la Revelación!',
  hiddenSubtitle: 'Toca la media cuando estés en un lugar privado para volver a verlo.',
  revealSubtitle: 'Toca la media navideña o el botón de abajo para descubrir quién te tocó en este sorteo.',
  privacyNotice: '¡Mira alrededor antes de abrir para evitar spoilers!',
  wakingServer: 'Despertando el servidor navideño...',
  rummaging: 'Buscando en la media...',
  showAgain: 'Mostrar de nuevo',
  revealButton: 'Revelar amigo invisible',
  greeting: (name) => `¡Hola, ${name}!`,
  revealLabel: 'Tu amigo invisible es:',
  suggestedBudget: 'Presupuesto sugerido:',
  footnote: '¡Guarda bien el secreto! Ningún dato de este sorteo se almacena en servidores.',
  hideResult: 'Ocultar resultado',
  retryButton: 'Intentar de nuevo',
  missingTokenTitle: 'No se encontró la invitación',
  missingTokenMessage: 'Abre el enlace exclusivo que recibiste por WhatsApp para descubrir quién te tocó.',
  unexpectedErrorTitle: 'Error inesperado',
  unexpectedErrorMessage: 'No se pudo abrir la invitación. Inténtalo de nuevo en unos instantes.',
  noConnectionTitle: 'Sin conexión con el servidor',
  noConnectionMessage: 'No pudimos abrir tu regalo ahora. Revisa tu conexión a internet e inténtalo de nuevo.',
  expiredTitle: 'Invitación expirada',
  expiredMessage: 'Este enlace de amigo invisible ya venció.',
  invalidTitle: 'Invitación inválida',
  invalidMessage: 'Este enlace parece incompleto o fue modificado. Pide al organizador que lo reenvíe.',
  genericErrorTitle: 'Ups, algo salió mal',
  genericErrorMessage: 'No pudimos revelar tu amigo invisible ahora. Inténtalo de nuevo.',
};

const EN: WebMessages = {
  footer: 'NoPeek - Secret Santa · 100% Private Draw.',
  privacyLinkLabel: 'Privacy Policy',
  toggleThemeAriaLabel: 'Toggle light and dark theme',
  stockingAriaLabel: 'Open Secret Santa Christmas stocking',
  hiddenTitle: 'Match Hidden',
  revealTitle: 'Reveal Time!',
  hiddenSubtitle: 'Tap the stocking when no one is looking to view your match again.',
  revealSubtitle: 'Tap the Christmas stocking or the button below to discover who you drew.',
  privacyNotice: 'Look around before opening so no one peeks!',
  wakingServer: 'Waking up the holiday server...',
  rummaging: 'Reaching into the stocking...',
  showAgain: 'Show again',
  revealButton: 'Reveal Secret Santa',
  greeting: (name) => `Hi, ${name}!`,
  revealLabel: 'Your Secret Santa match is:',
  suggestedBudget: 'Suggested budget:',
  footnote: 'Keep it a secret! No draw data is ever stored on any server.',
  hideResult: 'Hide result',
  retryButton: 'Try again',
  missingTokenTitle: 'No invite found',
  missingTokenMessage: 'Open the exclusive link you received on WhatsApp to reveal your Secret Santa match.',
  unexpectedErrorTitle: 'Unexpected error',
  unexpectedErrorMessage: 'Could not open your invite. Please try again in a moment.',
  noConnectionTitle: 'Cannot reach the server',
  noConnectionMessage: 'We could not open your gift right now. Check your internet connection and try again.',
  expiredTitle: 'Invite expired',
  expiredMessage: 'This Secret Santa link has passed its expiration date.',
  invalidTitle: 'Invalid invite',
  invalidMessage: 'This link looks incomplete or altered. Ask the organizer to send it again.',
  genericErrorTitle: 'Oops, something went wrong',
  genericErrorMessage: 'Could not reveal your Secret Santa right now. Please try again.',
};

const FR: WebMessages = {
  footer: 'NoPeek - Secret Santa · Tirage 100 % Privé.',
  privacyLinkLabel: 'Politique de Confidentialité',
  toggleThemeAriaLabel: 'Basculer entre le thème clair et sombre',
  stockingAriaLabel: 'Ouvrir la chaussette de Noël du Père Noël Secret',
  hiddenTitle: 'Résultat Masqué',
  revealTitle: 'C’est l’heure de la révélation !',
  hiddenSubtitle: 'Appuie sur la chaussette quand personne ne regarde pour revoir ton résultat.',
  revealSubtitle: 'Appuie sur la chaussette de Noël ou sur le bouton ci-dessous pour découvrir qui tu as tiré.',
  privacyNotice: 'Regarde autour de toi avant d’ouvrir pour éviter les spoilers !',
  wakingServer: 'Réveil du serveur de Noël...',
  rummaging: 'Fouille dans la chaussette...',
  showAgain: 'Afficher à nouveau',
  revealButton: 'Révéler mon Père Noël Secret',
  greeting: (name) => `Salut, ${name} !`,
  revealLabel: 'Ton Père Noël Secret est :',
  suggestedBudget: 'Budget suggéré :',
  footnote: 'Garde bien le secret ! Aucune donnée de ce tirage n’est stockée sur nos serveurs.',
  hideResult: 'Masquer le résultat',
  retryButton: 'Réessayer',
  missingTokenTitle: 'Aucune invitation trouvée',
  missingTokenMessage: 'Ouvre le lien exclusif reçu sur WhatsApp pour découvrir qui tu as tiré.',
  unexpectedErrorTitle: 'Erreur inattendue',
  unexpectedErrorMessage: 'Impossible d’ouvrir l’invitation. Réessaie dans quelques instants.',
  noConnectionTitle: 'Serveur inaccessible',
  noConnectionMessage: 'Impossible d’ouvrir ton cadeau pour le moment. Vérifie ta connexion Internet et réessaie.',
  expiredTitle: 'Invitation expirée',
  expiredMessage: 'Ce lien de Père Noël Secret a dépassé sa date d’expiration.',
  invalidTitle: 'Invitation invalide',
  invalidMessage: 'Ce lien semble incomplet ou modifié. Demande à l’organisateur de le renvoyer.',
  genericErrorTitle: 'Oups, une erreur est survenue',
  genericErrorMessage: 'Impossible de révéler ton résultat pour le moment. Réessaie.',
};

export function detectLanguage(): SupportedLang {
  const raw = (navigator.languages?.[0] ?? navigator.language ?? 'en').toLowerCase();
  if (raw.startsWith('pt')) return 'pt';
  if (raw.startsWith('es')) return 'es';
  if (raw.startsWith('fr')) return 'fr';
  return 'en';
}

export const messages: WebMessages = (() => {
  const lang = detectLanguage();
  document.documentElement.lang = lang;
  if (lang === 'pt') return PT;
  if (lang === 'es') return ES;
  if (lang === 'fr') return FR;
  return EN;
})();
