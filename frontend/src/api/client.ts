import type { Session, SessionInput, Skill } from './types'

async function request<T>(path: string, method = 'GET', body?: unknown): Promise<T> {
  const response = await fetch(`/api${path}`, {
    method,
    headers: body === undefined ? undefined : { 'Content-Type': 'application/json' },
    body: body === undefined ? undefined : JSON.stringify(body),
  }).catch(() => {
    throw new Error('서버에 연결할 수 없습니다.')
  })

  if (!response.ok) {
    const problem = await response.json().catch(() => null)
    throw new Error(problem?.detail ?? `요청에 실패했습니다. (${response.status})`)
  }
  return (response.status === 204 ? undefined : await response.json()) as T
}

export const api = {
  getSettings: () => request<{ weeklyGoal: number }>('/settings'),
  getSkills: () => request<Skill[]>('/skills'),
  getSessions: (from: string, to: string) => request<Session[]>(`/sessions?from=${from}&to=${to}`),
  getSession: (id: string) => request<Session>(`/sessions/${id}`),
  createSession: (input: SessionInput) => request<Session>('/sessions', 'POST', input),
  updateSession: (id: string, input: SessionInput) => request<Session>(`/sessions/${id}`, 'PUT', input),
  deleteSession: (id: string) => request<void>(`/sessions/${id}`, 'DELETE'),
}
