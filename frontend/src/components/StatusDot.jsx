export default function StatusDot({ status = "Active", label, subtle = false }) {
  const normalized = status.toLowerCase();
  let tone = "active";

  if (normalized.includes("pend")) {
    tone = "pending";
  } else if (normalized.includes("inactive") || normalized.includes("disabled")) {
    tone = "inactive";
  }

  return (
    <span className={`status-chip ${subtle ? "status-chip--subtle" : ""} status-chip--${tone}`}>
      <span className="status-dot" aria-hidden="true" />
      <span>{label ?? status}</span>
    </span>
  );
}
