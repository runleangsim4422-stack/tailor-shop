const API_ORIGIN = (import.meta.env.VITE_API_BASE_URL || "").replace(/\/$/, "");

export function assetUrl(path) {
  if (!path) return "";
  if (/^(https?:|data:|blob:)/i.test(path)) return path;
  const normalized = path.startsWith("/") ? path : `/${path}`;
  return `${API_ORIGIN}${normalized}`;
}
