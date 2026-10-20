import { useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { ApiError } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import { FormMessage } from '../components/FormMessage'

export function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const registered = (location.state as { registered?: boolean } | null)?.registered

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setSubmitting(true)
    try {
      await login(email.trim(), password)
      navigate('/listings', { replace: true })
    } catch (cause) {
      setError(cause instanceof ApiError ? cause.message : 'Giriş yapılamadı. Bilgilerinizi kontrol edin.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <AuthLayout eyebrow="Buildora’ya hoş geldin" title="Kariyer yolculuğuna devam et">
      {registered && <FormMessage tone="success">Kaydın tamamlandı. Şimdi giriş yapabilirsin.</FormMessage>}
      {error && <FormMessage>{error}</FormMessage>}
      <form className="auth-form" onSubmit={handleSubmit}>
        <label htmlFor="email">E-posta</label>
        <input id="email" type="email" autoComplete="email" value={email} onChange={(event) => setEmail(event.target.value)} required />
        <label htmlFor="password">Parola</label>
        <input id="password" type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required />
        <button className="primary-button" type="submit" disabled={submitting}>{submitting ? 'Giriş yapılıyor…' : 'Giriş yap'}</button>
      </form>
      <p className="auth-switch">Hesabın yok mu? <Link to="/register">Kayıt ol</Link></p>
    </AuthLayout>
  )
}

export function AuthLayout({ eyebrow, title, children }: { eyebrow: string; title: string; children: React.ReactNode }) {
  return (
    <div className="auth-page">
      <section className="auth-panel">
        <Link className="brand auth-brand" to="/login"><span className="brand-mark">B</span><span>buildora</span></Link>
        <p className="eyebrow">{eyebrow}</p>
        <h1>{title}</h1>
        <p className="muted">Doğru fırsat, doğru adımla başlar.</p>
        {children}
      </section>
      <aside className="auth-aside"><span className="aside-kicker">Kariyerini tasarla</span><h2>Potansiyeline uygun fırsatları keşfet.</h2><p>Buildora, yetenekleri anlamlı projelerle buluşturur.</p></aside>
    </div>
  )
}
