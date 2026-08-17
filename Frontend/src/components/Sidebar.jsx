

import { NavLink, Link } from 'react-router-dom'
import { LayoutDashboard, Users, Package, ShoppingCart, GitBranch, Network } from 'lucide-react'

const links = [
  { to: '/dashboard', label: 'Dashboard', Icon: LayoutDashboard, end: true },
  { to: '/users', label: 'Users', Icon: Users },
  { to: '/inventory', label: 'Inventory', Icon: Package },
  { to: '/orders', label: 'Orders', Icon: ShoppingCart },
  { to: '/event-flow', label: 'Event Flow', Icon: GitBranch },
  { to: '/architecture', label: 'Architecture', Icon: Network },
]

export default function Sidebar() {
  return (
    <aside className="w-60 shrink-0 bg-navy flex flex-col">
      <Link to="/" className="px-5 py-6 border-b border-white/10 block hover:bg-white/5 transition-colors">
        <div className="font-mono text-[11px] tracking-[0.2em] text-sky/70 uppercase">
          ← console
        </div>
        <div className="mt-1 font-mono text-sm font-semibold text-cream leading-tight">
          Event-Driven
          <br />
          E-Commerce
        </div>
      </Link>

      <nav className="flex-1 px-3 py-4 space-y-1">
        {links.map((link) => (
 

          <NavLink
  key={link.to}
  to={link.to}
  end={link.end}
  className={({ isActive }) =>
    `flex items-center gap-3 px-3 py-2 rounded-md text-sm font-medium transition-colors ${
      isActive
        ? 'bg-azure/20 text-cream'
        : 'text-sky/80 hover:text-cream hover:bg-white/5'
    }`
  }
>
  <link.Icon size={16} strokeWidth={2} className="shrink-0" />
  {link.label}
</NavLink>

        ))}
      </nav>

      <div className="px-5 py-4 border-t border-white/10">
        <div className="flex items-center gap-2 font-mono text-[11px] text-sky/70">
          <span className="relative flex h-2 w-2">
            <span className="pulse-dot absolute inline-flex h-full w-full rounded-full bg-aqua" />
            <span className="relative inline-flex rounded-full h-2 w-2 bg-aqua" />
          </span>
          gateway :8080
        </div>
      </div>
    </aside>
  )
}
