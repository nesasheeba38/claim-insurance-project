import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import toast from "react-hot-toast";
import { fraudApi, claimApi } from "../api/client.js";
import { useAuth } from "../context/AuthContext.jsx";
import { inr, riskColor, statusColor } from "../utils/format.js";
import { AlertTriangle } from "lucide-react";

export default function FraudInvestigation() {
  const { user } = useAuth();
  const [claims, setClaims] = useState([]);

  async function load() {
    const all = await claimApi.list();
    setClaims(all.filter((c) => c.riskLevel === "HIGH" || c.status === "Fraud Check Pending"));
  }
  useEffect(() => { load(); }, []);

  async function mark(claim, decision) {
    await claimApi.updateStatus(claim.id, decision, user);
    toast.success(`${claim.claimNumber} marked ${decision}`);
    load();
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center gap-2">
        <AlertTriangle className="w-6 h-6 text-red-500" />
        <h2 className="text-2xl font-bold">Fraud Investigation Queue</h2>
      </div>
      <div className="card overflow-x-auto">
        <table className="w-full">
          <thead className="bg-slate-50"><tr>
            <th className="table-th">Claim #</th><th className="table-th">Amount</th><th className="table-th">Risk</th>
            <th className="table-th">Status</th><th className="table-th">Actions</th>
          </tr></thead>
          <tbody className="divide-y divide-slate-100">
            {claims.map((c) => (
              <tr key={c.id} className="hover:bg-slate-50">
                <td className="table-td font-mono"><Link to={`/claims/${c.id}`} className="text-brand-600">{c.claimNumber}</Link></td>
                <td className="table-td">{inr(c.claimAmount)}</td>
                <td className="table-td"><span className={`badge ${riskColor(c.riskLevel)}`}>{c.riskLevel} • {c.fraudScore}</span></td>
                <td className="table-td"><span className={`badge ${statusColor(c.status)}`}>{c.status}</span></td>
                <td className="table-td">
                  <div className="flex gap-2">
                    <button className="btn-secondary" onClick={() => mark(c, "Approved")}>Mark Genuine</button>
                    <button className="btn-danger" onClick={() => mark(c, "Rejected")}>Mark Fraudulent</button>
                  </div>
                </td>
              </tr>
            ))}
            {claims.length === 0 && <tr><td colSpan={5} className="table-td text-center py-8 text-slate-500">No high-risk claims pending.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}