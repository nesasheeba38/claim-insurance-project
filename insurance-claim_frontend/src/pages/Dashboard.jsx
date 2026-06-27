import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { policyApi, claimApi } from "../api/client.js";
import { useAuth } from "../context/AuthContext.jsx";
import { inr, statusColor, riskColor } from "../utils/format.js";
import {
  PieChart, Pie, Cell, ResponsiveContainer, Tooltip,
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Legend,
} from "recharts";
import { ScrollText, FileText, CheckCircle2, AlertTriangle, Clock, XCircle } from "lucide-react";

function Stat({ icon: Icon, label, value, tone = "brand" }) {
  const tones = { brand: "bg-brand-50 text-brand-600", green: "bg-emerald-50 text-emerald-600", red: "bg-red-50 text-red-600", amber: "bg-amber-50 text-amber-600" };
  return (
    <div className="card p-5">
      <div className="flex items-center justify-between">
        <div>
          <div className="text-sm text-slate-500">{label}</div>
          <div className="text-2xl font-bold text-slate-900 mt-1">{value}</div>
        </div>
        <div className={`w-11 h-11 rounded-lg flex items-center justify-center ${tones[tone]}`}><Icon className="w-5 h-5" /></div>
      </div>
    </div>
  );
}

export default function Dashboard() {
  const { user } = useAuth();
  const [policies, setPolicies] = useState([]);
  const [claims, setClaims] = useState([]);

  useEffect(() => {
    const isCustomer = user.role === "CUSTOMER";
    policyApi.list(isCustomer ? user.id : undefined).then(setPolicies);
    claimApi.list(isCustomer ? { customerId: user.id } : {}).then(setClaims);
  }, [user]);

  const active = policies.filter((p) => p.status === "Active").length;
  const approved = claims.filter((c) => c.status === "Approved" || c.status === "Settled").length;
  const pending = claims.filter((c) => ["Submitted","Verification Pending","Fraud Check Pending","Under Review"].includes(c.status)).length;
  const rejected = claims.filter((c) => c.status === "Rejected").length;
  const fraud = claims.filter((c) => c.riskLevel === "HIGH").length;

  const pieData = [
    { name: "Approved", value: approved, color: "#10b981" },
    { name: "Pending", value: pending, color: "#f59e0b" },
    { name: "Rejected", value: rejected, color: "#ef4444" },
  ];

  const byCategory = ["Medical","Motor","Life","Home"].map((cat) => ({
    name: cat,
    Claims: claims.filter((c) => c.category === cat).length,
    Amount: claims.filter((c) => c.category === cat).reduce((a, c) => a + c.claimAmount, 0) / 1000,
  }));

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Welcome, {user.name.split(" ")[0]}</h2>
        <p className="text-sm text-slate-500">Role: {user.role.replace("_", " ")}</p>
      </div>

      <div className="grid grid-cols-2 lg:grid-cols-5 gap-4">
        <Stat icon={ScrollText} label="Active Policies" value={active} tone="brand" />
        <Stat icon={FileText} label="Total Claims" value={claims.length} tone="brand" />
        <Stat icon={CheckCircle2} label="Approved" value={approved} tone="green" />
        <Stat icon={Clock} label="Pending" value={pending} tone="amber" />
        <Stat icon={AlertTriangle} label="High-Risk" value={fraud} tone="red" />
      </div>

      <div className="grid lg:grid-cols-3 gap-4">
        <div className="card p-5 lg:col-span-2">
          <h3 className="font-semibold text-slate-800 mb-4">Claims by Category</h3>
          <ResponsiveContainer width="100%" height={260}>
            <BarChart data={byCategory}>
              <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
              <XAxis dataKey="name" stroke="#64748b" />
              <YAxis stroke="#64748b" />
              <Tooltip />
              <Legend />
              <Bar dataKey="Claims" fill="#3b5bdb" radius={[6, 6, 0, 0]} />
              <Bar dataKey="Amount" name="Amount (₹k)" fill="#10b981" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
        <div className="card p-5">
          <h3 className="font-semibold text-slate-800 mb-4">Status Distribution</h3>
          <ResponsiveContainer width="100%" height={260}>
            <PieChart>
              <Pie data={pieData} dataKey="value" nameKey="name" innerRadius={55} outerRadius={90}>
                {pieData.map((d, i) => <Cell key={i} fill={d.color} />)}
              </Pie>
              <Tooltip />
              <Legend />
            </PieChart>
          </ResponsiveContainer>
        </div>
      </div>

      <div className="card">
        <div className="px-5 py-4 border-b border-slate-200 flex justify-between items-center">
          <h3 className="font-semibold text-slate-800">Recent Claims</h3>
          <Link to="/claims" className="text-sm text-brand-600 font-medium">View all →</Link>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-slate-50"><tr>
              <th className="table-th">Claim #</th><th className="table-th">Category</th><th className="table-th">Amount</th>
              <th className="table-th">Status</th><th className="table-th">Risk</th><th className="table-th">Submitted</th>
            </tr></thead>
            <tbody className="divide-y divide-slate-100">
              {claims.slice(0, 5).map((c) => (
                <tr key={c.id} className="hover:bg-slate-50">
                  <td className="table-td font-mono"><Link to={`/claims/${c.id}`} className="text-brand-600">{c.claimNumber}</Link></td>
                  <td className="table-td">{c.category}</td>
                  <td className="table-td">{inr(c.claimAmount)}</td>
                  <td className="table-td"><span className={`badge ${statusColor(c.status)}`}>{c.status}</span></td>
                  <td className="table-td"><span className={`badge ${riskColor(c.riskLevel)}`}>{c.riskLevel} • {c.fraudScore}</span></td>
                  <td className="table-td text-slate-500">{c.submissionDate}</td>
                </tr>
              ))}
              {claims.length === 0 && (
                <tr><td colSpan={6} className="table-td text-center text-slate-500 py-8">No claims yet.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}