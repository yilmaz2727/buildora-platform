import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { ApiError } from '../api/client'
import { projectsApi } from '../api/projects'
import { FormMessage } from '../components/FormMessage'
import type { ProjectPage } from '../types'

const maturityLabels = { IDEA: 'Fikir', PROTOTYPE: 'Prototip', MVP: 'MVP', LIVE: 'Yayında' }

export function MyProjectsPage() {
  const [data, setData] = useState<ProjectPage | null>(null)
  const [page, setPage] = useState(0)
  const [retry, setRetry] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    setLoading(true)
    setError('')
    projectsApi.mine(page).then((result) => { if (active) setData(result) })
      .catch((cause) => { if (active) setError(cause instanceof ApiError ? cause.message : 'Projeler yüklenemedi.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [page, retry])

  return <section className="project-page">
    <div className="page-intro project-list-intro"><div><p className="eyebrow">Çalışma alanın</p><h1>Projelerim</h1><p className="muted">Taslaklarını burada geliştir ve güncel tut.</p></div><Link className="primary-button" to="/projects/new">Yeni proje oluştur</Link></div>
    {loading && <div className="screen-state" role="status">Projeler yükleniyor…</div>}
    {!loading && error && <div className="error-state"><FormMessage>{error}</FormMessage><button type="button" className="secondary-button" onClick={() => setRetry((value) => value + 1)}>Tekrar dene</button></div>}
    {!loading && !error && data?.content.length === 0 && <div className="empty-state"><h2>Henüz proje taslağın yok</h2><p>Bir fikri tanımlayarak başlayabilirsin.</p><Link className="secondary-link" to="/projects/new">İlk taslağını oluştur</Link></div>}
    {!loading && !error && data && data.content.length > 0 && <>
      <div className="project-list">{data.content.map((project) => <Link className="project-list-item" to={`/projects/${project.id}`} key={project.id}><div><span className="project-meta">Taslak · {maturityLabels[project.maturityStage]}</span><h2>{project.name}</h2><p>{project.purpose}</p></div><span className="project-list-action">Görüntüle ↗</span></Link>)}</div>
      <div className="pagination" aria-label="Proje sayfaları"><span>Sayfa {data.number + 1} / {Math.max(data.totalPages, 1)}</span><div className="pagination-actions"><button type="button" disabled={data.first || loading} onClick={() => setPage((value) => value - 1)}>← Önceki</button><button type="button" disabled={data.last || loading} onClick={() => setPage((value) => value + 1)}>Sonraki →</button></div></div>
    </>}
  </section>
}
