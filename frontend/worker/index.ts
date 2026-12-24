interface KVNamespace {
  get(key: string): Promise<string | null>;
  put(key: string, value: string, options?: { expirationTtl?: number }): Promise<void>;
}

interface Fetcher {
  fetch(input: RequestInfo | URL, init?: RequestInit): Promise<Response>;
}

export interface Env {
  ASSETS: Fetcher;
  SHORT_LINKS: KVNamespace;
  SHORTENER_API_KEY?: string;
}

const BASE62 = '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz';
const CODE_LENGTH = 6;
const MAX_BATCH_SIZE = 100;
const MIN_TTL_SECONDS = 60;
const MAX_TTL_SECONDS = 365 * 24 * 60 * 60;
const DEFAULT_TTL_SECONDS = 30 * 24 * 60 * 60;
const TOKEN_REGEX = /^[0-9A-Za-z_-]{16,512}$/;
const CODE_REGEX = /^[0-9A-Za-z]{6,12}$/;

const NO_STORE_HEADERS = {
  'Content-Type': 'application/json; charset=utf-8',
  'Cache-Control': 'no-store',
  'X-Content-Type-Options': 'nosniff',
};

function jsonResponse(body: unknown, status: number): Response {
  return new Response(JSON.stringify(body), { status, headers: NO_STORE_HEADERS });
}

function timingSafeEqual(a: string, b: string): boolean {
  const enc = new TextEncoder();
  const ab = enc.encode(a);
  const bb = enc.encode(b);
  if (ab.length !== bb.length) return false;
  let diff = 0;
  for (let i = 0; i < ab.length; i++) {
    diff |= ab[i] ^ bb[i];
  }
  return diff === 0;
}

function randomBase62(length: number): string {
  const bytes = new Uint8Array(length);
  crypto.getRandomValues(bytes);
  let out = '';
  for (let i = 0; i < length; i++) {
    out += BASE62[bytes[i] % BASE62.length];
  }
  return out;
}

async function allocateUniqueCode(kv: KVNamespace): Promise<string> {
  for (let attempt = 0; attempt < 4; attempt++) {
    const candidate = randomBase62(CODE_LENGTH);
    const existing = await kv.get(candidate);
    if (existing === null) {
      return candidate;
    }
  }
  return randomBase62(CODE_LENGTH + 2);
}

async function handleShorten(request: Request, env: Env): Promise<Response> {
  if (request.method !== 'POST') {
    return jsonResponse({ error: 'METHOD_NOT_ALLOWED' }, 405);
  }

  const configuredKey = env.SHORTENER_API_KEY?.trim();
  if (!configuredKey) {
    return jsonResponse({ error: 'SHORTENER_NOT_CONFIGURED' }, 503);
  }

  const providedKey = request.headers.get('X-Shortener-Key')?.trim() ?? '';
  if (!providedKey || !timingSafeEqual(providedKey, configuredKey)) {
    return jsonResponse({ error: 'UNAUTHORIZED' }, 401);
  }

  let body: { tokens?: unknown; ttlSeconds?: unknown };
  try {
    body = (await request.json()) as { tokens?: unknown; ttlSeconds?: unknown };
  } catch {
    return jsonResponse({ error: 'INVALID_JSON' }, 400);
  }

  if (!Array.isArray(body.tokens) || body.tokens.length === 0 || body.tokens.length > MAX_BATCH_SIZE) {
    return jsonResponse({ error: 'INVALID_TOKENS_BATCH' }, 400);
  }

  const tokens: string[] = [];
  for (const item of body.tokens) {
    if (typeof item !== 'string' || !TOKEN_REGEX.test(item.trim())) {
      return jsonResponse({ error: 'INVALID_TOKEN_FORMAT' }, 400);
    }
    tokens.push(item.trim());
  }

  const rawTtl = typeof body.ttlSeconds === 'number' && Number.isFinite(body.ttlSeconds)
    ? Math.floor(body.ttlSeconds)
    : DEFAULT_TTL_SECONDS;
  const ttlSeconds = Math.min(MAX_TTL_SECONDS, Math.max(MIN_TTL_SECONDS, rawTtl));

  const codes = await Promise.all(
    tokens.map(async (token) => {
      const code = await allocateUniqueCode(env.SHORT_LINKS);
      await env.SHORT_LINKS.put(code, token, { expirationTtl: ttlSeconds });
      return code;
    })
  );

  console.log(JSON.stringify({ event: 'short_links_created', count: codes.length, ttlSeconds }));
  return jsonResponse({ codes }, 200);
}

async function handleResolve(request: Request, code: string, env: Env): Promise<Response> {
  if (request.method !== 'GET') {
    return jsonResponse({ error: 'METHOD_NOT_ALLOWED' }, 405);
  }

  if (!CODE_REGEX.test(code)) {
    return jsonResponse({ error: 'INVALID_CODE' }, 400);
  }

  const token = await env.SHORT_LINKS.get(code);
  if (!token) {
    return jsonResponse({ error: 'NOT_FOUND' }, 404);
  }

  return jsonResponse({ token }, 200);
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const url = new URL(request.url);
    const pathname = url.pathname.replace(/\/+$/, '');

    if (pathname === '/api/shorten') {
      return handleShorten(request, env);
    }

    const resolveMatch = pathname.match(/^\/api\/resolve\/([^/]+)$/);
    if (resolveMatch?.[1]) {
      return handleResolve(request, decodeURIComponent(resolveMatch[1]), env);
    }

    if (pathname.startsWith('/api/')) {
      return jsonResponse({ error: 'NOT_FOUND' }, 404);
    }

    return env.ASSETS.fetch(request);
  },
};
