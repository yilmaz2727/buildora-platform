import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { authApi, } from '../api/auth'
import { authStorage } from '../api/client'
import type { User } from '../types'

type AuthContextValue = {
  user: User | null
  loading: boolean
  login: (email: string, password: string) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const handleUnauthorized = () => setUser(null)
    window.addEventListener('buildora:unauthorized', handleUnauthorized)

    const token = authStorage.getToken()
    if (!token) {
      setLoading(false)
    } else {
      authApi.me().then(setUser).catch(() => setUser(null)).finally(() => setLoading(false))
    }
    return () => window.removeEventListener('buildora:unauthorized', handleUnauthorized)
  }, [])

  const value = useMemo<AuthContextValue>(() => ({
    user,
    loading,
    login: async (email, password) => {
      await authApi.login({ email, password })
      setUser(await authApi.me())
    },
    logout: () => {
      authApi.logout()
      setUser(null)
    },
  }), [loading, user])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth AuthProvider içinde kullanılmalıdır.')
  return context
}
