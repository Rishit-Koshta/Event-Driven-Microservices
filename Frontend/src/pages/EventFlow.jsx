import { useEffect, useRef, useState } from 'react'
import Panel from '../components/Panel.jsx'

const NODES = [
  { key: 'order', label: 'Order Service', kind: 'service' },
  { key: 'k1', label: 'order-created', kind: 'topic' },
  { key: 'payment', label: 'Payment Service', kind: 'service' },
  { key: 'k2', label: 'payment-completed', kind: 'topic' },
  { key: 'inventory', label: 'Inventory Service', kind: 'service' },
  { key: 'k3', label: 'inventory-reserved', kind: 'topic' },
  { key: 'notification', label: 'Notification Service', kind: 'service' },
]

const LOGS = [
  'order-service   : order #1024 created, amount=1500',
  'order-service   : outbox event PENDING -> publishing to order-created',
  'kafka           : order-created [partition 0] offset 41',
  'payment-service : received order event : 1024',
  'payment-service : processing payment...',
  'payment-service : payment successful, publishing payment-completed',
  'inventory-service: payment completed event received',
  'inventory-service: stock reserved successfully for product 101',
  'notification-service: payment completed event received',
  'notification-service: sending email + push notification',
]

export default function EventFlow() {
  const [step, setStep] = useState(-1)
  const [logLines, setLogLines] = useState([])
  const [running, setRunning] = useState(false)
  const timerRef = useRef(null)
  const logEndRef = useRef(null)

  function simulate() {
    if (running) return
    setRunning(true)
    setStep(-1)
    setLogLines([])
    let i = -1
    timerRef.current = setInterval(() => {
      i += 1
      setStep(i)
      setLogLines((prev) => {
        const nextLog = LOGS[prev.length]
        return nextLog ? [...prev, nextLog] : prev
      })
      if (i >= NODES.length - 1) {
        clearInterval(timerRef.current)
        // flush remaining logs
        setLogLines(LOGS)
        setRunning(false)
      }
    }, 700)
  }

  useEffect(() => () => clearInterval(timerRef.current), [])
  useEffect(() => {
    logEndRef.current?.scrollIntoView({ behavior: 'smooth', block: 'end' })
  }, [logLines])

  return (
    <div className="space-y-6">
      <header className="flex items-center justify-between">
        <div>
          <div className="font-mono text-[11px] uppercase tracking-[0.2em] text-faint">
            Kafka pipeline
          </div>
          <h1 className="mt-1 text-xl font-semibold text-ink">Event Flow</h1>
        </div>
        <button
          onClick={simulate}
          disabled={running}
          className="px-4 py-2 rounded-md bg-teal/10 border border-teal/30 text-teal text-sm font-medium hover:bg-teal/20 transition-colors disabled:opacity-50 font-mono"
        >
          {running ? 'streaming…' : '▶ simulate order event'}
        </button>
      </header>

      <Panel eyebrow="Live trace" title="order-created → payment-completed → inventory-reserved → notification">
        <div className="relative flex items-center justify-between py-6 overflow-x-auto gap-2">
          {NODES.map((node, i) => {
            const reached = i <= step
            const isTopic = node.kind === 'topic'
            return (
              <div key={node.key} className="flex items-center flex-1 min-w-[92px]">
                <div className="flex flex-col items-center gap-2 mx-auto">
                  <div
                    className={`flex items-center justify-center rounded-md border font-mono text-[11px] text-center px-3 py-2 transition-all duration-300 ${
                      isTopic
                        ? reached
                          ? 'border-amber/50 bg-amber/10 text-amber'
                          : 'border-line bg-panel text-faint'
                        : reached
                        ? 'border-teal/50 bg-teal/10 text-teal shadow-glow'
                        : 'border-line bg-panel text-faint'
                    }`}
                  >
                    {node.label}
                  </div>
                  {reached && i === step && (
                    <span className="relative flex h-2 w-2">
                      <span className="pulse-dot absolute inline-flex h-full w-full rounded-full bg-current" />
                      <span className="relative inline-flex rounded-full h-2 w-2 bg-current" />
                    </span>
                  )}
                </div>
                {i < NODES.length - 1 && (
                  <div
                    className={`h-px flex-1 mx-1 transition-colors duration-300 ${
                      i < step ? 'bg-teal/50' : 'bg-line'
                    }`}
                  />
                )}
              </div>
            )
          })}
        </div>
      </Panel>

      <Panel eyebrow="Terminal" title="service logs">
        <div className="bg-navy rounded-md p-4 font-mono text-[12px] leading-relaxed h-56 overflow-y-auto">
          {logLines.length === 0 && (
            <div className="text-sky/60">$ waiting for order event…</div>
          )}
          {logLines.map((line, i) => (
            <div key={i} className="text-sky/90">
              <span className="text-aqua">$</span> {line}
            </div>
          ))}
          {running && <span className="caret text-aqua">▍</span>}
          <div ref={logEndRef} />
        </div>
      </Panel>
    </div>
  )
}
