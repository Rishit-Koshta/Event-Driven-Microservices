import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { UsersAPI, OrdersAPI, InventoryAPI, GATEWAY_URL } from '../services/api.js'
import StatCard from '../components/StatCard.jsx'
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

export default function Dashboard() {
  const [orders, setOrders] = useState([])
  const [userCount, setUserCount] = useState(null)
  const [skuCount, setSkuCount] = useState(null)
  const [gatewayUp, setGatewayUp] = useState(null)

  useEffect(() => {
    OrdersAPI.list()
      .then((data) => {
        setOrders([...data].reverse())
        setGatewayUp(true)
      })
      .catch(() => setGatewayUp(false))
    UsersAPI.list().then((data) => setUserCount(data.length)).catch(() => {})
    InventoryAPI.list().then((data) => setSkuCount(data.length)).catch(() => {})
  }, [])

  const completed = orders.filter((o) => o.status === 'CONFIRMED').length

  return (
    <div className="space-y-6">
      <header className="flex items-start justify-between">
        <div>
          <div className="font-mono text-[11px] uppercase tracking-[0.2em] text-faint">
            System overview
          </div>
          <h1 className="mt-1 text-xl font-semibold text-ink">Event-Driven E-Commerce</h1>
        </div>
        <StatusBadge tone={gatewayUp ? 'teal' : gatewayUp === false ? 'red' : 'muted'}>
          {gatewayUp === null ? 'checking gateway…' : gatewayUp ? 'gateway online' : 'gateway unreachable'}
        </StatusBadge>
      </header>

      <div className="grid grid-cols-4 gap-4">
        <StatCard label="Orders" value={orders.length} tone="violet" />
        <StatCard label="Completed" value={completed} tone="teal" />
        <StatCard label="Users" value={userCount ?? '—'} tone="amber" />
        <StatCard label="SKUs" value={skuCount ?? '—'} tone="teal" />
      </div>

      <Panel
        eyebrow="Live"
        title="Recent orders"
        action={
          <Link to="/orders" className="text-xs font-mono text-azure hover:underline">
            view all →
          </Link>
        }
      >
        {orders.length === 0 ? (
          <EmptyState />
        ) : (
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-faint font-mono text-[11px] uppercase tracking-wide">
                <th className="pb-2 font-medium">Order</th>
                <th className="pb-2 font-medium">User</th>
                <th className="pb-2 font-medium">Product</th>
                <th className="pb-2 font-medium">Amount</th>
                <th className="pb-2 font-medium">Status</th>
              </tr>
            </thead>
            <tbody>
              {orders.slice(0, 6).map((o) => (
                <tr key={o.orderId} className="border-t border-line hover:bg-raised/60">
                  <td className="py-2.5">
                    <Link to={`/orders/${o.orderId}`} className="font-mono text-azure hover:underline">
                      #{o.orderId}
                    </Link>
                  </td>
                  <td className="py-2.5 text-muted">{o.userId}</td>
                  <td className="py-2.5 text-muted">{o.productId}</td>
                  <td className="py-2.5 font-mono">₹{o.amount}</td>
                  <td className="py-2.5">
                    <StatusBadge tone={STATUS_TONE[o.status] || 'muted'}>{o.status}</StatusBadge>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </Panel>

      <div className="grid grid-cols-2 gap-4">
        <Panel eyebrow="Quick action" title="Place a new order">
          <p className="text-sm text-muted mb-3">
            Watch the order coordinator advance payment and inventory, or refund and cancel after inventory failure.
          </p>
          <Link
            to="/orders"
            className="inline-block px-4 py-2 rounded-md bg-blue text-cream text-sm font-medium hover:bg-navy transition-colors"
          >
            Create order
          </Link>
        </Panel>
        <Panel eyebrow="Quick action" title="Register a user or SKU">
          <p className="text-sm text-muted mb-3">
            Seed the demo with a user and a product before creating orders against it.
          </p>
          <div className="flex gap-2">
            <Link
              to="/users"
              className="px-4 py-2 rounded-md bg-raised border border-line text-sm font-medium hover:border-azure/50 transition-colors"
            >
              Add user
            </Link>
            <Link
              to="/inventory"
              className="px-4 py-2 rounded-md bg-raised border border-line text-sm font-medium hover:border-azure/50 transition-colors"
            >
              Add inventory
            </Link>
          </div>
        </Panel>
      </div>
    </div>
  )
}

function EmptyState() {
  return (
    <div className="py-10 text-center">
      <div className="font-mono text-faint text-sm">no orders yet</div>
      <div className="text-xs text-muted mt-1">
        Create your first order to watch the pipeline light up.
      </div>
    </div>
  )
}
