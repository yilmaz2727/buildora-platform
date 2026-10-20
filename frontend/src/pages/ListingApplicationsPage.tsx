import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { applicationsApi } from '../api/applications'
import { ApiError } from '../api/client'
import { FormMessage } from '../components/FormMessage'
import type { Application, ApplicationPage, ApplicationStatus } from '../types'

const dateFormatter = new Intl.DateTimeFormat('tr-TR', { dateStyle: 'medium', timeStyle: 'short' })
const statusLabels: Record<ApplicationStatus, string> = { PENDING: 'Beklemede', ACCEPTED: 'Kabul edildi', REJECTED: 'Reddedildi' }

export function ListingApplicationsPage() {
  const { id } = useParams<{ id: string }>()
  const listingId = Number(id)
  const [data, setData] = useState<ApplicationPage | null>(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [actionError, setActionError] = useState('')
  const [pendingActionId, setPendingActionId] = useState<number | null>(null)

  async function loadApplications(currentPage = page) {
    setLoading(true)
    setError('')
    try {
      setData(await applicationsApi.forListing(listingId, currentPage))
    } catch (cause) {
      if (cause instanceof ApiError) {
        if (cause.status === 403) setError('Bu ilanın başvurularını görme yetkiniz yok.')
        else if (cause.status === 404) setError('İlan bulunamadı.')
        else setError(cause.message)
      } else {
        setError('Başvurular yüklenemedi.')
      }
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (!Number.isInteger(listingId) || listingId < 1) {
      setError('İlan bulunamadı.')
      setLoading(false)
      return
    }
    void loadApplications(page)
    // The page number is the only value that should trigger a new request.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [listingId, page])

  async function updateStatus(application: Application, status: 'ACCEPTED' | 'REJECTED') {
    const decision = status === 'ACCEPTED' ? 'kabul etmek' : 'reddetmek'
    if (!window.confirm(`Bu başvuruyu ${decision} istediğinize emin misiniz?\n\nBu karar daha sonra değiştirilemez.`)) return
    setActionError('')
    setPendingActionId(application.id)
    try {
      const updated = await applicationsApi.updateStatus(application.id, status)
      setData((current) => current ? { ...current, content: current.content.map((item) => item.id === updated.id ? updated : item) } : current)
    } catch (cause) {
      if (cause instanceof ApiError && cause.status === 409) {
        setActionError('Başvuru başka bir işlemle sonuçlandırılmış olabilir. Güncel durum yeniden yükleniyor.')
        await loadApplications(page)
      } else {
        setActionError(cause instanceof ApiError ? cause.message : 'Başvuru durumu güncellenemedi.')
      }
    } finally {
      setPendingActionId(null)
    }
  }

  return <section className="applications-page">
    <Link className="back-link" to={`/listings/${listingId}`}>← İlan detayına dön</Link>
    <div className="page-intro"><div><p className="eyebrow">İlan yönetimi</p><h1>Gelen başvurular</h1><p className="muted">İlanınıza gelen başvuruları inceleyin ve karar verin.</p></div></div>
    {loading && <div className="screen-state" role="status">Başvurular yükleniyor…</div>}
    {!loading && error && <div className="detail-error"><FormMessage>{error}</FormMessage><Link className="secondary-link" to={`/listings/${listingId}`}>İlan detayına dön</Link></div>}
    {!loading && !error && actionError && <FormMessage>{actionError}</FormMessage>}
    {!loading && !error && data?.content.length === 0 && <div className="empty-state"><span className="empty-icon">⌁</span><h2>Henüz başvuru yok</h2><p>Bu ilana başvuru geldiğinde burada görünecek.</p></div>}
    {!loading && !error && data && data.content.length > 0 && <><div className="application-list">{data.content.map((application) => <article className="application-row incoming-application" key={application.id}><div className="application-main"><span className="application-title">Kullanıcı #{application.applicantId}</span><time dateTime={application.createdAt}>Başvuru: {dateFormatter.format(new Date(application.createdAt))}</time><p>{application.message || 'Mesaj bırakılmadı.'}</p>{application.updatedAt !== application.createdAt && <small className="updated-label">Güncellendi: {dateFormatter.format(new Date(application.updatedAt))}</small>}</div><div className="application-actions"><span className={`status-badge status-${application.status.toLowerCase()}`}>{statusLabels[application.status]}</span>{application.status === 'PENDING' && <div className="decision-actions"><button type="button" className="accept-button" onClick={() => void updateStatus(application, 'ACCEPTED')} disabled={pendingActionId !== null}>{pendingActionId === application.id ? 'İşleniyor…' : 'Kabul et'}</button><button type="button" className="reject-button" onClick={() => void updateStatus(application, 'REJECTED')} disabled={pendingActionId !== null}>Reddet</button></div>}</div></article>)}</div><div className="pagination" aria-label="Gelen başvuru sayfaları"><span>Sayfa {data.number + 1} / {Math.max(data.totalPages, 1)}</span><div className="pagination-actions"><button type="button" onClick={() => setPage((current) => current - 1)} disabled={data.first || loading}>← Önceki</button><button type="button" onClick={() => setPage((current) => current + 1)} disabled={data.last || loading}>Sonraki →</button></div></div></>}
  </section>
}
