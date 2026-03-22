import { useState, useCallback, useRef, useEffect } from 'react'
import { Routes, Route } from 'react-router-dom'
import { Toaster, toast } from 'sonner'
import { motion, AnimatePresence } from 'framer-motion'
import { X, CalendarDays } from 'lucide-react'

import DropZone from './components/DropZone'
import DisciplineHeader from './components/DisciplineHeader'
import StatsBar from './components/StatsBar'
import FormulaCard from './components/FormulaCard'
import Timeline from './components/Timeline'
import EventList from './components/EventList'
import ExportPanel from './components/ExportPanel'
import AuthCallback from './components/AuthCallback'
import { parsePdf } from './services/api'

function Header({ dashboard = false }) {
  return (
    <header className="flex justify-between items-center px-6 py-4 bg-[#EAF0F8]">
      <span className={`font-black tracking-tight ${dashboard ? 'uppercase tracking-widest text-sm' : 'text-xl'}`}>
        UTFPlanner
      </span>
      <a
        href="https://www.utfpr.edu.br/alunos/portal-do-aluno"
        target="_blank"
        rel="noopener noreferrer"
        className="bg-accent text-black font-bold text-sm px-5 py-2 rounded hover:brightness-105 transition-all uppercase tracking-wide"
      >
        Portal do Aluno
      </a>
    </header>
  )
}

function LandingFooter() {
  return (
    <footer className="px-6 py-7 border-t border-gray-200 mt-12">
      <div className="max-w-5xl mx-auto flex items-center justify-between flex-wrap gap-4">
        <div>
          <div className="font-black text-base">UTFPlanner</div>
          <div className="text-[11px] text-gray-400 mt-0.5 uppercase tracking-wide">
            © UTFPR — Universidade Tecnológica Federal do Paraná
          </div>
        </div>
        <div className="flex gap-6 text-[11px] font-semibold uppercase tracking-widest text-gray-400">
          <a href="https://www.utfpr.edu.br/alunos/portal-do-aluno" target="_blank" rel="noopener noreferrer" className="hover:text-gray-700 transition-colors">Portal do Aluno</a>
          <a href="https://www.utfpr.edu.br/calendario-academico-1" target="_blank" rel="noopener noreferrer" className="hover:text-gray-700 transition-colors">Calendário Acadêmico</a>
          <a href="https://www.utfpr.edu.br/editais" target="_blank" rel="noopener noreferrer" className="hover:text-gray-700 transition-colors">Editais</a>
          <a href="#" className="hover:text-gray-700 transition-colors">Contato</a>
        </div>
      </div>
    </footer>
  )
}

function DashboardFooter() {
  return (
    <footer className="px-6 py-5 border-t border-gray-200 mt-8">
      <div className="max-w-5xl mx-auto flex items-center justify-between flex-wrap gap-4">
        <div className="text-[11px] text-gray-400 uppercase tracking-wide">
          © 2024 UTFPR — Universidade Tecnológica Federal do Paraná
        </div>
        <div className="flex gap-5 text-[11px] font-semibold uppercase tracking-widest text-gray-400">
          <a href="https://www.utfpr.edu.br" target="_blank" rel="noopener noreferrer" className="hover:text-gray-700 transition-colors">Institucional</a>
          <a href="https://www.utfpr.edu.br/politica-de-privacidade" target="_blank" rel="noopener noreferrer" className="hover:text-gray-700 transition-colors">Privacidade</a>
          <a href="https://www.utfpr.edu.br/alunos/portal-do-aluno" target="_blank" rel="noopener noreferrer" className="hover:text-gray-700 transition-colors">Ajuda</a>
        </div>
      </div>
    </footer>
  )
}

function TimelineModal({ events, onClose }) {
  // Close on Escape key
  useEffect(() => {
    const handler = (e) => { if (e.key === 'Escape') onClose() }
    window.addEventListener('keydown', handler)
    return () => window.removeEventListener('keydown', handler)
  }, [onClose])

  return (
    <AnimatePresence>
      <motion.div
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        exit={{ opacity: 0 }}
        className="fixed inset-0 z-50 flex items-center justify-center p-4"
        style={{ backgroundColor: 'rgba(10,12,20,0.6)', backdropFilter: 'blur(4px)' }}
        onClick={onClose}
      >
        <motion.div
          initial={{ opacity: 0, y: 24, scale: 0.97 }}
          animate={{ opacity: 1, y: 0, scale: 1 }}
          exit={{ opacity: 0, y: 16, scale: 0.97 }}
          transition={{ type: 'spring', damping: 24, stiffness: 300 }}
          className="bg-white rounded-2xl w-full max-w-lg max-h-[80vh] flex flex-col shadow-2xl"
          onClick={(e) => e.stopPropagation()}
        >
          {/* Modal header */}
          <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100">
            <div className="flex items-center gap-2">
              <CalendarDays className="w-4 h-4 text-accent" />
              <span className="font-black text-sm uppercase tracking-widest text-gray-700">
                Linha do Tempo
              </span>
            </div>
            <button
              onClick={onClose}
              className="w-8 h-8 flex items-center justify-center rounded-lg text-gray-400
                         hover:text-gray-700 hover:bg-gray-100 transition-all"
            >
              <X className="w-4 h-4" />
            </button>
          </div>

          {/* Scrollable content */}
          <div className="overflow-y-auto px-6 py-5 flex-1">
            <Timeline events={events} />
          </div>
        </motion.div>
      </motion.div>
    </AnimatePresence>
  )
}

function HomePage() {
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(false)
  const [googleToken, setGoogleToken] = useState(null)
  const [timelineOpen, setTimelineOpen] = useState(false)
  const dropzoneRef = useRef(null)

  const handleFile = useCallback(async (file) => {
    setLoading(true)
    try {
      const result = await parsePdf(file)
      setData(result)
      toast.success(`${result.totalEvents} eventos encontrados!`)
    } catch (err) {
      console.error(err)
      if (err.response?.status === 413) {
        toast.error('Arquivo muito grande. Máximo: 10MB')
      } else {
        toast.error('Erro ao processar o PDF. Verifique se é um Planejamento de Aula válido.')
      }
    } finally {
      setLoading(false)
    }
  }, [])

  const handleReset = () => {
    setData(null)
    setGoogleToken(null)
  }

  const handleTokenReceived = useCallback((token) => {
    setGoogleToken(token)
    toast.success('Google Calendar conectado!')
  }, [])

  return (
    <div className="min-h-screen bg-[#EAF0F8] text-gray-900 font-sans">
      <Toaster
        position="top-center"
        toastOptions={{
          style: {
            background: '#1A1D2C',
            border: '1px solid #2A2D3E',
            color: '#F0F0F5',
          },
        }}
      />

      <Header dashboard={!!data} />

      {!data ? (
        /* ─── LANDING PAGE ─── */
        <>
          <main className="px-6 pt-10 pb-4 max-w-5xl mx-auto">
            {/* Hero */}
            <motion.div initial={{ opacity: 0, y: 20 }} animate={{ opacity: 1, y: 0 }}>
              <h1 className="text-5xl font-black leading-[1.05] mb-4 max-w-lg">
                Simplifique seu<br />Planejamento Acadêmico
              </h1>
              <p className="text-gray-500 text-[14px] max-w-sm leading-relaxed mb-10">
                Importe seu calendário da UTFPR e organize suas aulas, provas e trabalhos
                de forma automática. A inteligência institucional a serviço da sua rotina.
              </p>
            </motion.div>

            {/* Upload + CTA */}
            <motion.div
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.1 }}
              className="grid grid-cols-[1fr,280px] gap-5"
            >
              <DropZone ref={dropzoneRef} onFileAccepted={handleFile} loading={loading} />

              <div className="bg-[#1A1D2C] text-white rounded-2xl p-6 flex flex-col justify-between">
                <div>
                  <p className="text-[10px] tracking-[0.2em] uppercase text-gray-400 mb-2">
                    Pronto para começar?
                  </p>
                  <h2 className="text-2xl font-black leading-tight text-gray-200">
                    Sincronização imediata
                  </h2>
                </div>
                <button
                  onClick={() => dropzoneRef.current?.open()}
                  disabled={loading}
                  className="w-full bg-accent text-black font-black text-xs uppercase tracking-widest
                             py-3.5 px-5 rounded flex items-center justify-between
                             hover:brightness-105 transition-all disabled:opacity-50 mt-6"
                >
                  <span>Processar Calendário</span>
                  <span>→</span>
                </button>
              </div>
            </motion.div>

            {/* Steps */}
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              transition={{ delay: 0.2 }}
              className="grid grid-cols-3 gap-8 mt-14"
            >
              {[
                {
                  n: '01',
                  title: 'Baixe o PDF no Portal',
                  desc: 'Acesse o sistema acadêmico da UTFPR e faça o download do seu horário de aulas em formato PDF.',
                },
                {
                  n: '02',
                  title: 'Arraste para cá',
                  desc: 'Nossa ferramenta extrai automaticamente datas, horários e disciplinas sem necessidade de digitação manual.',
                },
                {
                  n: '03',
                  title: 'Sincronize com seu calendário',
                  desc: 'Exporte para o Google Agenda ou iCal e tenha todas as suas obrigações acadêmicas na palma da mão.',
                },
              ].map((s) => (
                <div key={s.n}>
                  <div className="text-6xl font-black text-accent leading-none mb-3">{s.n}</div>
                  <h3 className="font-bold text-base mb-1.5">{s.title}</h3>
                  <p className="text-gray-500 text-[13px] leading-relaxed">{s.desc}</p>
                </div>
              ))}
            </motion.div>
          </main>

          <LandingFooter />
        </>
      ) : (
        /* ─── DASHBOARD ─── */
        <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }}>
          <main className="px-6 py-8 max-w-5xl mx-auto">
            <DisciplineHeader data={data} onReset={handleReset} />
            <StatsBar events={data.events} />

            <div className="grid grid-cols-[1fr,300px] gap-6 mt-6">
              {/* Left: EventList + botão timeline */}
              <div>
                {/* Botão abrir linha do tempo */}
                <button
                  onClick={() => setTimelineOpen(true)}
                  className="flex items-center gap-2 mb-4 px-4 py-2.5 bg-white border border-gray-200
                             rounded-xl text-sm font-semibold text-gray-600 hover:border-accent
                             hover:text-accent transition-all shadow-sm w-full justify-between"
                >
                  <div className="flex items-center gap-2">
                    <CalendarDays className="w-4 h-4" />
                    <span>Ver Linha do Tempo</span>
                  </div>
                  <span className="text-xs bg-accent/10 text-accent font-bold px-2 py-0.5 rounded-full">
                    {data.events.length} eventos
                  </span>
                </button>

                <EventList events={data.events} disciplineName={data.disciplineName} />
              </div>

              {/* Right: Formula + Export */}
              <div className="flex flex-col gap-4">
                {data.formula && <FormulaCard formula={data.formula} />}
                <ExportPanel
                  planningId={data.id}
                  disciplineName={data.disciplineName}
                  events={data.events}
                  googleToken={googleToken}
                />
              </div>
            </div>
          </main>

          <DashboardFooter />

          {/* Timeline Modal */}
          {timelineOpen && (
            <TimelineModal events={data.events} onClose={() => setTimelineOpen(false)} />
          )}
        </motion.div>
      )}

      <Routes>
        <Route
          path="/auth/callback"
          element={<AuthCallback onTokenReceived={handleTokenReceived} />}
        />
      </Routes>
    </div>
  )
}

export default function App() {
  return (
    <Routes>
      <Route path="/*" element={<HomePage />} />
    </Routes>
  )
}
