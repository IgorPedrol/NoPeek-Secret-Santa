export type StockingThemeId =
  | 'classic-red'
  | 'emerald-tree'
  | 'candy-cane'
  | 'midnight-snow'
  | 'ginger-cocoa'
  | 'royal-gold';

const ALL_THEMES: readonly StockingThemeId[] = [
  'classic-red',
  'emerald-tree',
  'candy-cane',
  'midnight-snow',
  'ginger-cocoa',
  'royal-gold',
];

interface StockingPalette {
  body: string;
  bodyShade: string;
  cuff: string;
  cuffShadow: string;
  heelToe: string;
  accent: string;
  loop: string;
  giftBox: string;
  giftBow: string;
}

const PALETTES: Record<StockingThemeId, StockingPalette> = {
  'classic-red': {
    body: '#DA2C38',
    bodyShade: '#A61B26',
    cuff: '#F2E8CF',
    cuffShadow: '#DDD0B1',
    heelToe: '#F2E8CF',
    accent: '#F2E8CF',
    loop: '#6EE7B7',
    giftBox: '#059669',
    giftBow: '#6EE7B7',
  },
  'emerald-tree': {
    body: '#065F46',
    bodyShade: '#043F2E',
    cuff: '#F2E8CF',
    cuffShadow: '#DDD0B1',
    heelToe: '#DA2C38',
    accent: '#F2E8CF',
    loop: '#DA2C38',
    giftBox: '#DA2C38',
    giftBow: '#F2E8CF',
  },
  'candy-cane': {
    body: '#F2E8CF',
    bodyShade: '#DFD2B5',
    cuff: '#065F46',
    cuffShadow: '#043F2E',
    heelToe: '#DA2C38',
    accent: '#DA2C38',
    loop: '#34D399',
    giftBox: '#DA2C38',
    giftBow: '#6EE7B7',
  },
  'midnight-snow': {
    body: '#163C66',
    bodyShade: '#0E2847',
    cuff: '#ECFDF5',
    cuffShadow: '#CBEFE0',
    heelToe: '#6EE7B7',
    accent: '#F2E8CF',
    loop: '#6EE7B7',
    giftBox: '#059669',
    giftBow: '#F2E8CF',
  },
  'ginger-cocoa': {
    body: '#A85F2E',
    bodyShade: '#7C431E',
    cuff: '#F2E8CF',
    cuffShadow: '#DDD0B1',
    heelToe: '#DA2C38',
    accent: '#F2E8CF',
    loop: '#34D399',
    giftBox: '#059669',
    giftBow: '#6EE7B7',
  },
  'royal-gold': {
    body: '#881D36',
    bodyShade: '#5C1123',
    cuff: '#F2E8CF',
    cuffShadow: '#D7C49E',
    heelToe: '#E6C17A',
    accent: '#FFF3D1',
    loop: '#6EE7B7',
    giftBox: '#059669',
    giftBow: '#F2E8CF',
  },
};

export function resolveStockingTheme(
  queryParam: string | null,
  token: string | null
): StockingThemeId {
  if (queryParam && (ALL_THEMES as readonly string[]).includes(queryParam)) {
    return queryParam as StockingThemeId;
  }

  if (!token) return 'classic-red';

  // Formato v3 Base62 alfanumérico: prefixo "30".."35" (autenticado via AES-GCM AAD)
  const v3Match = token.trim().match(/^3([0-5])[0-9A-Za-z]+$/);
  if (v3Match?.[1]) {
    const index = Number(v3Match[1]);
    if (ALL_THEMES[index]) return ALL_THEMES[index];
  }

  // Formato v2 binário legado: byte 0 = (0x20 | styleIndex)
  const v2Theme = extractV2ThemeFromToken(token);
  if (v2Theme) return v2Theme;

  let hash = 0;
  for (let i = 0; i < token.length; i++) {
    hash = (hash * 31 + token.charCodeAt(i)) >>> 0;
  }
  return ALL_THEMES[hash % ALL_THEMES.length];
}

function extractV2ThemeFromToken(token: string): StockingThemeId | null {
  try {
    const clean = token.trim();
    if (clean.length < 2) return null;
    const base64 = clean.slice(0, 4).replace(/-/g, '+').replace(/_/g, '/').padEnd(4, '=');
    const firstByte = window.atob(base64).charCodeAt(0);
    if ((firstByte & 0xf0) === 0x20) {
      const index = firstByte & 0x0f;
      return ALL_THEMES[index] ?? null;
    }
    return null;
  } catch {
    return null;
  }
}

interface ChristmasStockingProps {
  theme: StockingThemeId;
  isRummaging: boolean;
}

export function ChristmasStocking({ theme, isRummaging }: ChristmasStockingProps) {
  const p = PALETTES[theme];
  const clipId = `stocking-clip-${theme}`;

  return (
    <div className={`stocking-stage ${isRummaging ? 'is-rummaging' : ''}`} aria-hidden="true">
      {/* Estrelinhas que saltam da abertura da meia durante o vasculhar */}
      <div className="rummage-sparks">
        <span className="rummage-spark spark-1" />
        <span className="rummage-spark spark-2" />
        <span className="rummage-spark spark-3" />
        <span className="rummage-spark spark-4" />
        <span className="rummage-spark spark-5" />
      </div>

      <svg className="stocking-svg" viewBox="0 0 180 206" fill="none">
        <defs>
          <clipPath id={clipId}>
            <path d="M56 50 H126 V118 C126 130 122 140 114 148 L94 166 C74 184 44 182 32 164 C20 146 26 122 44 110 L56 102 Z" />
          </clipPath>
        </defs>

        {/* Presente espiando de dentro da meia — identidade Meia D ("NoPeek!") do app */}
        <g className="peeking-gift" transform="rotate(-10 86 28)">
          <rect x="68" y="8" width="34" height="28" rx="4.5" fill={p.giftBox} />
          <rect x="82" y="8" width="6" height="28" fill="#F2E8CF" />
          <rect x="68" y="19" width="34" height="5.5" fill="#F2E8CF" />
          <circle cx="80" cy="6" r="4.5" stroke={p.giftBow} strokeWidth="2.8" />
          <circle cx="90" cy="6" r="4.5" stroke={p.giftBow} strokeWidth="2.8" />
        </g>

        {/* Alça para pendurar */}
        <path
          d="M116 32 C128 14 144 20 134 38"
          stroke={p.loop}
          strokeWidth="6"
          strokeLinecap="round"
          fill="none"
        />

        {/* Corpo principal da meia */}
        <path
          d="M56 50 H126 V118 C126 130 122 140 114 148 L94 166 C74 184 44 182 32 164 C20 146 26 122 44 110 L56 102 Z"
          fill={p.body}
          stroke="rgba(0,0,0,0.18)"
          strokeWidth="2"
        />

        {/* Desenhos internos recortados no formato da meia */}
        <g clipPath={`url(#${clipId})`}>
          <path d="M108 46 H134 V184 H108 Z" fill={p.bodyShade} opacity="0.35" />
          <circle cx="122" cy="132" r="22" fill={p.heelToe} />
          <circle cx="38" cy="150" r="26" fill={p.heelToe} />

          {theme === 'classic-red' && (
            <g stroke={p.accent} strokeWidth="2.8" strokeLinecap="round">
              <line x1="90" y1="74" x2="90" y2="110" />
              <line x1="72" y1="92" x2="108" y2="92" />
              <line x1="77" y1="79" x2="103" y2="105" />
              <line x1="103" y1="79" x2="77" y2="105" />
              <circle cx="90" cy="92" r="4" fill={p.accent} />
            </g>
          )}

          {theme === 'emerald-tree' && (
            <g>
              <polygon points="90,68 72,90 108,90" fill="#34D399" />
              <polygon points="90,80 68,106 112,106" fill="#10B981" />
              <rect x="86" y="106" width="8" height="10" rx="2" fill="#F2E8CF" />
              <circle cx="90" cy="66" r="4.5" fill={p.accent} />
              <circle cx="82" cy="94" r="2.8" fill="#DA2C38" />
              <circle cx="97" cy="98" r="2.8" fill={p.accent} />
            </g>
          )}

          {theme === 'candy-cane' && (
            <g stroke={p.accent} strokeWidth="11" opacity="0.9">
              <line x1="36" y1="60" x2="140" y2="102" />
              <line x1="36" y1="90" x2="140" y2="132" />
              <line x1="20" y1="114" x2="128" y2="158" />
            </g>
          )}

          {theme === 'midnight-snow' && (
            <g fill={p.accent}>
              <path d="M96 76 A14 14 0 1 0 96 104 A10 10 0 1 1 96 76 Z" />
              <circle cx="72" cy="76" r="2.5" />
              <circle cx="106" cy="90" r="3" />
              <circle cx="80" cy="114" r="2.5" />
              <circle cx="98" cy="118" r="2" />
            </g>
          )}

          {theme === 'ginger-cocoa' && (
            <g>
              <path
                d="M52 78 Q62 88 72 78 T92 78 T112 78 T132 78"
                stroke={p.accent}
                strokeWidth="4"
                strokeLinecap="round"
                fill="none"
              />
              <circle cx="76" cy="102" r="4.5" fill="#DA2C38" />
              <circle cx="92" cy="102" r="4.5" fill="#34D399" />
              <circle cx="108" cy="102" r="4.5" fill="#F2E8CF" />
            </g>
          )}

          {theme === 'royal-gold' && (
            <g fill={p.accent}>
              <path d="M90 70 L94 88 L112 92 L94 96 L90 114 L86 96 L68 92 L86 88 Z" />
              <circle cx="72" cy="74" r="2.2" opacity="0.8" />
              <circle cx="108" cy="110" r="2.2" opacity="0.8" />
            </g>
          )}
        </g>

        {/* Punho fofinho no topo da meia */}
        <g className="stocking-cuff">
          <rect
            x="48"
            y="28"
            width="86"
            height="32"
            rx="15"
            fill={p.cuff}
            stroke={p.cuffShadow}
            strokeWidth="2.5"
          />
          <path
            d="M56 44 Q70 50 84 44 T112 44 T128 44"
            stroke={p.cuffShadow}
            strokeWidth="2.5"
            strokeLinecap="round"
            fill="none"
          />
          <line x1="122" y1="58" x2="132" y2="72" stroke={p.loop} strokeWidth="2.2" />
          <line x1="116" y1="58" x2="120" y2="78" stroke={p.loop} strokeWidth="2.2" />
          <circle cx="132" cy="74" r="5.5" fill={p.cuff} stroke={p.cuffShadow} strokeWidth="1.5" />
          <circle cx="120" cy="80" r="5.5" fill={p.cuff} stroke={p.cuffShadow} strokeWidth="1.5" />
        </g>
      </svg>
    </div>
  );
}
