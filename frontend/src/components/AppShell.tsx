import { Link, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export function AppShell() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <div className="app-shell">
      <header className="site-header">
        <Link className="brand" to="/listings" aria-label="Buildora ilanlar">
          <span className="brand-mark">B</span>
          <span>buildora</span>
        </Link>
        <nav className="site-nav" aria-label="Ana menü">
          <Link to="/listings">İlanlar</Link>
          <Link to="/listings/new">İlan oluştur</Link>
          <Link to="/my-applications">Başvurularım</Link>
          <span className="user-chip">{user?.name}</span>
          <button className="text-button" type="button" onClick={handleLogout}>Çıkış yap</button>
        </nav>
      </header>
      <main className="page-content"><Outlet /></main>
    </div>
  )
}
