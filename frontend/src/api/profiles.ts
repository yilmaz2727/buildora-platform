import { apiRequest, ApiError } from './client'
import type { Profile } from '../types'

export type ProfileInput = Omit<Profile, 'userId' | 'name' | 'hasPhoto' | 'education' | 'experiences' | 'projects' | 'certifications'>

export const profilesApi = {
  mine: () => apiRequest<Profile>('/api/users/me/profile', { authenticated: true }),
  update: (input: ProfileInput) => apiRequest<Profile>('/api/users/me/profile', {
    method: 'PUT', authenticated: true, body: input,
  }),
  get: (userId: number) => apiRequest<Profile>(`/api/users/${userId}/profile`, { authenticated: true }),
  add: <T>(section: string, value: T) => apiRequest<T>(`/api/users/me/profile/${section}`, { method: 'POST', authenticated: true, body: value }),
  updateEntry: <T>(section: string, id: number, value: T) => apiRequest<T>(`/api/users/me/profile/${section}/${id}`, { method: 'PUT', authenticated: true, body: value }),
  remove: (section: string, id: number) => apiRequest<void>(`/api/users/me/profile/${section}/${id}`, { method: 'DELETE', authenticated: true }),
  photo: async (userId: number) => {
    const response = await fetch(`${(import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080').replace(/\/$/, '')}/api/users/${userId}/profile/photo`, { headers: { Authorization: `Bearer ${sessionStorage.getItem('buildora.accessToken') ?? ''}` } })
    if (!response.ok) throw new ApiError(response.status, 'Fotoğraf yüklenemedi.')
    return response.blob()
  },
  uploadPhoto: async (file: File) => {
    const body = new FormData(); body.append('file', file)
    const response = await fetch(`${(import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080').replace(/\/$/, '')}/api/users/me/profile/photo`, { method: 'POST', headers: { Authorization: `Bearer ${sessionStorage.getItem('buildora.accessToken') ?? ''}` }, body })
    if (!response.ok) { const data = await response.json().catch(() => ({})) as {error?: string}; throw new ApiError(response.status, data.error ?? 'Fotoğraf kaydedilemedi.') }
  },
  removePhoto: () => apiRequest<void>('/api/users/me/profile/photo', { method: 'DELETE', authenticated: true }),
}
