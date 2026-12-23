export interface Env {
  HEALTH_URL: string;
}

const DEFAULT_HEALTH_URL = 'https://amigo-secreto-api-crno.onrender.com/api/v1/health';
const TIMEOUT_MS = 15_000;

async function pingBackend(healthUrl: string): Promise<{ ok: boolean; status: number }> {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), TIMEOUT_MS);

  try {
    const response = await fetch(healthUrl, {
      method: 'GET',
      headers: {
        'User-Agent': 'NoPeek-KeepAlive/1.0',
        Accept: 'application/json',
      },
      signal: controller.signal,
    });
    return { ok: response.ok, status: response.status };
  } finally {
    clearTimeout(timer);
  }
}

export default {
  async scheduled(
    _controller: ScheduledController,
    env: Env,
    ctx: ExecutionContext
  ): Promise<void> {
    const targetUrl = env.HEALTH_URL || DEFAULT_HEALTH_URL;
    ctx.waitUntil(
      pingBackend(targetUrl)
        .then(({ ok, status }) => {
          console.log(`[NoPeek Keep-Alive] ${targetUrl} -> HTTP ${status} (ok=${ok})`);
        })
        .catch((error: unknown) => {
          console.warn('[NoPeek Keep-Alive] Falha ao pingar back-end:', String(error));
        })
    );
  },

  async fetch(): Promise<Response> {
    return new Response('NoPeek Keep-Alive Worker ativo.', {
      status: 200,
      headers: { 'Content-Type': 'text/plain; charset=utf-8' },
    });
  },
};
