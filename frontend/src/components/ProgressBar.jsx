export default function ProgressBar({ value = 0, tone = "primary", label }) {
  const bounded = Math.max(0, Math.min(100, value));

  return (
    <div className="progress-shell">
      {label ? <div className="progress-shell__label">{label}</div> : null}
      <div className="progress-track" aria-label={label || "progress"} aria-valuenow={bounded}>
        <div className={`progress-fill progress-fill--${tone}`} style={{ width: `${bounded}%` }} />
      </div>
    </div>
  );
}
