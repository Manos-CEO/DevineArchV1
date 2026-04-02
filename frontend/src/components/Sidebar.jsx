import { NavLink } from "react-router-dom";
import IconArtwork from "./IconArtwork";
import { navigationItems } from "../data/uiConfig";

export default function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="sidebar__brand">
        <div className="sidebar__logo">
          <IconArtwork name="cross" size={58} title="Church crest" />
        </div>
        <div>
          <h2>Church DevineArch</h2>
          <p>Sacred planning workspace</p>
        </div>
      </div>
      <nav className="sidebar__nav" aria-label="Primary">
        {navigationItems.map((item, index) => (
          <NavLink
            key={item.path}
            to={item.path}
            className={({ isActive }) => `sidebar__link ${isActive ? "is-active" : ""}`}
            style={{ animationDelay: `${index * 80}ms` }}
          >
            <span className="sidebar__icon">
              <IconArtwork name={item.icon} size={32} title={item.label} />
            </span>
            <span className="sidebar__text">
              <strong>{item.label}</strong>
              <small>{item.subtitle}</small>
            </span>
          </NavLink>
        ))}
      </nav>
    </aside>
  );
}
