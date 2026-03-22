import { RefreshCw } from 'lucide-react'
import { motion } from 'framer-motion'

export default function DisciplineHeader({ data, onReset }) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      className="mb-8"
    >
      <p className="text-[11px] font-black uppercase tracking-[0.2em] text-accent mb-2">
        Semestre Atual
      </p>
      <div className="flex items-start justify-between gap-4">
        <div>
          <h1 className="text-5xl font-black leading-tight">{data.disciplineName}</h1>
          <div className="w-20 h-1 bg-accent mt-3 rounded-full" />
          <div className="flex gap-5 mt-3 flex-wrap text-sm text-gray-500">
            {data.code && <span className="font-mono font-semibold text-gray-600">{data.code}</span>}
            {data.professor && <span>{data.professor}</span>}
            {data.semester && <span>{data.semester}</span>}
          </div>
        </div>
        <button
          onClick={onReset}
          className="flex items-center gap-2 px-4 py-2 text-xs text-gray-500
                     border border-gray-200 rounded-lg hover:border-gray-400
                     hover:text-gray-700 transition-all bg-white mt-1 shrink-0"
        >
          <RefreshCw className="w-3.5 h-3.5" />
          Trocar PDF
        </button>
      </div>
    </motion.div>
  )
}
