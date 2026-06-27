import { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import { policyApi, claimApi } from "../api/client.js";
import { inr, statusColor } from "../utils/format.js";
import { ArrowLeft } from "lucide-react";

export default function PolicyDetails() {
  const { id } = useParams();
  const [policy, setPolicy] = useState(null);
  const [claims, setClaims] = useState([]);

  useEffect(() => {
    policyApi.get(id).then(setPolicy);
    claimApi.list().then((all) => setClaims(all.filter((c) => c.policyId === Number(id))));
  }, [id]);

  if (!policy) return <div className="text-slate-500">Loading…</div>;

  const remaining = policy.coverageAmount - claims.filter((c) => c.status === "Approved" || c.status === "Settled").reduce((a, c) => a + c.claimAmount, 0);

  return (
    <div className="space-y-4">
      <Link to="/policies" className="inline-flex items-center text-sm text-brand-600 gap-1"><ArrowLeft className="w-4 h-4" />Back to policies</Link>
      <div className="card p-6">
        <div className="flex justify-between items-start">
          <div>
            <div className="text-sm text-slate-500">Policy Number</div>
            <div className="text-2xl font-bold font-mono">{policy.policyNumber}</div>
          </div>
          <span className={`badge ${statusColor(policy.status)}`}>{policy.status}</span>
        </div>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-6 mt-6">
          <Field label="Type" value={policy.type} />
          <Field label="Coverage Amount" value={inr(policy.coverageAmount)} />
          <Field label="Premium" value={inr(policy.premiumAmount)} />
          <Field label="Remaining Coverage" value={inr(remaining)} />
          <Field label="Effective Date" value={policy.effectiveDate} />
          <Field label="Expiry Date" value={policy.expiryDate} />
        </div>
      </div>
      <div className="card">
        <div className="px-5 py-4 border-b border-slate-200"><h3 className="font-semibold">Claim History</h3></div>
        <table className="w-full">
          <thead className="bg-slate-50"><tr>
            <th className="table-th">Claim #</th><th className="table-th">Amount</th><th className="table-th">Status</th><th className="table-th">Date</th>
          </tr></thead>
          <tbody className="divide-y divide-slate-100">
            {claims.map((c) => (
              <tr key={c.id}>
                <td className="table-td font-mono"><Link to={`/claims/${c.id}`} className="text-brand-600">{c.claimNumber}</Link></td>
                <td className="table-td">{inr(c.claimAmount)}</td>
                <td className="table-td"><span className={`badge ${statusColor(c.status)}`}>{c.status}</span></td>
                <td className="table-td">{c.submissionDate}</td>
              </tr>
            ))}
            {claims.length === 0 && <tr><td colSpan={4} className="table-td text-center text-slate-500 py-6">No claims for this policy.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}

function Field({ label, value }) {
  return (
    <div>
      <div className="text-xs uppercase text-slate-500 tracking-wider">{label}</div>
      <div className="font-medium text-slate-800 mt-1">{value}</div>
    </div>
  );
}