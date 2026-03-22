import { useState } from 'react'
import { Loader2, Check, Calendar } from 'lucide-react'
import { toast } from 'sonner'
import {
  exportIcs,
  downloadIcsBlob,
  getGoogleAuthUrl,
  exportToGoogleCalendar,
} from '../services/api'

export default function ExportPanel({ planningId, disciplineName, events, googleToken }) {
  const [loadingIcs, setLoadingIcs] = useState(false)
  const [loadingGoogle, setLoadingGoogle] = useState(false)
  const [googleDone, setGoogleDone] = useState(false)

  const handleIcsExport = async () => {
    setLoadingIcs(true)
    try {
      const blob = await exportIcs(planningId)
      const filename = `${disciplineName.replace(/\s+/g, '_')}_calendario.ics`
      downloadIcsBlob(blob, filename)
      toast.success('Arquivo .ics baixado com sucesso!')
    } catch (err) {
      toast.error('Erro ao gerar arquivo .ics')
      console.error(err)
    } finally {
      setLoadingIcs(false)
    }
  }

  const handleGoogleExport = async () => {
    if (!googleToken) {
      setLoadingGoogle(true)
      try {
        const authUrl = await getGoogleAuthUrl(planningId)
        window.location.href = authUrl
      } catch (err) {
        toast.error('Erro ao iniciar autenticação com Google')
        console.error(err)
        setLoadingGoogle(false)
      }
      return
    }

    setLoadingGoogle(true)
    try {
      const result = await exportToGoogleCalendar(googleToken, planningId)
      if (result.success) {
        setGoogleDone(true)
        toast.success(result.message)
      } else {
        toast.error(result.message)
      }
    } catch (err) {
      toast.error('Erro ao exportar para Google Calendar')
      console.error(err)
    } finally {
      setLoadingGoogle(false)
    }
  }

  const btnClass =
    'w-full flex items-center gap-3 px-5 py-4 bg-accent text-black font-black text-sm uppercase tracking-widest rounded-xl hover:brightness-105 transition-all disabled:opacity-50'

  return (
    <div className="bg-dark text-white rounded-2xl p-6">
      <p className="text-[10px] font-black uppercase tracking-[0.2em] text-gray-400 mb-5">
        Exportar para Calendário
      </p>

      <div className="flex flex-col gap-3">
        {/* Google Calendar */}
        <button
          onClick={handleGoogleExport}
          disabled={loadingGoogle || googleDone}
          className={btnClass}
        >
          {loadingGoogle ? (
            <Loader2 className="w-5 h-5 animate-spin shrink-0" />
          ) : googleDone ? (
            <Check className="w-5 h-5 shrink-0" />
          ) : (
            <Calendar className="w-5 h-5 shrink-0" />
          )}
          <span>{googleDone ? 'Adicionado!' : 'Google Agenda'}</span>
        </button>

        {/* Apple Calendar / ICS */}
        <button
          onClick={handleIcsExport}
          disabled={loadingIcs}
          className={btnClass}
        >
          {loadingIcs ? (
            <Loader2 className="w-5 h-5 animate-spin shrink-0" />
          ) : (
            <Calendar className="w-5 h-5 shrink-0" />
          )}
          <span>Apple Calendário / iCal</span>
        </button>
      </div>

      <p className="text-[11px] text-gray-600 mt-4 text-center">
        {events.length} prazos e avaliações para exportar
      </p>
    </div>
  )
}
