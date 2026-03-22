import { motion } from 'framer-motion'
import { Calendar, PenLine, ClipboardList, PackageCheck, Clock } from 'lucide-react'

const getStats = (events) => [
  {
    icon: Calendar,
    n: events.length,
    label: 'Eventos',
    accent: false,
  },
  {
    icon: PenLine,
    n: events.filter((e) => e.type === 'PROVA').length,
    label: 'Provas',
    accent: true,
  },
  {
    icon: ClipboardList,
    n: events.filter((e) => e.type === 'TRABALHO').length,
    label: 'Trabalhos',
    accent: false,
  },
  {
    icon: PackageCheck,
    n: events.filter((e) => e.type === 'ENTREGA').length,
    label: 'Entregas',
    accent: false,
  },
  {
    icon: Clock,
    n: events.filter((e) => new Date(e.date + 'T12:00:00') >= new Date()).length,
    label: 'Pendentes',
    accent: true,
    dark: true,
  },
]

export default function StatsBar({ events }) {
  return (
    <div className="grid grid-cols-5 gap-3 mb-6">
      {getStats(events).map((s, i) => {
        const Icon = s.icon
        return (
          <motion.div
            key={s.label}
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: i * 0.07 }}
            className={`rounded-xl p-5 flex flex-col gap-4
              ${s.dark
                ? 'bg-accent text-black'
                : 'bg-white text-gray-900 border border-gray-100'
              }`}
          >
            <Icon className={`w-5 h-5 ${s.dark ? 'text-black/70' : 'text-gray-400'}`} />
            <div>
              <div className={`text-2xl font-black ${s.accent && !s.dark ? 'text-accent' : ''}`}>
                {String(s.n).padStart(2, '0')}
              </div>
              <div className={`text-[10px] font-bold uppercase tracking-widest mt-0.5
                ${s.dark ? 'text-black/60' : 'text-gray-400'}`}>
                {s.label}
              </div>
            </div>
          </motion.div>
        )
      })}
    </div>
  )
}
