import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router'
import { api } from '../api/client'
import { RATING_LABELS, SESSION_TYPE_LABELS, type Rating, type SessionType, type Skill } from '../api/types'
import { toIsoDate } from '../dates'

export function SessionFormPage() {
  const { id } = useParams()
  const [searchParams] = useSearchParams()
  const navigate = useNavigate()
  const today = toIsoDate(new Date())

  const [swimDate, setSwimDate] = useState(searchParams.get('date') ?? today)
  const [type, setType] = useState<SessionType>('LESSON')
  const [memo, setMemo] = useState('')
  const [ratings, setRatings] = useState<Record<number, Rating>>({})
  const [skills, setSkills] = useState<Skill[]>([])
  const [loaded, setLoaded] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    let ignore = false
    Promise.all([api.getSkills(), id ? api.getSession(id) : null])
      .then(([skillList, session]) => {
        if (ignore) return
        setSkills(skillList)
        if (session) {
          setSwimDate(session.swimDate)
          setType(session.type)
          setMemo(session.memo ?? '')
          setRatings(Object.fromEntries(session.practices.map((p) => [p.skillId, p.rating])))
        }
        setLoaded(true)
      })
      .catch((e: Error) => !ignore && setError(e.message))
    return () => {
      ignore = true
    }
  }, [id])

  // 선택된 평가를 다시 누르면 해제한다.
  const toggle = (skillId: number, rating: Rating) =>
    setRatings((current) => {
      const next = { ...current }
      if (next[skillId] === rating) delete next[skillId]
      else next[skillId] = rating
      return next
    })

  const run = async (action: () => Promise<unknown>) => {
    setSaving(true)
    setError('')
    try {
      await action()
      navigate(`/?date=${swimDate}`, { replace: true })
    } catch (e) {
      setError((e as Error).message)
      setSaving(false)
    }
  }

  const submit = (event: FormEvent) => {
    event.preventDefault()
    const input = {
      swimDate,
      type,
      memo,
      practices: Object.entries(ratings).map(([skillId, rating]) => ({ skillId: Number(skillId), rating })),
    }
    run(() => (id ? api.updateSession(id, input) : api.createSession(input)))
  }

  const remove = () => {
    if (id && window.confirm('이 기록을 삭제할까요?')) {
      run(() => api.deleteSession(id))
    }
  }

  return (
    <main>
      <Link to="/">‹ 달력</Link>
      <h1>{id ? '기록 수정' : '기록 추가'}</h1>
      {error && <p role="alert">{error}</p>}
      {loaded && (
        <form onSubmit={submit}>
          <label>
            날짜
            <input type="date" value={swimDate} max={today} required onChange={(e) => setSwimDate(e.target.value)} />
          </label>

          <fieldset className="choices">
            <legend>구분</legend>
            {(Object.keys(SESSION_TYPE_LABELS) as SessionType[]).map((value) => (
              <button key={value} type="button" aria-pressed={type === value} onClick={() => setType(value)}>
                {SESSION_TYPE_LABELS[value]}
              </button>
            ))}
          </fieldset>

          {skills.map((skill) => (
            <fieldset key={skill.id} className="choices">
              <legend>{skill.name}</legend>
              {(Object.keys(RATING_LABELS) as Rating[]).map((rating) => (
                <button
                  key={rating}
                  type="button"
                  aria-pressed={ratings[skill.id] === rating}
                  onClick={() => toggle(skill.id, rating)}
                >
                  {RATING_LABELS[rating]}
                </button>
              ))}
            </fieldset>
          ))}

          <label>
            한 줄 메모
            <input type="text" value={memo} maxLength={200} onChange={(e) => setMemo(e.target.value)} />
          </label>

          <button type="submit" className="primary" disabled={saving}>저장</button>
          {id && (
            <button type="button" className="danger" disabled={saving} onClick={remove}>삭제</button>
          )}
        </form>
      )}
    </main>
  )
}
