export default function StatCard({ label, value, sublabel, tone = 'teal' }) {
  const toneText = {
    teal: 'text-teal',
    amber: 'text-amber',
    violet: 'text-violet',
    red: 'text-red',
  }[tone]

  return (
    <div className="rounded-lg border border-line bg-panel px-5 py-4">
      <div className="font-mono text-[11px] uppercase tracking-[0.15em] text-faint">
        {label}
      </div>
      <div className={`mt-2 font-mono text-3xl font-semibold ${toneText}`}>{value}</div>
      {sublabel && <div className="mt-1 text-xs text-muted">{sublabel}</div>}
    </div>
  )
}
