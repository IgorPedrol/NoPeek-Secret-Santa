import { useCallback, useEffect, useState } from 'react';
import { messages } from '../i18n/messages';
import { RevealApiError, resolverCodigoCurto, revelarAmigoSecreto } from '../services/revealApi';
import type { RevelacaoResponse, RevealError } from '../types/reveal';

export type InviteTarget =
  | { kind: 'token'; value: string }
  | { kind: 'shortCode'; value: string };

export type RevealState =
  | { status: 'closed' }
  | { status: 'loading'; wasHidden: boolean; slowServer: boolean }
  | { status: 'revealed'; data: RevelacaoResponse }
  | { status: 'hidden'; data: RevelacaoResponse }
  | { status: 'error'; error: RevealError };

const RUMMAGE_MIN_DURATION_MS = 1150;
const REOPEN_RUMMAGE_DURATION_MS = 650;
const COLD_START_HINT_DELAY_MS = 4000;

function wait(ms: number): Promise<void> {
  return new Promise((resolve) => window.setTimeout(resolve, ms));
}

export function useReveal(target: InviteTarget | null) {
  const [resolvedToken, setResolvedToken] = useState<string | null>(() =>
    target?.kind === 'token' ? target.value : null
  );

  const [state, setState] = useState<RevealState>(() =>
    target
      ? { status: 'closed' }
      : {
          status: 'error',
          error: {
            code: 'MISSING_TOKEN',
            title: messages.missingTokenTitle,
            message: messages.missingTokenMessage,
            canRetry: false,
          },
        }
  );

  // Pré-resolve o código curto na borda da Cloudflare (~10ms) para já exibir a meia correta
  useEffect(() => {
    if (target?.kind !== 'shortCode') return;
    let cancelled = false;

    resolverCodigoCurto(target.value)
      .then((token) => {
        if (!cancelled) {
          setResolvedToken(token);
        }
      })
      .catch((err) => {
        if (cancelled) return;
        if (err instanceof RevealApiError && !err.revealError.canRetry) {
          setState({ status: 'error', error: err.revealError });
        }
      });

    return () => {
      cancelled = true;
    };
  }, [target]);

  const reveal = useCallback(async () => {
    if (!target) return;

    if (state.status === 'hidden') {
      const cachedData = state.data;
      setState({ status: 'loading', wasHidden: true, slowServer: false });
      await wait(REOPEN_RUMMAGE_DURATION_MS);
      setState({ status: 'revealed', data: cachedData });
      return;
    }

    setState({ status: 'loading', wasHidden: false, slowServer: false });

    const slowTimer = window.setTimeout(() => {
      setState((current) =>
        current.status === 'loading' ? { ...current, slowServer: true } : current
      );
    }, COLD_START_HINT_DELAY_MS);

    try {
      const activeToken =
        resolvedToken ??
        (target.kind === 'token'
          ? target.value
          : await resolverCodigoCurto(target.value));

      if (!resolvedToken) {
        setResolvedToken(activeToken);
      }

      const [data] = await Promise.all([
        revelarAmigoSecreto(activeToken),
        wait(RUMMAGE_MIN_DURATION_MS),
      ]);
      window.clearTimeout(slowTimer);
      setState({ status: 'revealed', data });
    } catch (err) {
      window.clearTimeout(slowTimer);
      if (err instanceof RevealApiError) {
        setState({ status: 'error', error: err.revealError });
        return;
      }

      setState({
        status: 'error',
        error: {
          code: 'NETWORK_ERROR',
          title: messages.unexpectedErrorTitle,
          message: messages.unexpectedErrorMessage,
          canRetry: true,
        },
      });
    }
  }, [target, resolvedToken, state]);

  const hide = useCallback(() => {
    setState((current) =>
      current.status === 'revealed' ? { status: 'hidden', data: current.data } : current
    );
  }, []);

  return { state, resolvedToken, reveal, hide };
}
