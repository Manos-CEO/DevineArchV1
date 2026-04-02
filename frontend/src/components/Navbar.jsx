import { useAuth } from "../contexts/AuthContext";
import ThemeToggle from "./ThemeToggle";

export default function Navbar({ currentItem }) {
  const { logout } = useAuth();
  const { user, initials } = useAuth();

  const today = new Intl.DateTimeFormat("en-US", {
    weekday: "long",
    month: "long",
    day: "numeric",
  }).format(new Date());

  return (
    <header className="topbar">
      <div className="topbar__copy">
        <span className="eyebrow">{today}</span>
        <h1>{currentItem.label}</h1>
        <p>{currentItem.subtitle}</p>
      </div>
      <div className="topbar__actions">
        <div className="tenant-pill">{user?.tenantSubdomain || `Tenant ${user?.tenantId ?? "Parish"}`}</div>
        <ThemeToggle />
        <div className="user-chip">
          <div className="avatar-badge avatar-badge--large">
            <span>{initials}</span>
          </div>
          <div className="user-chip__meta">
            <strong>{user?.username || user?.email || "parish"}</strong>
            <span>{user?.role?.replace("ROLE_", "") ?? "Choir"}</span>
          </div>
        </div>
        <button type="button" className="button button--secondary" onClick={logout}>
          Logout
        </button>
      </div>
    </header>
  );
}
