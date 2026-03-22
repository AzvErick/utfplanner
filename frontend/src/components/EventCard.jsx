import { motion } from 'framer-motion'
import { CalendarPlus } from 'lucide-react'
import { getEventType, getMonth, getDay, getWeekday, getDaysUntil, isPast, isToday } from '../utils/eventTypes'

function googleCalendarUrl(event, disciplineName) {
  const d = new Date(event.date + 'T12:00:00')
  const pad = (n) => String(n).padStart(2, '0')
  const dateStr = `${d.getFullYear()}${pad(d.getMonth() + 1)}${pad(d.getDate())}`
  const next = new Date(d.getTime() + 86400000)
  const endStr = `${next.getFullYear()}${pad(next.getMonth() + 1)}${pad(next.getDate())}`
  const title = encodeURIComponent(`${event.description} - ${disciplineName}`)
  const details = encodeURIComponent(event.peso ? `Peso: ${event.peso}` : '')
  return `https://calendar.google.com/calendar/render?action=TEMPLATE&text=${title}&dates=${dateStr}/${endStr}&details=${details}`
}

export default function EventCard({ event, disciplineName, index }) {
  const t = getEventType(event.type)
  const past = isPast(event.date)
  const today = isToday(event.date)
  const daysLeft = getDaysUntil(event.date)

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ delay: index * 0.05 }}
      className={`bg-white border border-gray-100 rounded-xl p-4 flex gap-4 items-center
                  hover:border-gray-200 hover:shadow-sm transition-all group
                  ${past ? 'opacity-60' : ''}`}
    >
      {/* Date block */}
      <div
        className="min-w-[56px] h-[64px] rounded-lg flex flex-col items-center justify-center gap-0.5 shrink-0"
        style={{ background: t.bgColor }}
      >
        <span className="text-[10px] font-bold uppercase tracking-wider" style={{ color: t.color }}>
          {getMonth(event.date)}
        </span>
        <span className="text-2xl font-black leading-none text-gray-900">
          {getDay(event.date)}
        </span>
        <span className="text-[10px] text-gray-400">{event.weekday || getWeekday(event.date)}</span>
      </div>

      {/* Info */}
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2 mb-1">
          <span
            className="text-[10px] font-bold uppercase tracking-wide px-2 py-0.5 rounded"
            style={{ color: t.color, background: t.bgColor }}
          >
            {t.label}
          </span>
          {event.peso && (
            <span className="text-[10px] text-gray-400">Peso {event.peso}</span>
          )}
        </div>
        <p className="text-[15px] font-semibold text-gray-900 truncate">{event.description}</p>
        {!past && (
          <p className="text-xs text-gray-400 mt-0.5">
            {today ? '🔴 Hoje!' : daysLeft === 1 ? 'Amanhã' : `em ${daysLeft} dias`}
          </p>
        )}
        {past && <p className="text-xs text-gray-400 mt-0.5">✓ Concluído</p>}
      </div>

      {/* Quick add */}
      <a
        href={googleCalendarUrl(event, disciplineName)}
        target="_blank"
        rel="noopener noreferrer"
        onClick={(e) => e.stopPropagation()}
        className="w-9 h-9 rounded-lg border border-gray-200 flex items-center justify-center
                   text-gray-400 hover:text-accent hover:border-accent/40 hover:bg-accent/5
                   transition-all shrink-0 opacity-0 group-hover:opacity-100"
        title="Adicionar ao Google Calendar"
      >
        <CalendarPlus className="w-4 h-4" />
      </a>
    </motion.div>
  )
}
