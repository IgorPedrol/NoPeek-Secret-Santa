import { Eye, Gift, Loader2 } from 'lucide-react';
import { messages } from '../i18n/messages';
import { CardSnowCap } from './CardSnowCap';
import { ChristmasStocking, type StockingThemeId } from './ChristmasStocking';

interface GiftBoxCardProps {
  loading: boolean;
  slowServer?: boolean;
  wasHidden?: boolean;
  stockingTheme: StockingThemeId;
  onReveal: () => void;
}

export function GiftBoxCard({
  loading,
  slowServer = false,
  wasHidden = false,
  stockingTheme,
  onReveal,
}: GiftBoxCardProps) {
  return (
    <section className="card card-enter" aria-live="polite">
      <CardSnowCap />
      <div className="badge">
        <span>NoPeek · Secret Santa</span>
      </div>

      <button
        type="button"
        className={`gift-trigger ${loading ? 'is-opening' : ''}`}
        onClick={onReveal}
        disabled={loading}
        aria-label={messages.stockingAriaLabel}
      >
        <div className="gift-glow" aria-hidden="true" />
        <ChristmasStocking theme={stockingTheme} isRummaging={loading} />
      </button>

      <h1 className="card-title">
        {wasHidden ? messages.hiddenTitle : messages.revealTitle}
      </h1>

      <p className="card-subtitle">
        {wasHidden ? messages.hiddenSubtitle : messages.revealSubtitle}
      </p>

      <div className="privacy-notice">
        <Eye size={16} aria-hidden="true" />
        <span>{messages.privacyNotice}</span>
      </div>

      <button
        type="button"
        className="btn-primary"
        onClick={onReveal}
        disabled={loading}
      >
        {loading ? (
          <>
            <Loader2 size={18} className="spin" aria-hidden="true" />
            <span>{slowServer ? messages.wakingServer : messages.rummaging}</span>
          </>
        ) : (
          <>
            <Gift size={18} aria-hidden="true" />
            <span>{wasHidden ? messages.showAgain : messages.revealButton}</span>
          </>
        )}
      </button>
    </section>
  );
}
