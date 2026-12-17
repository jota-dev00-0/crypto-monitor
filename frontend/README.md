# Crypto Monitor - Frontend

Dashboard React em tempo real para acompanhar atualizações do monitor de criptomoedas.

## Stack

- React 19
- TypeScript
- Vite 8
- Tailwind CSS 4
- Oxlint

## Pré-requisitos

- Node.js
- npm
- Backend em execução em `http://localhost:8080`

## Executando

```bash
npm install
npm run dev
```

A aplicação fica disponível em `http://localhost:5173`.

O proxy do Vite encaminha `/api` para `http://localhost:8080`. O cliente abre o stream em:

```text
/api/prices/stream
```

## Configuração da API

Para usar diretamente outra URL do backend:

```bash
VITE_API_BASE_URL=http://localhost:8080 npm run dev
```

O valor é combinado com `/prices/stream` pelo serviço `src/services/priceService.ts`.

## Comandos

```bash
npm run dev      # Servidor de desenvolvimento
npm run build    # Build de produção
npm run lint     # Análise estática
npm run preview  # Preview do build
```

## Estrutura relevante

```text
src/
├── App.tsx
├── index.css
├── main.tsx
└── services/
    └── priceService.ts
```

`priceService.ts` cria o `EventSource`, escuta eventos nomeados `price-update` e valida os campos `symbol`, `price`, `variation` e `receivedAt` antes de atualizar o dashboard.
