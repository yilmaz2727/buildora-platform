import { useEffect, useRef, useState } from 'react'
import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { profilesApi } from '../api/profiles'
import { useAuth } from '../auth/AuthContext'
import { ProfileAvatar } from './ProfileAvatar'
import type { Profile } from '../types'

export function AppShell() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [menuOpen, setMenuOpen] = useState(false)
  const [accountOpen, setAccountOpen] = useState(false)
  const [profile, setProfile] = useState<Profile | null>(null)
  const accountRef = useRef<HTMLDivElement>(null)
  useEffect(() => {
    let active = true
    const load = () => { profilesApi.mine().then((value) => { if (active) setProfile(value) }).catch(() => {}) }
    load()
    window.addEventListener('buildora:photo-updated', load)
    return () => { active = false; window.removeEventListener('buildora:photo-updated', load) }
  }, [user?.id])
  useEffect(() => { setMenuOpen(false); setAccountOpen(false) }, [location.pathname, location.search])
  useEffect(() => {
    const close = (event: PointerEvent) => { if (accountRef.current && !accountRef.current.contains(event.target as Node)) setAccountOpen(false) }
    document.addEventListener('pointerdown', close)
    return () => document.removeEventListener('pointerdown', close)
  }, [])
  const handleLogout = () => { logout(); navigate('/login', { replace: true }) }
  return <div className="app-shell" onKeyDown={(event) => { if (event.key === 'Escape') { setMenuOpen(false); setAccountOpen(false) } }}>
    <header className="site-header">
      <Link className="brand" to="/listings" aria-label="Buildora ilanlar"><span className="brand-mark">B</span><span>buildora</span></Link>
      <button className="menu-toggle" type="button" aria-expanded={menuOpen} aria-controls="main-navigation" onClick={() => setMenuOpen((open) => !open)}><span className="sr-only">Menüyü aç veya kapat</span><span aria-hidden="true">☰</span></button>
      <nav id="main-navigation" className={`site-nav${menuOpen ? ' is-open' : ''}`} aria-label="Ana menü">
        <div className="nav-links"><NavLink to="/listings" end>İlanlar</NavLink><NavLink to="/projects">Projelerim</NavLink></div>
        <div className="nav-account" ref={accountRef}>
          <button className="account-toggle" type="button" aria-expanded={accountOpen} aria-controls="account-menu" onClick={() => setAccountOpen((open) => !open)}>
            {user && <ProfileAvatar userId={user.id} name={user.name} hasPhoto={profile?.hasPhoto ?? false} className="nav-avatar" />}<span>{user?.name}</span><span aria-hidden="true">⌄</span>
          </button>
          {accountOpen && <div id="account-menu" className="account-menu"><NavLink to="/profile">Profilim</NavLink><NavLink to="/my-applications">Başvurularım</NavLink><NavLink to="/listings?view=mine">İlanlarım</NavLink><button type="button" onClick={handleLogout}>Çıkış yap</button></div>}
        </div>
      </nav>
    </header><main className="page-content"><Outlet /></main>
  </div>
}
