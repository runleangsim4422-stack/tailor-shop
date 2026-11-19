import { useState } from "react";

import {
  Eye,
  EyeOff,
  LockKeyhole,
  Mail,
  Phone,
  Scissors,
  User,
} from "lucide-react";

import { Link, useNavigate } from "react-router-dom";

import { useAuth } from "../context/AuthContext";

import { getErrorMessage } from "../lib/api";

import "../portal.css";

export default function Register() {
  const navigate = useNavigate();

  const { register } = useAuth();

  const [form, setForm] = useState({
    fullName: "",
    email: "",
    phone: "",
    password: "",
    confirmPassword: "",
  });

  const [showPassword, setShowPassword] = useState(false);

  const [error, setError] = useState("");

  const [busy, setBusy] = useState(false);

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  async function handleSubmit(e) {
    e.preventDefault();

    setError("");

    if (form.password !== form.confirmPassword) {
      setError("Passwords do not match");
      return;
    }

    if (form.password.length < 8) {
      setError("Password must contain at least 8 characters");
      return;
    }

    setBusy(true);

    try {
      await register({
        ...form,
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        phone: form.phone.trim(),
      });

      navigate("/login", { replace: true });
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  const fields = [
    {
      name: "fullName",
      label: "Full Name",
      icon: User,
      placeholder: "Enter full name",
      type: "text",
      auto: "name",
    },
    {
      name: "email",
      label: "Email Address",
      icon: Mail,
      placeholder: "Enter email",
      type: "email",
      auto: "email",
    },
    {
      name: "phone",
      label: "Phone Number",
      icon: Phone,
      placeholder: "Enter phone number",
      type: "tel",
      auto: "tel",
    },
  ];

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
            Join us.
            <br />
            <em>Find your fit.</em>
          </h1>

          <p>Create your Tailor Studio account to start shopping.</p>
        </div>
      </section>

      <section className="login-form-panel">
        <div className="login-form-wrap">
          <div className="login-eyebrow">GET STARTED</div>

          <h2>
            Create account<span>.</span>
          </h2>

          <p className="login-subtitle">Fill in your details to register.</p>

          <form className="login-form" onSubmit={handleSubmit}>
            {fields.map(
              ({ name, label, icon: Icon, placeholder, type, auto }) => (
                <label className="form-field" key={name}>
                  <span>{label}</span>

                  <div className="login-input-wrap">
                    <Icon size={17} />

                    <input
                      name={name}
                      type={type}
                      value={form[name]}
                      onChange={handleChange}
                      placeholder={placeholder}
                      autoComplete={auto}
                      required
                    />
                  </div>
                </label>
              ),
            )}

            <label className="form-field">
              <span>Password</span>

              <div className="login-input-wrap">
                <LockKeyhole size={17} />

                <input
                  name="password"
                  type={showPassword ? "text" : "password"}
                  value={form.password}
                  onChange={handleChange}
                  placeholder="At least 8 characters"
                  autoComplete="new-password"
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

            <label className="form-field">
              <span>Confirm Password</span>

              <div className="login-input-wrap">
                <LockKeyhole size={17} />

                <input
                  name="confirmPassword"
                  type={showPassword ? "text" : "password"}
                  value={form.confirmPassword}
                  onChange={handleChange}
                  placeholder="Re-enter password"
                  autoComplete="new-password"
                  required
                />
              </div>
            </label>

            {error && <div className="login-error">{error}</div>}

            <button
              className="primary-button login-submit"
              disabled={busy}
              type="submit"
            >
              {busy ? "Creating..." : "Create Account"}
            </button>
          </form>

          <div className="login-divider">
            <span>Already have an account?</span>
          </div>

          <Link to="/login" className="secondary-button login-create">
            Sign In
          </Link>
        </div>
      </section>
    </main>
  );
}
