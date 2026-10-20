import { apiRequest } from './client'
import type { Application, ApplicationPage } from '../types'

export const applicationsApi = {
  create: (listingId: number, message: string) =>
    apiRequest<Application>(`/api/listings/${listingId}/applications`, {
      method: 'POST',
      authenticated: true,
      body: { message: message.trim() || null },
    }),
  mine: (page: number, size = 20) =>
    apiRequest<ApplicationPage>(`/api/users/me/applications?page=${page}&size=${size}`, { authenticated: true }),
  forListing: (listingId: number, page: number, size = 20) =>
    apiRequest<ApplicationPage>(`/api/listings/${listingId}/applications?page=${page}&size=${size}`, { authenticated: true }),
  updateStatus: (applicationId: number, status: 'ACCEPTED' | 'REJECTED') =>
    apiRequest<Application>(`/api/applications/${applicationId}/status`, {
      method: 'PATCH',
      authenticated: true,
      body: { status },
    }),
}
