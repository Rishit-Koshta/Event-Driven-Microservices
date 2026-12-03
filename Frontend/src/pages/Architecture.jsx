import { useEffect, useState } from 'react'
// import Panel from '../components/Panel.jsx'
import StatusBadge from '../components/StatusBadge.jsx'

// const INFRA = [
//   { name: 'Eureka', url: 'http://localhost:8761', note: 'service registry' },
//   { name: 'Config Server', url: 'http://localhost:8888/order-service/default', note: 'centralized config' },
//   { name: 'Zipkin', url: 'http://localhost:9411', note: 'distributed tracing' },
// ]

// const SERVICES = ['User', 'Order', 'Payment', 'Inventory', 'Notification']

// function Node({ children, active = true, className = '' }) {
//   return (
//     <div
//       className={`px-4 py-2.5 rounded-md border font-mono text-xs text-center whitespace-nowrap ${
//         active ? 'border-teal/40 bg-teal/5 text-ink' : 'border-line bg-raised text-faint'
//       } ${className}`}
//     >
//       {children}
//     </div>
//   )
// }

// function VLine({ h = 24 }) {
//   return <div className="w-px bg-line mx-auto" style={{ height: h }} />
// }

// export default function Architecture() {
//   const [checks, setChecks] = useState({})

//   useEffect(() => {
//     INFRA.forEach((svc) => {
//       fetch(svc.url, { mode: 'no-cors' })
//         .then(() => setChecks((c) => ({ ...c, [svc.name]: true })))
//         .catch(() => setChecks((c) => ({ ...c, [svc.name]: false })))
//     })
//   }, [])

//   return (
//     <div className="space-y-6">
//       <header>
//         <div className="font-mono text-[11px] uppercase tracking-[0.2em] text-faint">
//           System topology
//         </div>
//         <h1 className="mt-1 text-xl font-semibold text-ink">Architecture</h1>
//       </header>

//       <Panel eyebrow="Overview" title="Request &amp; event flow">
//         <div className="flex flex-col items-center py-4">
//           <Node className="border-violet/50 bg-violet/5">Client</Node>
//           <VLine />
//           <Node className="border-violet/50 bg-violet/5">API Gateway :8080</Node>
//           <VLine />
//           <div className="flex gap-6">
//             {SERVICES.map((s) => (
//               <div key={s} className="flex flex-col items-center">
//                 <Node>{s} Service</Node>
//               </div>
//             ))}
//           </div>
//           <VLine h={20} />
//           <Node className="border-amber/50 bg-amber/5 text-amber">Kafka</Node>
//           <div className="mt-2 text-[11px] text-faint font-mono max-w-md text-center leading-relaxed">
//             Order Service orchestrates payment → inventory; inventory failure triggers refund → cancel
//           </div>
//         </div>
//       </Panel>

//       <div className="grid grid-cols-2 gap-5">
//         <Panel eyebrow="Health" title="Service registry">
//           <ul className="space-y-2">
//             {['API-GATEWAY', 'USER-SERVICE', 'ORDER-SERVICE', 'PAYMENT-SERVICE', 'INVENTORY-SERVICE', 'NOTIFICATION-SERVICE'].map(
//               (s) => (
//                 <li key={s} className="flex items-center justify-between text-sm">
//                   <span className="font-mono text-muted">{s}</span>
//                   <StatusBadge tone="teal">registered</StatusBadge>
//                 </li>
//               ),
//             )}
//           </ul>
//           <p className="mt-4 pt-3 border-t border-line text-[11px] text-faint leading-relaxed">
//             This list mirrors expected registrations. Confirm live status at{' '}
//             <a href="http://localhost:8761" target="_blank" rel="noreferrer" className="text-teal hover:underline">
//               localhost:8761
//             </a>
//             .
//           </p>
//         </Panel>

//         <Panel eyebrow="Infra" title="Supporting services">
//           <ul className="space-y-3">
//             {INFRA.map((svc) => (
//               <li key={svc.name} className="flex items-center justify-between text-sm">
//                 <div>
//                   <div className="font-medium">{svc.name}</div>
//                   <div className="text-xs text-muted">{svc.note}</div>
//                 </div>
//                 <a
//                   href={svc.url}
//                   target="_blank"
//                   rel="noreferrer"
//                   className="text-xs font-mono text-teal hover:underline"
//                 >
//                   open →
//                 </a>
//               </li>
//             ))}
//           </ul>
//         </Panel>
//       </div>

//       <Panel eyebrow="Rule" title="Why the gateway matters">
//         <p className="text-sm text-muted leading-relaxed">
//           The dashboard only ever calls <code className="text-teal">localhost:8080</code>. It
//           never talks to User, Order, Payment, Inventory, or Notification Service directly —
//           that's the API Gateway pattern actually doing its job, not just sitting in the diagram
//           unused.
//         </p>
//       </Panel>
//     </div>
//   )
// }



import Panel from '../components/Panel.jsx'

const SERVICES = ['User', 'Order', 'Payment', 'Inventory', 'Notification']

function Node({ children, className = '' }) {
  return (
    <div
      className={`px-4 py-2.5 rounded-md border font-mono text-xs text-center whitespace-nowrap border-teal/40 bg-teal/5 text-ink ${className}`}
    >
      {children}
    </div>
  )
}

function VLine({ h = 24 }) {
  return <div className="w-px bg-line mx-auto" style={{ height: h }} />
}

export default function Architecture() {
  return (
    <div className="space-y-6">
      <header>
        <div className="font-mono text-[11px] uppercase tracking-[0.2em] text-faint">
          System topology
        </div>
        <h1 className="mt-1 text-xl font-semibold text-ink">Architecture</h1>
      </header>

      {/* <Panel eyebrow="Overview" title="Request &amp; event flow">
        <div className="flex flex-col items-center py-4">
          <Node className="border-violet/50 bg-violet/5">Client</Node>
          <VLine />
          <Node className="border-violet/50 bg-violet/5">API Gateway :8080</Node>
          <VLine />
          <div className="flex gap-6">
            {SERVICES.map((s) => (
              <div key={s} className="flex flex-col items-center">
                <Node>{s} Service</Node>
              </div>
            ))}
          </div>
          <VLine h={20} />
          <Node className="border-amber/50 bg-amber/5 text-amber">Kafka</Node>
          <div className="mt-2 text-[11px] text-faint font-mono max-w-md text-center leading-relaxed">
            Order Service orchestrates payment → inventory; inventory failure triggers refund → cancel
          </div>
        </div>
      </Panel> */}

      <Panel eyebrow="Overview" title="Request &amp; event flow">
  <svg viewBox="0 0 900 290" className="w-full h-auto">
    {/* Connectors — drawn first so boxes sit on top */}
    <g stroke="#DCE6E9" strokeWidth="1.5" fill="none">
      {/* Client -> Gateway */}
      <path d="M450,46 L450,70" />
      {/* Gateway -> bus -> each service */}
      <path d="M450,106 L450,125" />
      <path d="M126,125 L774,125" />
      {[126, 288, 450, 612, 774].map((x) => (
        <path key={`drop-${x}`} d={`M${x},125 L${x},140`} />
      ))}
      {/* Order, Payment, Inventory, Notification -> bus -> Kafka (User excluded) */}
      {[288, 450, 612, 774].map((x) => (
        <path key={`up-${x}`} d={`M${x},176 L${x},200`} />
      ))}
      <path d="M288,200 L774,200" />
      <path d="M450,200 L450,220" />
    </g>

    {/* Client */}
    <rect x="380" y="10" width="140" height="36" rx="6" className="fill-white stroke-[#DCE6E9]" />
    <text x="450" y="33" textAnchor="middle" className="fill-blue font-mono text-[13px]">Client</text>

    {/* API Gateway */}
    <rect x="340" y="70" width="220" height="36" rx="6" className="fill-white stroke-[#DCE6E9]" />
    <text x="450" y="93" textAnchor="middle" className="fill-blue font-mono text-[13px]">API Gateway :8080</text>

    {/* Services row */}
    {[
      { label: 'User Service', x: 51 },
      { label: 'Order Service', x: 213 },
      { label: 'Payment Service', x: 375 },
      { label: 'Inventory Service', x: 537 },
      { label: 'Notification Service', x: 699 },
    ].map((s) => (
      <g key={s.label}>
        <rect x={s.x} y="140" width="150" height="36" rx="6" className="fill-white stroke-[#DCE6E9]" />
        <text x={s.x + 75} y="163" textAnchor="middle" className="fill-ink font-mono text-[11px]">
          {s.label}
        </text>
      </g>
    ))}

    {/* Kafka */}
    <rect x="375" y="220" width="150" height="36" rx="6" className="fill-amber/5 stroke-amber/50" />
    <text x="450" y="243" textAnchor="middle" className="fill-amber font-mono text-[13px]">Kafka</text>
  </svg>

  <div className="mt-2 text-[11px] text-faint font-mono text-center leading-relaxed">
    Order Service orchestrates payment → inventory; inventory failure triggers refund → cancel
  </div>
</Panel>

      <Panel eyebrow="Rule" title="Why the gateway matters">
        <p className="text-sm text-muted leading-relaxed">
          The dashboard only ever calls <code className="text-teal">localhost:8080</code>. It
          never talks to User, Order, Payment, Inventory, or Notification Service directly —
          that's the API Gateway pattern actually doing its job, not just sitting in the diagram
          unused.
        </p>
      </Panel>
    </div>
  )
}