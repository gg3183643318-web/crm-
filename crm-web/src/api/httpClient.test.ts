import { afterEach, describe, expect, it, vi } from 'vitest';
import { ApiError, createHttpClient } from './httpClient';

describe('httpClient', () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('joins base url and query params, then unwraps response data', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: () =>
        Promise.resolve({
          code: 0,
          message: 'success',
          data: [{ id: 1, customerName: '龙岗水务集团' }]
        })
    });
    vi.stubGlobal('fetch', fetchMock);

    const client = createHttpClient({ baseUrl: 'http://localhost:8080/api' });
    const result = await client.get('/customers/tree', {
      keyword: '水务',
      status: undefined
    });

    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8080/api/customers/tree?keyword=%E6%B0%B4%E5%8A%A1', {
      headers: { Accept: 'application/json' },
      method: 'GET'
    });
    expect(result).toEqual([{ id: 1, customerName: '龙岗水务集团' }]);
  });

  it('throws ApiError when backend response code is not zero', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        json: () => Promise.resolve({ code: 40001, message: '客户不存在', data: null })
      })
    );

    const client = createHttpClient({ baseUrl: '/api' });

    await expect(client.get('/customers/999')).rejects.toMatchObject({
      name: 'ApiError',
      code: 40001,
      message: '客户不存在'
    } satisfies Partial<ApiError>);
  });

  it('posts JSON bodies and unwraps response data', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: () =>
        Promise.resolve({
          code: 0,
          message: 'success',
          data: { hasStrongDuplicate: false, matches: [] }
        })
    });
    vi.stubGlobal('fetch', fetchMock);

    const client = createHttpClient({ baseUrl: '/api' });
    const result = await client.post('/customers/duplicate-check', { customerName: '全新水务客户' });

    expect(fetchMock).toHaveBeenCalledWith('/api/customers/duplicate-check', {
      body: JSON.stringify({ customerName: '全新水务客户' }),
      headers: { Accept: 'application/json', 'Content-Type': 'application/json' },
      method: 'POST'
    });
    expect(result).toEqual({ hasStrongDuplicate: false, matches: [] });
  });
});
