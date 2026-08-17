export default function Panel({ title, eyebrow, action, children, className = '' }) {
  return (
    <div className={`rounded-lg border border-line bg-panel ${className}`}>
      {(title || action) && (
        <div className="flex items-center justify-between px-5 py-4 border-b border-line">
          <div>
            {eyebrow && (
              <div className="font-mono text-[10px] uppercase tracking-[0.2em] text-faint mb-0.5">
                {eyebrow}
              </div>
            )}
            {title && <h2 className="text-sm font-semibold text-ink">{title}</h2>}
          </div>
          {action}
        </div>
      )}
      <div className="p-5">{children}</div>
    </div>
  )
}
