const TONES = {
  teal: 'text-teal bg-teal/10 border-teal/30',
  amber: 'text-amber bg-amber/10 border-amber/30',
  red: 'text-red bg-red/10 border-red/30',
  violet: 'text-violet bg-violet/10 border-violet/30',
  muted: 'text-muted bg-muted/10 border-line',
}

export default function StatusBadge({ tone = 'muted', children, dot = true }) {
  return (
    <span
      className={`inline-flex items-center gap-1.5 px-2 py-0.5 rounded-full border font-mono text-[11px] tracking-wide uppercase ${TONES[tone]}`}
    >
      {dot && <span className="w-1.5 h-1.5 rounded-full bg-current" />}
      {children}
    </span>
  )
}
