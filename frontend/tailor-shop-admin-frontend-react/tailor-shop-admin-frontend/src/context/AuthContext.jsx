import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
} from "react";

import api, { unwrap } from "../lib/api";

import { normalizeRole, portalForRole, can as roleCan } from "../config/access";

const AuthContext = createContext(null);

const USER_KEY = "tailor_user";

// ===============================
// READ USER FROM LOCAL STORAGE
// ===============================
function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || "null");
  } catch {
    return null;
  }
}

// ===============================
// AUTH PROVIDER
// ===============================
export function AuthProvider({ children }) {
  const [user, setUser] = useState(readUser);

  // ===============================
  // LOGIN
  // ===============================
  const login = useCallback(async (credentials) => {
    const response = await api.post("/api/v1/auth/login", credentials);

    const data = unwrap(response.data);

    if (!data?.accessToken) {
      throw new Error("Invalid login response");
    }

    const sessionUser = {
      id: data.userId,
      username: data.username,
      fullName: data.fullName,
      email: data.email,
      phone: data.phone,
      role: normalizeRole(data.role),
    };

    localStorage.setItem("tailor_access_token", data.accessToken);

    localStorage.setItem("tailor_refresh_token", data.refreshToken || "");

    localStorage.setItem(USER_KEY, JSON.stringify(sessionUser));

    setUser(sessionUser);

    return sessionUser;
  }, []);

  // ===============================
  // REGISTER
  // ===============================
  const register = useCallback(async (formData) => {
    const response = await api.post("/api/v1/auth/register", formData);

    return unwrap(response.data);
  }, []);

  // ===============================
  // LOGOUT
  // ===============================
  const logout = useCallback(async () => {
    try {
      await api.post("/api/v1/auth/logout");
    } catch (error) {
      console.error("Logout request failed:", error);
    }

    localStorage.removeItem("tailor_access_token");
    localStorage.removeItem("tailor_refresh_token");
    localStorage.removeItem(USER_KEY);

    setUser(null);
  }, []);

  // ===============================
  // SESSION EXPIRED
  // ===============================
  useEffect(() => {
    const handleSessionExpired = () => {
      localStorage.removeItem("tailor_access_token");
      localStorage.removeItem("tailor_refresh_token");
      localStorage.removeItem(USER_KEY);

      setUser(null);
    };

    window.addEventListener("tailor:session-expired", handleSessionExpired);

    return () => {
      window.removeEventListener(
        "tailor:session-expired",
        handleSessionExpired,
      );
    };
  }, []);

  // ===============================
  // AUTH CONTEXT VALUE
  // ===============================
  const value = useMemo(
    () => ({
      user,

      role: normalizeRole(user?.role),

      portal: portalForRole(user?.role),

      login,

      register,

      logout,

      can: (path, action) => roleCan(user?.role, path, action),

      isAuthenticated: Boolean(
        user && localStorage.getItem("tailor_access_token"),
      ),
    }),
    [user, login, register, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

// ===============================
// USE AUTH
// ===============================
export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error("useAuth must be used inside AuthProvider");
  }

  return context;
}
