import { messages } from '../i18n/messages';
import type { ProblemDetail, RevelacaoResponse, RevealError } from '../types/reveal';

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? '').replace(/\/$/, '');

export class RevealApiError extends Error {
  readonly revealError: RevealError;

  constructor(revealError: RevealError) {
    super(revealError.message);
    this.name = 'RevealApiError';
    this.revealError = revealError;
  }
}

export async function resolverCodigoCurto(code: string): Promise<string> {
  let response: Response;

  try {
    response = await fetch(`/api/resolve/${encodeURIComponent(code)}`, {
      method: 'GET',
      headers: { Accept: 'application/json' },
    });
  } catch {
    throw new RevealApiError({
      code: 'NETWORK_ERROR',
      title: messages.noConnectionTitle,
      message: messages.noConnectionMessage,
      canRetry: true,
    });
  }

  if (response.ok) {
    const data = (await response.json()) as { token?: string };
    if (data.token) {
      return data.token;
    }
  }

  if (response.status === 404) {
    throw new RevealApiError({
      code: 'EXPIRED_TOKEN',
      title: messages.expiredTitle,
      message: messages.expiredMessage,
      canRetry: false,
    });
  }

  if (response.status === 400) {
    throw new RevealApiError({
      code: 'INVALID_TOKEN',
      title: messages.invalidTitle,
      message: messages.invalidMessage,
      canRetry: false,
    });
  }

  throw new RevealApiError({
    code: 'NETWORK_ERROR',
    title: messages.genericErrorTitle,
    message: messages.genericErrorMessage,
    canRetry: true,
  });
}

export async function revelarAmigoSecreto(token: string): Promise<RevelacaoResponse> {
  let response: Response;

  try {
    response = await fetch(`${API_BASE_URL}/api/v1/revelar`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'application/json',
      },
      body: JSON.stringify({ token }),
    });
  } catch {
    throw new RevealApiError({
      code: 'NETWORK_ERROR',
      title: messages.noConnectionTitle,
      message: messages.noConnectionMessage,
      canRetry: true,
    });
  }

  if (response.ok) {
    return (await response.json()) as RevelacaoResponse;
  }

  await parseProblemDetail(response);

  if (response.status === 410) {
    throw new RevealApiError({
      code: 'EXPIRED_TOKEN',
      title: messages.expiredTitle,
      message: messages.expiredMessage,
      canRetry: false,
    });
  }

  if (response.status === 400) {
    throw new RevealApiError({
      code: 'INVALID_TOKEN',
      title: messages.invalidTitle,
      message: messages.invalidMessage,
      canRetry: false,
    });
  }

  throw new RevealApiError({
    code: 'NETWORK_ERROR',
    title: messages.genericErrorTitle,
    message: messages.genericErrorMessage,
    canRetry: true,
  });
}

async function parseProblemDetail(response: Response): Promise<ProblemDetail | null> {
  try {
    return (await response.json()) as ProblemDetail;
  } catch {
    return null;
  }
}
