import { useEffect, useState } from "react";

import api from "../lib/api";

function pageRows(payload) {
  const body =
    payload &&
    typeof payload === "object" &&
    Object.prototype.hasOwnProperty.call(payload, "data") &&
    (Object.prototype.hasOwnProperty.call(payload, "success") ||
      Object.prototype.hasOwnProperty.call(payload, "timestamp"))
      ? payload.data
      : payload;

  if (Array.isArray(body)) return body;
  if (Array.isArray(body?.data)) return body.data;
  if (Array.isArray(body?.content)) return body.content;
  if (Array.isArray(body?.items)) return body.items;
  return [];
}

export default function SellerManagement() {
  const [sellers, setSellers] = useState([]);

  const [loading, setLoading] = useState(false);

  const [form, setForm] = useState({
    fullName: "",

    email: "",

    phone: "",

    password: "",
  });

  async function loadSellers() {
    setLoading(true);

    try {
      const { data } = await api.get("/api/v1/users");

      const result = pageRows(data);

      setSellers(result.filter((user) => user.roles?.includes("SELLER")));
    } catch (error) {
      console.error(error);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadSellers();
  }, []);

  async function createSeller(e) {
    e.preventDefault();

    try {
      await api.post("/api/v1/sellers", form);

      alert("Seller created successfully");

      setForm({
        fullName: "",

        email: "",

        phone: "",

        password: "",
      });

      loadSellers();
    } catch (error) {
      alert(error.response?.data?.message || "Unable to create seller");
    }
  }

  return (
    <div className="page-content">
      <h1>Seller Management</h1>

      <p>Create and manage seller accounts.</p>

      <div className="management-card">
        <h2>Create New Seller</h2>

        <form onSubmit={createSeller}>
          <input
            placeholder="Full Name"
            value={form.fullName}
            onChange={(e) => setForm({ ...form, fullName: e.target.value })}
            required
          />

          <input
            type="email"
            placeholder="Email"
            value={form.email}
            onChange={(e) => setForm({ ...form, email: e.target.value })}
            required
          />

          <input
            placeholder="Phone"
            value={form.phone}
            onChange={(e) => setForm({ ...form, phone: e.target.value })}
            required
          />

          <input
            type="password"
            placeholder="Password"
            value={form.password}
            onChange={(e) => setForm({ ...form, password: e.target.value })}
            minLength={8}
            required
          />

          <button type="submit">Create Seller</button>
        </form>
      </div>

      <div className="management-card">
        <h2>Seller Accounts</h2>

        {loading ? (
          <p>Loading...</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Status</th>
              </tr>
            </thead>

            <tbody>
              {sellers.map((seller) => (
                <tr key={seller.id}>
                  <td>{seller.id}</td>

                  <td>{seller.fullName}</td>

                  <td>{seller.email}</td>

                  <td>{seller.phone}</td>

                  <td>{seller.active ? "Active" : "Inactive"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
