import { messages } from '../i18n/messages';

interface ThemeToggleButtonProps {
  isDark: boolean;
  onToggle: () => void;
  className?: string;
}

/**
 * Botão circular minimalista com a mesma identidade visual e animação spring
 * do app Android (ThemeToggleButton.kt):
 * - Modo Claro: Lua crescente minimalista em preto (#111111) sobre fundo branco.
 * - Modo Escuro: Sol minimalista de 8 raios em branco (#FFFFFF) sobre fundo translúcido.
 */
export function ThemeToggleButton({
  isDark,
  onToggle,
  className = '',
}: ThemeToggleButtonProps) {
  return (
    <button
      type="button"
      className={`theme-toggle-btn ${isDark ? 'is-dark' : 'is-light'} ${className}`.trim()}
      onClick={onToggle}
      aria-label={messages.toggleThemeAriaLabel}
      aria-pressed={isDark}
    >
      <span className="theme-icon theme-icon-moon" aria-hidden="true">
        <svg viewBox="0 0 24 24" width="17" height="17" fill="none">
          <path
            d="M20.2 14.7A8.5 8.5 0 0 1 9.3 3.8a8.5 8.5 0 1 0 10.9 10.9Z"
            fill="#111111"
          />
        </svg>
      </span>
      <span className="theme-icon theme-icon-sun" aria-hidden="true">
        <svg viewBox="0 0 24 24" width="18" height="18" fill="none">
          <circle cx="12" cy="12" r="4.3" fill="#FFFFFF" />
          <g stroke="#FFFFFF" strokeWidth="2.1" strokeLinecap="round">
            <line x1="12" y1="2.4" x2="12" y2="4.9" />
            <line x1="12" y1="19.1" x2="12" y2="21.6" />
            <line x1="2.4" y1="12" x2="4.9" y2="12" />
            <line x1="19.1" y1="12" x2="21.6" y2="12" />
            <line x1="5.2" y1="5.2" x2="7.0" y2="7.0" />
            <line x1="17.0" y1="17.0" x2="18.8" y2="18.8" />
            <line x1="18.8" y1="5.2" x2="17.0" y2="7.0" />
            <line x1="7.0" y1="17.0" x2="5.2" y2="18.8" />
          </g>
        </svg>
      </span>
    </button>
  );
}
