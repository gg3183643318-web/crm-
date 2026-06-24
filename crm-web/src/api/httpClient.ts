export interface ApiEnvelope<T> {
  code: number;
  message: string;
  data: T;
}

export interface HttpClientOptions {
  baseUrl?: string;
  fetcher?: typeof fetch;
}

export type QueryParams = Record<string, string | number | boolean | undefined>;

export class ApiError extends Error {
  code: number;
  status?: number;

  constructor(message: string, options: { code: number; status?: number }) {
    super(message);
    this.name = 'ApiError';
    this.code = options.code;
    this.status = options.status;
  }
}

export interface HttpClient {
  get<T>(path: string, query?: QueryParams): Promise<T>;
  post<T, B = unknown>(path: string, body?: B): Promise<T>;
}

export function createHttpClient(options: HttpClientOptions = {}): HttpClient {
  const baseUrl = normalizeBaseUrl(options.baseUrl ?? getDefaultBaseUrl());
  const fetcher = options.fetcher ?? fetch;

  return {
    async get<T>(path: string, query?: QueryParams) {
      const response = await fetcher(buildUrl(baseUrl, path, query), {
        headers: { Accept: 'application/json' },
        method: 'GET'
      });

      return unwrapResponse<T>(response);
    },

    async post<T, B = unknown>(path: string, body?: B) {
      const response = await fetcher(buildUrl(baseUrl, path), {
        body: JSON.stringify(body ?? {}),
        headers: { Accept: 'application/json', 'Content-Type': 'application/json' },
        method: 'POST'
      });

      return unwrapResponse<T>(response);
    }
  };
}

async function unwrapResponse<T>(response: Response): Promise<T> {
  const body = (await response.json()) as ApiEnvelope<T>;

  if (!response.ok) {
    throw new ApiError(body.message || `HTTP ${response.status}`, {
      code: body.code ?? response.status,
      status: response.status
    });
  }

  if (body.code !== 0) {
    throw new ApiError(body.message || 'API request failed', { code: body.code });
  }

  return body.data;
}

function getDefaultBaseUrl() {
  return import.meta.env.VITE_CRM_API_BASE_URL || '/api';
}

function normalizeBaseUrl(baseUrl: string) {
  return baseUrl.endsWith('/') ? baseUrl.slice(0, -1) : baseUrl;
}

function buildUrl(baseUrl: string, path: string, query?: QueryParams) {
  const normalizedPath = path.startsWith('/') ? path : `/${path}`;
  const url = `${baseUrl}${normalizedPath}`;
  const params = new URLSearchParams();

  for (const [key, value] of Object.entries(query ?? {})) {
    if (value === undefined) continue;
    params.set(key, String(value));
  }

  const queryString = params.toString();
  return queryString ? `${url}?${queryString}` : url;
}
