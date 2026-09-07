import { useEffect, useState } from 'react'
import {
  subscribeToPriceUpdates,
  type PriceUpdate,
} from './services/priceService'

function App() {
  const [prices, setPrices] = useState<Record<string, PriceUpdate>>({})
  const [isConnected, setIsConnected] = useState(false)

  useEffect(() => {
    const unsubscribe = subscribeToPriceUpdates(
      (update) => {
        setPrices((current) => ({ ...current, [update.symbol]: update }))
        setIsConnected(true)
      },
      () => setIsConnected(false),
    )

    return unsubscribe
  }, [])

  const priceList = Object.values(prices)

  return (
    <main className="min-h-screen text-slate-100 bg-gray-600">
      <div className="mx-auto max-w">
        <header className="mb-5 flex items-center justify-between rounded-xs border border-slate-700/80  px-5 py-3 shadow-lg shadow-slate-950/30 backdrop-blur">
          <div className="flex items-center gap-3">
            <div>
              <p className="text-sm uppercase tracking-[0.25em] text-slate-400">
                Crypto
              </p>
              <h1 className="text-lg font-semibold text-white">Monitor</h1>
            </div>
          </div>
          <div className="flex items-center gap-3">
            <button className="rounded-full border border-cyan-400/50 bg-blue-300 px-4 py-2 text-sm font-medium text-cyan-800 transition hover:bg-cyan-500/20">
              {isConnected ? 'Conectado' : 'Conectar'}
            </button>
            <button className="rounded-full border border-cyan-400/50 bg-cyan-500/10 px-4 py-2 text-sm font-medium text-cyan-200 transition hover:bg-cyan-500/20">
              Login
            </button>
          </div>
        </header>

        <section className="px-12 grid gap-18 md:grid-cols-[1.3fr_0.7fr]">
          <div className="rounded-3xl border border-slate-700/80 bg-slate-700 p-8 shadow-2xl shadow-slate-950/30">
            <p className="mb-5 text-2xl font-medium uppercase tracking-[0.28em]  text-slate-400">
              Dashboard
            </p>
            <h2 className="max-w-xl text-4xl font-bold tracking-tight text-white md:text-5xl">
              Monitoramento de cripto em tempo real.
            </h2>
            <p className="mt-4 max-w-lg text-base text-slate-300">
              Acompanhe preços, alertas e tendências do mercado com uma
              interface limpa, rápida e pronta para evoluir.
            </p>

            <div className="mt-8 flex flex-wrap gap-3">
              <button className="rounded-full bg-blue-500 px-5 py-3 text-sm font-semibold text-slate-950 transition hover:bg-cyan-400">
                Ver ativos
              </button>
              <button className="rounded-full border border-slate-600 bg-slate-800 px-5 py-3 text-sm font-semibold text-slate-100 transition hover:border-slate-500 hover:bg-slate-700/80">
                Configurar alertas
              </button>
            </div>
          </div>

          <div className="rounded-3xl border border-slate-700/80 bg-slate-700 p-6 shadow-xl shadow-slate-950/20">
            <p className="text-sm uppercase tracking-[0.25em]   text-slate-400">
              Resumo
            </p>
            <div className="mt-6 space-y-4">
              {priceList.length === 0 && (
                <p className="rounded-2xl border border-slate-700 bg-slate-800/60 p-4 text-sm text-slate-400">
                  Aguardando dados do backend...
                </p>
              )}
              {priceList.map(({ symbol, price, variation }) => (
                <div
                  key={symbol}
                  className="rounded-2xl border border-slate-700 bg-slate-500 p-4"
                >
                  <div className="flex items-center justify-between text-sm text-slate-300">
                    <span>{symbol}</span>
                    <span
                      className={`font-semibold ${
                        variation >= 0 ? 'text-blue-400' : 'text-red-400'
                      }`}
                    >
                      {variation >= 0 ? '+' : ''}
                      {variation.toFixed(2)}%
                    </span>
                  </div>
                  <div className="mt-2 text-2xl font-bold text-white">
                    {price.toLocaleString('en-US', {
                      minimumFractionDigits: 2,
                      maximumFractionDigits: 2,
                    })}{' '}
                    USDT
                  </div>
                </div>
              ))}
            </div>
          </div>
        </section>
      </div>
    </main>
  );
}

export default App;
