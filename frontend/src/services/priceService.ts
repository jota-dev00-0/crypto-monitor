export type PriceUpdate = {
  symbol: string
  price: number
  variation: number
  receivedAt: string
}

const streamUrl = `${import.meta.env.VITE_API_BASE_URL ?? '/api'}/prices/stream`

function parseNumber(value: unknown): number | null {
  if (typeof value === 'number' && Number.isFinite(value)) {
    return value
  }

  if (typeof value === 'string' && value.trim() !== '') {
    const parsed = Number(value)
    return Number.isFinite(parsed) ? parsed : null
  }

  return null
}

function parsePriceUpdate(event: MessageEvent<string>): PriceUpdate {
  const data: unknown = JSON.parse(event.data)

  if (!data || typeof data !== 'object') {
    throw new Error('Resposta inválida recebida do stream de preços')
  }

  const update = data as Record<string, unknown>

  const price = parseNumber(update.price)
  const variation = parseNumber(update.variation)

  if (
    typeof update.symbol !== 'string' ||
    price === null ||
    variation === null ||
    typeof update.receivedAt !== 'string'
  ) {
    throw new Error('Formato de preço inválido recebido do backend')
  }

  return {
    symbol: update.symbol,
    price,
    variation,
    receivedAt: update.receivedAt,
  }
}

export function subscribeToPriceUpdates(
  onUpdate: (update: PriceUpdate) => void,
  onError?: (error: Event) => void,
): () => void {
  const source = new EventSource(streamUrl)

  source.addEventListener('price-update', (event) => {
    try {
      onUpdate(parsePriceUpdate(event as MessageEvent<string>))
    } catch (error) {
      console.error('Falha ao interpretar atualização de preço', error)
    }
  })

  source.onerror = (event) => {
    onError?.(event)
  }

  return () => source.close()
}
