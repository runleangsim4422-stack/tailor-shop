import { useEffect, useState } from "react";
import { Plus, Ruler } from "lucide-react";
import api, { getErrorMessage, unwrap } from "../lib/api";
import Modal from "../components/Modal";
import { useAuth } from "../context/AuthContext";
import { dateLabel } from "../utils/format";

function listRows(payload) {
  const value = unwrap(payload);
  return Array.isArray(value) ? value : value?.data || [];
}
// Keep this list aligned with every measurement property in MeasurementCreateDto.
const sizeFields = [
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

export default function Measurements() {
  const { can } = useAuth();
  const [customers, setCustomers] = useState([]);
  const [customerId, setCustomerId] = useState("");
  const [records, setRecords] = useState([]);
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({
    measurementName: "Standard measurements",
  });
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  useEffect(() => {
    api
      .get("/api/v1/customers", { params: { page: 0, size: 200 } })
      .then(({ data }) => {
        const list = listRows(data);
        setCustomers(list);
        if (list[0]) setCustomerId(String(list[0].id));
      })
      .catch((err) => setError(getErrorMessage(err)));
  }, []);
  useEffect(() => {
    if (!customerId) {
      setRecords([]);
      return;
    }
    api
      .get(`/api/v1/measurements/customer/${customerId}`)
      .then(({ data }) => setRecords(listRows(data)))
      .catch((err) => setError(getErrorMessage(err)));
  }, [customerId]);

  async function save(event) {
    event.preventDefault();
    setSaving(true);
    setError("");
    const payload = {
      customerId: Number(customerId),
      measurementName: form.measurementName || "Standard measurements",
      note: form.note || null,
    };
    sizeFields.forEach(([key]) => {
      if (form[key] !== "" && form[key] !== undefined)
        payload[key] = Number(form[key]);
    });
    try {
      await api.post("/api/v1/measurements", payload);
      setNotice("Measurement record saved.");
      setOpen(false);
      setForm({ measurementName: "Standard measurements" });
      const { data } = await api.get(
        `/api/v1/measurements/customer/${customerId}`,
      );
      setRecords(listRows(data));
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  const selected = customers.find(
    (customer) => String(customer.id) === customerId,
  );
  return (
    <div className="content-stack">
      <div className="page-heading-row">
        <div>
          <div className="eyebrow">FIT & CRAFT</div>
          <h1>Measurements</h1>
          <p>
            Keep a history of customer sizing details for consistent fittings.
          </p>
        </div>
        {can("/measurements", "create") && (
          <button
            className="primary-button"
            onClick={() => setOpen(true)}
            disabled={!customerId}
          >
            <Plus size={17} /> New measurement
          </button>
        )}
      </div>
      {error && (
        <div className="inline-error">
          <span>{error}</span>
          <button onClick={() => setError("")}>×</button>
        </div>
      )}
      {notice && (
        <div className="inline-notice">
          <span>{notice}</span>
          <button onClick={() => setNotice("")}>×</button>
        </div>
      )}
      <section className="panel measurement-toolbar">
        <div className="measurement-customer">
          <div className="measurement-avatar">
            <Ruler size={19} />
          </div>
          <div>
            <small>SELECTED CUSTOMER</small>
            <strong>{selected?.name || "Choose a customer"}</strong>
            <span>{selected?.phone || "Customer sizing records"}</span>
          </div>
        </div>
        <label className="form-field">
          <span>Customer</span>
          <select
            value={customerId}
            onChange={(event) => setCustomerId(event.target.value)}
          >
            <option value="">Select customer</option>
            {customers.map((customer) => (
              <option key={customer.id} value={customer.id}>
                {customer.name} · {customer.phone}
              </option>
            ))}
          </select>
        </label>
      </section>
      <section className="panel measurements-panel">
        <div className="panel-heading">
          <div>
            <div className="eyebrow">CUSTOMER RECORD</div>
            <h2>Measurement history</h2>
          </div>
          <span className="count-chip">{records.length} records</span>
        </div>
        {records.length ? (
          <div className="measurement-records">
            {records
              .slice()
              .reverse()
              .map((record) => (
                <article className="measurement-record" key={record.id}>
                  <div className="measurement-record-head">
                    <div>
                      <strong>
                        {record.measurementName || `Measurement #${record.id}`}
                      </strong>
                      <span>Saved {dateLabel(record.createdAt)}</span>
                    </div>
                    <span className="record-tag">Version {record.id}</span>
                  </div>
                  <div className="measurement-values">
                    {sizeFields.map(
                      ([key, label]) =>
                        record[key] !== null &&
                        record[key] !== undefined && (
                          <div key={key}>
                            <span>{label}</span>
                            <strong>
                              {record[key]} <small>cm</small>
                            </strong>
                          </div>
                        ),
                    )}
                  </div>
                  {record.note && (
                    <p className="measurement-note">{record.note}</p>
                  )}
                </article>
              ))}
          </div>
        ) : (
          <div className="panel-empty">
            <Ruler size={23} />
            <strong>No measurements recorded</strong>
            <span>
              Select a customer and create their first measurement record.
            </span>
          </div>
        )}
      </section>
      {open && (
        <Modal
          title="New measurement record"
          description={`Add a new sizing record for ${selected?.name || "this customer"}.`}
          onClose={() => setOpen(false)}
          size="large"
        >
          <form className="modal-form" onSubmit={save}>
            <div className="form-grid">
              <label className="form-field field-wide">
                <span>Measurement name</span>
                <input
                  value={form.measurementName}
                  required
                  onChange={(event) =>
                    setForm((current) => ({
                      ...current,
                      measurementName: event.target.value,
                    }))
                  }
                />
              </label>
              {sizeFields.map(([key, label]) => (
                <label className="form-field" key={key}>
                  <span>
                    {label} <small>cm</small>
                  </span>
                  <input
                    type="number"
                    min="0"
                    step="0.1"
                    value={form[key] || ""}
                    onChange={(event) =>
                      setForm((current) => ({
                        ...current,
                        [key]: event.target.value,
                      }))
                    }
                  />
                </label>
              ))}
              <label className="form-field field-wide">
                <span>Notes</span>
                <textarea
                  rows="2"
                  value={form.note || ""}
                  onChange={(event) =>
                    setForm((current) => ({
                      ...current,
                      note: event.target.value,
                    }))
                  }
                />
              </label>
            </div>
            <div className="modal-actions">
              <button
                type="button"
                className="secondary-button"
                onClick={() => setOpen(false)}
              >
                Cancel
              </button>
              <button
                type="submit"
                className="primary-button"
                disabled={saving}
              >
                {saving ? "Saving..." : "Save measurements"}
              </button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
}
