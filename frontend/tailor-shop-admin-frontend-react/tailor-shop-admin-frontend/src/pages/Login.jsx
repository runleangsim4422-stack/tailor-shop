import { useState } from "react";

import { Eye, EyeOff, LockKeyhole, Mail, Scissors } from "lucide-react";

import { Link, useNavigate } from "react-router-dom";

import { useAuth } from "../context/AuthContext";

import { portalForRole } from "../config/access";

import { getErrorMessage } from "../lib/api";

import "../portal.css";

export default function Login() {
  const [identifier, setIdentifier] = useState("");

  const [password, setPassword] = useState("");

  const [showPassword, setShowPassword] = useState(false);

  const [error, setError] = useState("");

  const [busy, setBusy] = useState(false);

  const { login } = useAuth();

  const navigate = useNavigate();

  async function submit(event) {
    event.preventDefault();

    setBusy(true);

    setError("");

    try {
      const user = await login({
        identifier: identifier.trim(),

        password,
      });

      const portal = portalForRole(user.role);

      if (portal === "user") {
        navigate("/shop", { replace: true });
      } else {
        navigate("/", { replace: true });
      }
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="login-page">
      <section className="login-art-panel">
        <div className="login-art-top">
          <div className="login-brand-mark">
            <Scissors size={22} />
          </div>

          <span>TAILOR STUDIO</span>
        </div>

        <div className="login-art-content">
          <h1>
            Every detail.
            <br />
            <em>In its place.</em>
          </h1>

          <p>Welcome to Tailor Studio. Your workspace for a perfect fit.</p>
        </div>
      </section>

      <section className="login-form-panel">
        <div className="login-form-wrap">
          <div className="login-eyebrow">WELCOME BACK</div>

          <h2>
            Sign in<span>.</span>
          </h2>

          <p className="login-subtitle">Login to your Tailor Studio account.</p>

          <form className="login-form" onSubmit={submit}>
            <label className="form-field">
              <span>Email or Phone Number</span>

              <div className="login-input-wrap">
                <Mail size={17} />

                <input
                  type="text"
                  value={identifier}
                  onChange={(e) => setIdentifier(e.target.value)}
                  placeholder="Enter email or phone"
                  autoComplete="username"
                  required
                />
              </div>
            </label>

            <label className="form-field">
              <span>Password</span>

              <div className="login-input-wrap">
                <LockKeyhole size={17} />

                <input
                  type={showPassword ? "text" : "password"}
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="Enter password"
                  autoComplete="current-password"
                  required
                />

                <button
                  type="button"
                  className="password-toggle"
                  onClick={() => setShowPassword(!showPassword)}
                >
                  {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
                </button>
              </div>
            </label>

            {error && <div className="login-error">{error}</div>}

            <button
              className="primary-button login-submit"
              disabled={busy}
              type="submit"
            >
              {busy ? "Signing in..." : "Sign In"}
            </button>
          </form>

          <div className="login-divider">
            <span>New to Tailor Studio?</span>
          </div>

          <Link to="/register" className="secondary-button login-create">
            Create Account
          </Link>
        </div>
      </section>
    </main>
  );
}
