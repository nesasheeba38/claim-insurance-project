import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import toast from "react-hot-toast";
import { policyApi, claimApi } from "../api/client.js";
import { useAuth } from "../context/AuthContext.jsx";

const categories = ["Medical","Motor","Life","Home","Travel"];

export default function NewClaim() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [policies, setPolicies] = useState([]);
  const [form, setForm] = useState({ policyId: "", incidentDate: "", claimAmount: "", category: "Medical", description: "", documentCount: 1 });
  const [loading, setLoading] = useState(false);

  useEffect(() => { policyApi.list(user.id).then((p) => { setPolicies(p); setForm((f) => ({ ...f, policyId: p[0]?.id || "" })); }); }, [user]);

  function update(k, v) { setForm((f) => ({ ...f, [k]: v })); }

  async function submit(e) {
    e.preventDefault();
    if (!form.policyId) return toast.error("Select a policy");
    setLoading(true);
    try {
      const claim = await claimApi.create(form, user);
      toast.success(`Claim ${claim.claimNumber} submitted — Risk: ${claim.riskLevel} (${claim.fraudScore})`);
      navigate(`/claims/${claim.id}`);
    } catch (err) {
      toast.error(err.message);
    } finally { setLoading(false); }
  }

  return (
    <div className="max-w-3xl mx-auto space-y-4">
      <h2 className="text-2xl font-bold">Submit New Claim</h2>
      <form onSubmit={submit} className="card p-6 space-y-4">
        <div className="grid md:grid-cols-2 gap-4">
          <div>
            <label className="label">Policy</label>
            <select className="input" value={form.policyId} onChange={(e) => update("policyId", e.target.value)}>
              {policies.map((p) => <option key={p.id} value={p.id}>{p.policyNumber} — {p.type}</option>)}
            </select>
          </div>
          <div>
            <label className="label">Category</label>
            <select className="input" value={form.category} onChange={(e) => update("category", e.target.value)}>
              {categories.map((c) => <option key={c}>{c}</option>)}
            </select>
          </div>
          <div>
            <label className="label">Incident Date</label>
            <input type="date" max={new Date().toISOString().split("T")[0]} className="input" value={form.incidentDate} onChange={(e) => update("incidentDate", e.target.value)} required />
          </div>
          <div>
            <label className="label">Claim Amount (₹)</label>
            <input type="number" className="input" value={form.claimAmount} onChange={(e) => update("claimAmount", e.target.value)} required />
          </div>
        </div>
        <div>
          <label className="label">Incident Description</label>
          <textarea minLength={10} placeholder="Provide a detailed description of the incident (minimum 10 characters)..." className="input" rows={4} value={form.description} onChange={(e) => update("description", e.target.value)} required />
          <p className="text-xs text-slate-500 mt-1">Minimum 10 characters required.</p>
        </div>
        <div>
          <label className="label">Number of supporting documents</label>
          <input type="number" min="0" className="input max-w-xs" value={form.documentCount} onChange={(e) => update("documentCount", Number(e.target.value))} />
          <p className="text-xs text-slate-500 mt-1">Upload actual files on the claim details page after submission.</p>
        </div>
        <div className="flex justify-end gap-3 pt-2">
          <button type="button" className="btn-secondary" onClick={() => navigate("/claims")}>Cancel</button>
          <button disabled={loading} className="btn-primary">{loading ? "Processing…" : "Submit & Run Fraud Check"}</button>
        </div>
      </form>
      <div className="card p-4 text-sm text-slate-600">
        <strong className="text-slate-800">What happens next?</strong>
        <ol className="list-decimal ml-5 mt-2 space-y-1">
          <li>Policy & document validation (Module 5)</li>
          <li>Claim data sent to Python ML Service</li>
          <li>Fraud Score & Risk Level returned (LOW / MEDIUM / HIGH)</li>
          <li>Routed to approval workflow per business rules</li>
        </ol>
      </div>
    </div>
  );
}