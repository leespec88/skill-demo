export type SessionType = 'LESSON' | 'FREE'
export type Rating = 'HARD' | 'PRACTICING' | 'DONE'

export const SESSION_TYPE_LABELS: Record<SessionType, string> = {
  LESSON: '강습',
  FREE: '자유수영',
}

export const RATING_LABELS: Record<Rating, string> = {
  HARD: '어려움',
  PRACTICING: '연습 중',
  DONE: '됨',
}

export interface Skill {
  id: number
  name: string
  category: string
}

export interface SessionInput {
  swimDate: string
  type: SessionType
  memo: string
  practices: { skillId: number; rating: Rating }[]
}

export interface Session {
  id: number
  swimDate: string
  type: SessionType
  memo: string | null
  practices: { skillId: number; skillName: string; rating: Rating }[]
}
