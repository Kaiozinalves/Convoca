const apiBase = import.meta.env.VITE_API_URL || '/api'

export async function api(path, options = {}) {
  const response = await fetch(`${apiBase}${path}`, {
    ...options,
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...options.headers,
    },
  })

  if (response.status === 204) return null

  const contentType = response.headers.get('content-type') || ''
  const body = contentType.includes('application/json')
    ? await response.json()
    : await response.text()

  if (!response.ok) {
    const message = body?.mensagem || body?.message || body || 'Não foi possível concluir a operação.'
    throw new Error(typeof message === 'string' ? message : 'Não foi possível concluir a operação.')
  }

  return body
}

export const json = (method, value) => ({ method, body: JSON.stringify(value) })
