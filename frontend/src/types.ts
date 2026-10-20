export type User = {
  id: number
  name: string
  email: string
  createdAt: string
  updatedAt: string
}

export type LoginResponse = {
  accessToken: string
  tokenType: string
  expiresIn: number
}

export type Listing = {
  id: number
  title: string
  description: string
  createdBy: number
  createdAt: string
  updatedAt: string
}

export type ListingPage = {
  content: Listing[]
  number: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
}

export type ApplicationStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED'

export type Application = {
  id: number
  listingId: number
  applicantId: number
  message: string | null
  status: ApplicationStatus
  createdAt: string
  updatedAt: string
}

export type ApplicationPage = {
  content: Application[]
  number: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
}
