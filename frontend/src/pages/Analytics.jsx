import { useEffect, useState } from "react";
import { policyApi, claimApi } from "../api/client.js";
import { inr } from "../utils/format.js";
import {
  AreaChart, Area, LineChart, Line, BarChart, Bar, PieChart, Pie, Cell,
  XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend,
} from "recharts";

export default function Analytics() {
  const [policies, setPolicies] = useState([]);
  const [claims, setClaims] = useState([]);

  useEffect(() => { policyApi.list().then(setPolicies); claimApi.list().then(setClaims); }, []);

  const totalClaims = claims.length;
  const fraudCount = claims.filter((c) => c.riskLevel === "HIGH").length;
  const approved = claims.filter((c) => c.status === "Approved" || c.status === "Settled");
  const paid = approved.reduce((a, c) => a + c.claimAmount, 0);
  const premium = policies.reduce((a, p) => a + p.premiumAmount, 0);
  const settlementRate = totalClaims ? Math.round((approved.length / totalClaims) * 100) : 0;
  const fraudPct = totalClaims ? Math.round((fraudCount / totalClaims) * 100) : 0;

  const monthly = ["Jan","Feb","Mar","Apr","May","Jun"].map((m, i) => ({
    month: m,
    Claims: Math.max(0, totalClaims - (5 - i) + Math.floor(Math.random() * 3)),
    Fraud: Math.max(0, fraudCount - (3 - Math.floor(i / 2))),
  }));
  const risk = [
    { name: "Low", value: claims.filter((c) => c.riskLevel === "LOW").length, color: "#10b981" },
    { name: "Medium", value: claims.filter((c) => c.riskLevel === "MEDIUM").length, color: "#f59e0b" },
    { name: "High", value: fraudCount, color: "#ef4444" },
  ];
  const byCat = ["Medical","Motor","Life","Home"].map((cat) => ({
    name: cat,
    Amount: claims.filter((c) => c.category === cat).reduce((a, c) => a + c.claimAmount, 0),
  }));

  const stats = [
    { label: "Total Policies", value: policies.length },
    { label: "Active Policies", value: policies.filter((p) => p.status === "Active").length },
    { label: "Total Claims", value: totalClaims },
    { label: "Fraud Cases", value: fraudCount },
    { label: "Fraud %", value: `${fraudPct}%` },
    { label: "Premium Revenue", value: inr(premium) },
    { label: "Claims Paid", value: inr(paid) },
    { label: "Settlement Rate", value: `${settlementRate}%` },
  ];

  return (
    <div className="space-y-6">
      <h2 className="text-2xl font-bold">Analytics</h2>
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        {stats.map((s) => (
          <div key={s.label} className="card p-4">
            <div className="text-xs uppercase text-slate-500">{s.label}</div>
            <div className="text-xl font-bold mt-1">{s.value}</div>
          </div>
        ))}
      </div>
      <div className="grid lg:grid-cols-2 gap-4">
        <div className="card p-5">
          <h3 className="font-semibold mb-4">Claims Trend</h3>
          <ResponsiveContainer width="100%" height={260}>
            <AreaChart data={monthly}>
              <defs>
                <linearGradient id="g1" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#3b5bdb" stopOpacity={0.4} />
                  <stop offset="95%" stopColor="#3b5bdb" stopOpacity={0} />
                </linearGradient>
              </defs>
              <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
              <XAxis dataKey="month" /><YAxis /><Tooltip /><Legend />
              <Area type="monotone" dataKey="Claims" stroke="#3b5bdb" fill="url(#g1)" />
            </AreaChart>
          </ResponsiveContainer>
        </div>
        <div className="card p-5">
          <h3 className="font-semibold mb-4">Fraud Cases Trend</h3>
          <ResponsiveContainer width="100%" height={260}>
            <LineChart data={monthly}>
              <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
              <XAxis dataKey="month" /><YAxis /><Tooltip /><Legend />
              <Line type="monotone" dataKey="Fraud" stroke="#ef4444" strokeWidth={2} />
            </LineChart>
          </ResponsiveContainer>
        </div>
        <div className="card p-5">
          <h3 className="font-semibold mb-4">Risk Level Distribution</h3>
          <ResponsiveContainer width="100%" height={260}>
            <PieChart>
              <Pie data={risk} dataKey="value" nameKey="name" innerRadius={55} outerRadius={90}>
                {risk.map((d, i) => <Cell key={i} fill={d.color} />)}
              </Pie>
              <Tooltip /><Legend />
            </PieChart>
          </ResponsiveContainer>
        </div>
        <div className="card p-5">
          <h3 className="font-semibold mb-4">Claim Amount by Category</h3>
          <ResponsiveContainer width="100%" height={260}>
            <BarChart data={byCat}>
              <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
              <XAxis dataKey="name" /><YAxis /><Tooltip />
              <Bar dataKey="Amount" fill="#3b5bdb" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}