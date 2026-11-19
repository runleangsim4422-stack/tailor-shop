export function normalizeRole(role) {
  return String(role || "")
    .trim()
    .toUpperCase()
    .replace(/^ROLE_/, "");
}

export const PORTALS = {
  admin: { path: "/login" },
  seller: { path: "/login" },
  user: { path: "/login" },
};

export function portalForRole(role) {
  const r = normalizeRole(role);

  if (r === "ADMIN") {
    return "admin";
  }

  if (r === "SELLER") {
    return "seller";
  }

  return "user";
}

const STAFF = ["read", "create", "update", "delete"];

const ROLE_ACCESS = {
  ADMIN: {
    "*": STAFF,
  },

  MANAGER: {
    "/": ["read"],
    "/orders": STAFF,
    "/customers": STAFF,
    "/measurements": STAFF,
    "/products": STAFF,
    "/categories": STAFF,
    "/brands": STAFF,
    "/fabrics": STAFF,
    "/inventory": STAFF,
    "/suppliers": STAFF,
    "/sales": STAFF,
    "/sales-history": STAFF,
    "/purchases": STAFF,
    "/payments": STAFF,
    "/expenses": STAFF,
    "/reports": ["read"],
  },

  SELLER: {
    "/": ["read"],
    "/seller/dashboard": ["read"],
    "/products": ["read"],
    "/customers": ["read", "create", "update"],
    "/sales": ["read", "create"],
    "/sales-history": ["read"],
    "/orders": ["read", "update"],
    "/payments": ["read", "create"],
  },

  TAILOR: {
    "/": ["read"],
    "/orders": ["read", "update"],
    "/customers": ["read"],
    "/measurements": ["read", "create", "update"],
  },

  CASHIER: {
    "/": ["read"],
    "/customers": ["read"],
    "/sales": ["read", "create"],
    "/sales-history": ["read"],
    "/payments": ["read", "create"],
  },

  USER: {
    "/shop": ["read"],
    "/profile": ["read", "update"],
    "/cart": ["read", "create", "delete"],
    "/my-orders": ["read"],
  },
};

export function can(role, path, action = "read") {
  const r = normalizeRole(role);
  const permissions = ROLE_ACCESS[r];

  if (!permissions) {
    return false;
  }

  if (r === "ADMIN") {
    return true;
  }

  return Boolean(permissions[path]?.includes(action));
}
