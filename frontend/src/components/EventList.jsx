import { useState } from 'react'
import FilterBar from './FilterBar'
import EventCard from './EventCard'

export default function EventList({ events, disciplineName }) {
  const [filter, setFilter] = useState('all')

  const filtered = filter === 'all' ? events : events.filter((e) => e.type === filter)

  return (
    <div className="mb-7">
      <FilterBar active={filter} onChange={setFilter} />

      <div className="flex flex-col gap-2.5">
        {filtered.length > 0 ? (
          filtered.map((ev, i) => (
            <EventCard
              key={ev.id}
              event={ev}
              disciplineName={disciplineName}
              index={i}
            />
          ))
        ) : (
          <div className="text-center py-10 text-gray-500">
            Nenhum evento encontrado para este filtro.
          </div>
        )}
      </div>
    </div>
  )
}
