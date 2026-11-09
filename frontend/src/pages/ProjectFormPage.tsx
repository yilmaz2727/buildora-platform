import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { ApiError } from '../api/client'
import { projectsApi } from '../api/projects'
import { FormMessage } from '../components/FormMessage'
import type { ProjectInput } from '../types'

const technologyOptions = ['Java', 'Spring Boot', 'React', 'TypeScript', 'JavaScript', 'Python', 'Node.js', 'PostgreSQL', 'Docker', 'Flutter', 'Kotlin', 'Swift', 'AWS', 'Azure', 'Figma']
const toolOptions = ['GitHub', 'GitLab', 'Jira', 'Trello', 'Notion', 'Slack', 'Discord', 'Figma', 'Miro', 'Linear']
const empty: ProjectInput = {
  name: '', purpose: '', description: '', maturityStage: 'IDEA', workMode: 'REMOTE',
  city: null, startDate: null, estimatedEndDate: null, technologies: [], collaborationTools: [],
}

function ItemPicker({ label, options, values, onChange }: { label: string; options: string[]; values: string[]; onChange: (values: string[]) => void }) {
  const [query, setQuery] = useState('')
  const [custom, setCustom] = useState('')
  const normalized = (value: string) => value.toLocaleLowerCase('tr-TR')
  const add = (raw: string) => {
    const value = raw.trim()
    if (!value || value.length > 80 || values.some((item) => normalized(item) === normalized(value)) || values.length >= 30) return
    onChange([...values, value])
    setCustom('')
  }
  return <div className="project-picker">
    <label htmlFor={`search-${label}`}>{label}</label>
    <input id={`search-${label}`} type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Seçeneklerde ara" />
    <div className="project-options" aria-label={`${label} seçenekleri`}>
      {options.filter((option) => normalized(option).includes(normalized(query)) && !values.some((item) => normalized(item) === normalized(option))).map((option) =>
        <button key={option} type="button" className="project-option" onClick={() => add(option)}>{option} <span aria-hidden="true">+</span></button>)}
    </div>
    <div className="project-custom"><label htmlFor={`custom-${label}`}>Özel ekle</label><div><input id={`custom-${label}`} value={custom} maxLength={80} onChange={(event) => setCustom(event.target.value)} onKeyDown={(event) => { if (event.key === 'Enter') { event.preventDefault(); add(custom) } }} placeholder="Yeni ad" /><button type="button" className="secondary-button" onClick={() => add(custom)} disabled={!custom.trim()}>Ekle</button></div></div>
    {values.length > 0 && <div className="project-selected">{values.map((value) => <span className="skill-chip" key={value}>{value}<button type="button" aria-label={`${value} kaldır`} onClick={() => onChange(values.filter((item) => item !== value))}>×</button></span>)}</div>}
    <p className="field-hint">En fazla 30 öğe; her biri en fazla 80 karakter.</p>
  </div>
}

export function ProjectFormPage() {
  const { id } = useParams<{ id: string }>()
  const projectId = Number(id)
  const editing = id !== undefined
  const navigate = useNavigate()
  const [form, setForm] = useState<ProjectInput>(empty)
  const [loading, setLoading] = useState(editing)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!editing) return
    let active = true
    if (!Number.isInteger(projectId) || projectId < 1) { setError('Proje taslağı bulunamadı.'); setLoading(false); return }
    projectsApi.get(projectId).then((project) => {
      if (active) setForm({ name: project.name, purpose: project.purpose, description: project.description, maturityStage: project.maturityStage, workMode: project.workMode, city: project.city, startDate: project.startDate, estimatedEndDate: project.estimatedEndDate, technologies: project.technologies, collaborationTools: project.collaborationTools })
    }).catch((cause) => { if (active) setError(cause instanceof ApiError ? cause.message : 'Proje yüklenemedi.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [editing, projectId])

  const set = <K extends keyof ProjectInput>(field: K, value: ProjectInput[K]) => setForm((old) => ({ ...old, [field]: value }))

  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    if (form.startDate && form.estimatedEndDate && form.estimatedEndDate < form.startDate) {
      setError('Tahmini bitiş tarihi başlangıç tarihinden önce olamaz.')
      return
    }
    if (form.workMode !== 'REMOTE' && !form.city?.trim()) {
      setError('Ofis ve hibrit çalışma için şehir gereklidir.')
      return
    }
    setSaving(true)
    try {
      const payload = { ...form, name: form.name.trim(), purpose: form.purpose.trim(), description: form.description.trim(), city: form.workMode === 'REMOTE' ? null : form.city?.trim() || null }
      const project = editing ? await projectsApi.update(projectId, payload) : await projectsApi.create(payload)
      navigate(`/projects/${project.id}`, { replace: true })
    } catch (cause) {
      setError(cause instanceof ApiError ? cause.message : 'Proje kaydedilemedi.')
    } finally {
      setSaving(false)
    }
  }

  return <section className="project-page">
    <Link className="back-link" to={editing ? `/projects/${id}` : '/projects'}>← Projelerime dön</Link>
    <div className="page-intro"><div><p className="eyebrow">Proje taslağı</p><h1>{editing ? 'Projeyi düzenle' : 'Yeni proje'}</h1><p className="muted">Fikrini tanımla; taslağın yalnızca sana görünür.</p></div></div>
    {loading && <div className="screen-state" role="status">Proje yükleniyor…</div>}
    {!loading && error && editing && !form.name && <FormMessage>{error}</FormMessage>}
    {!loading && (!editing || form.name) && <form className="project-form" onSubmit={save}>
      {error && <FormMessage>{error}</FormMessage>}
      <section className="project-form-section"><h2>Proje bilgileri</h2>
        <label htmlFor="project-name">Proje adı</label><input id="project-name" value={form.name} onChange={(event) => set('name', event.target.value)} required maxLength={200} />
        <label htmlFor="project-purpose">Çözülen problem / amaç</label><textarea id="project-purpose" value={form.purpose} onChange={(event) => set('purpose', event.target.value)} required maxLength={1000} rows={3} />
        <label htmlFor="project-description">Açıklama</label><textarea id="project-description" value={form.description} onChange={(event) => set('description', event.target.value)} required maxLength={5000} rows={6} />
        <label htmlFor="project-maturity">Olgunluk aşaması</label><select id="project-maturity" value={form.maturityStage} onChange={(event) => set('maturityStage', event.target.value as ProjectInput['maturityStage'])}><option value="IDEA">Fikir</option><option value="PROTOTYPE">Prototip</option><option value="MVP">MVP</option><option value="LIVE">Yayında</option></select>
      </section>
      <section className="project-form-section"><h2>Çalışma düzeni</h2>
        <label htmlFor="project-work-mode">Çalışma şekli</label><select id="project-work-mode" value={form.workMode} onChange={(event) => set('workMode', event.target.value as ProjectInput['workMode'])}><option value="REMOTE">Uzaktan</option><option value="OFFICE">Ofis</option><option value="HYBRID">Hibrit</option></select>
        {form.workMode !== 'REMOTE' && <><label htmlFor="project-city">Şehir</label><input id="project-city" value={form.city ?? ''} onChange={(event) => set('city', event.target.value)} maxLength={120} required /></>}
        <div className="project-date-grid"><div><label htmlFor="project-start-date">Başlangıç tarihi</label><input id="project-start-date" type="date" value={form.startDate ?? ''} onChange={(event) => set('startDate', event.target.value || null)} /></div><div><label htmlFor="project-end-date">Tahmini bitiş tarihi</label><input id="project-end-date" type="date" min={form.startDate ?? undefined} value={form.estimatedEndDate ?? ''} onChange={(event) => set('estimatedEndDate', event.target.value || null)} /></div></div>
        <p className="field-hint">Tarihler henüz belli değilse boş bırakabilirsin.</p>
      </section>
      <section className="project-form-section"><h2>Teknolojiler ve araçlar</h2>
        <ItemPicker label="Teknolojiler" options={technologyOptions} values={form.technologies} onChange={(values) => set('technologies', values)} />
        <ItemPicker label="Ortak çalışma araçları" options={toolOptions} values={form.collaborationTools} onChange={(values) => set('collaborationTools', values)} />
      </section>
      <div className="form-actions"><Link className="secondary-button" to={editing ? `/projects/${id}` : '/projects'}>Vazgeç</Link><button className="primary-button" type="submit" disabled={saving}>{saving ? 'Kaydediliyor…' : 'Taslağı kaydet'}</button></div>
    </form>}
  </section>
}
