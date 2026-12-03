import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { OrdersAPI } from '../services/api.js'
import Panel from '../components/Panel.jsx'
import StatusBadge from '../components/StatusBadge.jsx'

const STATUS_TONE = {
  CREATED: 'amber',
  PAYMENT_PENDING: 'amber',
  INVENTORY_PENDING: 'amber',
  REFUND_PENDING: 'amber',
  CONFIRMED: 'teal',
  PAYMENT_FAILED: 'red',
  CANCELLED: 'red',
  REFUND_FAILED: 'red',
}

export default function Orders() {
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [form, setForm] = useState({ userId: '', productId: '', amount: '' })
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState(null)

  async function refresh() {
    setLoading(true)
    try {
      const data = await OrdersAPI.list()
      setOrders([...data].reverse())
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    refresh()
  }, [])

  async function handleCreate(e) {
    e.preventDefault()
    setSubmitting(true)
    setError(null)
    try {
      await OrdersAPI.create({
        userId: Number(form.userId),
        productId: Number(form.productId),
        amount: Number(form.amount),
      })
      setForm({ userId: '', productId: '', amount: '' })
      await refresh()
    } catch (err) {
      setError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="space-y-6">
      <header>
        <div className="font-mono text-[11px] uppercase tracking-[0.2em] text-faint">
          Order Service
        </div>
        <h1 className="mt-1 text-xl font-semibold text-ink">Orders</h1>
      </header>

      <div className="grid grid-cols-3 gap-5">
        <Panel eyebrow="POST /orders" title="Create order" className="col-span-1 h-fit">
          <form onSubmit={handleCreate} className="space-y-3">
            <Field label="User ID">
              <input
                required
                type="number"
                value={form.userId}
                onChange={(e) => setForm({ ...form, userId: e.target.value })}
                className="input"
                placeholder="1"
              />
            </Field>
            <Field label="Product ID">
              <input
                required
                type="number"
                value={form.productId}
                onChange={(e) => setForm({ ...form, productId: e.target.value })}
                className="input"
                placeholder="101"
              />
            </Field>
            <Field label="Amount (₹)">
              <input
                required
                type="number"
                value={form.amount}
                onChange={(e) => setForm({ ...form, amount: e.target.value })}
                className="input"
                placeholder="1500"
              />
            </Field>
            {error && <div className="text-xs text-red font-mono">{error}</div>}
            <button
              type="submit"
              disabled={submitting}
              className="w-full px-4 py-2 rounded-md bg-blue text-cream text-sm font-medium hover:bg-navy transition-colors disabled:opacity-50"
            >
              {submitting ? 'Placing…' : 'Place order'}
            </button>
            <p className="text-[11px] text-faint leading-relaxed">
              Order Service coordinates payment and inventory; inventory failure triggers refund and cancellation.
            </p>
          </form>
        </Panel>

        <Panel eyebrow="GET /orders" title="All orders" className="col-span-2 h-fit">
          {loading ? (
            <div className="text-sm text-muted font-mono">loading…</div>
          ) : orders.length === 0 ? (
            <div className="py-10 text-center">
              <div className="font-mono text-faint text-sm">no orders yet</div>
            </div>
          ) : (
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-faint font-mono text-[11px] uppercase tracking-wide">
                  <th className="pb-2 font-medium">Order</th>
                  <th className="pb-2 font-medium">User</th>
                  <th className="pb-2 font-medium">Product</th>
                  <th className="pb-2 font-medium">Amount</th>
                  <th className="pb-2 font-medium">Status</th>
                  <th className="pb-2 font-medium" />
                </tr>
              </thead>
              <tbody>
                {orders.map((o) => (
                  <tr key={o.orderId} className="border-t border-line hover:bg-raised/60">
                    <td className="py-2.5 font-mono text-violet">#{o.orderId}</td>
                    <td className="py-2.5 text-muted">{o.userId}</td>
                    <td className="py-2.5 text-muted">{o.productId}</td>
                    <td className="py-2.5 font-mono">₹{o.amount}</td>
                    <td className="py-2.5">
                      <StatusBadge tone={STATUS_TONE[o.status] || 'muted'}>
                        {o.status}
                      </StatusBadge>
                    </td>
                    <td className="py-2.5 text-right">
                      <Link to={`/orders/${o.orderId}`} className="text-xs font-mono text-azure hover:underline">
                        details →
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </Panel>
      </div>
    </div>
  )
}

function Field({ label, children }) {
  return (
    <label className="block">
      <span className="block text-xs font-medium text-muted mb-1">{label}</span>
      {children}
    </label>
  )
}
