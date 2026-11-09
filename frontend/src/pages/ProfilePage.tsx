import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { profilesApi } from '../api/profiles'
import { ApiError } from '../api/client'
import { FormMessage } from '../components/FormMessage'
import { ProfileAvatar } from '../components/ProfileAvatar'
import type { Profile } from '../types'

export function ProfilePage() {
  const { id } = useParams<{ id: string }>(); const userId = Number(id); const [profile, setProfile] = useState<Profile | null>(null); const [loading, setLoading] = useState(true); const [error, setError] = useState('')
  useEffect(() => { if (!Number.isInteger(userId) || userId < 1) { setError('Kullanıcı bulunamadı.'); setLoading(false); return } void profilesApi.get(userId).then(setProfile).catch((cause) => setError(cause instanceof ApiError && cause.status === 404 ? 'Kullanıcı bulunamadı.' : 'Profil yüklenemedi.')).finally(() => setLoading(false)) }, [userId])
  if (loading) return <div className="screen-state" role="status">Profil yükleniyor…</div>
  if (error || !profile) return <section className="profile-page"><Link className="back-link" to="/listings">← İlanlara dön</Link><FormMessage>{error || 'Profil bulunamadı.'}</FormMessage></section>
  const details = profile.bio || profile.skills.length || profile.professionalTitle || profile.city || profile.education.length || profile.experiences.length || profile.projects.length || profile.certifications.length
  return <section className="profile-page"><Link className="back-link" to="/listings">← İlanlara dön</Link><div className="profile-card"><div className="profile-heading"><ProfileAvatar userId={profile.userId} name={profile.name} hasPhoto={profile.hasPhoto} /><div><p className="eyebrow">Kullanıcı profili</p><h1>{profile.name}</h1><p className="muted">{[profile.professionalTitle, profile.city].filter(Boolean).join(' · ')}</p></div></div>
    {!details && <div className="profile-empty"><h2>Profil henüz doldurulmamış</h2><p className="muted">Bu kullanıcı henüz profil bilgisi eklememiş.</p></div>}
    {profile.bio && <section className="profile-section"><h2>Hakkımda</h2><p className="profile-bio">{profile.bio}</p></section>}
    {profile.skills.length > 0 && <section className="profile-section"><h2>Yetenekler</h2><div className="profile-skills">{profile.skills.map((s) => <span className="skill-chip" key={s}>{s}</span>)}</div></section>}
    {profile.education.length > 0 && <section className="profile-section"><h2>Eğitim</h2>{profile.education.map((e) => <article className="profile-entry" key={e.id}><div><h3>{e.program}</h3><p className="muted">{e.institution} · {e.startDate} – {e.ongoing ? 'Devam ediyor' : e.endDate}</p></div></article>)}</section>}
    {profile.experiences.length > 0 && <section className="profile-section"><h2>Deneyim</h2>{profile.experiences.map((e) => <article className="profile-entry" key={e.id}><div><h3>{e.role}</h3><p className="muted">{e.organization} · {e.experienceType} · {e.startDate} – {e.ongoing ? 'Devam ediyor' : e.endDate}</p>{e.description && <p>{e.description}</p>}</div></article>)}</section>}
    {profile.projects.length > 0 && <section className="profile-section"><h2>Projeler</h2>{profile.projects.map((p) => <article className="profile-entry" key={p.id}><div><h3>{p.name}</h3><p className="muted">{p.role}{p.technologies && ` · ${p.technologies}`}</p><p>{p.description}</p><div className="profile-links">{p.githubUrl && <a href={p.githubUrl} target="_blank" rel="noopener noreferrer">GitHub ↗</a>}{p.demoUrl && <a href={p.demoUrl} target="_blank" rel="noopener noreferrer">Demo ↗</a>}</div></div></article>)}</section>}
    {profile.certifications.length > 0 && <section className="profile-section"><h2>Sertifikalar</h2>{profile.certifications.map((c) => <article className="profile-entry" key={c.id}><div><h3>{c.name}</h3><p className="muted">{c.issuer} · {c.issuedDate}{c.expiresDate && ` – ${c.expiresDate}`}</p>{c.verificationUrl && <a className="card-link" href={c.verificationUrl} target="_blank" rel="noopener noreferrer">Doğrulama bağlantısı ↗</a>}</div></article>)}</section>}
    {(profile.projectInterests || profile.contributionRoles || profile.weeklyAvailability) && <section className="profile-section"><h2>Birlikte çalışma tercihleri</h2>{profile.projectInterests && <p><strong>İlgilendiği alanlar:</strong> {profile.projectInterests}</p>}{profile.contributionRoles && <p><strong>Katkı sunmak istediği roller:</strong> {profile.contributionRoles}</p>}{profile.weeklyAvailability && <p><strong>Haftalık süre:</strong> {profile.weeklyAvailability}</p>}</section>}
    {(profile.githubUrl || profile.portfolioUrl || profile.linkedinUrl) && <section className="profile-section"><h2>Bağlantılar</h2><div className="profile-links">{profile.githubUrl && <a href={profile.githubUrl} target="_blank" rel="noopener noreferrer">GitHub ↗</a>}{profile.portfolioUrl && <a href={profile.portfolioUrl} target="_blank" rel="noopener noreferrer">Portföy ↗</a>}{profile.linkedinUrl && <a href={profile.linkedinUrl} target="_blank" rel="noopener noreferrer">LinkedIn ↗</a>}</div></section>}
  </div></section>
}
