function CornerWreath({ side }: { side: 'left' | 'right' }) {
  return (
    <svg
      className={`festive-wreath festive-wreath-${side}`}
      viewBox="0 0 180 180"
      fill="none"
      aria-hidden="true"
    >
      <circle cx="90" cy="90" r="62" stroke="#065F46" strokeWidth="26" strokeDasharray="14 6" />
      <circle cx="90" cy="90" r="56" stroke="#059669" strokeWidth="18" strokeDasharray="10 8" />
      <circle cx="90" cy="90" r="48" stroke="#043F2E" strokeWidth="10" />
      <circle
        cx="90"
        cy="90"
        r="58"
        stroke="#6EE7B7"
        strokeWidth="2.8"
        strokeDasharray="18 22"
        strokeLinecap="round"
      />
      <circle cx="48" cy="52" r="5" fill="#DA2C38" />
      <circle cx="56" cy="46" r="4.5" fill="#E13A46" />
      <circle cx="132" cy="52" r="5" fill="#DA2C38" />
      <circle cx="124" cy="46" r="4.5" fill="#E13A46" />
      <circle cx="42" cy="116" r="5" fill="#DA2C38" />
      <circle cx="138" cy="116" r="5" fill="#DA2C38" />
      <circle cx="90" cy="34" r="5.5" fill="#F2E8CF" />
      <circle cx="34" cy="84" r="4.5" fill="#F2E8CF" />
      <circle cx="146" cy="84" r="4.5" fill="#F2E8CF" />
      <path d="M90 140 L68 164 L78 168 L90 148 L102 168 L112 164 Z" fill="#B4202B" />
      <ellipse cx="74" cy="142" rx="16" ry="10" transform="rotate(-18 74 142)" fill="#DA2C38" />
      <ellipse cx="106" cy="142" rx="16" ry="10" transform="rotate(18 106 142)" fill="#DA2C38" />
      <circle cx="90" cy="142" r="7" fill="#A81D27" />
      <circle cx="90" cy="142" r="3" fill="#F2E8CF" />
    </svg>
  );
}

function GingerbreadCookie({ className }: { className: string }) {
  return (
    <svg className={className} viewBox="0 0 110 130" fill="none" aria-hidden="true">
      <circle cx="55" cy="28" r="18" fill="#B86B35" stroke="#8A4B1F" strokeWidth="2.5" />
      <rect x="35" y="44" width="40" height="44" rx="14" fill="#B86B35" stroke="#8A4B1F" strokeWidth="2.5" />
      <rect x="12" y="48" width="28" height="14" rx="7" transform="rotate(-14 12 48)" fill="#B86B35" stroke="#8A4B1F" strokeWidth="2.5" />
      <rect x="70" y="42" width="28" height="14" rx="7" transform="rotate(14 70 42)" fill="#B86B35" stroke="#8A4B1F" strokeWidth="2.5" />
      <rect x="35" y="80" width="16" height="34" rx="8" transform="rotate(8 35 80)" fill="#B86B35" stroke="#8A4B1F" strokeWidth="2.5" />
      <rect x="59" y="82" width="16" height="34" rx="8" transform="rotate(-8 59 82)" fill="#B86B35" stroke="#8A4B1F" strokeWidth="2.5" />
      <circle cx="49" cy="25" r="2.6" fill="#F2E8CF" />
      <circle cx="61" cy="25" r="2.6" fill="#F2E8CF" />
      <path d="M48 33 Q55 39 62 33" stroke="#F2E8CF" strokeWidth="2.5" strokeLinecap="round" />
      <path d="M46 47 L55 51 L46 55 Z" fill="#DA2C38" />
      <path d="M64 47 L55 51 L64 55 Z" fill="#DA2C38" />
      <circle cx="55" cy="51" r="2.5" fill="#F2E8CF" />
      <circle cx="55" cy="63" r="3.6" fill="#34D399" />
      <circle cx="55" cy="75" r="3.6" fill="#DA2C38" />
      <path d="M18 52 Q21 57 24 53" stroke="#F2E8CF" strokeWidth="2.2" strokeLinecap="round" />
      <path d="M86 52 Q89 57 92 53" stroke="#F2E8CF" strokeWidth="2.2" strokeLinecap="round" />
      <path d="M36 104 Q41 108 46 104" stroke="#F2E8CF" strokeWidth="2.2" strokeLinecap="round" />
      <path d="M64 104 Q69 108 74 104" stroke="#F2E8CF" strokeWidth="2.2" strokeLinecap="round" />
    </svg>
  );
}

function FestiveStar({ className, color = '#F2E8CF' }: { className: string; color?: string }) {
  return (
    <svg className={className} viewBox="0 0 64 64" fill="none" aria-hidden="true">
      <path
        d="M32 4 L37.5 26.5 L60 32 L37.5 37.5 L32 60 L26.5 37.5 L4 32 L26.5 26.5 Z"
        fill={color}
      />
      <circle cx="32" cy="32" r="4" fill="#34D399" opacity="0.7" />
    </svg>
  );
}

function HollyCorner({ side }: { side: 'left' | 'right' }) {
  return (
    <svg
      className={`holly-corner holly-corner-${side}`}
      viewBox="0 0 150 110"
      fill="none"
      aria-hidden="true"
    >
      <path d="M10 92 Q42 36 92 46 Q62 82 10 92 Z" fill="#059669" stroke="#6EE7B7" strokeWidth="1.6" />
      <path d="M26 98 Q78 56 134 80 Q86 104 26 98 Z" fill="#065F46" stroke="#6EE7B7" strokeWidth="1.6" />
      <path d="M16 74 Q24 28 60 18 Q48 56 16 74 Z" fill="#047857" stroke="#6EE7B7" strokeWidth="1.5" />
      <circle cx="56" cy="68" r="7.2" fill="#DA2C38" />
      <circle cx="71" cy="73" r="6.8" fill="#DA2C38" />
      <circle cx="63" cy="57" r="6.2" fill="#E13A46" />
      <circle cx="54" cy="65" r="2" fill="#F2E8CF" opacity="0.6" />
      <circle cx="69" cy="70" r="1.8" fill="#F2E8CF" opacity="0.6" />
      <circle cx="61" cy="54" r="1.8" fill="#F2E8CF" opacity="0.6" />
    </svg>
  );
}

interface LightBulbPoint {
  x: number;
  y: number;
  color: string;
  glow: string;
  delaySec: number;
}

const BULB_STYLES = [
  { color: '#F2E8CF', glow: 'rgba(242, 232, 207, 0.85)' },
  { color: '#DA2C38', glow: 'rgba(218, 44, 56, 0.85)' },
  { color: '#6EE7B7', glow: 'rgba(110, 231, 183, 0.85)' },
  { color: '#ECFDF5', glow: 'rgba(236, 253, 245, 0.85)' },
];

const STRING_BULBS: LightBulbPoint[] = (() => {
  const arches = [
    { x0: 150, y0: 4, x1: 340, y1: 52, x2: 530, y2: 18 },
    { x0: 530, y0: 18, x1: 720, y1: 56, x2: 910, y2: 18 },
    { x0: 910, y0: 18, x1: 1100, y1: 52, x2: 1290, y2: 4 },
  ];
  const tSteps = [0.22, 0.45, 0.68, 0.88];
  const points: LightBulbPoint[] = [];
  let idx = 0;

  arches.forEach((arch, archIndex) => {
    const steps = archIndex === 2 ? [0.16, 0.38, 0.62, 0.82] : tSteps;
    for (const t of steps) {
      const omt = 1 - t;
      const x = omt * omt * arch.x0 + 2 * omt * t * arch.x1 + t * t * arch.x2;
      const y = omt * omt * arch.y0 + 2 * omt * t * arch.y1 + t * t * arch.y2;
      const style = BULB_STYLES[idx % BULB_STYLES.length];
      points.push({
        x: Math.round(x * 10) / 10,
        y: Math.round(y * 10) / 10,
        color: style.color,
        glow: style.glow,
        delaySec: (idx % 4) * 0.45,
      });
      idx++;
    }
  });
  return points;
})();

export function FestiveDecorations() {
  return (
    <div className="festive-decorations" aria-hidden="true">
      {/* Pisca-pisca alinhado à paleta Emerald + BerryRed + WarmCream */}
      <div className="string-lights">
        <svg
          className="string-lights-svg"
          viewBox="0 0 1440 86"
          preserveAspectRatio="xMidYMin meet"
        >
          <path
            d="M150 4 Q340 52 530 18 Q720 56 910 18 Q1100 52 1290 4"
            stroke="rgba(110, 231, 183, 0.42)"
            strokeWidth="2.4"
            strokeLinecap="round"
            fill="none"
          />

          {STRING_BULBS.map((bulb, index) => (
            <g
              key={index}
              transform={`translate(${bulb.x}, ${bulb.y})`}
              className="svg-bulb-group"
              style={{ animationDelay: `${bulb.delaySec}s` }}
            >
              <circle cx="0" cy="11" r="11" fill={bulb.glow} opacity="0.32" />
              <rect x="-3" y="-1" width="6" height="5.5" rx="1.5" fill="#043F2E" />
              <ellipse cx="0" cy="11" rx="5.2" ry="7.4" fill={bulb.color} />
              <ellipse cx="-1.6" cy="9" rx="1.3" ry="2.4" fill="#ffffff" opacity="0.55" />
            </g>
          ))}
        </svg>
      </div>

      {/* Guirlandas nos cantos superiores */}
      <CornerWreath side="left" />
      <CornerWreath side="right" />

      {/* Bolas de Natal penduradas nas laterais (desktop/tablet) */}
      <svg className="ornament-bauble bauble-left" viewBox="0 0 100 220" fill="none">
        <line x1="50" y1="0" x2="50" y2="122" stroke="#6EE7B7" strokeWidth="1.6" opacity="0.5" />
        <rect x="42" y="120" width="16" height="10" rx="3" fill="#F2E8CF" />
        <circle cx="50" cy="164" r="35" fill="#DA2C38" />
        <path d="M20 158 Q50 174 80 158" stroke="#F2E8CF" strokeWidth="2.8" fill="none" />
        <path d="M22 174 Q50 190 78 174" stroke="#6EE7B7" strokeWidth="2.4" strokeDasharray="5 5" fill="none" />
        <circle cx="38" cy="148" r="7" fill="#ffffff" opacity="0.22" />
      </svg>

      <svg className="ornament-bauble bauble-right" viewBox="0 0 100 250" fill="none">
        <line x1="50" y1="0" x2="50" y2="148" stroke="#6EE7B7" strokeWidth="1.6" opacity="0.5" />
        <rect x="42" y="146" width="16" height="10" rx="3" fill="#F2E8CF" />
        <circle cx="50" cy="188" r="33" fill="#059669" stroke="#6EE7B7" strokeWidth="2" />
        <path d="M50 164 L54 180 L70 184 L54 188 L50 204 L46 188 L30 184 L46 180 Z" fill="#F2E8CF" />
      </svg>

      {/* Estrelas ao lado do card */}
      <FestiveStar className="side-star side-star-left-top" color="#F2E8CF" />
      <FestiveStar className="side-star side-star-left-bottom" color="#6EE7B7" />
      <FestiveStar className="side-star side-star-right-top" color="#6EE7B7" />
      <FestiveStar className="side-star side-star-right-bottom" color="#F2E8CF" />

      {/* Sino e Bengala Doce nas laterais externas (desktop) */}
      <svg className="ornament-bell" viewBox="0 0 120 120" fill="none">
        <path d="M60 28 C38 28 32 54 26 78 L94 78 C88 54 82 28 60 28 Z" fill="#F2E8CF" stroke="#6EE7B7" strokeWidth="2.5" />
        <circle cx="60" cy="84" r="8" fill="#34D399" />
        <ellipse cx="48" cy="28" rx="14" ry="8" transform="rotate(-18 48 28)" fill="#DA2C38" />
        <ellipse cx="72" cy="28" rx="14" ry="8" transform="rotate(18 72 28)" fill="#DA2C38" />
        <circle cx="60" cy="28" r="5" fill="#B4202B" />
      </svg>

      <svg className="ornament-candy" viewBox="0 0 100 130" fill="none">
        <path d="M68 112 V42 C68 18 32 18 32 42" stroke="#F2E8CF" strokeWidth="16" strokeLinecap="round" fill="none" />
        <path d="M68 112 V42 C68 18 32 18 32 42" stroke="#DA2C38" strokeWidth="16" strokeDasharray="12 12" strokeLinecap="butt" fill="none" />
      </svg>

      {/* Biscoitos Gingerbread */}
      <GingerbreadCookie className="gingerbread gingerbread-left-mid" />
      <GingerbreadCookie className="gingerbread gingerbread-right-mid" />

      {/* Folhas de pinheiro com cerejas nos cantos inferiores */}
      <HollyCorner side="left" />
      <HollyCorner side="right" />
    </div>
  );
}
