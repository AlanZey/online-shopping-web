const configuredOrigin = (import.meta.env.VITE_BACKEND_ORIGIN || '').replace(/\/$/, '')
const developmentOrigin = import.meta.env.DEV ? 'http://localhost:8080' : ''

export function resolveAssetUrl(url, fallback = '') {
  if (!url) return fallback
  if (/^(https?:)?\/\//i.test(url) || url.startsWith('data:') || url.startsWith('blob:')) {
    return url
  }

  const origin = configuredOrigin || developmentOrigin
  const path = url.startsWith('/') ? url : `/${url}`
  return `${origin}${path}`
}
