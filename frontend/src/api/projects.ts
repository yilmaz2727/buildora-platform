import { apiRequest } from './client'
import type { Project, ProjectInput, ProjectPage } from '../types'

export const projectsApi = {
  mine: (page: number, size = 20) =>
    apiRequest<ProjectPage>(`/api/projects?page=${page}&size=${size}`, { authenticated: true }),
  get: (id: number) => apiRequest<Project>(`/api/projects/${id}`, { authenticated: true }),
  create: (payload: ProjectInput) =>
    apiRequest<Project>('/api/projects', { method: 'POST', authenticated: true, body: payload }),
  update: (id: number, payload: ProjectInput) =>
    apiRequest<Project>(`/api/projects/${id}`, { method: 'PUT', authenticated: true, body: payload }),
}
