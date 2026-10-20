import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { ApiError } from '../api/client'
import { listingsApi } from '../api/listings'
import { useAuth } from '../auth/AuthContext'
import { FormMessage } from '../components/FormMessage'

const MAX_TITLE_LENGTH = 200
const MAX_DESCRIPTION_LENGTH = 5000

function validate(title: string, description: string) {
  if (!title.trim()) return 'Başlık zorunludur.'
  if (title.length > MAX_TITLE_LENGTH) return `Başlık en fazla ${MAX_TITLE_LENGTH} karakter olabilir.`
  if (!description.trim()) return 'Açıklama zorunludur.'
  if (description.length > MAX_DESCRIPTION_LENGTH) return `Açıklama en fazla ${MAX_DESCRIPTION_LENGTH} karakter olabilir.`
  return ''
}

export function ListingFormPage() {
  const { id } = useParams<{ id: string }>()
  const isEdit = Boolean(id)
  const listingId = Number(id)
  const { user } = useAuth()
  const navigate = useNavigate()
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [loading, setLoading] = useState(isEdit)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!isEdit) return
    let active = true
    if (!Number.isInteger(listingId) || listingId < 1) {
      setError('İlan bulunamadı.')
      setLoading(false)
      return () => { active = false }
    }
    listingsApi.get(listingId).then((listing) => {
      if (!active) return
      if (listing.createdBy !== user?.id) {
        setError('Bu ilanı düzenleme yetkiniz yok.')
      } else {
        setTitle(listing.title)
        setDescription(listing.description)
      }
    }).catch((cause) => {
      if (active) setError(cause instanceof ApiError && cause.status === 404 ? 'İlan bulunamadı.' : cause instanceof ApiError ? cause.message : 'İlan yüklenemedi.')
    }).finally(() => {
      if (active) setLoading(false)
    })
    return () => { active = false }
  }, [isEdit, listingId, user?.id])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const validationError = validate(title, description)
    if (validationError) {
      setError(validationError)
      return
    }
    setError('')
    setSubmitting(true)
    try {
      const listing = isEdit
        ? await listingsApi.update(listingId, { title: title.trim(), description: description.trim() })
        : await listingsApi.create({ title: title.trim(), description: description.trim() })
      navigate(`/listings/${listing.id}`, { replace: true })
    } catch (cause) {
      setError(cause instanceof ApiError ? cause.message : 'İlan kaydedilemedi.')
    } finally {
      setSubmitting(false)
    }
  }

  return <section className="listing-form-page">
    <Link className="back-link" to={isEdit && id ? `/listings/${id}` : '/listings'}>← Geri dön</Link>
    <div className="form-card">
      <p className="eyebrow">{isEdit ? 'İlanını güncelle' : 'Yeni fırsat'}</p>
      <h1>{isEdit ? 'İlanı düzenle' : 'İlan oluştur'}</h1>
      <p className="muted">{isEdit ? 'İlan bilgilerini güncel tut.' : 'Doğru adayı bulmak için fırsatını açıkça anlat.'}</p>
      {loading && <div className="screen-state" role="status">İlan yükleniyor…</div>}
      {!loading && error && isEdit && <><FormMessage>{error}</FormMessage><Link className="secondary-link" to={id ? `/listings/${id}` : '/listings'}>İlana dön</Link></>}
      {!loading && (!isEdit || !error) && <form className="listing-form" onSubmit={handleSubmit}>
        {error && <FormMessage>{error}</FormMessage>}
        <label htmlFor="listing-title">Başlık</label>
        <input id="listing-title" type="text" maxLength={MAX_TITLE_LENGTH} value={title} onChange={(event) => setTitle(event.target.value)} required aria-describedby="title-count" />
        <span className="field-hint" id="title-count">{title.length}/{MAX_TITLE_LENGTH}</span>
        <label htmlFor="listing-description">Açıklama</label>
        <textarea id="listing-description" rows={10} maxLength={MAX_DESCRIPTION_LENGTH} value={description} onChange={(event) => setDescription(event.target.value)} required aria-describedby="description-count" />
        <span className="field-hint" id="description-count">{description.length}/{MAX_DESCRIPTION_LENGTH}</span>
        <div className="form-actions"><Link className="secondary-button" to={isEdit && id ? `/listings/${id}` : '/listings'}>Vazgeç</Link><button className="primary-button" type="submit" disabled={submitting}>{submitting ? 'Kaydediliyor…' : isEdit ? 'Değişiklikleri kaydet' : 'İlanı yayınla'}</button></div>
      </form>}
    </div>
  </section>
}
