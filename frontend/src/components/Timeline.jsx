import { motion } from 'framer-motion'
import { getDaysUntil } from '../utils/eventTypes'

function getStatus(dateStr) {
  const days = getDaysUntil(dateStr)
  if (days < 0) return { label: 'Concluído', color: 'bg-gray-300', textColor: 'text-gray-400' }
  if (days === 0) return { label: 'Hoje', color: 'bg-red-400', textColor: 'text-red-500' }
  if (days <= 7) return { label: 'Próxima semana', color: 'bg-accent', textColor: 'text-accent' }
  return { label: 'Pendente', color: 'bg-accent', textColor: 'text-amber-600' }
}

export default function Timeline({ events }) {
  if (!events || events.length === 0) return null

  const sorted = [...events].sort((a, b) => {
    const da = getDaysUntil(a.date)
    const db = getDaysUntil(b.date)
    // Future events first (sorted by closeness), then past
    if (da >= 0 && db >= 0) return da - db
    if (da < 0 && db < 0) return db - da
    return da >= 0 ? -1 : 1
  })

  return (
    <div className="mb-8">
      <h2 className="text-[11px] font-black uppercase tracking-[0.2em] text-gray-400 mb-5 flex items-center gap-3">
        Linha do Tempo
        <span className="flex-1 h-px bg-gray-200" />
      </h2>

      <div className="flex flex-col">
        {sorted.map((ev, i) => {
          const status = getStatus(ev.date)
          return (
            <motion.div
              key={ev.id}
              initial={{ opacity: 0, x: -10 }}
              animate={{ opacity: 1, x: 0 }}
              transition={{ delay: i * 0.05 }}
              className="flex gap-4 pb-6 relative"
            >
              {/* Connector line */}
              {i < sorted.length - 1 && (
                <div className="absolute left-[9px] top-5 bottom-0 w-px bg-gray-200" />
              )}

              {/* Dot */}
              <div className={`w-5 h-5 rounded-sm shrink-0 mt-0.5 ${status.color}`} />

              {/* Content */}
              <div className="flex-1 min-w-0">
                <p className={`text-[10px] font-black uppercase tracking-widest mb-1 ${status.textColor}`}>
                  {status.label}
                </p>
                <p className="font-bold text-gray-900 leading-snug">{ev.description}</p>
                {ev.location && (
                  <p className="text-sm text-gray-400 mt-0.5">{ev.location}</p>
                )}
                <p className="text-xs text-gray-400 mt-0.5">
                  {new Date(ev.date + 'T12:00:00').toLocaleDateString('pt-BR', {
                    weekday: 'long',
                    day: 'numeric',
                    month: 'long',
                  })}
                </p>
              </div>
            </motion.div>
          )
        })}
      </div>
    </div>
  )
}
