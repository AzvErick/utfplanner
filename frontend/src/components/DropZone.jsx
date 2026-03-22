import { forwardRef, useCallback, useImperativeHandle } from 'react'
import { useDropzone } from 'react-dropzone'
import { Loader2 } from 'lucide-react'

const DropZone = forwardRef(function DropZone({ onFileAccepted, loading }, ref) {
  const onDrop = useCallback(
    (accepted) => {
      if (accepted.length > 0) onFileAccepted(accepted[0])
    },
    [onFileAccepted]
  )

  const { getRootProps, getInputProps, isDragActive, open } = useDropzone({
    onDrop,
    accept: { 'application/pdf': ['.pdf'] },
    maxFiles: 1,
    maxSize: 10 * 1024 * 1024,
    disabled: loading,
    noClick: false,
  })

  useImperativeHandle(ref, () => ({ open }))

  return (
    <div
      {...getRootProps()}
      className={`
        border-2 border-dashed rounded-2xl p-16 text-center cursor-pointer
        transition-all duration-200 bg-white/50
        ${isDragActive ? 'border-accent bg-accent/5' : 'border-gray-300 hover:border-gray-400'}
        ${loading ? 'pointer-events-none' : ''}
      `}
    >
      <input {...getInputProps()} />

      {loading ? (
        <div className="flex flex-col items-center gap-4">
          <Loader2 className="w-12 h-12 text-accent animate-spin" />
          <p className="text-gray-500 text-sm font-medium">Enviando e processando o PDF...</p>
        </div>
      ) : (
        <>
          {/* File icon */}
          <div className="flex justify-center mb-5">
            <div className="w-14 h-14 bg-accent rounded-lg flex items-center justify-center relative">
              <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="black" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
                <polyline points="14 2 14 8 20 8" />
                <line x1="12" y1="18" x2="12" y2="12" />
                <line x1="9" y1="15" x2="15" y2="15" />
              </svg>
            </div>
          </div>

          <p className="text-gray-900 text-lg font-bold mb-1">
            {isDragActive ? 'Solte o PDF aqui' : 'Arraste seu PDF aqui ou clique para selecionar'}
          </p>
          <p className="text-gray-400 text-[11px] font-semibold uppercase tracking-widest">
            Apenas arquivos PDF do Portal do Aluno
          </p>
        </>
      )}
    </div>
  )
})

export default DropZone
