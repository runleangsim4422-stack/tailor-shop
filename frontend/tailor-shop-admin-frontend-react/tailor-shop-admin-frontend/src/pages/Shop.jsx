import { useCallback, useEffect, useMemo, useState } from "react";

import { Link, useNavigate } from "react-router-dom";

import {
  ArrowRight,
  Layers,
  LogOut,
  Minus,
  Plus,
  Ruler,
  Scissors,
  Search,
  Shirt,
  ShoppingCart,
  Sparkles,
} from "lucide-react";

import { useAuth } from "../context/AuthContext";

import Modal from "../components/Modal";

import api, { getErrorMessage, unwrap } from "../lib/api";

import "../shop.css";

const PAYMENT_METHODS = [
  { value: "ABA", label: "ABA Pay" },
  { value: "BANK_TRANSFER", label: "Bank transfer" },
  { value: "CASH", label: "Cash (pay at the shop)" },
];

const TABS = [
  { id: "products", label: "Ready-made", icon: ShoppingCart },
  { id: "fabrics", label: "Our fabrics", icon: Layers },
  { id: "styles", label: "Styles", icon: Shirt },
];

// Style catalogue shown to customers. Edit freely.
// "garment" must match a value in the GARMENTS list of MyOrders.jsx
const STYLES = [
  {
    garment: "Suit",
    name: "Classic Suit",
    tag: "Formal",
    text: "Two-piece suit tailored to your shoulders and waist. Slim, regular or relaxed fit.",
    from: "#2f3550",
    to: "#191d30",
  },
  {
    garment: "Shirt",
    name: "Tailored Shirt",
    tag: "Everyday",
    text: "Custom collar, cuffs and sleeve length. Cotton, linen or silk blends.",
    from: "#c9a47e",
    to: "#a5805d",
  },
  {
    garment: "Pants",
    name: "Dress Pants",
    tag: "Office",
    text: "Straight or tapered legs with the rise and inseam that suit you.",
    from: "#6b7181",
    to: "#3f4557",
  },
  {
    garment: "Dress",
    name: "Evening Dress",
    tag: "Occasion",
    text: "Weddings, parties and ceremonies. Choose the neckline, length and fabric.",
    from: "#b9675e",
    to: "#8a4a43",
  },
  {
    garment: "Skirt",
    name: "Pencil & A-line Skirt",
    tag: "Women",
    text: "Fitted pencil or flowing A-line cut in the length you prefer.",
    from: "#7a8f7d",
    to: "#4f6552",
  },
  {
    garment: "Uniform",
    name: "Uniforms",
    tag: "Groups",
    text: "School, company and team uniforms made in matching sets.",
    from: "#4b6a8a",
    to: "#2f4a66",
  },
];

function rowsOf(result) {
  if (Array.isArray(result)) return result;
  if (Array.isArray(result?.data)) return result.data;
  if (Array.isArray(result?.content)) return result.content;
  return [];
}

function price(value) {
  return new Intl.NumberFormat("en-US", {
    style: "currency",
    currency: "USD",
  }).format(Number(value || 0));
}

// Turn a colour name such as "Navy" into a CSS colour, with a fallback.
function swatchColor(name) {
  const value = String(name || "")
    .trim()
    .toLowerCase()
    .replace(/\s+/g, "");
  if (
    value &&
    typeof CSS !== "undefined" &&
    typeof CSS.supports === "function" &&
    CSS.supports("color", value)
  ) {
    return value;
  }
  return "#a5805d";
}

function fabricStock(fabric) {
  const available = Number(fabric.availableMeter || 0);
  const minimum = Number(fabric.minimumMeter || 0);
  if (available <= 0) return { label: "Out of stock", cls: "out-stock" };
  if (available <= minimum) return { label: "Low stock", cls: "low-stock" };
  return { label: "Available", cls: "in-stock" };
}

export default function Shop() {
  const { user, logout } = useAuth();

  const navigate = useNavigate();

  const [tab, setTab] = useState("products");

  const [products, setProducts] = useState([]);

  const [fabrics, setFabrics] = useState([]);

  const [fabricError, setFabricError] = useState("");

  const [query, setQuery] = useState("");

  const [error, setError] = useState("");

  const [success, setSuccess] = useState("");

  const [busy, setBusy] = useState(true);

  // cart = { [productId]: quantity }
  const [cart, setCart] = useState({});

  const [cartOpen, setCartOpen] = useState(false);

  const [cartBump, setCartBump] = useState(false);

  const [paymentMethod, setPaymentMethod] = useState("ABA");

  const [paying, setPaying] = useState(false);

  const [checkoutError, setCheckoutError] = useState("");

  const loadProducts = useCallback(async () => {
    try {
      const response = await api.get("/api/v1/products", {
        params: { page: 0, size: 100 },
      });

      setProducts(rowsOf(unwrap(response.data)));
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }, []);

  const loadFabrics = useCallback(async () => {
    try {
      const response = await api.get("/api/v1/fabrics", {
        params: { page: 0, size: 100 },
      });

      setFabrics(rowsOf(unwrap(response.data)));
    } catch (err) {
      setFabricError(getErrorMessage(err));
    }
  }, []);

  useEffect(() => {
    loadProducts();
    loadFabrics();
  }, [loadProducts, loadFabrics]);

  const q = query.trim().toLowerCase();

  const visible = useMemo(
    () =>
      products
        .filter((p) => !p.status || p.status === "ACTIVE")
        .filter((p) =>
          q
            ? [p.name, p.color, p.material, p.size, p.productCode]
                .filter(Boolean)
                .some((v) => String(v).toLowerCase().includes(q))
            : true,
        ),
    [products, q],
  );

  const visibleFabrics = useMemo(
    () =>
      fabrics
        .filter((f) => !f.status || f.status === "ACTIVE")
        .filter((f) =>
          q
            ? [f.name, f.color, f.material, f.fabricCode]
                .filter(Boolean)
                .some((v) => String(v).toLowerCase().includes(q))
            : true,
        ),
    [fabrics, q],
  );

  const visibleStyles = useMemo(
    () =>
      STYLES.filter((s) =>
        q
          ? [s.name, s.garment, s.tag, s.text].some((v) =>
              String(v).toLowerCase().includes(q),
            )
          : true,
      ),
    [q],
  );

  const cartLines = useMemo(
    () =>
      Object.entries(cart)
        .map(([id, qty]) => {
          const product = products.find((p) => String(p.id) === String(id));
          return product ? { product, qty } : null;
        })
        .filter(Boolean),
    [cart, products],
  );

  const cartCount = cartLines.reduce((sum, line) => sum + line.qty, 0);

  const cartTotal = cartLines.reduce(
    (sum, line) => sum + Number(line.product.sellingPrice || 0) * line.qty,
    0,
  );

  // Short bounce on the cart button whenever the count changes
  useEffect(() => {
    if (cartCount === 0) return undefined;
    setCartBump(true);
    const timer = setTimeout(() => setCartBump(false), 500);
    return () => clearTimeout(timer);
  }, [cartCount]);

  function addToCart(product) {
    setSuccess("");
    setCart((current) => {
      const qty = current[product.id] || 0;
      if (qty >= product.quantity) return current;
      return { ...current, [product.id]: qty + 1 };
    });
  }

  function changeQty(product, delta) {
    setCart((current) => {
      const next = (current[product.id] || 0) + delta;
      const copy = { ...current };
      if (next <= 0) {
        delete copy[product.id];
      } else if (next <= product.quantity) {
        copy[product.id] = next;
      }
      return copy;
    });
  }

  async function checkout() {
    if (cartLines.length === 0) return;

    setPaying(true);
    setCheckoutError("");

    try {
      const response = await api.post("/api/v1/my/purchases/checkout", {
        paymentMethod,
        items: cartLines.map((line) => ({
          productId: line.product.id,
          quantity: line.qty,
        })),
      });

      const sale = unwrap(response.data);

      setCart({});
      setCartOpen(false);
      setSuccess(
        paymentMethod === "CASH"
          ? `Order ${sale?.invoiceNumber || ""} placed. Please pay at the shop when you pick it up.`
          : `Payment received. Invoice ${sale?.invoiceNumber || ""}. Thank you!`,
      );

      await loadProducts();
    } catch (err) {
      setCheckoutError(getErrorMessage(err));
    } finally {
      setPaying(false);
    }
  }

  async function handleLogout() {
    await logout();

    navigate("/login", { replace: true });
  }

  const searchPlaceholder =
    tab === "fabrics"
      ? "Search fabrics by name, colour, material..."
      : tab === "styles"
        ? "Search styles..."
        : "Search by name, color, material...";

  return (
    <div className="shop-page">
      <header className="shop-header header-anim">
        <div className="shop-brand">
          <div className="login-brand-mark brand-mark-anim">
            <Scissors size={20} className="brand-scissors" />
          </div>

          <span className="brand-text" aria-label="TAILOR STUDIO">
            {"TAILOR STUDIO".split("").map((ch, i) => (
              <span
                key={i}
                className="brand-letter"
                style={{ "--i": i }}
                aria-hidden="true"
              >
                {ch === " " ? "\u00A0" : ch}
              </span>
            ))}
          </span>
        </div>

        <div className="shop-user">
          <Link to="/my-orders" className="shop-link nav-link-anim">
            Order Tailoring
          </Link>

          <button
            type="button"
            className={`secondary-button cart-button ${cartBump ? "bump" : ""}`}
            onClick={() => setCartOpen(true)}
          >
            <ShoppingCart size={14} />
            Cart (
            <span key={cartCount} className="cart-count">
              {cartCount}
            </span>
            )
          </button>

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

      {/* Measuring tape that slowly scrolls under the header */}
      <div className="measure-tape" aria-hidden="true" />

      <section className="shop-hero">
        {/* Floating buttons in the background */}
        <span className="float-button fb-1" aria-hidden="true" />
        <span className="float-button fb-2" aria-hidden="true" />
        <span className="float-button fb-3" aria-hidden="true" />

        <div className="hero-thread" aria-hidden="true">
          <span className="hero-ring" />
          <span className="hero-ring hero-ring-2" />
          <Scissors size={22} className="hero-scissors" />
        </div>

        <h1 className="hero-title">
          <span className="hero-welcome">
            Welcome, {user?.fullName?.split(" ")[0] || "friend"}
          </span>
          <span className="hero-dot">.</span>
        </h1>

        {/* A needle sews the stitched line from left to right */}
        <div className="hero-sew" aria-hidden="true">
          <svg
            className="hero-stitch"
            viewBox="0 0 220 6"
            width="220"
            height="6"
          >
            <line x1="0" y1="3" x2="220" y2="3" />
          </svg>

          <svg
            className="hero-needle"
            viewBox="0 0 24 24"
            width="18"
            height="18"
          >
            <path
              d="M20 3 L4 19 M4 19 L3 21 L5 20"
              fill="none"
              stroke="#c9a47e"
              strokeWidth="1.8"
              strokeLinecap="round"
              strokeLinejoin="round"
            />
            <circle
              cx="19"
              cy="4"
              r="2"
              fill="none"
              stroke="#c9a47e"
              strokeWidth="1.5"
            />
          </svg>
        </div>

        <p className="hero-sub">
          Browse our collection, fabrics and tailoring styles.
        </p>

        <div className="shop-search">
          <Search size={17} />

          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder={searchPlaceholder}
          />
        </div>

        <div className="shop-tabs" role="tablist">
          {TABS.map((t) => {
            const Icon = t.icon;
            return (
              <button
                key={t.id}
                type="button"
                role="tab"
                aria-selected={tab === t.id}
                className={tab === t.id ? "active" : ""}
                onClick={() => setTab(t.id)}
              >
                <Icon size={14} />
                {t.label}
              </button>
            );
          })}
        </div>
      </section>

      <main className="shop-content">
        {success && <div className="order-success">{success}</div>}

        {error && tab === "products" && (
          <div className="login-error">{error}</div>
        )}

        {/* ================= PRODUCTS ================= */}
        {tab === "products" && (
          <div key="products" className="tab-panel">
            {busy && <p className="shop-empty">Loading products...</p>}

            {!busy && !error && visible.length === 0 && (
              <p className="shop-empty">No products found.</p>
            )}

            <div className="shop-grid">
              {visible.map((p, i) => {
                const inCart = cart[p.id] || 0;
                const soldOut = !(p.quantity > 0);

                return (
                  <article
                    className="shop-card reveal"
                    style={{ "--i": i }}
                    key={p.id}
                  >
                    <div className="shop-card-art">
                      <span>{p.name?.slice(0, 1).toUpperCase()}</span>
                    </div>

                    <div className="shop-card-body">
                      <h3>{p.name}</h3>

                      <p className="shop-meta">
                        {[p.color, p.size, p.material]
                          .filter(Boolean)
                          .join(" · ")}
                      </p>

                      {p.description && (
                        <p className="shop-desc">{p.description}</p>
                      )}

                      <div className="shop-card-foot">
                        <strong>{price(p.sellingPrice)}</strong>

                        <span className={soldOut ? "out-stock" : "in-stock"}>
                          {soldOut ? "Out of stock" : "In stock"}
                        </span>
                      </div>

                      <button
                        type="button"
                        className="primary-button shop-buy"
                        disabled={soldOut || inCart >= p.quantity}
                        onClick={() => addToCart(p)}
                      >
                        <ShoppingCart size={15} />
                        {inCart > 0 ? `Add more (${inCart} in cart)` : "Buy"}
                      </button>
                    </div>
                  </article>
                );
              })}
            </div>
          </div>
        )}

        {/* ================= FABRICS ================= */}
        {tab === "fabrics" && (
          <div key="fabrics" className="tab-panel">
            <div className="section-intro reveal" style={{ "--i": 0 }}>
              <h2>
                <Sparkles size={18} /> Fabrics in our shop
              </h2>
              <p>
                Choose a fabric you like, then mention it when you order your
                custom clothes.
              </p>
            </div>

            {fabricError && <div className="login-error">{fabricError}</div>}

            {!fabricError && visibleFabrics.length === 0 && (
              <p className="shop-empty">No fabrics found.</p>
            )}

            <div className="fabric-grid">
              {visibleFabrics.map((f, i) => {
                const stock = fabricStock(f);
                const color = swatchColor(f.color);

                return (
                  <article
                    className="fabric-card reveal"
                    style={{ "--i": i }}
                    key={f.id}
                  >
                    <div
                      className="fabric-swatch"
                      style={{ "--swatch": color }}
                    >
                      <span className="fabric-weave" />
                      <span className="fabric-shine" />
                    </div>

                    <div className="fabric-body">
                      <div className="fabric-top">
                        <h3>{f.name}</h3>
                        <span className={stock.cls}>{stock.label}</span>
                      </div>

                      <p className="shop-meta">
                        {[f.material, f.color].filter(Boolean).join(" · ")}
                      </p>

                      {f.note && <p className="shop-desc">{f.note}</p>}

                      <div className="fabric-foot">
                        <span>
                          <Ruler size={13} />{" "}
                          {Number(f.availableMeter || 0).toLocaleString()} m
                          available
                        </span>
                      </div>
                    </div>
                  </article>
                );
              })}
            </div>
          </div>
        )}

        {/* ================= STYLES ================= */}
        {tab === "styles" && (
          <div key="styles" className="tab-panel">
            <div className="section-intro reveal" style={{ "--i": 0 }}>
              <h2>
                <Shirt size={18} /> Styles we make
              </h2>
              <p>
                Pick a style and we will open the order form with it already
                selected.
              </p>
            </div>

            {visibleStyles.length === 0 && (
              <p className="shop-empty">No styles found.</p>
            )}

            <div className="style-grid">
              {visibleStyles.map((s, i) => (
                <article
                  className="style-card reveal"
                  style={{
                    "--i": i,
                    "--from": s.from,
                    "--to": s.to,
                  }}
                  key={s.garment}
                >
                  <div className="style-art">
                    <Shirt size={64} strokeWidth={1.2} />
                    <span className="style-tag">{s.tag}</span>
                  </div>

                  <div className="style-body">
                    <h3>{s.name}</h3>
                    <p>{s.text}</p>

                    <Link
                      to="/my-orders"
                      state={{ garment: s.garment }}
                      className="style-cta"
                    >
                      Order this style <ArrowRight size={14} />
                    </Link>
                  </div>
                </article>
              ))}
            </div>
          </div>
        )}
      </main>

      {cartOpen && (
        <Modal
          title="Your cart"
          description="Review your items and choose how to pay."
          onClose={() => setCartOpen(false)}
        >
          <div className="modal-form">
            {cartLines.length === 0 ? (
              <p className="field-help">Your cart is empty.</p>
            ) : (
              <>
                <div className="cart-lines">
                  {cartLines.map(({ product, qty }) => (
                    <div className="cart-line" key={product.id}>
                      <div>
                        <strong>{product.name}</strong>
                        <div className="shop-meta">
                          {price(product.sellingPrice)} each
                        </div>
                      </div>

                      <div className="cart-qty">
                        <button
                          type="button"
                          className="row-action"
                          onClick={() => changeQty(product, -1)}
                          aria-label="Decrease quantity"
                        >
                          <Minus size={14} />
                        </button>

                        <span>{qty}</span>

                        <button
                          type="button"
                          className="row-action"
                          disabled={qty >= product.quantity}
                          onClick={() => changeQty(product, 1)}
                          aria-label="Increase quantity"
                        >
                          <Plus size={14} />
                        </button>
                      </div>

                      <strong>
                        {price(Number(product.sellingPrice) * qty)}
                      </strong>
                    </div>
                  ))}
                </div>

                <div className="cart-total">
                  <span>Total</span>
                  <strong>{price(cartTotal)}</strong>
                </div>

                <label className="form-field">
                  <span>Payment method</span>
                  <select
                    value={paymentMethod}
                    onChange={(e) => setPaymentMethod(e.target.value)}
                  >
                    {PAYMENT_METHODS.map((m) => (
                      <option key={m.value} value={m.value}>
                        {m.label}
                      </option>
                    ))}
                  </select>
                </label>
              </>
            )}

            {checkoutError && (
              <div className="login-error">{checkoutError}</div>
            )}

            <div className="modal-actions">
              <button
                type="button"
                className="secondary-button"
                onClick={() => setCartOpen(false)}
              >
                Keep shopping
              </button>

              <button
                type="button"
                className="primary-button"
                disabled={paying || cartLines.length === 0}
                onClick={checkout}
              >
                {paying
                  ? "Processing..."
                  : paymentMethod === "CASH"
                    ? "Place order"
                    : `Pay ${price(cartTotal)}`}
              </button>
            </div>
          </div>
        </Modal>
      )}
    </div>
  );
}
