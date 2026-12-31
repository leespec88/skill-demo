import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Route, Routes } from 'react-router'
import { CalendarPage } from './pages/CalendarPage'
import { SessionFormPage } from './pages/SessionFormPage'
import './styles.css'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<CalendarPage />} />
        <Route path="/sessions/new" element={<SessionFormPage />} />
        <Route path="/sessions/:id" element={<SessionFormPage />} />
      </Routes>
    </BrowserRouter>
  </StrictMode>,
)
