import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { ApiError } from '../api/client'
import { listingsApi } from '../api/listings'
import { projectsApi } from '../api/projects'
import { useAuth } from '../auth/AuthContext'
import { FormMessage } from '../components/FormMessage'
import type { ListingInput, Project, WorkMode } from '../types'

const options = ['Java', 'Spring Boot', 'PostgreSQL', 'React', 'TypeScript', 'JavaScript', 'Python', 'Node.js', 'Docker', 'AWS', 'Azure', 'Figma', 'Flutter']
const empty: ListingInput = { title: '', description: '', projectId: null, roleName: null, responsibilities: null, expectations: null, technologies: [], workMode: null, city: null, weeklyHours: null, applicationDeadline: null }
const names = ['Proje ve rol', 'İçerik ve teknolojiler', 'Çalışma koşulları', 'Önizleme']
function localDateTime(value: string | null) {
  if (!value) return ''
  const date = new Date(value)
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`
}
function validate(step: number, form: ListingInput, dateValue: string, originalDeadline: string | null) {
  if (step === 0) {
    if (!form.title.trim() || form.title.length > 200) return 'Başlık 1-200 karakter olmalıdır.'
    if (form.roleName && form.roleName.length > 160) return 'Rol en fazla 160 karakter olabilir.'
  }
  if (step === 1) {
    if (!form.description.trim() || form.description.length > 5000) return 'Açıklama 1-5000 karakter olmalıdır.'
    if ((form.responsibilities?.length ?? 0) > 3000 || (form.expectations?.length ?? 0) > 3000) return 'Görevler ve beklentiler en fazla 3000 karakter olabilir.'
  }
  if (step === 2) {
    if ((form.workMode === 'OFFICE' || form.workMode === 'HYBRID') && !form.city?.trim()) return 'Yerinde veya hibrit çalışma için şehir girin.'
    if (form.weeklyHours !== null && (form.weeklyHours < 1 || form.weeklyHours > 80)) return 'Haftalık süre 1-80 saat olmalıdır.'
    if (dateValue && new Date(dateValue).getTime() <= Date.now() && dateValue !== localDateTime(originalDeadline)) return 'Son başvuru tarihi gelecekte olmalıdır.'
  }
  return ''
}

export function ListingFormPage() {
  const { id } = useParams<{ id: string }>()
  const isEdit = Boolean(id)
  const listingId = Number(id)
  const { user } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState<ListingInput>(empty)
  const [step, setStep] = useState(0)
  const [dateValue, setDateValue] = useState('')
  const [originalDeadline, setOriginalDeadline] = useState<string | null>(null)
  const [projects, setProjects] = useState<Project[]>([])
  const [projectLoading, setProjectLoading] = useState(true)
  const [projectError, setProjectError] = useState('')
  const [projectRetry, setProjectRetry] = useState(0)
  const [loading, setLoading] = useState(isEdit)
  const [loadError, setLoadError] = useState('')
  const [loadRetry, setLoadRetry] = useState(0)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [skillSearch, setSkillSearch] = useState('')
  const [customSkill, setCustomSkill] = useState('')
  const set = <K extends keyof ListingInput>(key: K, value: ListingInput[K]) => setForm((old) => ({ ...old, [key]: value }))
  useEffect(() => {
    let active = true
    setProjectLoading(true); setProjectError('')
    async function loadProjects() {
      const values: Project[] = []
      let page = 0
      let last = false
      while (!last) {
        const response = await projectsApi.mine(page, 50)
        values.push(...response.content)
        last = response.last || page + 1 >= response.totalPages
        page += 1
      }
      if (active) setProjects(values)
    }
    loadProjects().catch((cause) => { if (active) setProjectError(cause instanceof ApiError ? cause.message : 'Projeler yüklenemedi.') }).finally(() => { if (active) setProjectLoading(false) })
    return () => { active = false }
  }, [projectRetry])
  useEffect(() => {
    if (!isEdit) return
    let active = true
    if (!Number.isInteger(listingId) || listingId < 1) { setLoadError('İlan bulunamadı.'); setLoading(false); return }
    listingsApi.get(listingId).then((listing) => {
      if (!active) return
      if (listing.createdBy !== user?.id) { setLoadError('Bu ilanı düzenleme yetkiniz yok.'); return }
      setForm({ title: listing.title, description: listing.description, projectId: listing.projectId, roleName: listing.roleName, responsibilities: listing.responsibilities, expectations: listing.expectations, technologies: listing.technologies, workMode: listing.workMode, city: listing.city, weeklyHours: listing.weeklyHours, applicationDeadline: listing.applicationDeadline })
      setDateValue(localDateTime(listing.applicationDeadline)); setOriginalDeadline(listing.applicationDeadline)
    }).catch((cause) => { if (active) setLoadError(cause instanceof ApiError ? cause.message : 'İlan yüklenemedi.') }).finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [isEdit, listingId, user?.id, loadRetry])
  function addSkill(value: string) {
    const skill = value.trim()
    if (!skill || skill.length > 50) { setError('Teknoloji 1-50 karakter olmalıdır.'); return }
    if (form.technologies.some((item) => item.toLocaleLowerCase('tr-TR') === skill.toLocaleLowerCase('tr-TR'))) return
    if (form.technologies.length >= 15) { setError('En fazla 15 teknoloji seçebilirsiniz.'); return }
    set('technologies', [...form.technologies, skill]); setCustomSkill(''); setError('')
  }
  function next() { const problem = validate(step, form, dateValue, originalDeadline); if (problem) { setError(problem); return }; setError(''); setStep((value) => Math.min(value + 1, 3)) }
  async function save() {
    for (let current = 0; current < 3; current++) { const problem = validate(current, form, dateValue, originalDeadline); if (problem) { setStep(current); setError(problem); return } }
    setError(''); setSubmitting(true)
    try {
      const deadline = dateValue ? (dateValue === localDateTime(originalDeadline) ? originalDeadline : new Date(dateValue).toISOString()) : null
      const payload = { ...form, title: form.title.trim(), description: form.description.trim(), applicationDeadline: deadline }
      const listing = isEdit ? await listingsApi.update(listingId, payload) : await listingsApi.create(payload)
      navigate(`/listings/${listing.id}`, { replace: true })
    } catch (cause) { setError(cause instanceof ApiError ? cause.message : 'İlan kaydedilemedi.') }
    finally { setSubmitting(false) }
  }
  return <section className="listing-form-page"><Link className="back-link" to={isEdit ? `/listings/${id}` : '/listings'}>← Geri dön</Link><div className="form-card listing-wizard"><h1>{isEdit ? 'İlanı düzenle' : 'İlan oluştur'}</h1><ol className="wizard-steps" aria-label="Form adımları">{names.map((name, index) => <li key={name} aria-current={index === step ? 'step' : undefined} className={index === step ? 'active' : ''}>{index + 1}. {name}</li>)}</ol>
    {loading && <div className="screen-state" role="status">İlan yükleniyor…</div>}{loadError && <div><FormMessage>{loadError}</FormMessage><button type="button" className="secondary-button" onClick={() => { setLoadError(''); setLoading(true); setLoadRetry((value) => value + 1) }}>Yeniden yükle</button></div>}
    {!loading && <div className="listing-form">
      {error && <FormMessage>{error}</FormMessage>}
      {step === 0 && <div className="wizard-fields"><h2>Proje ve aranan rol</h2><label>İlan başlığı<input value={form.title} maxLength={200} onChange={(event) => set('title', event.target.value)} required /></label><label>Bağlı proje (isteğe bağlı)<select value={form.projectId ?? ''} onChange={(event) => set('projectId', event.target.value ? Number(event.target.value) : null)} disabled={projectLoading || Boolean(projectError)}><option value="">Bağımsız ilan</option>{projects.map((project) => <option key={project.id} value={project.id}>{project.name}</option>)}</select></label>{projectLoading && <p role="status">Projeler yükleniyor…</p>}{projectError && <div><FormMessage>{projectError}</FormMessage><button type="button" className="secondary-button" onClick={() => setProjectRetry((value) => value + 1)}>Tekrar dene</button></div>}{!projectLoading && !projectError && projects.length === 0 && <p className="field-hint">Henüz projeniz yok. Bağımsız ilan açabilir veya <Link to="/projects/new">proje oluşturabilirsiniz</Link>.</p>}<label>Aranan rol<input value={form.roleName ?? ''} maxLength={160} onChange={(event) => set('roleName', event.target.value)} placeholder="Örn. Backend geliştirici" /></label></div>}
      {step === 1 && <div className="wizard-fields"><h2>İçerik ve teknolojiler</h2><label>Açıklama<textarea rows={6} maxLength={5000} value={form.description} onChange={(event) => set('description', event.target.value)} required /></label><label>Görevler<textarea rows={4} maxLength={3000} value={form.responsibilities ?? ''} onChange={(event) => set('responsibilities', event.target.value)} /></label><label>Beklentiler<textarea rows={4} maxLength={3000} value={form.expectations ?? ''} onChange={(event) => set('expectations', event.target.value)} /></label><label>Teknoloji ara<input type="search" value={skillSearch} onChange={(event) => setSkillSearch(event.target.value)} /></label><div className="project-options">{options.filter((item) => item.toLocaleLowerCase('tr-TR').includes(skillSearch.toLocaleLowerCase('tr-TR')) && !form.technologies.includes(item)).map((item) => <button className="project-option" type="button" key={item} onClick={() => addSkill(item)}>{item} +</button>)}</div><div className="project-selected">{form.technologies.map((item) => <button type="button" className="project-option" key={item} onClick={() => set('technologies', form.technologies.filter((value) => value !== item))} aria-label={`${item} teknolojisini kaldır`}>{item} ×</button>)}</div><label>Özel teknoloji<input value={customSkill} maxLength={50} onChange={(event) => setCustomSkill(event.target.value)} onKeyDown={(event) => { if (event.key === 'Enter') { event.preventDefault(); addSkill(customSkill) } }} /></label><button className="secondary-button" type="button" onClick={() => addSkill(customSkill)}>Teknoloji ekle</button></div>}
      {step === 2 && <div className="wizard-fields"><h2>Çalışma koşulları</h2><label>Çalışma şekli<select value={form.workMode ?? ''} onChange={(event) => set('workMode', event.target.value ? event.target.value as WorkMode : null)}><option value="">Belirtilmedi</option><option value="REMOTE">Uzaktan</option><option value="HYBRID">Hibrit</option><option value="OFFICE">Yerinde</option></select></label>{(form.workMode === 'HYBRID' || form.workMode === 'OFFICE') && <label>Şehir<input value={form.city ?? ''} maxLength={120} onChange={(event) => set('city', event.target.value)} required /></label>}<label>Haftalık zaman beklentisi (saat)<input type="number" min={1} max={80} value={form.weeklyHours ?? ''} onChange={(event) => set('weeklyHours', event.target.value ? Number(event.target.value) : null)} /></label><label>Son başvuru tarihi ve saati<input type="datetime-local" value={dateValue} onChange={(event) => setDateValue(event.target.value)} /></label><p className="field-hint">Tarih ve saat cihazınızın yerel saatine göredir. Boş bırakılan ilanlar süresiz açık kalır.</p></div>}
      {step === 3 && <div className="wizard-preview"><h2>İlanı gözden geçir</h2><h3>{form.title}</h3><p>{form.projectId ? projects.find((project) => project.id === form.projectId)?.name || 'Seçili proje' : 'Bağımsız ilan'}{form.roleName && ` · ${form.roleName}`}</p><p>{form.description}</p>{form.responsibilities && <section><h4>Görevler</h4><p>{form.responsibilities}</p></section>}{form.expectations && <section><h4>Beklentiler</h4><p>{form.expectations}</p></section>}{form.technologies.length > 0 && <p>{form.technologies.join(' · ')}</p>}<p>{form.workMode || 'Çalışma şekli belirtilmedi'}{form.city && ` · ${form.city}`}{form.weeklyHours && ` · Haftada ${form.weeklyHours} saat`}</p><p>{dateValue ? `Son başvuru: ${new Date(dateValue).toLocaleString('tr-TR')}` : 'Son başvuru tarihi yok'}</p></div>}
      <div className="form-actions">{step > 0 && <button type="button" className="secondary-button" onClick={() => { setError(''); setStep((value) => value - 1) }}>Geri</button>}{step < 3 ? <button type="button" className="primary-button" onClick={next}>İleri</button> : <button type="button" className="primary-button" onClick={save} disabled={submitting}>{submitting ? 'Kaydediliyor…' : isEdit ? 'Değişiklikleri kaydet' : 'İlanı yayınla'}</button>}</div>
    </div>}</div></section>
}
