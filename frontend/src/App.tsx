import { useMemo } from 'react';
import { resolveStockingTheme } from './components/ChristmasStocking';
import { ErrorCard } from './components/ErrorCard';
import { FestiveDecorations } from './components/FestiveDecorations';
import { GiftBoxCard } from './components/GiftBoxCard';
import { PrivacyPage } from './components/PrivacyPage';
import { RevealedCard } from './components/RevealedCard';
import { Snowfall } from './components/Snowfall';
import { ThemeToggleButton } from './components/ThemeToggleButton';
import { type InviteTarget, useReveal } from './hooks/useReveal';
import { useThemeMode } from './hooks/useThemeMode';
import { messages } from './i18n/messages';

const SHORT_CODE_REGEX = /^[0-9A-Za-z]{6,12}$/;

function extractInviteTargetFromLocation(): InviteTarget | null {
  const pathname = window.location.pathname.replace(/\/+$/, '');

  // Link completo stateless (/r/<token>) — mantido 100% compatível como fallback e legado
  const directMatch = pathname.match(/^\/r\/([^/]+)$/);
  if (directMatch?.[1]) {
    return { kind: 'token', value: decodeURIComponent(directMatch[1]) };
  }

  // Link curto via Cloudflare KV (/<codigo6chars>, ex.: /a7K9mP)
  const shortMatch = pathname.match(/^\/([^/]+)$/);
  if (shortMatch?.[1]) {
    const candidate = decodeURIComponent(shortMatch[1]);
    if (SHORT_CODE_REGEX.test(candidate)) {
      return { kind: 'shortCode', value: candidate };
    }
  }

  const hashToken = window.location.hash.replace(/^#\/?/, '').trim();
  if (hashToken) {
    return { kind: 'token', value: decodeURIComponent(hashToken) };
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
  const target = useMemo(() => extractInviteTargetFromLocation(), []);
  const { state, resolvedToken, reveal, hide } = useReveal(isPrivacyRoute() ? null : target);

  if (isPrivacyRoute()) {
    return <PrivacyPage isDark={isDark} onToggleTheme={toggleTheme} />;
  }

  const stockingTheme = resolveStockingTheme(
    extractStockingParam(),
    resolvedToken ?? target?.value ?? null
  );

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
