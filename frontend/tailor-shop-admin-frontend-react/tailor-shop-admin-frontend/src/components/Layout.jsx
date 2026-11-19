import { useEffect, useState } from "react";
import { NavLink, Outlet, useLocation, useNavigate } from "react-router-dom";
import {
  Activity,
  Bell,
  ChevronDown,
  ChevronLeft,
  ChevronRight,
  CircleHelp,
  Command,
  CreditCard,
  LayoutDashboard,
  LogOut,
  Menu,
  Package,
  Search,
  Scissors,
  Settings2,
  Shirt,
  ShoppingBag,
  Users,
  Wallet,
  X,
} from "lucide-react";
import { useAuth } from "../context/AuthContext";
import api, { unwrap } from "../lib/api";
import { initials, titleCase } from "../utils/format";
import { PORTALS, portalForRole } from "../config/access";

const sections = [
  {
    label: "Overview",
    items: [{ label: "Dashboard", to: "/", icon: LayoutDashboard }],
  },
  {
    label: "Studio",
    items: [
      { label: "Orders", to: "/orders", icon: Scissors },
      { label: "Customers", to: "/customers", icon: Users },
      { label: "Measurements", to: "/measurements", icon: Activity },
    ],
  },
  {
    label: "Inventory",
    items: [
      { label: "Products", to: "/products", icon: Shirt },
      { label: "Categories", to: "/categories", icon: Package },
      { label: "Brands", to: "/brands", icon: ShoppingBag },
      { label: "Fabrics", to: "/fabrics", icon: Package },
      { label: "Stock control", to: "/inventory", icon: Activity },
      { label: "Suppliers", to: "/suppliers", icon: Users },
    ],
  },
  {
    label: "Business",
    items: [
      { label: "Point of sale", to: "/sales", icon: CreditCard },
      { label: "Sales history", to: "/sales-history", icon: ShoppingBag },
      { label: "Purchases", to: "/purchases", icon: Package },
      { label: "Payments", to: "/payments", icon: Wallet },
      { label: "Expenses", to: "/expenses", icon: Wallet },
      { label: "Reports", to: "/reports", icon: Activity },
    ],
  },
  {
    label: "Workspace",
    items: [{ label: "Team members", to: "/users", icon: Users }],
  },
];

const pageNames = Object.fromEntries(
  sections.flatMap((section) =>
    section.items.map((item) => [item.to, item.label]),
  ),
);

export default function Layout() {
  const [collapsed, setCollapsed] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);
  const [profileOpen, setProfileOpen] = useState(false);
  const { user, logout, can } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const pageTitle = pageNames[location.pathname] || "Dashboard";
  const [pendingOnline, setPendingOnline] = useState(0);
  const canSeeOrders = can("/orders", "read");

  // Count new orders placed online by customers (USER role) that are still pending.
  useEffect(() => {
    if (!canSeeOrders) return undefined;
    let active = true;
    async function loadPending() {
      try {
        const response = await api.get("/api/v1/orders", {
          params: { page: 0, size: 200 },
        });
        const data = unwrap(response.data);
        const rows = Array.isArray(data) ? data : data?.data || [];
        const count = rows.filter(
          (o) =>
            o.status === "PENDING" &&
            String(o.note || "").startsWith("Online order"),
        ).length;
        if (active) setPendingOnline(count);
      } catch {
        // keep the previous count if the request fails
      }
    }
    loadPending();
    const timer = setInterval(loadPending, 30000);
    return () => {
      active = false;
      clearInterval(timer);
    };
  }, [canSeeOrders, location.pathname]);
  // លាក់ម៉ឺនុយដែល role នេះគ្មានសិទ្ធិ
  const visibleSections = sections
    .map((section) => ({
      ...section,
      items: section.items.filter((item) => can(item.to, "read")),
    }))
    .filter((section) => section.items.length);

  async function handleLogout() {
    setProfileOpen(false);
    const target = PORTALS[portalForRole(user?.role)].path;
    await logout();
    navigate(target);
  }

  return (
    <div className={`app-shell ${collapsed ? "sidebar-collapsed" : ""}`}>
      {mobileOpen && (
        <button
          className="mobile-scrim"
          aria-label="Close navigation"
          onClick={() => setMobileOpen(false)}
        />
      )}
      <aside className={`sidebar ${mobileOpen ? "mobile-visible" : ""}`}>
        <div className="brand-lockup">
          <div className="brand-mark">
            <Scissors size={21} strokeWidth={2.1} />
          </div>
          <div className="brand-copy">
            <strong>
              tailor<span>studio</span>
            </strong>
            <small>MANAGEMENT SUITE</small>
          </div>
          <button
            className="sidebar-close"
            onClick={() => setMobileOpen(false)}
            aria-label="Close menu"
          >
            <X size={18} />
          </button>
        </div>
        <div className="workspace-switcher">
          <div className="workspace-avatar">TS</div>
          <div className="workspace-copy">
            <strong>Tailor Studio</strong>
            <span>Main workspace</span>
          </div>
          <ChevronDown size={15} />
        </div>
        <nav className="side-nav">
          {visibleSections.map((section) => (
            <div className="nav-section" key={section.label}>
              <div className="nav-section-label">{section.label}</div>
              {section.items.map((item) => {
                const Icon = item.icon;
                return (
                  <NavLink
                    key={item.to}
                    to={item.to}
                    end={item.to === "/"}
                    onClick={() => setMobileOpen(false)}
                    className={({ isActive }) =>
                      `nav-link ${isActive ? "active" : ""}`
                    }
                    title={collapsed ? item.label : undefined}
                  >
                    <Icon size={18} strokeWidth={1.8} />
                    <span>{item.label}</span>
                    {item.to === "/orders" &&
                      (pendingOnline > 0 ? (
                        <b
                          className="nav-badge"
                          title={`${pendingOnline} new online order(s)`}
                        >
                          {pendingOnline}
                        </b>
                      ) : (
                        <i className="nav-dot" />
                      ))}
                  </NavLink>
                );
              })}
            </div>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <div className="help-card">
            <div className="help-icon">
              <CircleHelp size={17} />
            </div>
            <div>
              <strong>Need a hand?</strong>
              <span>Visit help center</span>
            </div>
            <ChevronRight size={15} />
          </div>
          <div className="sidebar-user">
            <div className="avatar avatar-sidebar">
              {initials(user?.fullName)}
            </div>
            <div className="sidebar-user-meta">
              <strong>
                {user?.fullName || user?.username || "Team member"}
              </strong>
              <span>{titleCase(user?.role || "Staff")}</span>
            </div>
            <button
              className="more-button"
              onClick={() => setProfileOpen((v) => !v)}
              aria-label="Open profile menu"
            >
              <ChevronDown size={16} />
            </button>
            {profileOpen && (
              <div className="profile-menu">
                <button onClick={handleLogout}>
                  <LogOut size={15} /> Sign out
                </button>
              </div>
            )}
          </div>
        </div>
        <button
          className="collapse-control"
          onClick={() => setCollapsed((value) => !value)}
          aria-label={collapsed ? "Expand sidebar" : "Collapse sidebar"}
        >
          {collapsed ? <ChevronRight size={16} /> : <ChevronLeft size={16} />}
        </button>
      </aside>
      <main className="main-area">
        <header className="topbar">
          <div className="topbar-left">
            <button
              className="mobile-menu-button"
              onClick={() => setMobileOpen(true)}
              aria-label="Open menu"
            >
              <Menu size={20} />
            </button>
            <div className="breadcrumbs">
              <span>Workspace</span>
              <ChevronRight size={14} />
              <strong>{pageTitle}</strong>
            </div>
          </div>
          <div className="topbar-actions">
            <div className="topbar-date">
              <span className="date-indicator" />{" "}
              {new Intl.DateTimeFormat("en-US", {
                weekday: "short",
                month: "short",
                day: "numeric",
              }).format(new Date())}
            </div>
            <button
              className="topbar-icon"
              aria-label="Search"
              onClick={() => navigate("/customers")}
            >
              <Search size={18} />
            </button>
            {pendingOnline > 0 && (
              <button
                className="online-alert"
                onClick={() => navigate("/orders")}
                title="Open the Orders page"
              >
                <Bell size={14} />
                {pendingOnline} new online order{pendingOnline > 1 ? "s" : ""}
              </button>
            )}
            {can("/inventory", "read") && (
              <button
                className="topbar-icon notification-button"
                aria-label="Review stock alerts"
                title="Review stock alerts"
                onClick={() => navigate("/inventory")}
              >
                <Bell size={18} />
                <i />
              </button>
            )}
            <div className="topbar-divider" />
            <div className="topbar-account">
              <div className="avatar">{initials(user?.fullName)}</div>
              <div>
                <strong>{user?.fullName || user?.username}</strong>
                <span>{titleCase(user?.role || "Staff")}</span>
              </div>
            </div>
          </div>
        </header>
        <div className="page-frame">
          <Outlet />
        </div>
        <footer className="app-footer">
          <span>© {new Date().getFullYear()} Tailor Studio</span>
          <span>
            Made for the art of a perfect fit{" "}
            <span className="footer-sparkle">✦</span>
          </span>
        </footer>
      </main>
    </div>
  );
}
