import { apiRequest } from './client'
import type { Listing, ListingInput, ListingPage, WorkMode } from '../types'

type ListingPayload = ListingInput

export const listingsApi = {
  list: (page: number, size = 20, query = '', workMode: WorkMode | '' = '') =>
    apiRequest<ListingPage>(`/api/listings?page=${page}&size=${size}&query=${encodeURIComponent(query)}${workMode ? `&workMode=${workMode}` : ''}`, { authenticated: true }),
  mine: (page: number, size = 20, expired = false) =>
    apiRequest<ListingPage>(`/api/listings/mine?page=${page}&size=${size}&expired=${expired}`, { authenticated: true }),
  get: (id: number) => apiRequest<Listing>(`/api/listings/${id}`, { authenticated: true }),
  create: (payload: ListingPayload) =>
    apiRequest<Listing>('/api/listings', { method: 'POST', authenticated: true, body: payload }),
  update: (id: number, payload: ListingPayload) =>
    apiRequest<Listing>(`/api/listings/${id}`, { method: 'PUT', authenticated: true, body: payload }),
  remove: (id: number) =>
    apiRequest<void>(`/api/listings/${id}`, { method: 'DELETE', authenticated: true }),
}
