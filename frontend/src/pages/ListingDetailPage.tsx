import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { applicationsApi } from '../api/applications'
import { ApiError } from '../api/client'
import { listingsApi } from '../api/listings'
import { useAuth } from '../auth/AuthContext'
import { FormMessage } from '../components/FormMessage'
import type { Application, Listing } from '../types'

const dateFormatter = new Intl.DateTimeFormat('tr-TR', { dateStyle: 'long', timeStyle: 'short' })
export function ListingDetailPage() {
  const { id } = useParams<{ id: string }>()
  const { user } = useAuth()
  const navigate = useNavigate()
  const listingId = Number(id)
  const [listing, setListing] = useState<Listing | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [submitted, setSubmitted] = useState<Application | null>(null)
  const [submitError, setSubmitError] = useState('')
  const [deleting, setDeleting] = useState(false)
  const [deleteError, setDeleteError] = useState('')
  useEffect(() => {
    let active = true
    if (!Number.isInteger(listingId) || listingId < 1) { setError('İlan bulunamadı.'); setLoading(false); return }
    setLoading(true); setError('')
    listingsApi.get(listingId).then((value) => { if (active) setListing(value) }).catch((cause) => { if (active) setError(cause instanceof ApiError ? cause.message : 'İlan yüklenemedi.') }).finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [listingId])
  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!listing || listing.expired) return
    setSubmitError(''); setSubmitting(true)
    try { setSubmitted(await applicationsApi.create(listing.id, message)); setMessage('') }
    catch (cause) { setSubmitError(cause instanceof ApiError ? cause.message : 'Başvuru gönderilemedi.') }
    finally { setSubmitting(false) }
  }
  async function handleDelete() {
    if (!listing || !window.confirm(`İlanı silmek istediğinize emin misiniz?\n\n${listing.title}`)) return
    setDeleteError(''); setDeleting(true)
    try { await listingsApi.remove(listing.id); navigate('/listings?view=mine', { replace: true }) }
    catch (cause) { setDeleteError(cause instanceof ApiError ? cause.message : 'İlan silinemedi.') }
    finally { setDeleting(false) }
  }
  return <section className="detail-page"><Link className="back-link" to="/listings">← İlanlara dön</Link>
    {loading && <div className="screen-state" role="status">İlan yükleniyor…</div>}
    {!loading && error && <div className="detail-error"><FormMessage>{error}</FormMessage><Link className="secondary-link" to="/listings">İlan listesine dön</Link></div>}
    {!loading && !error && listing && <><article className="detail-card">
      {listing.expired && <div className="expired-notice" role="status">Bu ilanın son başvuru tarihi geçti. Yeni başvuru alınmıyor.</div>}
      <div className="listing-card-top"><span>{listing.expired ? 'Süresi doldu' : 'İlan'}</span><time dateTime={listing.createdAt}>{dateFormatter.format(new Date(listing.createdAt))}</time></div>
      <div className="detail-title-row"><h1>{listing.title}</h1>{user?.id === listing.createdBy && <div className="owner-actions"><Link className="secondary-button" to={`/listings/${listing.id}/edit`}>Düzenle</Link><Link className="secondary-button" to={`/listings/${listing.id}/applications`}>Başvuruları gör</Link><button className="danger-button" type="button" onClick={handleDelete} disabled={deleting}>{deleting ? 'Siliniyor…' : 'Sil'}</button></div>}</div>
      <p className="detail-byline">Yayınlayan: <Link to={`/users/${listing.createdBy}`}>{listing.createdByName}</Link>{listing.projectName && ` · Proje: ${listing.projectName}`}</p>
      <div className="listing-detail-facts">{listing.roleName && <span>Rol: {listing.roleName}</span>}{listing.workMode && <span>Çalışma: {{ REMOTE: 'Uzaktan', HYBRID: 'Hibrit', OFFICE: 'Yerinde' }[listing.workMode]}{listing.city && ` · ${listing.city}`}</span>}{listing.weeklyHours && <span>Haftada {listing.weeklyHours} saat</span>}{listing.applicationDeadline && <span>Son başvuru: <time dateTime={listing.applicationDeadline}>{dateFormatter.format(new Date(listing.applicationDeadline))}</time></span>}</div>
      {listing.technologies.length > 0 && <div className="listing-tags">{listing.technologies.map((technology) => <span key={technology}>{technology}</span>)}</div>}
      <h2>Açıklama</h2><p className="detail-description">{listing.description}</p>
      {listing.responsibilities && <section className="detail-section"><h2>Görevler</h2><p>{listing.responsibilities}</p></section>}
      {listing.expectations && <section className="detail-section"><h2>Beklentiler</h2><p>{listing.expectations}</p></section>}
      {deleteError && <FormMessage>{deleteError}</FormMessage>}
    </article>
    {user?.id !== listing.createdBy && <section className="application-panel" aria-labelledby="application-title"><h2 id="application-title">Bu ilana başvur</h2>{listing.expired ? <p className="muted">Son başvuru tarihi geçtiği için başvuru formu kapalı.</p> : <><p className="muted">Mesajını ekleyerek başvurunu ilan sahibine ilet.</p>{submitted && <FormMessage tone="success">Başvurunuz alındı. Durum: Beklemede.</FormMessage>}{submitError && <FormMessage>{submitError}</FormMessage>}{!submitted && <form className="application-form" onSubmit={handleSubmit}><label htmlFor="application-message">Mesaj (isteğe bağlı)</label><textarea id="application-message" maxLength={2000} rows={6} value={message} onChange={(event) => setMessage(event.target.value)} /><div className="form-footer"><span>{message.length}/2000</span><button className="primary-button" type="submit" disabled={submitting}>{submitting ? 'Gönderiliyor…' : 'Başvuruyu gönder'}</button></div></form>}</>}</section>}
    </>}
  </section>
}
