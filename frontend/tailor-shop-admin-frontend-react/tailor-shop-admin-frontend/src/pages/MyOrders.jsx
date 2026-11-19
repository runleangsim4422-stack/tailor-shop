import { useCallback, useEffect, useState } from "react";

import { Link, useLocation, useNavigate } from "react-router-dom"; // CHANGED

import { LogOut, Scissors } from "lucide-react";

import { useAuth } from "../context/AuthContext";

import api, { getErrorMessage, unwrap } from "../lib/api";

import "../shop.css";

const GARMENTS = [
  "Shirt",
  "Pants",
  "Suit",
  "Dress",
  "Skirt",
  "Uniform",
  "Other",
];

const MEASUREMENT_FIELDS = [
  ["shoulderWidth", "Shoulder width"],
  ["chest", "Chest"],
  ["waist", "Waist"],
  ["hip", "Hip"],
  ["neck", "Neck"],
  ["sleeveLength", "Sleeve length"],
  ["shirtLength", "Shirt length"],
  ["armhole", "Armhole"],
  ["bicep", "Bicep"],
  ["wrist", "Wrist"],
  ["pantsWaist", "Pants waist"],
  ["pantsHip", "Pants hip"],
  ["pantsLength", "Pants length"],
  ["thigh", "Thigh"],
  ["knee", "Knee"],
  ["bottom", "Bottom opening"],
  ["inseam", "Inseam"],
  ["rise", "Rise"],
];

const STATUS_LABEL = {
  PENDING: "Pending review",
  MEASUREMENT_TAKEN: "Measurement taken",
  CUTTING: "Cutting",
  SEWING: "Sewing",
  FITTING: "Fitting",
  ADJUSTMENT: "Adjustment",
  COMPLETED: "Completed",
  DELIVERED: "Delivered",
  CANCELLED: "Cancelled",
};

function emptyForm() {
  return {
    garmentType: "Shirt",
    color: "",
    style: "",
    description: "",
    quantity: 1,
    deadline: "",
    note: "",
  };
}

function money(value) {
  const n = Number(value || 0);

  return n > 0
    ? new Intl.NumberFormat("en-US", {
        style: "currency",
        currency: "USD",
      }).format(n)
    : "To be quoted";
}

function dateText(value) {
  return value ? new Date(value).toLocaleDateString() : "-";
}

export default function MyOrders() {
  const { user, logout } = useAuth();

  const navigate = useNavigate();

  const location = useLocation(); // CHANGED

  const [tab, setTab] = useState("new");

  // CHANGED: preselect the garment chosen from the Styles tab in /shop
  const [form, setForm] = useState(() => {
    const garment = location.state?.garment;
    return {
      ...emptyForm(),
      garmentType: GARMENTS.includes(garment) ? garment : "Shirt",
    };
  });

  const [measureMode, setMeasureMode] = useState("shop");

  const [measure, setMeasure] = useState({});

  const [orders, setOrders] = useState([]);

  const [error, setError] = useState("");

  const [success, setSuccess] = useState("");

  const [busy, setBusy] = useState(false);

  const loadOrders = useCallback(async () => {
    try {
      const response = await api.get("/api/v1/my/orders");

      const data = unwrap(response.data);

      setOrders(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }, []);

  useEffect(() => {
    loadOrders();
  }, [loadOrders]);

  function change(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  function changeMeasure(e) {
    setMeasure({ ...measure, [e.target.name]: e.target.value });
  }

  async function submit(e) {
    e.preventDefault();

    setError("");

    setSuccess("");

    setBusy(true);

    const payload = {
      garmentType: form.garmentType,
      color: form.color.trim() || null,
      style: form.style.trim() || null,
      description: form.description.trim() || null,
      quantity: Number(form.quantity) || 1,
      deadline: new Date(`${form.deadline}T23:59:00`).toISOString(),
      note: form.note.trim() || null,
    };

    if (measureMode === "enter") {
      const values = {};

      Object.entries(measure).forEach(([key, value]) => {
        if (value !== "" && value !== undefined) values[key] = Number(value);
      });

      payload.measurement = {
        measurementName: "Online measurements",
        ...values,
      };
    }

    try {
      await api.post("/api/v1/my/orders", payload);

      setForm(emptyForm());

      setMeasure({});

      setMeasureMode("shop");

      setSuccess(
        "Your order was sent. Our team will review it and quote a price.",
      );

      await loadOrders();

      setTab("list");
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  async function handleLogout() {
    await logout();

    navigate("/login", { replace: true });
  }

  const today = new Date().toISOString().slice(0, 10);

  return (
    <div className="shop-page">
      <header className="shop-header">
        <div className="shop-brand">
          <div className="login-brand-mark">
            <Scissors size={20} />
          </div>

          <span>TAILOR STUDIO</span>
        </div>

        <div className="shop-user">
          <Link to="/shop" className="shop-link">
            Shop
          </Link>

          <span>{user?.fullName || user?.email}</span>

          <button
            type="button"
            className="secondary-button"
            onClick={handleLogout}
          >
            <LogOut size={14} />
            Logout
          </button>
        </div>
      </header>

      <section className="shop-hero">
        <h1>
          Tailoring orders<span>.</span>
        </h1>

        <p>Order custom-made clothes and track their progress.</p>

        <div className="order-tabs">
          <button
            type="button"
            className={tab === "new" ? "active" : ""}
            onClick={() => setTab("new")}
          >
            New order
          </button>

          <button
            type="button"
            className={tab === "list" ? "active" : ""}
            onClick={() => setTab("list")}
          >
            My orders ({orders.length})
          </button>
        </div>
      </section>

      <main className="shop-content">
        {success && <div className="order-success">{success}</div>}

        {error && <div className="login-error">{error}</div>}

        {tab === "new" && (
          <form className="order-form" onSubmit={submit}>
            <div className="order-grid">
              <label className="order-field">
                <span>Garment type</span>
                <select
                  name="garmentType"
                  value={form.garmentType}
                  onChange={change}
                >
                  {GARMENTS.map((g) => (
                    <option key={g}>{g}</option>
                  ))}
                </select>
              </label>

              <label className="order-field">
                <span>Quantity</span>
                <input
                  name="quantity"
                  type="number"
                  min="1"
                  value={form.quantity}
                  onChange={change}
                  required
                />
              </label>

              <label className="order-field">
                <span>Color / fabric</span>
                <input
                  name="color"
                  value={form.color}
                  onChange={change}
                  placeholder="e.g. Navy blue, cotton"
                />
              </label>

              <label className="order-field">
                <span>Style</span>
                <input
                  name="style"
                  value={form.style}
                  onChange={change}
                  placeholder="e.g. Slim fit, two buttons"
                />
              </label>

              <label className="order-field">
                <span>Needed by</span>
                <input
                  name="deadline"
                  type="date"
                  min={today}
                  value={form.deadline}
                  onChange={change}
                  required
                />
              </label>
            </div>

            <label className="order-field">
              <span>Description</span>
              <textarea
                name="description"
                rows="3"
                value={form.description}
                onChange={change}
                placeholder="Describe what you want made"
              />
            </label>

            <label className="order-field">
              <span>Note for our team (optional)</span>
              <textarea
                name="note"
                rows="2"
                value={form.note}
                onChange={change}
              />
            </label>

            <div className="order-measure-choice">
              <strong>Measurements</strong>

              <label>
                <input
                  type="radio"
                  checked={measureMode === "shop"}
                  onChange={() => setMeasureMode("shop")}
                />
                I will be measured at the shop
              </label>

              <label>
                <input
                  type="radio"
                  checked={measureMode === "enter"}
                  onChange={() => setMeasureMode("enter")}
                />
                I will enter my measurements (cm)
              </label>
            </div>

            {measureMode === "enter" && (
              <div className="order-grid">
                {MEASUREMENT_FIELDS.map(([name, label]) => (
                  <label className="order-field" key={name}>
                    <span>
                      {label} <small>cm</small>
                    </span>
                    <input
                      name={name}
                      type="number"
                      min="0"
                      step="0.1"
                      value={measure[name] ?? ""}
                      onChange={changeMeasure}
                    />
                  </label>
                ))}
              </div>
            )}

            <button
              className="primary-button order-submit"
              disabled={busy}
              type="submit"
            >
              {busy ? "Sending..." : "Place order"}
            </button>
          </form>
        )}

        {tab === "list" && (
          <div className="order-list">
            {orders.length === 0 && (
              <p className="shop-empty">You have not placed any orders yet.</p>
            )}

            {orders.map((o) => (
              <article className="order-card" key={o.id}>
                <div className="order-card-top">
                  <strong>{o.orderNumber}</strong>

                  <span className={`order-status status-${o.status}`}>
                    {STATUS_LABEL[o.status] || o.status}
                  </span>
                </div>

                <h3>
                  {o.garmentType} × {o.quantity}
                </h3>

                <p className="shop-meta">
                  {[o.color, o.style].filter(Boolean).join(" · ")}
                </p>

                {o.description && <p className="shop-desc">{o.description}</p>}

                <div className="order-card-foot">
                  <span>Needed by {dateText(o.deadline)}</span>

                  <strong>{money(o.totalPrice)}</strong>
                </div>
              </article>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}
