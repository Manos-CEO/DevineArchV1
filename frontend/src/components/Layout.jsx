import { NavLink, Outlet, useLocation } from "react-router-dom";
import Sidebar from "./Sidebar";
import Navbar from "./Navbar";
import { navigationItems } from "../data/uiConfig";

export default function Layout() {
  const location = useLocation();
  const currentItem =
    navigationItems.find((item) => location.pathname.startsWith(item.path)) ?? navigationItems[0];

  return (
    <div className="app-shell">
      <Sidebar currentPath={location.pathname} />
      <main className="app-shell__main">
        <Navbar currentItem={currentItem} />
        <section className="app-shell__page animate-float-in">
          <Outlet />
        </section>
      </main>
      <nav className="mobile-tabbar" aria-label="Mobile navigation">
        {navigationItems.map((item) => (
          <NavLink
            key={item.path}
            to={item.path}
            className={({ isActive }) => `mobile-tabbar__item ${isActive ? "is-active" : ""}`}
          >
            <span>{item.shortLabel}</span>
          </NavLink>
        ))}
      </nav>
    </div>
  );
}
