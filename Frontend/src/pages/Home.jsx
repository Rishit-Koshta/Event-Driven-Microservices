import { Link } from 'react-router-dom'
import { Workflow, ShieldCheck, Radar, Router } from 'lucide-react'


const GITHUB_URL = 'https://github.com/Rishit-Koshta/Event-Driven-Microservices'



const FEATURES = [
  {
    title: 'Event-driven pipeline',
    body: 'Order Service publishes through a transactional outbox to Kafka; Payment, Inventory, and Notification services react to events independently, with no synchronous coupling between them.',
    Icon: Workflow,
  },
  {
    title: 'Resilience patterns',
    body: 'Feign clients with circuit breakers and fallbacks, idempotent consumers to guard against duplicate event delivery, and an outbox table for at-least-once publishing guarantees.',
    Icon: ShieldCheck,
  },
  {
    title: 'Observability',
    body: 'Distributed tracing via Zipkin, service discovery via Eureka, and per-step order timelines exposed through the API so every stage of a saga is inspectable, not a black box.',
    Icon: Radar,
  },
  {
    title: 'API Gateway pattern',
    body: 'Every client request — including this dashboard — flows through a single Spring Cloud Gateway entry point. No service is ever called directly.',
    Icon: Router,
  },

]



const STACK = [
  'Spring Boot',
  'Spring Cloud Gateway',
  'Kafka',
  'Eureka',
  'Config Server',
  'Zipkin',
  'React',
  'Vite',
  'Tailwind CSS',
]

export default function Home() {
  return (
    <div className="min-h-screen">
  

      {/* Top nav */}
    <header className="flex items-center justify-between px-8 py-6 max-w-6xl mx-auto">
        <div className="font-mono text-sm font-semibold text-navy">
            Event-Driven<span className="text-azure">.</span>Ecommerce
        </div>

        <div className="flex items-center gap-3">
            <a
                href={GITHUB_URL}
                target="_blank"
                rel="noreferrer"
                lassName="text-sm font-medium text-muted hover:text-navy transition-colors"
            >
                GitHub ↗
            </a>

            <Link
                to="/dashboard"
                className="px-4 py-2 rounded-md bg-blue text-cream text-sm font-medium hover:bg-navy transition-colors"
            >
                Enter dashboard
            </Link>
        </div>
    </header>

      {/* Hero */}
      <section className="max-w-4xl mx-auto px-8 pt-16 pb-20 text-center">
        <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full border border-line bg-panel font-mono text-[11px] uppercase tracking-[0.15em] text-azure mb-6">
          <span className="relative flex h-1.5 w-1.5">
            <span className="pulse-dot absolute inline-flex h-full w-full rounded-full bg-azure" />
            <span className="relative inline-flex rounded-full h-1.5 w-1.5 bg-azure" />
          </span>
          live system demo
        </div>
        <h1 className="text-4xl md:text-5xl font-semibold text-navy leading-tight">
          A microservices e-commerce backend,
          <br className="hidden md:block" />
          built to be watched running.
        </h1>
        <p className="mt-5 text-muted text-lg max-w-2xl mx-auto leading-relaxed">
          Six Spring Boot services, an API Gateway, and a Kafka-driven order
          pipeline — with a live console that shows exactly what's happening
          at every step, instead of asking you to trust the diagram.
        </p>
        <div className="mt-8 flex items-center justify-center gap-3">
          <Link
            to="/dashboard"
            className="px-6 py-3 rounded-md bg-blue text-cream text-sm font-semibold hover:bg-navy transition-colors"
          >
            Open the live dashboard →
          </Link>
          <Link
            to="/event-flow"
            className="px-6 py-3 rounded-md border border-line bg-panel text-sm font-semibold text-navy hover:border-azure/50 transition-colors"
          >
            Watch the Kafka pipeline
          </Link>
        </div>
      </section>

      {/* Feature grid */}
      <section className="max-w-5xl mx-auto px-8 pb-16">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        

             {FEATURES.map((f) => (
              <div
                key={f.title}
                className="rounded-lg border border-line bg-panel p-6 hover:border-azure/40 transition-colors"
              >
              <div className="w-9 h-9 rounded-md bg-aqua/50 text-blue flex items-center justify-center mb-4">
                <f.Icon size={18} strokeWidth={2} />
              </div>
              <h3 className="text-sm font-semibold text-navy mb-1.5">{f.title}</h3>
                <p className="text-sm text-muted leading-relaxed">{f.body}</p>
              </div>
              ))}

        </div>
      </section>

      {/* Tech stack */}
      <section className="max-w-5xl mx-auto px-8 pb-20">
        <div className="rounded-lg border border-line bg-panel p-6">
          <div className="font-mono text-[11px] uppercase tracking-[0.2em] text-faint mb-4">
            Built with
          </div>
          <div className="flex flex-wrap gap-2">
            {STACK.map((tech) => (
              <span
                key={tech}
                className="px-3 py-1.5 rounded-full border border-line bg-raised text-xs font-mono text-navy"
              >
                {tech}
              </span>
            ))}
          </div>
        </div>
      </section>

      <footer className="max-w-5xl mx-auto px-8 pb-10 text-center text-xs text-faint">
        Built by Rishit Koshta ·{' '}
        <a href={GITHUB_URL} target="_blank" rel="noreferrer" className="text-azure hover:underline">
          source on GitHub
        </a>
      </footer>
    </div>
  )
}