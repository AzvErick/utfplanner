import { useEffect } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { Loader2 } from 'lucide-react'

export default function AuthCallback({ onTokenReceived }) {
  const [params] = useSearchParams()
  const navigate = useNavigate()

  useEffect(() => {
    const token = params.get('token')
    const error = params.get('error')
    const planningId = params.get('planningId')

    if (token) {
      onTokenReceived(token, planningId)
      navigate('/', { replace: true })
    } else if (error) {
      console.error('Auth error:', error)
      navigate('/', { replace: true })
    }
  }, [params, navigate, onTokenReceived])

  return (
    <div className="min-h-screen flex items-center justify-center bg-dark-900">
      <div className="flex flex-col items-center gap-4">
        <Loader2 className="w-10 h-10 text-accent animate-spin" />
        <p className="text-gray-400 text-sm">Finalizando autenticação...</p>
      </div>
    </div>
  )
}
