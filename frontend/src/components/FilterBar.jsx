import { EVENT_TYPES } from '../utils/eventTypes'

const filters = [
  { key: 'all', label: 'Todos', color: '#374151' },
  ...Object.values(EVENT_TYPES).map((t) => ({
    key: t.key,
    label: t.label,
    color: t.color,
  })),
]

export default function FilterBar({ active, onChange }) {
  return (
    <div className="flex gap-2 mb-4 flex-wrap">
      {filters.map((f) => {
        const isActive = active === f.key
        return (
          <button
            key={f.key}
            onClick={() => onChange(f.key)}
            className="px-4 py-1.5 rounded-lg text-xs font-bold uppercase tracking-wide transition-all border"
            style={{
              borderColor: isActive ? f.color : '#E5E7EB',
              background: isActive ? `${f.color}15` : '#FFFFFF',
              color: isActive ? f.color : '#9CA3AF',
            }}
          >
            {f.label}
          </button>
        )
      })}
    </div>
  )
}
