export default function FormulaCard({ formula }) {
  if (!formula) return null

  // Try to extract a numeric average from the formula string if it contains one
  // Otherwise just show the formula

  return (
    <div className="bg-dark text-white rounded-2xl p-6">
      <p className="text-[10px] font-black uppercase tracking-[0.2em] text-gray-400 mb-4">
        Fórmula da Média Final
      </p>

      <div className="bg-dark-800 rounded-lg px-4 py-3 mb-5 font-mono text-sm text-gray-200 leading-relaxed">
        {formula}
      </div>

      <p className="text-[10px] font-black uppercase tracking-[0.2em] text-gray-400 mb-1">
        Média Atual
      </p>
      <div className="text-4xl font-black text-accent">—</div>
    </div>
  )
}
