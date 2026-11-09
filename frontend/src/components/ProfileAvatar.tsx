import { useEffect, useState } from 'react'
import { profilesApi } from '../api/profiles'

export function ProfileAvatar({ userId, name, hasPhoto, className = '' }: { userId: number; name: string; hasPhoto: boolean; className?: string }) {
  const [source, setSource] = useState<string | null>(null)
  const [version, setVersion] = useState(0)
  useEffect(() => {
    const refresh = () => setVersion((value) => value + 1)
    window.addEventListener('buildora:photo-updated', refresh)
    return () => window.removeEventListener('buildora:photo-updated', refresh)
  }, [])
  useEffect(() => {
    if (!hasPhoto) { setSource(null); return }
    let active = true
    let objectUrl: string | null = null
    profilesApi.photo(userId).then((blob) => {
      if (active) { objectUrl = URL.createObjectURL(blob); setSource(objectUrl) }
    }).catch(() => { if (active) setSource(null) })
    return () => { active = false; if (objectUrl) URL.revokeObjectURL(objectUrl) }
  }, [userId, hasPhoto, version])
  const initials = name.trim().split(/\s+/).slice(0, 2).map((part) => part[0]?.toLocaleUpperCase('tr-TR')).join('') || '?'
  return <span className={`profile-avatar ${className}`} aria-label={`${name} profil fotoğrafı`} role="img">{source ? <img src={source} alt="" onError={() => setSource(null)} /> : initials}</span>
}
