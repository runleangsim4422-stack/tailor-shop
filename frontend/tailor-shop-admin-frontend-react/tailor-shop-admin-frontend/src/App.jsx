import {
  BrowserRouter,
  Navigate,
  Route,
  Routes,
  useNavigate,
} from "react-router-dom";

import { useEffect } from "react";

import Layout from "./components/Layout";
import EntityPage from "./components/EntityPage";
import AccessDenied from "./components/AccessDenied";
import ProtectedRoute from "./components/ProtectedRoute";

import Dashboard from "./pages/Dashboard";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Shop from "./pages/Shop";
import MyOrders from "./pages/MyOrders";
import Orders from "./pages/Orders";
import Sales from "./pages/Sales";
import Inventory from "./pages/Inventory";
import Measurements from "./pages/Measurements";
import Reports from "./pages/Reports";
import UserManagement from "./pages/UserManagement";
import SellerManagement from "./pages/SellerManagement";

import { PORTALS, portalForRole, normalizeRole } from "./config/access";

import { moduleDefinitions } from "./config/modules";

import { useAuth } from "./context/AuthContext";

import api, { getErrorMessage } from "./lib/api";

function getDashboardPath(role) {
  const normalizedRole = normalizeRole(role);

  switch (normalizedRole) {
    case "ADMIN":
    case "MANAGER":
    case "SELLER":
    case "CASHIER":
    case "TAILOR":
      return "/";

    case "USER":
      return "/shop";

    default:
      return "/login";
  }
}

function PurchasePage() {
  const { can } = useAuth();

  return (
    <EntityPage
      config={moduleDefinitions.purchases}
      extraActions={
        !can("/purchases", "update")
          ? undefined
          : (purchase, reload) => (
              <button
                className="row-action receive-action"
                title="Mark as received"
                disabled={purchase.purchaseStatus === "RECEIVED"}
                onClick={async () => {
                  try {
                    await api.patch(`/api/v1/purchases/${purchase.id}/receive`);

                    reload();
                  } catch (error) {
                    window.alert(getErrorMessage(error));
                  }
                }}
              >
                ✓
              </button>
            )
      }
    />
  );
}

function RolesReady() {
  return (
    <div className="content-stack">
      <h1>Roles</h1>
      <p>
        Default roles are created automatically when the backend starts. Sign in
        as the admin account to manage staff from Team members.
      </p>
    </div>
  );
}

function LoginRoute({ portal }) {
  const { isAuthenticated, user } = useAuth();

  if (isAuthenticated) {
    return <Navigate to={getDashboardPath(user?.role)} replace />;
  }

  return <Login portal={portal} />;
}

function Guard({ path, children }) {
  const { can } = useAuth();

  if (!can(path, "read")) {
    return <AccessDenied />;
  }

  return children;
}

function AdminRoutes() {
  return (
    <ProtectedRoute allowedRoles={["ADMIN"]}>
      <Layout />
    </ProtectedRoute>
  );
}

function SellerRoutes() {
  return (
    <ProtectedRoute allowedRoles={["SELLER"]}>
      <Layout />
    </ProtectedRoute>
  );
}

function ApplicationRoutes() {
  const { user, logout } = useAuth();

  const navigate = useNavigate();

  useEffect(() => {
    const handler = async () => {
      await logout();

      navigate("/login", {
        replace: true,
      });
    };

    window.addEventListener("tailor:session-expired", handler);

    return () => {
      window.removeEventListener("tailor:session-expired", handler);
    };
  }, [logout, navigate]);

  return (
    <Routes>
      <Route path="/login" element={<LoginRoute portal="staff" />} />

      <Route path="/admin/login" element={<LoginRoute portal="admin" />} />

      <Route path="/register" element={<Register />} />

      <Route path="/admin/dashboard" element={<AdminRoutes />}>
        <Route index element={<Dashboard />} />

        <Route path="users" element={<UserManagement />} />

        <Route path="sellers" element={<SellerManagement />} />

        <Route path="roles" element={<RolesReady />} />
      </Route>

      <Route path="/seller/dashboard" element={<SellerRoutes />}>
        <Route index element={<Dashboard />} />

        <Route
          path="orders"
          element={
            <Guard path="/orders">
              <Orders />
            </Guard>
          }
        />

        <Route
          path="products"
          element={
            <Guard path="/products">
              <EntityPage config={moduleDefinitions.products} />
            </Guard>
          }
        />

        <Route
          path="sales"
          element={
            <Guard path="/sales">
              <Sales />
            </Guard>
          }
        />
      </Route>

      <Route
        path="/shop"
        element={
          <ProtectedRoute allowedRoles={["USER"]}>
            <Shop />
          </ProtectedRoute>
        }
      />

      <Route
        path="/my-orders"
        element={
          <ProtectedRoute allowedRoles={["USER"]}>
            <MyOrders />
          </ProtectedRoute>
        }
      />

      <Route
        path="/"
        element={
          <ProtectedRoute
            allowedRoles={["ADMIN", "MANAGER", "SELLER", "CASHIER", "TAILOR"]}
          >
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route index element={<Dashboard />} />

        <Route
          path="orders"
          element={
            <Guard path="/orders">
              <Orders />
            </Guard>
          }
        />

        <Route
          path="sales"
          element={
            <Guard path="/sales">
              <Sales />
            </Guard>
          }
        />

        <Route
          path="sales-history"
          element={
            <Guard path="/sales-history">
              <EntityPage
                config={{
                  ...moduleDefinitions.sales,
                }}
                extraActions={(sale, reload) => (
                  <button
                    className="row-action danger-action"
                    title="Cancel sale"
                    disabled={sale.saleStatus === "CANCELLED"}
                    onClick={async () => {
                      if (
                        !window.confirm(`Cancel invoice ${sale.invoiceNumber}?`)
                      ) {
                        return;
                      }

                      try {
                        await api.patch(`/api/v1/sales/${sale.id}/cancel`);

                        reload();
                      } catch (error) {
                        window.alert(getErrorMessage(error));
                      }
                    }}
                  >
                    ×
                  </button>
                )}
              />
            </Guard>
          }
        />

        <Route
          path="inventory"
          element={
            <Guard path="/inventory">
              <Inventory />
            </Guard>
          }
        />

        <Route
          path="measurements"
          element={
            <Guard path="/measurements">
              <Measurements />
            </Guard>
          }
        />

        <Route
          path="reports"
          element={
            <Guard path="/reports">
              <Reports />
            </Guard>
          }
        />

        <Route
          path="purchases"
          element={
            <Guard path="/purchases">
              <PurchasePage />
            </Guard>
          }
        />

        {Object.entries(moduleDefinitions)
          .filter(([key]) => key !== "sales")
          .map(([key, config]) => (
            <Route
              key={key}
              path={key}
              element={
                <Guard path={`/${key}`}>
                  <EntityPage config={config} />
                </Guard>
              }
            />
          ))}
      </Route>

      <Route path="/access-denied" element={<AccessDenied />} />

      <Route
        path="*"
        element={
          <Navigate
            to={user ? getDashboardPath(user.role) : "/login"}
            replace
          />
        }
      />
    </Routes>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <ApplicationRoutes />
    </BrowserRouter>
  );
}
