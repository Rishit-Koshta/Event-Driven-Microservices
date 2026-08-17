import { Routes, Route } from 'react-router-dom'
import AppLayout from './layouts/AppLayout.jsx'
import Home from './pages/Home.jsx'
import Dashboard from './pages/Dashboard.jsx'
import Users from './pages/Users.jsx'
import Inventory from './pages/Inventory.jsx'
import Orders from './pages/Orders.jsx'
import OrderDetails from './pages/OrderDetails.jsx'
import EventFlow from './pages/EventFlow.jsx'
import Architecture from './pages/Architecture.jsx'

export default function App() {
  return (
    <Routes>
      {/* Public landing page — no sidebar */}
      <Route path="/" element={<Home />} />

      {/* Everything else lives inside the console shell */}
      <Route element={<AppLayout />}>
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/users" element={<Users />} />
        <Route path="/inventory" element={<Inventory />} />
        <Route path="/orders" element={<Orders />} />
        <Route path="/orders/:orderId" element={<OrderDetails />} />
        <Route path="/event-flow" element={<EventFlow />} />
        <Route path="/architecture" element={<Architecture />} />
      </Route>
    </Routes>
  )
}
