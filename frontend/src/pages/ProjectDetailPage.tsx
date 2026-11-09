import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ApiError } from '../api/client'
import { projectsApi } from '../api/projects'
import { FormMessage } from '../components/FormMessage'
import type { Project } from '../types'

const maturityLabels = { IDEA: 'Fikir', PROTOTYPE: 'Prototip', MVP: 'MVP', LIVE: 'Yayında' }
const modeLabels = { REMOTE: 'Uzaktan', OFFICE: 'Ofis', HYBRID: 'Hibrit' }

export function ProjectDetailPage() {
  const { id } = useParams<{ id: string }>()
  const projectId = Number(id)
  const [project, setProject] = useState<Project | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    if (!Number.isInteger(projectId) || projectId < 1) { setError('Proje taslağı bulunamadı.'); setLoading(false); return }
    projectsApi.get(projectId).then((result) => { if (active) setProject(result) })
      .catch((cause) => { if (active) setError(cause instanceof ApiError ? cause.message : 'Proje yüklenemedi.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [projectId])

  return <section className="project-page">
    <Link className="back-link" to="/projects">← Projelerim</Link>
    {loading && <div className="screen-state" role="status">Proje yükleniyor…</div>}
    {!loading && error && <FormMessage>{error}</FormMessage>}
    {!loading && project && <>
      <div className="project-detail-head"><div><p className="eyebrow">Yalnızca sana görünen taslak</p><h1>{project.name}</h1><p className="project-meta">{maturityLabels[project.maturityStage]} · {modeLabels[project.workMode]}{project.city ? ` · ${project.city}` : ''}</p></div><Link className="secondary-button" to={`/projects/${project.id}/edit`}>Düzenle</Link></div>
      <div className="project-detail-section"><h2>Çözülen problem / amaç</h2><p>{project.purpose}</p></div>
      <div className="project-detail-section"><h2>Açıklama</h2><p>{project.description}</p></div>
      <div className="project-detail-section"><h2>Çalışma düzeni</h2><p>{modeLabels[project.workMode]}{project.city ? ` · ${project.city}` : ''}</p><p>Başlangıç: {project.startDate ?? 'Henüz belli değil'} · Tahmini bitiş: {project.estimatedEndDate ?? 'Henüz belli değil'}</p></div>
      <div className="project-detail-section"><h2>Teknolojiler ve araçlar</h2><p>Teknolojiler: {project.technologies.length ? project.technologies.join(', ') : 'Henüz eklenmedi'}</p><p>Ortak çalışma araçları: {project.collaborationTools.length ? project.collaborationTools.join(', ') : 'Henüz eklenmedi'}</p></div>
    </>}
  </section>
}
