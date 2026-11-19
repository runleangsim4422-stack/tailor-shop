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

export default function UserManagement() {
  const [users, setUsers] = useState([]);

  const [loading, setLoading] = useState(false);

  async function loadUsers() {
    setLoading(true);

    try {
      const { data } = await api.get("/api/v1/users");

      const result = pageRows(data);

      setUsers(result.filter((user) => user.roles?.includes("USER")));
    } catch (error) {
      console.error(error);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadUsers();
  }, []);

  return (
    <div className="page-content">
      <h1>User Management</h1>

      <p>Manage customer accounts.</p>

      <div className="management-card">
        {loading ? (
          <p>Loading users...</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Full Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Status</th>
              </tr>
            </thead>

            <tbody>
              {users.map((user) => (
                <tr key={user.id}>
                  <td>{user.id}</td>

                  <td>{user.fullName}</td>

                  <td>{user.email}</td>

                  <td>{user.phone}</td>

                  <td>{user.active ? "Active" : "Inactive"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
