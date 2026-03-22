export const EVENT_TYPES = {
  PROVA: {
    key: 'PROVA',
    label: 'Avaliação',
    icon: '📝',
    color: '#FF4757',
    bgColor: '#FF475720',
    twColor: 'text-danger',
    twBg: 'bg-danger/10',
  },
  TRABALHO: {
    key: 'TRABALHO',
    label: 'Trabalho',
    icon: '📋',
    color: '#FFD600',
    bgColor: '#FFD60020',
    twColor: 'text-accent',
    twBg: 'bg-accent/10',
  },
  ENTREGA: {
    key: 'ENTREGA',
    label: 'Entrega',
    icon: '📦',
    color: '#2ED573',
    bgColor: '#2ED57320',
    twColor: 'text-success',
    twBg: 'bg-success/10',
  },
  REAVALIACAO: {
    key: 'REAVALIACAO',
    label: 'Reavaliação',
    icon: '🔄',
    color: '#5B9BFF',
    bgColor: '#5B9BFF20',
    twColor: 'text-info',
    twBg: 'bg-info/10',
  },
}

export function getEventType(type) {
  return EVENT_TYPES[type] || EVENT_TYPES.PROVA
}

export function formatDateBR(dateStr) {
  const d = new Date(dateStr + 'T12:00:00')
  return d.toLocaleDateString('pt-BR')
}

export function getDaysUntil(dateStr) {
  const d = new Date(dateStr + 'T12:00:00')
  const now = new Date()
  now.setHours(0, 0, 0, 0)
  return Math.ceil((d - now) / 86400000)
}

export function isPast(dateStr) {
  return getDaysUntil(dateStr) < 0
}

export function isToday(dateStr) {
  return getDaysUntil(dateStr) === 0
}

const MONTHS = ['Jan', 'Fev', 'Mar', 'Abr', 'Mai', 'Jun', 'Jul', 'Ago', 'Set', 'Out', 'Nov', 'Dez']
const WEEKDAYS = ['Dom', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb']

export function getMonth(dateStr) {
  const d = new Date(dateStr + 'T12:00:00')
  return MONTHS[d.getMonth()]
}

export function getDay(dateStr) {
  const d = new Date(dateStr + 'T12:00:00')
  return String(d.getDate()).padStart(2, '0')
}

export function getWeekday(dateStr) {
  const d = new Date(dateStr + 'T12:00:00')
  return WEEKDAYS[d.getDay()]
}
