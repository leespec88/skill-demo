import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import { api } from '../api/client'
import { RATING_LABELS, SESSION_TYPE_LABELS, type Session } from '../api/types'
import { addDays, parseIsoDate, startOfWeek, toIsoDate } from '../dates'

const WEEKDAYS = ['월', '화', '수', '목', '금', '토', '일']

export function CalendarPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const today = toIsoDate(new Date())
  const selected = searchParams.get('date') ?? today
  const selectedDate = parseIsoDate(selected)
  const year = selectedDate.getFullYear()
  const month = selectedDate.getMonth()

  const [sessions, setSessions] = useState<Session[]>([])
  const [week, setWeek] = useState<{ count: number; goal: number }>()
  const [monthError, setMonthError] = useState('')
  const [weekError, setWeekError] = useState('')
  const error = monthError || weekError

  useEffect(() => {
    let ignore = false
    setSessions([])
    setMonthError('')
    api
      .getSessions(toIsoDate(new Date(year, month, 1)), toIsoDate(new Date(year, month + 1, 0)))
      .then((result) => !ignore && setSessions(result))
      .catch((e: Error) => !ignore && setMonthError(e.message))
    return () => {
      ignore = true
    }
  }, [year, month])

  useEffect(() => {
    const monday = startOfWeek(new Date())
    Promise.all([api.getSessions(toIsoDate(monday), toIsoDate(addDays(monday, 6))), api.getSettings()])
      .then(([result, settings]) => setWeek({ count: result.length, goal: settings.weeklyGoal }))
      .catch((e: Error) => setWeekError(e.message))
  }, [])

  const select = (date: string) => setSearchParams({ date }, { replace: true })

  const moveMonth = (offset: number) => {
    const first = toIsoDate(new Date(year, month + offset, 1))
    select(first.slice(0, 7) === today.slice(0, 7) ? today : first)
  }

  const leadingBlanks = (new Date(year, month, 1).getDay() + 6) % 7
  const dayCount = new Date(year, month + 1, 0).getDate()
  const selectedSessions = sessions.filter((session) => session.swimDate === selected)

  return (
    <main>
      <h1>수영 기록</h1>
      {error && <p role="alert">{error}</p>}
      {week && (
        <p className="goal">
          이번 주 <strong>{week.count}</strong> / {week.goal}
          {week.count >= week.goal && ' 목표 달성'}
        </p>
      )}

      <div className="month-nav">
        <button type="button" onClick={() => moveMonth(-1)} aria-label="이전 달">‹</button>
        <h2>{year}년 {month + 1}월</h2>
        <button type="button" onClick={() => moveMonth(1)} aria-label="다음 달">›</button>
      </div>

      <div className="calendar">
        {WEEKDAYS.map((weekday) => (
          <span key={weekday} className="weekday">{weekday}</span>
        ))}
        {Array.from({ length: leadingBlanks }, (_, i) => (
          <span key={`blank-${i}`} />
        ))}
        {Array.from({ length: dayCount }, (_, i) => {
          const date = toIsoDate(new Date(year, month, i + 1))
          const count = sessions.filter((session) => session.swimDate === date).length
          return (
            <button
              key={date}
              type="button"
              className={date === today ? 'day today' : 'day'}
              aria-pressed={date === selected}
              aria-label={`${month + 1}월 ${i + 1}일, 기록 ${count}건`}
              onClick={() => select(date)}
            >
              {i + 1}
              <span className="dots">{'●'.repeat(Math.min(count, 3))}</span>
            </button>
          )
        })}
      </div>

      <ul className="sessions">
        {selectedSessions.map((session) => (
          <li key={session.id}>
            <Link to={`/sessions/${session.id}`}>
              <strong>{SESSION_TYPE_LABELS[session.type]}</strong>
              <span>
                {session.practices
                  .map((practice) => `${practice.skillName} (${RATING_LABELS[practice.rating]})`)
                  .join(', ') || '선택한 기술 없음'}
              </span>
              {session.memo && <span className="memo">{session.memo}</span>}
            </Link>
          </li>
        ))}
      </ul>

      {selected <= today && (
        <Link className="primary" to={`/sessions/new?date=${selected}`}>
          {selected === today ? '오늘' : `${month + 1}월 ${selectedDate.getDate()}일`} 기록 추가
        </Link>
      )}
    </main>
  )
}
