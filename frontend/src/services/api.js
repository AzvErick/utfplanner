import axios from 'axios'

const API_URL = import.meta.env.VITE_API_URL || '/api'

const api = axios.create({
  baseURL: API_URL,
  timeout: 30000,
})

// ─── PDF Parsing ───────────────────────────────

export async function parsePdf(file) {
  const formData = new FormData()
  formData.append('file', file)

  const { data } = await api.post('/pdf/parse', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
  return data
}

export async function getParseResult(id) {
  const { data } = await api.get(`/pdf/parse/${id}`)
  return data
}

// ─── ICS Export ────────────────────────────────

export async function exportIcs(planningId, eventIds = null) {
  const { data } = await api.post(
    '/export/ics',
    { planningId, eventIds },
    { responseType: 'blob' }
  )
  return data
}

export function downloadIcsBlob(blob, filename) {
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
}

// ─── Google Calendar ───────────────────────────

export async function getGoogleAuthUrl(planningId) {
  const { data } = await api.get('/auth/google', {
    params: { planningId },
  })
  return data.authUrl
}

export async function exportToGoogleCalendar(accessToken, planningId, eventIds = null) {
  const { data } = await api.post('/export/google-calendar', {
    accessToken,
    calendarId: 'primary',
    planningId,
    eventIds,
  })
  return data
}

// ─── Notion ────────────────────────────────────

export async function exportToNotion(planningId, databaseId, eventIds = null) {
  const { data } = await api.post('/export/notion', {
    planningId,
    databaseId,
    eventIds,
  })
  return data
}

// ─── Health ────────────────────────────────────

export async function healthCheck() {
  const { data } = await api.get('/health')
  return data
}

export default api
