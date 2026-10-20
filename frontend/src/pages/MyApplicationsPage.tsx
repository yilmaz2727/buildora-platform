import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { applicationsApi } from '../api/applications'
import { ApiError } from '../api/client'
import { FormMessage } from '../components/FormMessage'
import type { ApplicationPage, ApplicationStatus } from '../types'

const dateFormatter = new Intl.DateTimeFormat('tr-TR', { dateStyle: 'medium' })
const statusLabels: Record<ApplicationStatus, string> = { PENDING: 'Beklemede', ACCEPTED: 'Kabul edildi', REJECTED: 'Reddedildi' }

export function MyApplicationsPage() {
  const [data, setData] = useState<ApplicationPage | null>(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    setLoading(true)
    setError('')
    applicationsApi.mine(page).then((result) => {
      if (active) setData(result)
    }).catch((cause) => {
      if (active) setError(cause instanceof ApiError ? cause.message : 'Başvurularınız yüklenemedi.')
    }).finally(() => {
      if (active) setLoading(false)
    })
    return () => { active = false }
  }, [page])

  return <section className="applications-page"><div className="page-intro"><div><p className="eyebrow">Kariyer yolculuğun</p><h1>Başvurularım</h1><p className="muted">Başvurularının durumunu buradan takip et.</p></div></div>
    {loading && <div className="screen-state" role="status">Başvurular yükleniyor…</div>}
    {!loading && error && <FormMessage>{error}</FormMessage>}
    {!loading && !error && data?.content.length === 0 && <div className="empty-state"><span className="empty-icon">⌁</span><h2>Henüz başvurun yok</h2><p>İlanlar sayfasından sana uygun bir fırsata başvurabilirsin.</p><Link className="secondary-link" to="/listings">İlanları keşfet</Link></div>}
    {!loading && !error && data && data.content.length > 0 && <><div className="application-list">{data.content.map((application) => <article className="application-row" key={application.id}><div className="application-main"><Link className="application-title" to={`/listings/${application.listingId}`}>İlan #{application.listingId}</Link><time dateTime={application.createdAt}>{dateFormatter.format(new Date(application.createdAt))}</time><p>{application.message || 'Mesaj bırakılmadı.'}</p></div><span className={`status-badge status-${application.status.toLowerCase()}`}>{statusLabels[application.status]}</span></article>)}</div><div className="pagination" aria-label="Başvuru sayfaları"><span>Sayfa {data.number + 1} / {Math.max(data.totalPages, 1)}</span><div className="pagination-actions"><button type="button" onClick={() => setPage((current) => current - 1)} disabled={data.first}>← Önceki</button><button type="button" onClick={() => setPage((current) => current + 1)} disabled={data.last}>Sonraki →</button></div></div></>}
  </section>
}
