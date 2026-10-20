import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { authApi } from '../api/auth'
import { ApiError } from '../api/client'
import { FormMessage } from '../components/FormMessage'
import { AuthLayout } from './LoginPage'

export function RegisterPage() {
  const navigate = useNavigate()
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    if (password.length < 8) {
      setError('Parola en az 8 karakter olmalıdır.')
      return
    }
    setSubmitting(true)
    try {
      await authApi.register({ name: name.trim(), email: email.trim(), password })
      navigate('/login', { replace: true, state: { registered: true } })
    } catch (cause) {
      setError(cause instanceof ApiError ? cause.message : 'Kayıt oluşturulamadı. Lütfen tekrar deneyin.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <AuthLayout eyebrow="Buildora’ya katıl" title="Yeni fırsatlara ilk adımı at">
      {error && <FormMessage>{error}</FormMessage>}
      <form className="auth-form" onSubmit={handleSubmit}>
        <label htmlFor="name">Ad soyad</label>
        <input id="name" type="text" autoComplete="name" maxLength={100} value={name} onChange={(event) => setName(event.target.value)} required />
        <label htmlFor="register-email">E-posta</label>
        <input id="register-email" type="email" autoComplete="email" maxLength={320} value={email} onChange={(event) => setEmail(event.target.value)} required />
        <label htmlFor="register-password">Parola</label>
        <input id="register-password" type="password" autoComplete="new-password" minLength={8} maxLength={72} value={password} onChange={(event) => setPassword(event.target.value)} required />
        <span className="field-hint">En az 8 karakter.</span>
        <button className="primary-button" type="submit" disabled={submitting}>{submitting ? 'Kayıt oluşturuluyor…' : 'Kayıt ol'}</button>
      </form>
      <p className="auth-switch">Zaten hesabın var mı? <Link to="/login">Giriş yap</Link></p>
    </AuthLayout>
  )
}
