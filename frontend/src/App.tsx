import { resolveStockingTheme } from './components/ChristmasStocking';
import { ErrorCard } from './components/ErrorCard';
import { FestiveDecorations } from './components/FestiveDecorations';
import { GiftBoxCard } from './components/GiftBoxCard';
import { PrivacyPage } from './components/PrivacyPage';
import { RevealedCard } from './components/RevealedCard';
import { Snowfall } from './components/Snowfall';
import { ThemeToggleButton } from './components/ThemeToggleButton';
import { useReveal } from './hooks/useReveal';
import { useThemeMode } from './hooks/useThemeMode';
import { messages } from './i18n/messages';

function extractTokenFromLocation(): string | null {
  const pathname = window.location.pathname.replace(/\/+$/, '');
  const match = pathname.match(/^\/r\/([^/]+)$/);
  if (match?.[1]) {
    return decodeURIComponent(match[1]);
  }

  const hashToken = window.location.hash.replace(/^#\/?/, '').trim();
  if (hashToken) {
    return decodeURIComponent(hashToken);
  }

  return null;
}

function extractStockingParam(): string | null {
  return new URLSearchParams(window.location.search).get('m');
}

function isPrivacyRoute(): boolean {
  const pathname = window.location.pathname.replace(/\/+$/, '').toLowerCase();
  return pathname === '/privacy' || pathname === '/privacidade';
}

export function App() {
  const { isDark, toggleTheme } = useThemeMode();

  if (isPrivacyRoute()) {
    return <PrivacyPage isDark={isDark} onToggleTheme={toggleTheme} />;
  }

  const token = extractTokenFromLocation();
  const stockingTheme = resolveStockingTheme(extractStockingParam(), token);
  const { state, reveal, hide } = useReveal(token);

  return (
    <main className="page">
      <FestiveDecorations />
      <Snowfall />

      <ThemeToggleButton
        isDark={isDark}
        onToggle={toggleTheme}
        className="theme-toggle-floating"
      />

      <div className="content-shell">
        {state.status === 'closed' && (
          <GiftBoxCard
            loading={false}
            stockingTheme={stockingTheme}
            onReveal={reveal}
          />
        )}

        {state.status === 'loading' && (
          <GiftBoxCard
            loading={true}
            slowServer={state.slowServer}
            wasHidden={state.wasHidden}
            stockingTheme={stockingTheme}
            onReveal={reveal}
          />
        )}

        {state.status === 'hidden' && (
          <GiftBoxCard
            loading={false}
            wasHidden={true}
            stockingTheme={stockingTheme}
            onReveal={reveal}
          />
        )}

        {state.status === 'revealed' && (
          <RevealedCard data={state.data} onHide={hide} />
        )}

        {state.status === 'error' && (
          <ErrorCard error={state.error} onRetry={reveal} />
        )}

        <footer className="footer">
          <span>
            {messages.footer}{' '}
            <a href="/privacy" className="footer-link">
              {messages.privacyLinkLabel}
            </a>
          </span>
        </footer>
      </div>
    </main>
  );
}

export default App;
