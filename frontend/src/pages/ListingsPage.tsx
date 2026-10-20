import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { ApiError } from '../api/client'
import { listingsApi } from '../api/listings'
import { FormMessage } from '../components/FormMessage'
import type { ListingPage } from '../types'

const dateFormatter = new Intl.DateTimeFormat('tr-TR', { dateStyle: 'medium' })

export function ListingsPage() {
  const [data, setData] = useState<ListingPage | null>(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    setLoading(true)
    setError('')
    listingsApi.list(page).then((result) => {
      if (active) setData(result)
    }).catch((cause) => {
      if (active) setError(cause instanceof ApiError ? cause.message : 'İlanlar yüklenemedi.')
    }).finally(() => {
      if (active) setLoading(false)
    })
    return () => { active = false }
  }, [page])

  return (
    <section className="listings-page">
      <div className="page-intro"><div><p className="eyebrow">Fırsatları keşfet</p><h1>İlanlar</h1><p className="muted">Sana uygun bir sonraki adımı bul.</p></div></div>
      {loading && <div className="screen-state" role="status">İlanlar yükleniyor…</div>}
      {!loading && error && <FormMessage>{error}</FormMessage>}
      {!loading && !error && data?.content.length === 0 && <div className="empty-state"><span className="empty-icon">⌁</span><h2>Henüz ilan yok</h2><p>Yeni fırsatlar yayınlandığında burada görünecek.</p></div>}
      {!loading && !error && data && data.content.length > 0 && <>
        <div className="listing-grid">{data.content.map((listing) => <Link className="listing-card" key={listing.id} to={`/listings/${listing.id}`}><div className="listing-card-top"><span className="listing-label">Fırsat</span><time dateTime={listing.createdAt}>{dateFormatter.format(new Date(listing.createdAt))}</time></div><h2>{listing.title}</h2><p>{listing.description}</p><span className="card-link">Detayları incele <span>→</span></span></Link>)}</div>
        <div className="pagination" aria-label="İlan sayfaları"><span>Sayfa {(data.number ?? page) + 1} / {Math.max(data.totalPages, 1)}</span><div className="pagination-actions"><button type="button" onClick={() => setPage((current) => current - 1)} disabled={loading || data.first}>← Önceki</button><button type="button" onClick={() => setPage((current) => current + 1)} disabled={loading || data.last}>Sonraki →</button></div></div>
      </>}
    </section>
  )
}
