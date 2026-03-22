# UTFPlanner

Ferramenta para importar o Planejamento de Aula da UTFPR e exportar as datas para Google Calendar ou arquivo .ics.

Fiz esse projeto porque perdia tempo toda semana copiando datas de prova e trabalho do PDF para o calendário. Agora é só arrastar o PDF.

## Como funciona

Você baixa o PDF do Planejamento de Aula no Portal do Aluno, arrasta na interface, e o sistema extrai automaticamente as datas de provas, trabalhos e entregas. Depois exporta direto pro Google Calendar ou gera um .ics para importar onde quiser.

## Stack

- Backend: Spring Boot 3.2 + Java 17, Apache PDFBox para leitura do PDF, Google Calendar API
- Frontend: React 18 + Vite, Tailwind CSS, Framer Motion

## Rodando localmente

**Com Docker (recomendado)**

```bash
cp .env.example .env
# preencha o .env com suas credenciais do Google
docker-compose up --build
```

Acesse em `http://localhost`

**Sem Docker**

Backend:
```bash
cd backend
mvn spring-boot:run
```

Frontend:
```bash
cd frontend
npm install
cp .env.example .env
npm run dev
```

## Configuração Google Calendar

1. Crie um projeto no [Google Cloud Console](https://console.cloud.google.com)
2. Ative a **Google Calendar API**
3. Crie credenciais OAuth 2.0 (tipo Web Application)
4. Adicione `http://localhost:8080/api/auth/google/callback` como redirect URI autorizado
5. Preencha `GOOGLE_CLIENT_ID` e `GOOGLE_CLIENT_SECRET` no `.env`
6. Em modo de teste, adicione seu email em **Usuários de teste** na tela de consentimento OAuth

## Endpoints

```
POST /api/pdf/parse              - faz o parse do PDF
GET  /api/auth/google            - inicia o OAuth do Google
GET  /api/auth/google/callback   - callback do OAuth
POST /api/export/google-calendar - exporta eventos pro Google Calendar
POST /api/export/ics             - gera arquivo .ics
GET  /api/health                 - health check
```
