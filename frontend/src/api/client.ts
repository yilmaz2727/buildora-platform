const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080').replace(/\/$/, '')

export class ApiError extends Error {
  status: number

  constructor(status: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

const tokenKey = 'buildora.accessToken'

export const authStorage = {
  getToken: () => sessionStorage.getItem(tokenKey),
  setToken: (token: string) => sessionStorage.setItem(tokenKey, token),
  clear: () => sessionStorage.removeItem(tokenKey),
}

type RequestOptions = Omit<RequestInit, 'body'> & { body?: unknown; authenticated?: boolean }

export async function apiRequest<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const { body, authenticated = false, headers, ...requestInit } = options
  const requestHeaders = new Headers(headers)
  if (body !== undefined) requestHeaders.set('Content-Type', 'application/json')
  if (authenticated) {
    const token = authStorage.getToken()
    if (token) requestHeaders.set('Authorization', `Bearer ${token}`)
  }

  let response: Response
  try {
    response = await fetch(`${apiBaseUrl}${path}`, {
      ...requestInit,
      headers: requestHeaders,
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError(0, "Backend API'ye bağlanılamadı. Backend servisinin çalıştığını kontrol edin.")
  }

  if (response.status === 401 && authenticated) {
    authStorage.clear()
    window.dispatchEvent(new Event('buildora:unauthorized'))
  }

  if (!response.ok) {
    let message = 'İşlem sırasında bir hata oluştu.'
    try {
      const payload = (await response.json()) as { error?: string }
      if (payload.error) message = payload.error
    } catch {
      // Empty/non-JSON error responses retain the generic message.
    }
    throw new ApiError(response.status, message)
  }

  if (response.status === 204) return undefined as T
  return (await response.json()) as T
}
