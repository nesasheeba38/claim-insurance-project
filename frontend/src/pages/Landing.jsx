import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";

const features = [
  {
    title: "AI Fraud Detection",
    desc: "Real-time risk scoring on every claim with explainable signals: velocity, anomaly, document tampering, and network linkage.",
    icon: "🛡️",
  },
  {
    title: "Claims Workflow",
    desc: "Intake → triage → verification → investigation → approval. Role-based queues for officers, managers and investigators.",
    icon: "📋",
  },
  {
    title: "Policy Management",
    desc: "Track active policies, coverage, premiums and renewals. Link claims to policies with full audit history.",
    icon: "📑",
  },
  {
    title: "Document Intelligence",
    desc: "Upload medical reports, FIRs, invoices and photos. Automated OCR validation and tamper checks.",
    icon: "📎",
  },
  {
    title: "Analytics & KPIs",
    desc: "Approval rate, average TAT, fraud savings and investigator performance — all on one dashboard.",
    icon: "📊",
  },
  {
    title: "Role-Based Access",
    desc: "Customer, Claims Officer, Senior Manager, Fraud Investigator and Admin — each with the right view and permissions.",
    icon: "🔐",
  },
];

const steps = [
  { n: "01", t: "File a Claim", d: "Customer submits claim details and uploads supporting documents in minutes." },
  { n: "02", t: "AI Risk Score", d: "ClaimGuard analyzes the claim across 40+ signals and assigns a fraud risk score." },
  { n: "03", t: "Verification", d: "Claims officers verify policy, coverage, and supporting evidence with one-click checks." },
  { n: "04", t: "Investigation", d: "High-risk claims escalate to fraud investigators with a complete evidence trail." },
  { n: "05", t: "Decision", d: "Approve, reject or settle. Customer gets notified and payout is scheduled." },
];

const stats = [
  { v: "98.4%", l: "Detection accuracy" },
  { v: "2.3 days", l: "Avg. claim TAT" },
  { v: "$42M+", l: "Fraud prevented" },
  { v: "120k+", l: "Claims processed" },
];

export default function Landing() {
  const { user } = useAuth();
  return (
    <div className="min-h-screen bg-white">
      {/* Nav */}
      <header className="sticky top-0 z-40 backdrop-blur bg-white/80 border-b border-slate-200">
        <div className="max-w-7xl mx-auto px-6 h-16 flex items-center justify-between">
          <Link to="/" className="flex items-center gap-2">
            <div className="w-9 h-9 rounded-lg bg-gradient-to-br from-brand-500 to-brand-700 flex items-center justify-center text-white font-bold">CG</div>
            <span className="font-semibold text-slate-900">ClaimGuard</span>
          </Link>
          <nav className="hidden md:flex items-center gap-8 text-sm text-slate-600">
            <a href="#features" className="hover:text-slate-900">Features</a>
            <a href="#workflow" className="hover:text-slate-900">Workflow</a>
            <a href="#stats" className="hover:text-slate-900">Results</a>
            <a href="#cta" className="hover:text-slate-900">Get Started</a>
          </nav>
          <div className="flex items-center gap-3">
            {user ? (
              <Link to="/dashboard" className="btn btn-primary">Open Dashboard</Link>
            ) : (
              <>
                <Link to="/login" className="text-sm text-slate-700 hover:text-slate-900">Sign in</Link>
                <Link to="/register" className="btn btn-primary">Get started</Link>
              </>
            )}
          </div>
        </div>
      </header>

      {/* Hero */}
      <section className="relative overflow-hidden">
        <div className="absolute inset-0 -z-10 bg-gradient-to-b from-slate-50 via-white to-white" />
        <div className="absolute -top-40 -right-40 w-[40rem] h-[40rem] rounded-full bg-brand-100 blur-3xl opacity-60 -z-10" />
        <div className="max-w-7xl mx-auto px-6 py-20 md:py-28 grid md:grid-cols-2 gap-12 items-center">
          <div>
            <span className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-brand-50 text-brand-700 text-xs font-medium border border-brand-100">
              ● Enterprise AI for Insurance
            </span>
            <h1 className="mt-5 text-4xl md:text-6xl font-bold tracking-tight text-slate-900 leading-[1.05]">
              Process claims faster.<br/>
              <span className="bg-gradient-to-r from-brand-600 to-indigo-600 bg-clip-text text-transparent">Catch fraud sooner.</span>
            </h1>
            <p className="mt-6 text-lg text-slate-600 max-w-xl">
              ClaimGuard unifies claim intake, verification, AI fraud detection, and investigator workflows into one secure platform — purpose-built for modern insurers.
            </p>
            <div className="mt-8 flex flex-wrap gap-3">
              <Link to={user ? "/dashboard" : "/register"} className="btn btn-primary px-6 py-3 text-base">
                {user ? "Go to Dashboard" : "Start free trial"}
              </Link>
              <a href="#workflow" className="btn btn-secondary px-6 py-3 text-base">See how it works</a>
            </div>
            <div className="mt-8 flex items-center gap-6 text-xs text-slate-500">
              <span>✓ SOC 2 ready</span>
              <span>✓ Role-based access</span>
              <span>✓ Audit trails</span>
            </div>
          </div>
          <div className="relative">
            <div className="card p-6 shadow-2xl border border-slate-200 bg-white">
              <div className="flex items-center justify-between mb-4">
                <div>
                  <div className="text-xs text-slate-500">Claim #CLM-48219</div>
                  <div className="font-semibold text-slate-900">Auto Collision — $12,450</div>
                </div>
                <span className="badge bg-red-100 text-red-700">High Risk</span>
              </div>
              <div className="space-y-3">
                {[
                  { l: "Velocity anomaly", v: 92 },
                  { l: "Document integrity", v: 71 },
                  { l: "Claimant network link", v: 84 },
                  { l: "Policy age", v: 38 },
                ].map((s) => (
                  <div key={s.l}>
                    <div className="flex justify-between text-xs text-slate-600 mb-1">
                      <span>{s.l}</span><span className="font-medium">{s.v}</span>
                    </div>
                    <div className="h-2 rounded-full bg-slate-100 overflow-hidden">
                      <div className="h-full bg-gradient-to-r from-brand-500 to-red-500" style={{ width: `${s.v}%` }} />
                    </div>
                  </div>
                ))}
              </div>
              <div className="mt-5 pt-4 border-t border-slate-100 flex items-center justify-between">
                <div className="text-sm"><span className="text-slate-500">AI Verdict:</span> <span className="font-semibold text-red-600">Escalate</span></div>
                <div className="text-xs text-slate-400">scored in 1.2s</div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Stats */}
      <section id="stats" className="border-y border-slate-200 bg-slate-50">
        <div className="max-w-7xl mx-auto px-6 py-12 grid grid-cols-2 md:grid-cols-4 gap-8">
          {stats.map((s) => (
            <div key={s.l} className="text-center">
              <div className="text-3xl md:text-4xl font-bold text-slate-900">{s.v}</div>
              <div className="mt-1 text-sm text-slate-500">{s.l}</div>
            </div>
          ))}
        </div>
      </section>

      {/* Features */}
      <section id="features" className="max-w-7xl mx-auto px-6 py-20">
        <div className="max-w-2xl">
          <h2 className="text-3xl md:text-4xl font-bold text-slate-900">Everything you need to run claims</h2>
          <p className="mt-4 text-slate-600">From the first notice of loss to settlement — ClaimGuard handles the entire lifecycle with AI in the loop.</p>
        </div>
        <div className="mt-12 grid md:grid-cols-2 lg:grid-cols-3 gap-6">
          {features.map((f) => (
            <div key={f.title} className="card p-6 hover:shadow-lg transition-shadow border border-slate-200">
              <div className="text-3xl">{f.icon}</div>
              <h3 className="mt-4 font-semibold text-slate-900">{f.title}</h3>
              <p className="mt-2 text-sm text-slate-600 leading-relaxed">{f.desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Workflow */}
      <section id="workflow" className="bg-slate-900 text-white">
        <div className="max-w-7xl mx-auto px-6 py-20">
          <div className="max-w-2xl">
            <h2 className="text-3xl md:text-4xl font-bold">From notice of loss to payout</h2>
            <p className="mt-4 text-slate-300">A workflow built for accuracy, speed and accountability — every step tracked.</p>
          </div>
          <div className="mt-12 grid md:grid-cols-5 gap-4">
            {steps.map((s) => (
              <div key={s.n} className="p-5 rounded-xl bg-slate-800/60 border border-slate-700">
                <div className="text-brand-400 font-mono text-sm">{s.n}</div>
                <div className="mt-2 font-semibold">{s.t}</div>
                <div className="mt-2 text-sm text-slate-400 leading-relaxed">{s.d}</div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section id="cta" className="max-w-5xl mx-auto px-6 py-20 text-center">
        <h2 className="text-3xl md:text-5xl font-bold text-slate-900">Ready to modernize your claims operation?</h2>
        <p className="mt-4 text-lg text-slate-600">Join insurers using ClaimGuard to cut fraud losses and process claims in days, not weeks.</p>
        <div className="mt-8 flex flex-wrap justify-center gap-3">
          <Link to={user ? "/dashboard" : "/register"} className="btn btn-primary px-8 py-3 text-base">
            {user ? "Go to Dashboard" : "Create free account"}
          </Link>
          <Link to="/login" className="btn btn-secondary px-8 py-3 text-base">Sign in</Link>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t border-slate-200">
        <div className="max-w-7xl mx-auto px-6 py-10 flex flex-col md:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-2">
            <div className="w-7 h-7 rounded-md bg-gradient-to-br from-brand-500 to-brand-700 flex items-center justify-center text-white font-bold text-xs">CG</div>
            <span className="text-sm text-slate-600">© {new Date().getFullYear()} ClaimGuard. All rights reserved.</span>
          </div>
          <div className="flex gap-6 text-sm text-slate-500">
            <a href="#features" className="hover:text-slate-900">Features</a>
            <a href="#workflow" className="hover:text-slate-900">Workflow</a>
            <Link to="/login" className="hover:text-slate-900">Sign in</Link>
          </div>
        </div>
      </footer>
    </div>
  );
}