import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { OrdersAPI } from '../services/api.js'
import Panel from '../components/Panel.jsx'
import StatusBadge from '../components/StatusBadge.jsx'

const STEPS = [
  { key: 'ORDER_CREATED', label: 'Order created' },
  { key: 'OUTBOX', label: 'Outbox event → Kafka' },
  { key: 'PAYMENT', label: 'Payment completed' },
  { key: 'INVENTORY', label: 'Inventory reserved' },
  { key: 'REFUND', label: 'Payment refunded (if inventory fails)' },
  { key: 'NOTIFICATION', label: 'Notification sent' },
]

const TERMINAL_STATUSES = ['CANCELLED', 'REFUND_FAILED']

// How each step's own status renders: icon + text tone.
function stepIcon(eventStatus) {
  if (eventStatus === 'SUCCESS') return '✓'
  if (eventStatus === 'FAILED') return '✕'
  return null
}

export default function OrderDetails() {
  const { orderId } = useParams()
  const [order, setOrder] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    let cancelled = false
    let attempts = 0
    const MAX_ATTEMPTS = 30 // ~2.5 minutes at 5s intervals before we stop nagging the gateway

    async function poll() {
      try {
        const fresh = await OrdersAPI.get(orderId)
        if (cancelled) return
        setOrder(fresh)
        setError(null)
        const notificationComplete = fresh.events?.some((event) => event.step === 'NOTIFICATION')
        if (TERMINAL_STATUSES.includes(fresh.status) ||
          (fresh.status === 'CONFIRMED' && notificationComplete)) return
      } catch (err) {
        if (!cancelled) setError(err.message)
      }
      attempts += 1
      if (attempts < MAX_ATTEMPTS && !cancelled) setTimeout(poll, 3000)
    }
    poll()

    return () => {
      cancelled = true
    }
  }, [orderId])

  const status = order?.status || 'CREATED'
  const isDone = status === 'CONFIRMED'
  const isFailed = status === 'CANCELLED' || status === 'REFUND_FAILED'
  const events = order?.events || []

  // Which step is "the current one" — first step whose status is still PENDING,
  // used only to show the pulsing "in progress" tag.
  const activeIndex = STEPS.findIndex((s) => {
    const ev = events.find((e) => e.step === s.key)
    return (ev?.status ?? 'PENDING') === 'PENDING'
  })

  return (
    <div className="space-y-6">
      <header className="flex items-center justify-between">
        <div>
          <Link to="/orders" className="text-xs font-mono text-azure hover:underline">
            ← orders
          </Link>
          <h1 className="mt-1 text-xl font-semibold text-ink font-mono">Order #{orderId}</h1>
        </div>
        <StatusBadge tone={isDone ? 'teal' : isFailed ? 'red' : 'amber'}>{status}</StatusBadge>
      </header>

      <div className="grid grid-cols-3 gap-5">
        <Panel eyebrow="Order" title="Summary">
          {!order && !error && <div className="text-sm text-muted font-mono">loading…</div>}
          {error && <div className="text-sm text-red font-mono">{error}</div>}
          {order && (
            <dl className="space-y-3 text-sm">
              <Row label="Amount" value={`₹${order.amount ?? '—'}`} />
              <Row label="User" value={order.userId ?? '—'} />
              <Row label="Product" value={order.productId ?? '—'} />
            </dl>
          )}
        </Panel>

        <Panel eyebrow="Pipeline" title="Order processing" className="col-span-2">
          <ol className="space-y-3">
            {STEPS.map((step, i) => {
              const ev = events.find((e) => e.step === step.key)
              const eventStatus = ev?.status ?? 'PENDING'
              const icon = stepIcon(eventStatus)
              const active = i === activeIndex && !isFailed

              return (
                <li key={step.key} className="flex items-center gap-3">
                  <span
                    className={`flex items-center justify-center w-5 h-5 rounded-full border text-[11px] font-mono ${
                      eventStatus === 'SUCCESS'
                        ? 'bg-teal/15 border-teal/40 text-teal'
                        : eventStatus === 'FAILED'
                        ? 'bg-red/15 border-red/40 text-red'
                        : active
                        ? 'border-amber/50 text-amber'
                        : 'border-line text-faint'
                    }`}
                  >
                    {icon ?? i + 1}
                  </span>
                  <span className={`text-sm ${eventStatus === 'PENDING' ? 'text-faint' : 'text-ink'}`}>
                    {step.label}
                  </span>
                  {ev?.timestamp && (
                    <span className="text-[10px] font-mono text-faint">
                      {new Date(ev.timestamp).toLocaleTimeString()}
                    </span>
                  )}
                  {active && (
                    <span className="ml-auto font-mono text-[10px] text-amber uppercase tracking-wide">
                      in progress
                    </span>
                  )}
                  {eventStatus === 'FAILED' && (
                    <span className="ml-auto font-mono text-[10px] text-red uppercase tracking-wide">
                      failed
                    </span>
                  )}
                </li>
              )
            })}
          </ol>
          <p className="mt-5 pt-4 border-t border-line text-[11px] text-faint leading-relaxed">
            Kafka processes asynchronously, so this checklist reflects each step's own status
            from the last poll of the gateway.
          </p>
        </Panel>
      </div>
    </div>
  )
}

function Row({ label, value }) {
  return (
    <div className="flex items-center justify-between">
      <dt className="text-muted">{label}</dt>
      <dd className="font-mono text-ink">{value}</dd>
    </div>
  )
}
