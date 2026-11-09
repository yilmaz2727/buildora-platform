export type User = {
  id: number
  name: string
  email: string
  createdAt: string
  updatedAt: string
}

export type Profile = {
  userId: number
  name: string
  hasPhoto: boolean
  bio: string | null
  skills: string[]
  githubUrl: string | null
  portfolioUrl: string | null
  professionalTitle: string | null
  city: string | null
  linkedinUrl: string | null
  projectInterests: string | null
  contributionRoles: string | null
  weeklyAvailability: string | null
  education: Education[]
  experiences: Experience[]
  projects: ProfileProject[]
  certifications: Certification[]
}
export type Education = { id: number; institution: string; program: string; startDate: string; endDate: string | null; ongoing: boolean }
export type Experience = { id: number; organization: string; role: string; experienceType: string; description: string | null; startDate: string; endDate: string | null; ongoing: boolean }
export type ProfileProject = { id: number; name: string; description: string; role: string; technologies: string | null; githubUrl: string | null; demoUrl: string | null }
export type Certification = { id: number; name: string; issuer: string; issuedDate: string; expiresDate: string | null; credentialId: string | null; verificationUrl: string | null }

export type MaturityStage = 'IDEA' | 'PROTOTYPE' | 'MVP' | 'LIVE'
export type WorkMode = 'REMOTE' | 'OFFICE' | 'HYBRID'
export type Project = {
  id: number
  name: string
  purpose: string
  description: string
  maturityStage: MaturityStage
  workMode: WorkMode
  city: string | null
  startDate: string | null
  estimatedEndDate: string | null
  technologies: string[]
  collaborationTools: string[]
  ownerId: number
  workStatus: 'DRAFT'
  createdAt: string
  updatedAt: string
}
export type ProjectInput = Pick<Project, 'name' | 'purpose' | 'description' | 'maturityStage' | 'workMode' | 'city' | 'startDate' | 'estimatedEndDate' | 'technologies' | 'collaborationTools'>
export type ProjectPage = {
  content: Project[]
  number: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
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
  createdByName: string
  projectId: number | null
  projectName: string | null
  roleName: string | null
  responsibilities: string | null
  expectations: string | null
  technologies: string[]
  workMode: WorkMode | null
  city: string | null
  weeklyHours: number | null
  applicationDeadline: string | null
  expired: boolean
}
export type ListingInput = Pick<Listing, 'title' | 'description' | 'projectId' | 'roleName' | 'responsibilities' | 'expectations' | 'technologies' | 'workMode' | 'city' | 'weeklyHours' | 'applicationDeadline'>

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
  applicantName: string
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
