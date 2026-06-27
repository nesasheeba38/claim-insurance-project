import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { claimApi } from "../api/client.js";
import { useAuth } from "../context/AuthContext.jsx";
import { inr, statusColor, riskColor } from "../utils/format.js";
import { Plus, Search } from "lucide-react";

const statuses = ["Submitted","Verification Pending","Fraud Check Pending","Under Review","Approved","Rejected","Settled"];

export default function Claims() {
  const { user } = useAuth();
  const [claims, setClaims] = useState([]);
  const [q, setQ] = useState("");
  const [status, setStatus] = useState("");
  const [page, setPage] = useState(1);
  const pageSize = 6;

  useEffect(() => {
    claimApi.list(user.role === "CUSTOMER" ? { customerId: user.id } : {}).then(setClaims);
  }, [user]);

  const filtered = claims.filter((c) =>
    (!q || c.claimNumber.toLowerCase().includes(q.toLowerCase()) || c.description.toLowerCase().includes(q.toLowerCase()))
    && (!status || c.status === status)
  );
  const pages = Math.max(1, Math.ceil(filtered.length / pageSize));
  const pageItems = filtered.slice((page - 1) * pageSize, page * pageSize);

  return (
    <div className="space-y-4">
      <div className="flex justify-between items-center">
        <h2 className="text-2xl font-bold">Claims</h2>
        {user.role === "CUSTOMER" && (
          <Link to="/claims/new" className="btn-primary"><Plus className="w-4 h-4" />New Claim</Link>
        )}
      </div>
      <div className="card p-4 flex flex-wrap gap-3">
        <div className="relative flex-1 min-w-[200px]">
          <Search className="w-4 h-4 absolute left-3 top-3 text-slate-400" />
          <input className="input pl-9" placeholder="Search claim # or description" value={q} onChange={(e) => { setQ(e.target.value); setPage(1); }} />
        </div>
        <select className="input max-w-xs" value={status} onChange={(e) => { setStatus(e.target.value); setPage(1); }}>
          <option value="">All statuses</option>
          {statuses.map((s) => <option key={s}>{s}</option>)}
        </select>
      </div>
      <div className="card overflow-x-auto">
        <table className="w-full">
          <thead className="bg-slate-50"><tr>
            <th className="table-th">Claim #</th><th className="table-th">Category</th><th className="table-th">Amount</th>
            <th className="table-th">Status</th><th className="table-th">Risk</th><th className="table-th">Date</th>
          </tr></thead>
          <tbody className="divide-y divide-slate-100">
            {pageItems.map((c) => (
              <tr key={c.id} className="hover:bg-slate-50">
                <td className="table-td font-mono"><Link to={`/claims/${c.id}`} className="text-brand-600">{c.claimNumber}</Link></td>
                <td className="table-td">{c.category}</td>
                <td className="table-td">{inr(c.claimAmount)}</td>
                <td className="table-td"><span className={`badge ${statusColor(c.status)}`}>{c.status}</span></td>
                <td className="table-td"><span className={`badge ${riskColor(c.riskLevel)}`}>{c.riskLevel} • {c.fraudScore}</span></td>
                <td className="table-td text-slate-500">{c.submissionDate}</td>
              </tr>
            ))}
            {pageItems.length === 0 && <tr><td colSpan={6} className="table-td text-center py-8 text-slate-500">No claims match.</td></tr>}
          </tbody>
        </table>
        <div className="flex justify-between items-center px-4 py-3 border-t border-slate-200 text-sm text-slate-500">
          <span>Page {page} of {pages}</span>
          <div className="flex gap-2">
            <button className="btn-secondary" disabled={page <= 1} onClick={() => setPage((p) => p - 1)}>Prev</button>
            <button className="btn-secondary" disabled={page >= pages} onClick={() => setPage((p) => p + 1)}>Next</button>
          </div>
        </div>
      </div>
    </div>
  );
}