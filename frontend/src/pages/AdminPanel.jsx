import { useEffect, useState } from "react";
import { adminApi } from "../api/client.js";

export default function AdminPanel() {
  const [users, setUsers] = useState([]);
  const [audit, setAudit] = useState([]);

  useEffect(() => { adminApi.users().then(setUsers); adminApi.audit().then(setAudit); }, []);

  return (
    <div className="space-y-4">
      <h2 className="text-2xl font-bold">Admin Panel</h2>
      <div className="card">
        <div className="px-5 py-4 border-b border-slate-200"><h3 className="font-semibold">Users & Roles</h3></div>
        <table className="w-full">
          <thead className="bg-slate-50"><tr>
            <th className="table-th">Name</th><th className="table-th">Email</th><th className="table-th">Role</th><th className="table-th">Verified</th>
          </tr></thead>
          <tbody className="divide-y divide-slate-100">
            {users.map((u) => (
              <tr key={u.id}>
                <td className="table-td">{u.name}</td>
                <td className="table-td font-mono">{u.email}</td>
                <td className="table-td"><span className="badge bg-brand-50 text-brand-700">{u.role}</span></td>
                <td className="table-td">{u.verified ? "Yes" : "No"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <div className="card">
        <div className="px-5 py-4 border-b border-slate-200"><h3 className="font-semibold">Audit Logs</h3></div>
        <table className="w-full">
          <thead className="bg-slate-50"><tr>
            <th className="table-th">When</th><th className="table-th">Actor</th><th className="table-th">Action</th><th className="table-th">Target</th>
          </tr></thead>
          <tbody className="divide-y divide-slate-100">
            {audit.map((a) => (
              <tr key={a.id}>
                <td className="table-td text-slate-500">{a.at}</td>
                <td className="table-td font-mono">{a.actor}</td>
                <td className="table-td">{a.action}</td>
                <td className="table-td">{a.target}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}