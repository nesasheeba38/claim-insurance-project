import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { policyApi } from "../api/client.js";
import { useAuth } from "../context/AuthContext.jsx";
import { inr, statusColor } from "../utils/format.js";
import { Search } from "lucide-react";

export default function Policies() {
  const { user } = useAuth();
  const [policies, setPolicies] = useState([]);
  const [q, setQ] = useState("");
  const [status, setStatus] = useState("");

  useEffect(() => {
    policyApi.list(user.role === "CUSTOMER" ? user.id : undefined).then(setPolicies);
  }, [user]);

  const filtered = policies.filter((p) => {
    const matches = !q || p.policyNumber.toLowerCase().includes(q.toLowerCase()) || p.type.toLowerCase().includes(q.toLowerCase());
    return matches && (!status || p.status === status);
  });

  return (
    <div className="space-y-4">
      <div className="flex justify-between items-center"><h2 className="text-2xl font-bold">Policies</h2></div>
      <div className="card p-4 flex flex-wrap gap-3">
        <div className="relative flex-1 min-w-[200px]">
          <Search className="w-4 h-4 absolute left-3 top-3 text-slate-400" />
          <input className="input pl-9" placeholder="Search by number or type" value={q} onChange={(e) => setQ(e.target.value)} />
        </div>
        <select className="input max-w-xs" value={status} onChange={(e) => setStatus(e.target.value)}>
          <option value="">All statuses</option>
          {["Active","Expired","Cancelled","Pending"].map((s) => <option key={s}>{s}</option>)}
        </select>
      </div>
      <div className="card overflow-hidden">
        <table className="w-full">
          <thead className="bg-slate-50"><tr>
            <th className="table-th">Policy #</th><th className="table-th">Type</th><th className="table-th">Coverage</th>
            <th className="table-th">Premium</th><th className="table-th">Expiry</th><th className="table-th">Status</th>
          </tr></thead>
          <tbody className="divide-y divide-slate-100">
            {filtered.map((p) => (
              <tr key={p.id} className="hover:bg-slate-50">
                <td className="table-td font-mono"><Link to={`/policies/${p.id}`} className="text-brand-600">{p.policyNumber}</Link></td>
                <td className="table-td">{p.type}</td>
                <td className="table-td">{inr(p.coverageAmount)}</td>
                <td className="table-td">{inr(p.premiumAmount)}</td>
                <td className="table-td">{p.expiryDate}</td>
                <td className="table-td"><span className={`badge ${statusColor(p.status)}`}>{p.status}</span></td>
              </tr>
            ))}
            {filtered.length === 0 && <tr><td colSpan={6} className="table-td text-center py-8 text-slate-500">No policies.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}