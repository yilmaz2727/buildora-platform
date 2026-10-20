export function FormMessage({ children, tone = 'error' }: { children: string; tone?: 'error' | 'success' }) {
  return <div className={`form-message ${tone}`} role={tone === 'error' ? 'alert' : 'status'}>{children}</div>
}
