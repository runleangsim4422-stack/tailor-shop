import { useEffect, useMemo, useState } from "react";
import { Banknote, Eye, Trash2, UserRoundPlus } from "lucide-react"; // NEW: Trash2
import EntityPage from "../components/EntityPage";
import { useAuth } from "../context/AuthContext";
import Modal from "../components/Modal";
import api, { getErrorMessage, unwrap } from "../lib/api";
import { orderConfig, orderStatusesOptions } from "../config/modules";
import { money } from "../utils/format";

function rowsFrom(payload) {
  const value = unwrap(payload);
  return Array.isArray(value) ? value : value?.data || [];
}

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

export default function Orders() {
  const { can } = useAuth();
  const [message, setMessage] = useState("");
  const [dialog, setDialog] = useState(null);
  const [tailorId, setTailorId] = useState("");
  const [paymentAmount, setPaymentAmount] = useState("");
  const [staff, setStaff] = useState([]);
  const [staffLoading, setStaffLoading] = useState(false);
  const [staffError, setStaffError] = useState("");
  const [saving, setSaving] = useState(false);
  const [detail, setDetail] = useState(null);

  // Load the customer (name, phone, email) and the measurements for one order.
  async function openDetail(order) {
    setDetail({ order, loading: true });
    try {
      const [customerRes, measurementRes] = await Promise.all([
        order.customerId
          ? api.get(`/api/v1/customers/${order.customerId}`)
          : null,
        order.measurementId
          ? api.get(`/api/v1/measurements/${order.measurementId}`)
          : null,
      ]);
      setDetail({
        order,
        customer: customerRes ? unwrap(customerRes.data) : null,
        measurement: measurementRes ? unwrap(measurementRes.data) : null,
      });
    } catch (error) {
      setDetail({ order, error: getErrorMessage(error) });
    }
  }

  useEffect(() => {
    let active = true;
    setStaffLoading(true);
    api
      .get("/api/v1/users", { params: { page: 0, size: 200 } })
      .then(({ data }) => {
        if (active) setStaff(rowsFrom(data));
      })
      .catch((error) => {
        if (active) setStaffError(getErrorMessage(error));
      })
      .finally(() => {
        if (active) setStaffLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const tailorOptions = useMemo(() => {
    const activeStaff = staff.filter((person) => person.active !== false);
    const tailorStaff = activeStaff.filter((person) =>
      (person.roles || []).some((role) =>
        String(role).toUpperCase().includes("TAILOR"),
      ),
    );
    return tailorStaff.length ? tailorStaff : activeStaff;
  }, [staff]);

  async function changeStatus(order, nextStatus, reload) {
    if (!nextStatus || nextStatus === order.status) return;
    try {
      await api.patch(`/api/v1/orders/${order.id}/status`, {
        newStatus: nextStatus,
        note: "Updated from Tailor Studio workspace",
      });
      setMessage(`Order ${order.orderNumber} status updated.`);
      reload();
    } catch (error) {
      setMessage(getErrorMessage(error));
    }
  }

  async function assignTailor() {
    if (!tailorId || !dialog) return;
    setSaving(true);
    try {
      await api.patch(`/api/v1/orders/${dialog.order.id}/assign-tailor`, null, {
        params: { tailorId: Number(tailorId) },
      });
      setMessage(`Tailor assigned to ${dialog.order.orderNumber}.`);
      dialog.reload?.();
      setDialog(null);
    } catch (error) {
      setMessage(getErrorMessage(error));
    } finally {
      setSaving(false);
    }
  }

  async function addOrderPayment() {
    const amount = Number(paymentAmount);
    if (!dialog || !Number.isFinite(amount) || amount <= 0) return;
    setSaving(true);
    try {
      // This endpoint expects a JSON BigDecimal value in the request body, not an object.
      await api.post(`/api/v1/orders/${dialog.order.id}/payment`, amount);
      setMessage(
        `Payment of ${money(amount)} added to ${dialog.order.orderNumber}.`,
      );
      dialog.reload?.();
      setDialog(null);
      setPaymentAmount("");
    } catch (error) {
      setMessage(getErrorMessage(error));
    } finally {
      setSaving(false);
    }
  }

  // NEW: delete an order (backend allows ADMIN and MANAGER only)
  async function deleteOrder() {
    if (!dialog) return;
    setSaving(true);
    try {
      const res = await api.delete(`/api/v1/orders/${dialog.order.id}`);
      unwrap(res.data);
      setMessage(`Order ${dialog.order.orderNumber} deleted.`);
      dialog.reload?.();
      setDialog(null);
    } catch (error) {
      setMessage(getErrorMessage(error));
      setDialog(null);
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="content-stack">
      {message && (
        <div className="inline-notice">
          <span>{message}</span>
          <button onClick={() => setMessage("")} aria-label="Dismiss">
            ×
          </button>
        </div>
      )}
      <EntityPage
        config={orderConfig}
        extraActions={(order, reload) => (
          <>
            <button
              className="row-action"
              title="View customer and measurements"
              onClick={() => openDetail(order)}
            >
              <Eye size={15} />
            </button>
            {can("/orders", "status") && (
              <select
                className="inline-status-select"
                aria-label={`Change status for ${order.orderNumber}`}
                value={order.status || ""}
                onChange={(event) =>
                  changeStatus(order, event.target.value, reload)
                }
              >
                {orderStatusesOptions.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
            )}
            {can("/orders", "assign") && (
              <button
                className="row-action"
                title="Assign tailor"
                onClick={() => {
                  setTailorId(order.tailorId ? String(order.tailorId) : "");
                  setDialog({ type: "assign", order, reload });
                }}
              >
                <UserRoundPlus size={15} />
              </button>
            )}
            {can("/orders", "payment") &&
              Number(order.remainingAmount || 0) > 0 && (
                <button
                  className="row-action"
                  title="Add order payment"
                  onClick={() => {
                    setPaymentAmount(String(order.remainingAmount));
                    setDialog({ type: "payment", order, reload });
                  }}
                >
                  <Banknote size={15} />
                </button>
              )}
            {/* NEW: delete button, shown only when the role has "delete" */}
            {can("/orders", "delete") && (
              <button
                className="row-action"
                title="Delete order"
                onClick={() => setDialog({ type: "delete", order, reload })}
              >
                <Trash2 size={15} />
              </button>
            )}
          </>
        )}
      />

      {dialog?.type === "assign" && (
        <Modal
          title="Assign a tailor"
          description={`Choose the team member responsible for ${dialog.order.orderNumber}.`}
          onClose={() => setDialog(null)}
        >
          <div className="modal-form">
            {staff.length ? (
              <label className="form-field">
                <span>Tailor</span>
                <select
                  value={tailorId}
                  onChange={(event) => setTailorId(event.target.value)}
                  required
                >
                  <option value="">Choose a team member</option>
                  {tailorOptions.map((person) => (
                    <option key={person.id} value={person.id}>
                      {person.fullName} ·{" "}
                      {person.roles?.length
                        ? person.roles.join(", ")
                        : `User #${person.id}`}
                    </option>
                  ))}
                </select>
              </label>
            ) : (
              <>
                <label className="form-field">
                  <span>Tailor user ID</span>
                  <input
                    type="number"
                    min="1"
                    value={tailorId}
                    onChange={(event) => setTailorId(event.target.value)}
                    placeholder="Enter a staff user ID"
                  />
                </label>
                {staffError && (
                  <p className="field-help">
                    Could not load team members ({staffError}). You can enter
                    the tailor's user ID instead.
                  </p>
                )}
              </>
            )}
            {staffLoading && (
              <p className="field-help">Loading team members…</p>
            )}
            <div className="modal-actions">
              <button
                className="secondary-button"
                onClick={() => setDialog(null)}
              >
                Cancel
              </button>
              <button
                className="primary-button"
                disabled={saving || !tailorId}
                onClick={assignTailor}
              >
                {saving ? "Assigning…" : "Assign tailor"}
              </button>
            </div>
          </div>
        </Modal>
      )}

      {dialog?.type === "payment" && (
        <Modal
          title="Add order payment"
          description={`${dialog.order.orderNumber} · Remaining ${money(dialog.order.remainingAmount)}`}
          onClose={() => setDialog(null)}
        >
          <div className="modal-form">
            <label className="form-field">
              <span>Payment amount</span>
              <input
                type="number"
                min="0.01"
                max={Number(dialog.order.remainingAmount)}
                step="0.01"
                value={paymentAmount}
                onChange={(event) => setPaymentAmount(event.target.value)}
                required
              />
            </label>
            <div className="modal-actions">
              <button
                className="secondary-button"
                onClick={() => setDialog(null)}
              >
                Cancel
              </button>
              <button
                className="primary-button"
                disabled={
                  saving ||
                  !(Number(paymentAmount) > 0) ||
                  Number(paymentAmount) > Number(dialog.order.remainingAmount)
                }
                onClick={addOrderPayment}
              >
                {saving ? "Saving payment…" : "Add payment"}
              </button>
            </div>
          </div>
        </Modal>
      )}

      {/* NEW: delete confirmation */}
      {dialog?.type === "delete" && (
        <Modal
          title="Delete order"
          description={`Delete ${dialog.order.orderNumber}? Its payments and status history will also be deleted. This cannot be undone.`}
          onClose={() => setDialog(null)}
        >
          <div className="modal-form">
            <div className="modal-actions">
              <button
                className="secondary-button"
                onClick={() => setDialog(null)}
              >
                Cancel
              </button>
              <button
                className="primary-button"
                disabled={saving}
                onClick={deleteOrder}
              >
                {saving ? "Deleting…" : "Delete order"}
              </button>
            </div>
          </div>
        </Modal>
      )}

      {detail && (
        <Modal
          title={`Order ${detail.order.orderNumber}`}
          description="Customer details, order details and measurements."
          size="large"
          onClose={() => setDetail(null)}
        >
          <div className="detail-body">
            {detail.loading && <p className="field-help">Loading…</p>}
            {detail.error && <p className="field-help">{detail.error}</p>}

            {!detail.loading && !detail.error && (
              <>
                <h3 className="detail-title">Customer</h3>
                <dl className="detail-grid">
                  <div>
                    <dt>Full name</dt>
                    <dd>
                      {detail.customer?.name ||
                        detail.order.customerName ||
                        "—"}
                    </dd>
                  </div>
                  <div>
                    <dt>Phone</dt>
                    <dd>{detail.customer?.phone || "—"}</dd>
                  </div>
                  <div>
                    <dt>Email</dt>
                    <dd>{detail.customer?.email || "—"}</dd>
                  </div>
                </dl>

                <h3 className="detail-title">Order</h3>
                <dl className="detail-grid">
                  <div>
                    <dt>Garment</dt>
                    <dd>
                      {detail.order.garmentType} × {detail.order.quantity}
                    </dd>
                  </div>
                  <div>
                    <dt>Color / fabric</dt>
                    <dd>{detail.order.color || "—"}</dd>
                  </div>
                  <div>
                    <dt>Style</dt>
                    <dd>{detail.order.style || "—"}</dd>
                  </div>
                  <div>
                    <dt>Due date</dt>
                    <dd>
                      {detail.order.deadline
                        ? new Date(detail.order.deadline).toLocaleDateString()
                        : "—"}
                    </dd>
                  </div>
                  <div className="detail-wide">
                    <dt>Description</dt>
                    <dd>{detail.order.description || "—"}</dd>
                  </div>
                  <div className="detail-wide">
                    <dt>Note</dt>
                    <dd>{detail.order.note || "—"}</dd>
                  </div>
                </dl>

                <h3 className="detail-title">Measurements (cm)</h3>
                {detail.measurement ? (
                  <dl className="detail-grid detail-measure">
                    {MEASUREMENT_FIELDS.filter(
                      ([key]) =>
                        detail.measurement[key] !== null &&
                        detail.measurement[key] !== undefined,
                    ).map(([key, label]) => (
                      <div key={key}>
                        <dt>{label}</dt>
                        <dd>{Number(detail.measurement[key])}</dd>
                      </div>
                    ))}
                  </dl>
                ) : (
                  <p className="field-help">
                    No measurements entered. The customer will be measured at
                    the shop.
                  </p>
                )}
              </>
            )}
          </div>
        </Modal>
      )}
    </div>
  );
}
