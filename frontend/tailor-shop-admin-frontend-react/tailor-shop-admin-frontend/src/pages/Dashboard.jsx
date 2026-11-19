import { useEffect, useState } from "react";
import {
  ArrowDownRight,
  ArrowRight,
  ArrowUpRight,
  Banknote,
  CalendarDays,
  CircleAlert,
  Clock3,
  Package,
  Plus,
  Scissors,
  ShoppingBag,
  Sparkles,
  TrendingUp,
  Users,
} from "lucide-react";
import { Link } from "react-router-dom";
import api, { getErrorMessage, unwrap } from "../lib/api";
import { dateLabel, money } from "../utils/format";
import { useAuth } from "../context/AuthContext";
import CountUp, { GrowBar } from "../components/CountUp";

function StatCard({ label, value, note, icon: Icon, tone = "sage", trend }) {
  return (
    <article className="stat-card">
      <div className="stat-card-top">
        <span>{label}</span>
        <div className={`stat-icon ${tone}`}>
          <Icon size={18} />
        </div>
      </div>
      <strong className="stat-value">{value}</strong>
      <div className="stat-foot">
        <span>{note}</span>
        {trend && (
          <span className="stat-trend">
            <ArrowUpRight size={13} /> {trend}
          </span>
        )}
      </div>
    </article>
  );
}

function greeting() {
  const hour = new Date().getHours();
  return hour < 12
    ? "Good morning"
    : hour < 18
      ? "Good afternoon"
      : "Good evening";
}

export default function Dashboard() {
  const { can } = useAuth();
  // សិទ្ធិមើលផ្នែកនីមួយៗតាម role
  const showFinance = can("/reports", "read");
  const showOrders = can("/orders", "read");
  const showSales = can("/sales", "read");
  const showStock = can("/inventory", "read");
  const nothingVisible =
    !showFinance && !showOrders && !showSales && !showStock;
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api
      .get("/api/v1/dashboard")
      .then(({ data: response }) => {
        if (active) setData(unwrap(response) || {});
      })
      .catch((err) => {
        if (active) setError(getErrorMessage(err));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const lowStock = data?.lowStockProducts || [];
  const products = data?.topSellingProducts || [];
  const customers = data?.topCustomers || [];
  const outstanding = data?.outstandingPayments || [];
  const maxRevenue = Math.max(
    1,
    ...products.map((product) => Number(product.totalRevenue || 0)),
  );
  const weekday = new Intl.DateTimeFormat("en-US", { weekday: "long" })
    .format(new Date())
    .toUpperCase();

  return (
    <div className="content-stack dashboard-page">
      <div className="dashboard-welcome">
        <div>
          <div className="eyebrow">{weekday} · YOUR BUSINESS AT A GLANCE</div>
          <h1>
            {greeting()}
            <span className="heading-period">.</span>
          </h1>
          <p>Here’s what’s happening at your studio today.</p>
        </div>
        <div className="welcome-actions">
          <div className="today-chip">
            <CalendarDays size={16} />{" "}
            {new Intl.DateTimeFormat("en-US", {
              month: "long",
              day: "numeric",
              year: "numeric",
            }).format(new Date())}
          </div>
          {can("/orders", "create") && (
            <Link to="/orders" className="primary-button">
              <Plus size={17} /> New order
            </Link>
          )}
        </div>
      </div>
      {error && <div className="inline-error">{error}</div>}
      {nothingVisible && (
        <div className="inline-notice">
          <span>
            Your account has limited dashboard access. Use the menu on the left
            to open the pages available to you.
          </span>
        </div>
      )}
      {loading ? (
        <div className="dashboard-loading">
          <span className="spinner" /> Loading your studio overview...
        </div>
      ) : (
        <>
          {showFinance && (
            <div className="stats-grid">
              <StatCard
                label="Today's sales"
                value={<CountUp value={data?.todaySales} format={money} />}
                note="Sales recorded today"
                icon={ShoppingBag}
                tone="lavender"
              />
              <StatCard
                label="Monthly revenue"
                value={<CountUp value={data?.monthlyRevenue} format={money} />}
                note="Revenue this month"
                icon={Banknote}
                tone="mint"
              />
              <StatCard
                label="Monthly expenses"
                value={<CountUp value={data?.monthlyExpense} format={money} />}
                note="Operating costs"
                icon={TrendingUp}
                tone="peach"
              />
              <StatCard
                label="Net profit"
                value={<CountUp value={data?.netProfit} format={money} />}
                note="Current monthly result"
                icon={Sparkles}
                tone="gold"
              />
            </div>
          )}
          <div className="dashboard-grid-main">
            {showSales && (
              <section className="panel performance-panel">
                <div className="panel-heading">
                  <div>
                    <div className="eyebrow">PRODUCT PERFORMANCE</div>
                    <h2>Top selling products</h2>
                  </div>
                  <span className="panel-icon">
                    <TrendingUp size={18} />
                  </span>
                </div>
                {products.length ? (
                  <div className="ranked-bars">
                    {products.slice(0, 5).map((product, index) => (
                      <div
                        className="ranked-bar-row"
                        key={product.id ?? product.name}
                      >
                        <div className="rank-number">0{index + 1}</div>
                        <div className="bar-info">
                          <div className="bar-label">
                            <strong>{product.name}</strong>
                            <span>
                              <CountUp value={product.quantitySold} /> sold
                            </span>
                          </div>
                          <div className="bar-track">
                            <GrowBar
                              percent={Math.max(
                                5,
                                (Number(product.totalRevenue || 0) /
                                  maxRevenue) *
                                  100,
                              )}
                            />
                          </div>
                        </div>
                        <strong className="bar-value">
                          <CountUp
                            value={product.totalRevenue}
                            format={money}
                          />
                        </strong>
                      </div>
                    ))}
                  </div>
                ) : (
                  <div className="panel-empty">
                    <Package size={21} />
                    <strong>No product sales yet</strong>
                    <span>
                      Product performance will appear after sales are recorded.
                    </span>
                  </div>
                )}
                <Link to="/sales" className="panel-link">
                  Go to point of sale <ArrowRight size={15} />
                </Link>
              </section>
            )}
            {showOrders && (
              <section className="panel order-summary-panel">
                <div className="panel-heading">
                  <div>
                    <div className="eyebrow">TAILORING WORKFLOW</div>
                    <h2>Order overview</h2>
                  </div>
                  <span className="panel-icon">
                    <Scissors size={18} />
                  </span>
                </div>
                <div className="order-summary-feature">
                  <div className="order-summary-number">
                    <CountUp value={data?.pendingTailoringOrders} />
                  </div>
                  <span>Orders in progress</span>
                  <div className="order-progress">
                    <GrowBar
                      percent={Math.min(
                        100,
                        (Number(data?.completedTailoringOrders || 0) /
                          Math.max(
                            1,
                            Number(data?.completedTailoringOrders || 0) +
                              Number(data?.pendingTailoringOrders || 0),
                          )) *
                          100,
                      )}
                    />
                  </div>
                  <small>
                    <CountUp value={data?.completedTailoringOrders} /> completed
                    orders
                  </small>
                </div>
                <div className="order-summary-bottom">
                  <div>
                    <span className="mini-status amber" />
                    Delayed orders
                  </div>
                  <strong>
                    <CountUp value={data?.delayedTailoringOrders} />
                  </strong>
                </div>
                <Link to="/orders" className="panel-link">
                  View all orders <ArrowRight size={15} />
                </Link>
              </section>
            )}
          </div>
          <div className="dashboard-grid-bottom">
            {showStock && (
              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <div className="eyebrow">INVENTORY HEALTH</div>
                    <h2>Low stock alerts</h2>
                  </div>
                  <Link to="/inventory" className="subtle-link">
                    Manage stock <ArrowRight size={14} />
                  </Link>
                </div>
                {lowStock.length ? (
                  <div className="compact-list">
                    {lowStock.slice(0, 5).map((item) => (
                      <div className="compact-row" key={item.id}>
                        <div className="item-avatar item-avatar-orange">
                          <Package size={17} />
                        </div>
                        <div className="compact-row-main">
                          <strong>{item.name}</strong>
                          <span>
                            {item.productCode || `Product #${item.id}`}
                          </span>
                        </div>
                        <div className="stock-count">
                          <strong>
                            <CountUp value={item.quantity} />
                          </strong>
                          <span>min. {item.minimumStock}</span>
                        </div>
                        <span className="warning-mark">
                          <CircleAlert size={16} />
                        </span>
                      </div>
                    ))}
                  </div>
                ) : (
                  <div className="panel-empty compact-empty">
                    <Package size={20} />
                    <strong>All clear</strong>
                    <span>No products are currently below minimum stock.</span>
                  </div>
                )}
              </section>
            )}
            {showFinance && (
              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <div className="eyebrow">CUSTOMER LOYALTY</div>
                    <h2>Top customers</h2>
                  </div>
                  <span className="panel-icon">
                    <Users size={18} />
                  </span>
                </div>
                {customers.length ? (
                  <div className="compact-list">
                    {customers.slice(0, 5).map((customer, index) => (
                      <div className="compact-row" key={customer.id}>
                        <div className={`customer-rank rank-${index + 1}`}>
                          {index + 1}
                        </div>
                        <div className="compact-row-main">
                          <strong>{customer.name}</strong>
                          <span>Customer #{customer.id}</span>
                        </div>
                        <strong className="customer-spend">
                          <CountUp value={customer.totalSpent} format={money} />
                        </strong>
                      </div>
                    ))}
                  </div>
                ) : (
                  <div className="panel-empty compact-empty">
                    <Users size={20} />
                    <strong>Build your customer list</strong>
                    <span>Your most valuable customers will appear here.</span>
                  </div>
                )}
              </section>
            )}
            {showFinance && (
              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <div className="eyebrow">FOLLOW UP</div>
                    <h2>Outstanding balances</h2>
                  </div>
                  <span className="panel-icon">
                    <Clock3 size={18} />
                  </span>
                </div>
                {outstanding.length ? (
                  <div className="compact-list">
                    {outstanding.slice(0, 5).map((item) => (
                      <div
                        className="compact-row"
                        key={`${item.referenceType}-${item.id}`}
                      >
                        <div className="item-avatar item-avatar-purple">
                          <Banknote size={16} />
                        </div>
                        <div className="compact-row-main">
                          <strong>
                            {item.referenceType} #{item.referenceId}
                          </strong>
                          <span>Outstanding payment</span>
                        </div>
                        <strong className="balance-value">
                          <CountUp value={item.amount} format={money} />
                        </strong>
                      </div>
                    ))}
                  </div>
                ) : (
                  <div className="panel-empty compact-empty">
                    <Sparkles size={20} />
                    <strong>No balances to chase</strong>
                    <span>Outstanding payments will be listed here.</span>
                  </div>
                )}
              </section>
            )}
          </div>
          <div className="dashboard-quick-actions">
            <div className="quick-action-copy">
              <span className="eyebrow">KEEP THINGS MOVING</span>
              <strong>What would you like to do next?</strong>
              <span>Jump straight into the most common studio tasks.</span>
            </div>
            {can("/orders", "create") && (
              <Link to="/orders">
                <span className="quick-action-icon mint">
                  <Scissors size={18} />
                </span>
                <span>
                  <strong>Create an order</strong>
                  <small>Start a new tailoring job</small>
                </span>
                <ArrowRight size={16} />
              </Link>
            )}
            {can("/customers", "create") && (
              <Link to="/customers">
                <span className="quick-action-icon lilac">
                  <Users size={18} />
                </span>
                <span>
                  <strong>Add a customer</strong>
                  <small>Save a new customer profile</small>
                </span>
                <ArrowRight size={16} />
              </Link>
            )}
            {can("/sales", "create") && (
              <Link to="/sales">
                <span className="quick-action-icon peach">
                  <ShoppingBag size={18} />
                </span>
                <span>
                  <strong>Make a sale</strong>
                  <small>Open the point of sale</small>
                </span>
                <ArrowRight size={16} />
              </Link>
            )}
          </div>
        </>
      )}
    </div>
  );
}
