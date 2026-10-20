import { apiRequest, authStorage } from './client'
import type { LoginResponse, User } from '../types'

export const authApi = {
  register: (payload: { name: string; email: string; password: string }) =>
    apiRequest<User>('/api/auth/register', { method: 'POST', body: payload }),
  login: async (payload: { email: string; password: string }) => {
    const response = await apiRequest<LoginResponse>('/api/auth/login', { method: 'POST', body: payload })
    authStorage.setToken(response.accessToken)
    return response
  },
  me: () => apiRequest<User>('/api/users/me', { authenticated: true }),
  logout: () => authStorage.clear(),
}
