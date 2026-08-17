import { useEffect, useState } from 'react'
import { InventoryAPI } from '../services/api.js'
import Panel from '../components/Panel.jsx'
import StatusBadge from '../components/StatusBadge.jsx'

function stockTone(qty) {
  if (qty <= 0) return 'red'
  if (qty <= 5) return 'amber'
  return 'teal'
}
function stockLabel(qty) {
  if (qty <= 0) return 'out'
  if (qty <= 5) return 'low stock'
  return 'in stock'
}

export default function Inventory() {
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [addForm, setAddForm] = useState({ productId: '', quantity: '' })
  const [updateForm, setUpdateForm] = useState({ productId: '', quantity: '' })
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)

  async function refresh() {
    setLoading(true)
    try {
      const data = await InventoryAPI.list()
      setItems(data)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    refresh()
  }, [])

  async function handleAdd(e) {
    e.preventDefault()
    setBusy(true)
    setError(null)
    try {
      await InventoryAPI.add({
        productId: Number(addForm.productId),
        quantity: Number(addForm.quantity),
      })
      setAddForm({ productId: '', quantity: '' })
      await refresh()
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  async function handleUpdate(e) {
    e.preventDefault()
    setBusy(true)
    setError(null)
    try {
      await InventoryAPI.update(Number(updateForm.productId), {
        productId: Number(updateForm.productId),
        quantity: Number(updateForm.quantity),
      })
      setUpdateForm({ productId: '', quantity: '' })
      await refresh()
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="space-y-6">
      <header>
        <div className="font-mono text-[11px] uppercase tracking-[0.2em] text-faint">
          Inventory Service
        </div>
        <h1 className="mt-1 text-xl font-semibold text-ink">Inventory</h1>
      </header>

      <div className="grid grid-cols-3 gap-5">
        <div className="col-span-1 space-y-5">
          <Panel eyebrow="POST /inventory" title="Add inventory">
            <form onSubmit={handleAdd} className="space-y-3">
              <Field label="Product ID">
                <input
                  required
                  type="number"
                  value={addForm.productId}
                  onChange={(e) => setAddForm({ ...addForm, productId: e.target.value })}
                  className="input"
                />
              </Field>
              <Field label="Quantity">
                <input
                  required
                  type="number"
                  value={addForm.quantity}
                  onChange={(e) => setAddForm({ ...addForm, quantity: e.target.value })}
                  className="input"
                />
              </Field>
              <button
                type="submit"
                disabled={busy}
                className="w-full px-4 py-2 rounded-md bg-blue text-cream text-sm font-medium hover:bg-navy transition-colors disabled:opacity-50"
              >
                Add
              </button>
            </form>
          </Panel>

          <Panel eyebrow="PUT /inventory/:productId" title="Update quantity">
            <form onSubmit={handleUpdate} className="space-y-3">
              <Field label="Product ID">
                <input
                  required
                  type="number"
                  value={updateForm.productId}
                  onChange={(e) => setUpdateForm({ ...updateForm, productId: e.target.value })}
                  className="input"
                />
              </Field>
              <Field label="New quantity">
                <input
                  required
                  type="number"
                  value={updateForm.quantity}
                  onChange={(e) => setUpdateForm({ ...updateForm, quantity: e.target.value })}
                  className="input"
                />
              </Field>
              {error && <div className="text-xs text-red font-mono">{error}</div>}
              <button
                type="submit"
                disabled={busy}
                className="w-full px-4 py-2 rounded-md bg-raised border border-line text-sm font-medium hover:border-azure/50 transition-colors disabled:opacity-50"
              >
                Update
              </button>
            </form>
          </Panel>
        </div>

        <Panel eyebrow="GET /inventory" title="All SKUs" className="col-span-2 h-fit">
          {loading ? (
            <div className="text-sm text-muted font-mono">loading…</div>
          ) : items.length === 0 ? (
            <div className="py-10 text-center">
              <div className="font-mono text-faint text-sm">no inventory yet</div>
            </div>
          ) : (
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-faint font-mono text-[11px] uppercase tracking-wide">
                  <th className="pb-2 font-medium">Product</th>
                  <th className="pb-2 font-medium">Quantity</th>
                  <th className="pb-2 font-medium">Status</th>
                </tr>
              </thead>
              <tbody>
                {items.map((it) => (
                  <tr key={it.productId} className="border-t border-line hover:bg-raised/60">
                    <td className="py-2.5 font-mono text-violet">{it.productId}</td>
                    <td className="py-2.5 font-mono">{it.quantity}</td>
                    <td className="py-2.5">
                      <StatusBadge tone={stockTone(it.quantity)}>
                        {stockLabel(it.quantity)}
                      </StatusBadge>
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
