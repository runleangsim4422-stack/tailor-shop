import axios from "axios";

// ==========================================
// AXIOS INSTANCE
// ==========================================
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "",
  headers: {
    "Content-Type": "application/json",
  },
  timeout: 20000,
});

let refreshPromise = null;

// ==========================================
// REQUEST INTERCEPTOR
// ==========================================
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("tailor_access_token");

    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
  },
  (error) => {
    return Promise.reject(error);
  },
);

// ==========================================
// RESPONSE INTERCEPTOR
// ==========================================
api.interceptors.response.use(
  (response) => {
    return response;
  },

  async (error) => {
    const original = error.config;

    const refreshToken = localStorage.getItem("tailor_refresh_token");

    const isAuthCall =
      original?.url?.includes("/auth/login") ||
      original?.url?.includes("/auth/register") ||
      original?.url?.includes("/auth/refresh");

    // ==========================================
    // CHECK ACCESS TOKEN EXPIRED
    // ==========================================
    if (
      error.response?.status === 401 &&
      original &&
      !original._retry &&
      refreshToken &&
      !isAuthCall
    ) {
      original._retry = true;

      try {
        // ==========================================
        // REFRESH TOKEN
        // ==========================================
        if (!refreshPromise) {
          refreshPromise = axios
            .post(
              `${import.meta.env.VITE_API_BASE_URL || ""}/api/v1/auth/refresh`,
              null,
              {
                params: {
                  refreshToken,
                },
              },
            )
            .finally(() => {
              refreshPromise = null;
            });
        }

        const response = await refreshPromise;

        const data = unwrap(response.data);

        if (!data?.accessToken) {
          throw new Error("Unable to refresh access token");
        }

        // ==========================================
        // SAVE NEW TOKENS
        // ==========================================
        localStorage.setItem("tailor_access_token", data.accessToken);

        if (data.refreshToken) {
          localStorage.setItem("tailor_refresh_token", data.refreshToken);
        }

        // ==========================================
        // RETRY ORIGINAL REQUEST
        // ==========================================
        original.headers.Authorization = `Bearer ${data.accessToken}`;

        return api(original);
      } catch (refreshError) {
        // ==========================================
        // CLEAR SESSION
        // ==========================================
        localStorage.removeItem("tailor_access_token");
        localStorage.removeItem("tailor_refresh_token");
        localStorage.removeItem("tailor_user");

        window.dispatchEvent(new Event("tailor:session-expired"));

        return Promise.reject(refreshError);
      }
    }

    return Promise.reject(error);
  },
);

// ==========================================
// UNWRAP API RESPONSE
// ==========================================
export function unwrap(payload) {
  // Check null or non-object
  if (payload === null || typeof payload !== "object") {
    return payload;
  }

  const response = payload;

  // Check whether response is ApiResponse
  const isApiResponse =
    Object.prototype.hasOwnProperty.call(response, "data") &&
    (Object.prototype.hasOwnProperty.call(response, "success") ||
      Object.prototype.hasOwnProperty.call(response, "timestamp"));

  // Handle ApiResponse wrapper
  if (isApiResponse) {
    if (response.success === false) {
      throw new Error(response.message || "The request was not successful.");
    }

    return response.data;
  }

  // Handle direct response
  return response.data ?? payload;
}

// ==========================================
// GET ERROR MESSAGE
// ==========================================
export function getErrorMessage(error) {
  const body = error?.response?.data;

  if (typeof body === "string") {
    return body;
  }

  return (
    body?.message ||
    body?.error ||
    error?.message ||
    "Something went wrong. Please try again."
  );
}

// ==========================================
// EXPORT AXIOS INSTANCE
// ==========================================
export default api;
