import { apiRequest } from './client'
import type { Listing, ListingPage } from '../types'

type ListingPayload = { title: string; description: string }

export const listingsApi = {
  list: (page: number, size = 20) =>
    apiRequest<ListingPage>(`/api/listings?page=${page}&size=${size}`, { authenticated: true }),
  get: (id: number) => apiRequest<Listing>(`/api/listings/${id}`, { authenticated: true }),
  create: (payload: ListingPayload) =>
    apiRequest<Listing>('/api/listings', { method: 'POST', authenticated: true, body: payload }),
  update: (id: number, payload: ListingPayload) =>
    apiRequest<Listing>(`/api/listings/${id}`, { method: 'PUT', authenticated: true, body: payload }),
  remove: (id: number) =>
    apiRequest<void>(`/api/listings/${id}`, { method: 'DELETE', authenticated: true }),
}
