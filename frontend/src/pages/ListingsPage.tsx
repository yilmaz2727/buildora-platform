import { useEffect, useState, type CSSProperties, type PointerEvent } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { ApiError } from '../api/client'
import { listingsApi } from '../api/listings'
import { profilesApi } from '../api/profiles'
import { useAuth } from '../auth/AuthContext'
import { FormMessage } from '../components/FormMessage'
import { ProfileAvatar } from '../components/ProfileAvatar'
import type { ListingPage, Profile, WorkMode } from '../types'

const dateFormatter = new Intl.DateTimeFormat('tr-TR', { dateStyle: 'medium', timeStyle: 'short' })
const workModeLabel: Record<WorkMode, string> = { REMOTE: 'Uzaktan', HYBRID: 'Hibrit', OFFICE: 'Yerinde' }

export function ListingsPage() {
  const { user } = useAuth()
  const [params, setParams] = useSearchParams()
  const mine = params.get('view') === 'mine'
  const [profile, setProfile] = useState<Profile | null>(null)
  const [data, setData] = useState<ListingPage | null>(null)
  const [page, setPage] = useState(0)
  const [query, setQuery] = useState('')
  const [search, setSearch] = useState('')
  const [mode, setMode] = useState<WorkMode | ''>('')
  const [expired, setExpired] = useState(false)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [pointer, setPointer] = useState({ x: 50, y: 50 })
  const [reloadToken, setReloadToken] = useState(0)
  useEffect(() => {
    let active = true
    const load = () => profilesApi.mine().then((value) => { if (active) setProfile(value) }).catch(() => {})
    load()
    window.addEventListener('buildora:photo-updated', load)
    return () => { active = false; window.removeEventListener('buildora:photo-updated', load) }
  }, [])
  useEffect(() => { const timer = window.setTimeout(() => { setPage(0); setSearch(query.trim()) }, 300); return () => window.clearTimeout(timer) }, [query])
  useEffect(() => { setPage(0) }, [mine])
  useEffect(() => {
    let active = true
    setLoading(true); setError('')
    const request = mine ? listingsApi.mine(page, 20, expired) : listingsApi.list(page, 20, search, mode)
    request.then((result) => { if (active) setData(result) })
      .catch((cause) => { if (active) setError(cause instanceof ApiError ? cause.message : 'İlanlar yüklenemedi.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [page, reloadToken, mine, expired, search, mode])
  function handlePointerMove(event: PointerEvent<HTMLElement>) {
    if (event.pointerType === 'touch') return
    const bounds = event.currentTarget.getBoundingClientRect()
    setPointer({ x: ((event.clientX - bounds.left) / bounds.width) * 100, y: ((event.clientY - bounds.top) / bounds.height) * 100 })
  }
  return <section className="listings-page listing-flow">
    <aside className="flow-profile" aria-label="Kullanıcı bağlantıları">
      {user && <div className="flow-user"><ProfileAvatar userId={user.id} name={user.name} hasPhoto={profile?.hasPhoto ?? false} /><div><strong>{user.name}</strong><span>{profile?.professionalTitle || 'Buildora üyesi'}</span></div></div>}
      <nav className="flow-links"><Link to="/profile">Profilim</Link><Link to="/projects">Projelerim</Link><Link to="/my-applications">Başvurularım</Link><Link to="/listings?view=mine">İlanlarım</Link></nav>
    </aside>
    <div className="flow-main">
      <div className="listings-hero" onPointerMove={handlePointerMove} style={{ '--pointer-x': `${pointer.x}%`, '--pointer-y': `${pointer.y}%` } as CSSProperties}>
        <div className="hero-copy"><h1>Üreteceğin ekibi bul.</h1><p className="hero-description">Projeleri keşfet veya kendi ilanını yayınla.</p></div>
        <Link className="primary-button hero-action" to="/listings/new">İlan oluştur <span aria-hidden="true">↗</span></Link>
      </div>
      <div className="flow-tabs" role="group" aria-label="İlan görünümü"><button type="button" className={!mine ? 'active' : ''} onClick={() => setParams({})}>Keşfet</button><button type="button" className={mine ? 'active' : ''} onClick={() => setParams({ view: 'mine' })}>İlanlarım</button></div>
      {mine ? <div className="flow-filters" role="group" aria-label="İlan durumu"><button type="button" aria-pressed={!expired} className={!expired ? 'active' : ''} onClick={() => { setExpired(false); setPage(0) }}>Aktif</button><button type="button" aria-pressed={expired} className={expired ? 'active' : ''} onClick={() => { setExpired(true); setPage(0) }}>Süresi dolan</button></div>
        : <div className="flow-filters"><label>İlan ara<input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Başlık veya açıklama" /></label><label>Çalışma şekli<select value={mode} onChange={(event) => { setMode(event.target.value as WorkMode | ''); setPage(0) }}><option value="">Tümü</option><option value="REMOTE">Uzaktan</option><option value="HYBRID">Hibrit</option><option value="OFFICE">Yerinde</option></select></label></div>}
      <div className="section-heading listings-heading"><h2>{mine ? 'İlanlarım' : 'İlanları keşfet'}</h2><span className="result-count">{data && !loading ? `${data.totalElements} ilan` : ''}</span></div>
      {loading && <div className="screen-state" role="status">İlanlar yükleniyor…</div>}
      {!loading && error && <div className="error-state"><FormMessage>{error}</FormMessage><button className="secondary-button" type="button" onClick={() => setReloadToken((token) => token + 1)}>Tekrar dene</button></div>}
      {!loading && !error && data?.content.length === 0 && <div className="empty-state"><h2>İlan bulunamadı</h2><p>{mine ? 'Bu durumda bir ilanınız yok.' : 'Aramanıza uyan aktif ilan yok.'}</p></div>}
      {!loading && !error && data && data.content.length > 0 && <><div className="listing-grid">{data.content.map((listing) => <Link className="listing-card" key={listing.id} to={`/listings/${listing.id}`}><div className="listing-card-top"><span>{listing.expired ? 'Süresi doldu' : listing.projectName || 'Bağımsız ilan'}</span><time dateTime={listing.createdAt}>{dateFormatter.format(new Date(listing.createdAt))}</time></div><h3>{listing.title}</h3><p className="listing-byline">{listing.createdByName}{listing.roleName && ` · ${listing.roleName}`}{listing.workMode && ` · ${workModeLabel[listing.workMode]}`}</p><p className="listing-summary">{listing.description}</p>{listing.technologies.length > 0 && <div className="listing-tags">{listing.technologies.slice(0, 5).map((technology) => <span key={technology}>{technology}</span>)}</div>}<div className="listing-card-footer">{listing.applicationDeadline && <span>Son başvuru: {dateFormatter.format(new Date(listing.applicationDeadline))}</span>}<span className="card-link">Detayları incele ↗</span></div></Link>)}</div><div className="pagination" aria-label="İlan sayfaları"><span>Sayfa {data.number + 1} / {Math.max(data.totalPages, 1)}</span><div className="pagination-actions"><button type="button" onClick={() => setPage((current) => current - 1)} disabled={data.first}>← Önceki</button><button type="button" onClick={() => setPage((current) => current + 1)} disabled={data.last}>Sonraki →</button></div></div></>}
    </div>
    <aside className="flow-recommendations"><div className="recommendations-title"><h2>Sana önerilenler</h2><span>Beta</span></div><p>Öneriler hazırlanıyor. Şimdilik ilanları keşfederek ilgini çeken projeleri bulabilirsin.</p></aside>
  </section>
}
