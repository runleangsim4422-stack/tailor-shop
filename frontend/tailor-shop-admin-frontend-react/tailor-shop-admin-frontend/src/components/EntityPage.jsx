import { useEffect, useMemo, useState } from "react";
import {
  ArrowDownUp,
  ChevronLeft,
  ChevronRight,
  Edit2,
  Plus,
  Search,
  Trash2,
  X,
} from "lucide-react";
import { useLocation } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import api, { getErrorMessage, unwrap } from "../lib/api";
import Modal from "./Modal";
import { dateLabel, money, titleCase, toLocalDateTime } from "../utils/format";

function rowsFrom(result) {
  if (Array.isArray(result))
    return {
      rows: result,
      page: 0,
      totalPages: 1,
      totalElements: result.length,
    };
  if (Array.isArray(result?.data))
    return {
      rows: result.data,
      page: result.page ?? 0,
      totalPages: result.totalPages ?? 1,
      totalElements: result.totalElements ?? result.data.length,
    };
  return { rows: [], page: 0, totalPages: 1, totalElements: 0 };
}

function Field({ field, value, onChange, options = [], isEdit = false }) {
  const type = field.type || "text";
  const normalizedValue =
    type === "select" && typeof value === "boolean"
      ? String(value)
      : (value ?? "");
  const common = {
    id: field.name,
    name: field.name,
    value: normalizedValue,
    required: Boolean(field.required),
    onChange: (event) => onChange(field.name, event.target.value),
    placeholder: field.placeholder || `Enter ${field.label.toLowerCase()}`,
  };
  if (type === "textarea") return <textarea {...common} rows="3" />;
  if (type === "select" || type === "foreign")
    return (
      <select {...common}>
        <option value="">Select {field.label.toLowerCase()}</option>
        {(field.options || options).map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
    );
  return (
    <input
      {...common}
      type={type === "datetime-local" ? "datetime-local" : type}
      min={field.min}
      step={field.step || (type === "number" ? "any" : undefined)}
      readOnly={isEdit && field.readOnlyOnEdit}
    />
  );
}

function statusClass(value) {
  const status = String(value ?? "").toLowerCase();
  if (["active", "paid", "completed", "delivered", "received"].includes(status))
    return "status-positive";
  if (
    [
      "pending",
      "partially_paid",
      "measurement_taken",
      "cutting",
      "sewing",
      "fitting",
      "adjustment",
      "high",
      "urgent",
    ].includes(status)
  )
    return "status-warning";
  if (["inactive", "cancelled", "discontinued", "unpaid"].includes(status))
    return "status-muted";
  return "status-neutral";
}

export default function EntityPage({ config, extraActions, canDelete = true }) {
  // សិទ្ធិតាម role: បន្ថែម / កែ / លុប
  const { can } = useAuth();
  const { pathname } = useLocation();
  const allowCreate = config.canCreate !== false && can(pathname, "create");
  const allowEdit = config.canEdit !== false && can(pathname, "update");
  const allowDelete =
    config.canDelete !== false && canDelete && can(pathname, "delete");
  const [rows, setRows] = useState([]);
  const [busy, setBusy] = useState(true);
  const [error, setError] = useState("");
  const [keyword, setKeyword] = useState("");
  const [status, setStatus] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState({});
  const [fieldOptions, setFieldOptions] = useState({});
  const [lookupMaps, setLookupMaps] = useState({});
  const [saving, setSaving] = useState(false);
  const [notice, setNotice] = useState("");
  const [formError, setFormError] = useState("");

  const load = async (currentPage = page) => {
    setBusy(true);
    setError("");
    try {
      const params = { page: currentPage, size: 10 };
      if (keyword.trim()) params.keyword = keyword.trim();
      if (status) params.status = status;
      const response = await api.get(config.endpoint, { params });
      const result = rowsFrom(unwrap(response.data));
      setRows(result.rows);
      setPage(result.page);
      setTotalPages(Math.max(1, result.totalPages));
      setTotalElements(result.totalElements);
    } catch (err) {
      setError(getErrorMessage(err));
      setRows([]);
    } finally {
      setBusy(false);
    }
  };

  useEffect(() => {
    load(0);
  }, [config.endpoint]);
  useEffect(() => {
    const timer = setTimeout(() => load(0), 300);
    return () => clearTimeout(timer);
  }, [keyword, status]);

  useEffect(() => {
    let alive = true;
    const foreignFields = (config.fields || []).filter(
      (field) => field.type === "foreign" && field.endpoint,
    );
    const lookupColumns = (config.columns || []).filter(
      (column) => column.type === "lookup" && column.endpoint,
    );
    const loadItems = async (endpoint) => {
      const response = await api.get(endpoint, {
        params: { page: 0, size: 200 },
      });
      const raw = unwrap(response.data);
      return Array.isArray(raw) ? raw : raw?.data || [];
    };
    Promise.all([
      ...foreignFields.map(async (field) => {
        try {
          const items = await loadItems(field.endpoint);
          return [
            "field",
            field.name,
            items.map((item) => ({
              value: item[field.valueKey || "id"],
              label: item[field.labelKey || "name"] || `#${item.id}`,
            })),
          ];
        } catch {
          return ["field", field.name, []];
        }
      }),
      ...lookupColumns.map(async (column) => {
        try {
          const items = await loadItems(column.endpoint);
          return [
            "lookup",
            column.endpoint,
            Object.fromEntries(
              items.map((item) => [
                String(item.id),
                item[column.lookupKey || "name"] || `#${item.id}`,
              ]),
            ),
          ];
        } catch {
          return ["lookup", column.endpoint, {}];
        }
      }),
    ]).then((results) => {
      if (!alive) return;
      setFieldOptions(
        Object.fromEntries(
          results
            .filter(([kind]) => kind === "field")
            .map(([, key, value]) => [key, value]),
        ),
      );
      setLookupMaps(
        Object.fromEntries(
          results
            .filter(([kind]) => kind === "lookup")
            .map(([, key, value]) => [key, value]),
        ),
      );
    });
    return () => {
      alive = false;
    };
  }, [config.endpoint]);

  const visibleFields = useMemo(
    () =>
      (config.fields || []).filter((field) =>
        editing ? !field.createOnly && !field.hideOnEdit : !field.hideOnCreate,
      ),
    [config.fields, editing],
  );

  function openCreate() {
    setEditing(null);
    setFormError("");
    const pad = (n) => String(n).padStart(2, "0");
    const localInput = (date) =>
      `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
    const defaultFor = (field) => {
      if (field.defaultValue !== undefined) return field.defaultValue;
      if (field.type === "datetime-local") {
        const date = new Date();
        // FIX: ប្រើ defaultDays (ឧ. +7 ថ្ងៃ) ដើម្បីកុំឱ្យ deadline ជាអតីតកាល
        date.setDate(date.getDate() + (field.defaultDays ?? 0));
        return localInput(date);
      }
      return "";
    };
    setForm(
      Object.fromEntries(
        (config.fields || [])
          .filter((field) => !field.hideOnCreate)
          .map((field) => [field.name, defaultFor(field)]),
      ),
    );
    setModalOpen(true);
  }
  function openEdit(item) {
    setEditing(item);
    setFormError("");
    const initial = Object.fromEntries(
      (config.fields || [])
        .filter((field) => !field.createOnly && !field.hideOnEdit)
        .map((field) => {
          let value = item[field.name] ?? "";
          if (field.type === "datetime-local") value = toLocalDateTime(value);
          return [field.name, value];
        }),
    );
    setForm(initial);
    setModalOpen(true);
  }

  async function save(event) {
    event.preventDefault();
    setSaving(true);
    setNotice("");
    setFormError("");
    try {
      const allowed = new Set(
        editing
          ? config.updateFields || visibleFields.map((field) => field.name)
          : config.createFields || visibleFields.map((field) => field.name),
      );
      const payload = {};
      for (const field of config.fields || []) {
        if (!allowed.has(field.name)) continue;
        let value = form[field.name];
        if (value === "" || value === undefined) value = null;
        if (field.type === "number" || field.type === "foreign")
          value = value === null ? null : Number(value);
        if (field.name === "active" && value !== null)
          value = value === true || value === "true";
        if (field.type === "datetime-local")
          value = value ? new Date(value).toISOString() : null;
        if (value !== null) payload[field.name] = value;
      }
      if (config.beforeSave)
        Object.assign(payload, config.beforeSave(payload, editing));
      if (editing) await api.put(`${config.endpoint}/${editing.id}`, payload);
      else await api.post(config.endpoint, payload);
      setModalOpen(false);
      setNotice(
        `${config.singular} ${editing ? "updated" : "created"} successfully.`,
      );
      await load(page);
    } catch (err) {
      setFormError(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  async function remove(item) {
    const ok = window.confirm(
      `Delete ${item.name || item.fullName || item.id}? This action cannot be undone.`,
    );
    if (!ok) return;
    try {
      await api.delete(`${config.endpoint}/${item.id}`);
      setNotice(`${config.singular} deleted.`);
      await load(page);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  function cellValue(item, column) {
    if (column.source) {
      const online = String(item[column.key] || "").startsWith("Online order");
      return (
        <span className={online ? "online-tag" : "walkin-tag"}>
          {online ? "Online" : "Walk-in"}
        </span>
      );
    }
    const raw = item[column.key];
    if (raw === null || raw === undefined || raw === "") return "—";
    if (column.type === "money") return money(raw);
    if (column.type === "date") return dateLabel(raw);
    if (column.type === "number") return Number(raw).toLocaleString();
    if (column.type === "array")
      return Array.isArray(raw) ? raw.join(", ") : raw;
    if (column.type === "lookup")
      return lookupMaps[column.endpoint]?.[String(raw)] || raw;
    if (column.badge)
      return (
        <span className={`status-pill ${statusClass(raw)}`}>
          {titleCase(raw)}
        </span>
      );
    return `${raw}${column.suffix || ""}`;
  }

  const statuses = [
    ...new Set(
      rows
        .map((row) => row.status || row.purchaseStatus || row.paymentStatus)
        .filter(Boolean),
    ),
  ];

  return (
    <div className="content-stack">
      <div className="page-heading-row">
        <div>
          <div className="eyebrow">MANAGEMENT</div>
          <h1>{config.title}</h1>
          <p>{config.description}</p>
        </div>
        <div className="heading-actions">
          {allowCreate && (
            <button className="primary-button" onClick={openCreate}>
              <Plus size={17} /> Add {config.singular}
            </button>
          )}
        </div>
      </div>
      {notice && (
        <div className="inline-notice">
          <span>{notice}</span>
          <button onClick={() => setNotice("")} aria-label="Dismiss">
            <X size={15} />
          </button>
        </div>
      )}
      {error && (
        <div className="inline-error">
          <span>{error}</span>
          <button onClick={() => setError("")} aria-label="Dismiss">
            <X size={15} />
          </button>
        </div>
      )}
      <section className="panel table-panel">
        <div className="table-toolbar">
          <div className="table-toolbar-title">
            <h2>All {config.title.toLowerCase()}</h2>
            <span className="count-chip">{totalElements}</span>
          </div>
          <div className="table-filters">
            <label className="search-field">
              <Search size={16} />
              <input
                value={keyword}
                onChange={(event) => setKeyword(event.target.value)}
                placeholder={`Search ${config.title.toLowerCase()}...`}
              />
            </label>
            <label className="filter-select">
              <ArrowDownUp size={15} />
              <select
                value={status}
                onChange={(event) => setStatus(event.target.value)}
              >
                <option value="">All statuses</option>
                {statuses.map((value) => (
                  <option key={value} value={value}>
                    {titleCase(value)}
                  </option>
                ))}
              </select>
            </label>
          </div>
        </div>
        <div className="table-scroll">
          <table className="data-table">
            <thead>
              <tr>
                {config.columns.map((column) => (
                  <th key={column.key} style={{ width: column.width }}>
                    {column.label}
                  </th>
                ))}
                <th className="action-heading">Actions</th>
              </tr>
            </thead>
            <tbody>
              {busy ? (
                <tr>
                  <td colSpan={config.columns.length + 1}>
                    <div className="table-state">
                      <span className="spinner" /> Loading records...
                    </div>
                  </td>
                </tr>
              ) : rows.length === 0 ? (
                <tr>
                  <td colSpan={config.columns.length + 1}>
                    <div className="empty-state">
                      <div className="empty-icon">⌁</div>
                      <strong>No records found</strong>
                      <span>
                        Try changing your search or add a new{" "}
                        {config.singular.toLowerCase()}.
                      </span>
                    </div>
                  </td>
                </tr>
              ) : (
                rows.map((item) => (
                  <tr key={item.id}>
                    {config.columns.map((column) => (
                      <td key={column.key}>
                        {column.key === "name" || column.key === "fullName" ? (
                          <span className="primary-cell">
                            {cellValue(item, column)}
                          </span>
                        ) : (
                          cellValue(item, column)
                        )}
                      </td>
                    ))}
                    <td>
                      <div className="row-actions">
                        {extraActions?.(item, () => load(page))}
                        {allowEdit && (
                          <button
                            className="row-action"
                            title="Edit"
                            onClick={() => openEdit(item)}
                          >
                            <Edit2 size={15} />
                          </button>
                        )}
                        {allowDelete && (
                          <button
                            className="row-action danger-action"
                            title="Delete"
                            onClick={() => remove(item)}
                          >
                            <Trash2 size={15} />
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
        <div className="table-pagination">
          <span>
            Showing{" "}
            <strong>
              {rows.length ? page * 10 + 1 : 0}–{page * 10 + rows.length}
            </strong>{" "}
            of <strong>{totalElements}</strong>
          </span>
          <div className="pagination-controls">
            <button
              className="page-button"
              disabled={page <= 0}
              onClick={() => load(page - 1)}
              aria-label="Previous page"
            >
              <ChevronLeft size={16} />
            </button>
            <span>
              Page {page + 1} of {totalPages}
            </span>
            <button
              className="page-button"
              disabled={page + 1 >= totalPages}
              onClick={() => load(page + 1)}
              aria-label="Next page"
            >
              <ChevronRight size={16} />
            </button>
          </div>
        </div>
      </section>
      {modalOpen && (
        <Modal
          title={`${editing ? "Edit" : "Add"} ${config.singular}`}
          description={
            editing
              ? `Update the details for this ${config.singular.toLowerCase()}.`
              : `Enter the information to create a new ${config.singular.toLowerCase()}.`
          }
          onClose={() => setModalOpen(false)}
          size="large"
        >
          <form className="modal-form" onSubmit={save}>
            {formError && (
              <div className="inline-error" role="alert">
                <span>{formError}</span>
                <button
                  type="button"
                  onClick={() => setFormError("")}
                  aria-label="Dismiss"
                >
                  <X size={15} />
                </button>
              </div>
            )}
            <div className="form-grid">
              {visibleFields.map((field) => (
                <label
                  key={field.name}
                  className={`form-field ${field.wide || field.type === "textarea" ? "field-wide" : ""}`}
                >
                  <span>
                    {field.label}
                    {field.required && <i> *</i>}
                  </span>
                  <Field
                    field={field}
                    value={form[field.name]}
                    options={fieldOptions[field.name] || []}
                    onChange={(name, value) =>
                      setForm((current) => ({ ...current, [name]: value }))
                    }
                    isEdit={Boolean(editing)}
                  />
                </label>
              ))}
            </div>
            <div className="modal-actions">
              <button
                type="button"
                className="secondary-button"
                onClick={() => setModalOpen(false)}
              >
                Cancel
              </button>
              <button
                type="submit"
                className="primary-button"
                disabled={saving}
              >
                {saving ? (
                  <span className="button-spinner" />
                ) : (
                  <Plus size={16} />
                )}
                {saving
                  ? "Saving..."
                  : editing
                    ? "Save changes"
                    : `Create ${config.singular}`}
              </button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
}
