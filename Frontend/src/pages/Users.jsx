import { useEffect, useState } from 'react'
import { UsersAPI } from '../services/api.js'
import Panel from '../components/Panel.jsx'

export default function Users() {
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', phone: '' })
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState(null)

  async function refresh() {
    setLoading(true)
    try {
      const data = await UsersAPI.list()
      setUsers([...data].reverse())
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
      await UsersAPI.create({
        firstName: form.firstName,
        lastName: form.lastName,
        email: form.email,
        phone: Number(form.phone),
      })
      setForm({ firstName: '', lastName: '', email: '', phone: '' })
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
          User Service
        </div>
        <h1 className="mt-1 text-xl font-semibold text-ink">Users</h1>
      </header>

      <div className="grid grid-cols-3 gap-5">
        <Panel eyebrow="POST /users" title="Create user" className="col-span-1 h-fit">
          <form onSubmit={handleCreate} className="space-y-3">
            <Field label="First name">
              <input
                required
                value={form.firstName}
                onChange={(e) => setForm({ ...form, firstName: e.target.value })}
                className="input"
              />
            </Field>
            <Field label="Last name">
              <input
                required
                value={form.lastName}
                onChange={(e) => setForm({ ...form, lastName: e.target.value })}
                className="input"
              />
            </Field>
            <Field label="Email">
              <input
                required
                type="email"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                className="input"
              />
            </Field>
            <Field label="Phone">
              <input
                required
                type="tel"
                value={form.phone}
                onChange={(e) => setForm({ ...form, phone: e.target.value })}
                className="input"
              />
            </Field>
            {error && <div className="text-xs text-red font-mono">{error}</div>}
            <button
              type="submit"
              disabled={submitting}
              className="w-full mt-1 px-4 py-2 rounded-md bg-blue text-cream text-sm font-medium hover:bg-navy transition-colors disabled:opacity-50"
            >
              {submitting ? 'Creating…' : 'Create user'}
            </button>
          </form>
        </Panel>

        <Panel eyebrow="GET /users" title="All users" className="col-span-2">
          {loading ? (
            <div className="text-sm text-muted font-mono">loading…</div>
          ) : users.length === 0 ? (
            <div className="py-10 text-center">
              <div className="font-mono text-faint text-sm">no users yet</div>
            </div>
          ) : (
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-faint font-mono text-[11px] uppercase tracking-wide">
                  <th className="pb-2 font-medium">ID</th>
                  <th className="pb-2 font-medium">Name</th>
                  <th className="pb-2 font-medium">Email</th>
                  <th className="pb-2 font-medium">Phone</th>
                </tr>
              </thead>
              <tbody>
                {users.map((u) => (
                  <tr key={u.id} className="border-t border-line hover:bg-raised/60">
                    <td className="py-2.5 font-mono text-violet">{u.id}</td>
                    <td className="py-2.5">
                      {u.firstName} {u.lastName}
                    </td>
                    <td className="py-2.5 text-muted">{u.email}</td>
                    <td className="py-2.5 text-muted font-mono">{u.phone}</td>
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
