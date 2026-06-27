import { useState } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import toast from "react-hot-toast";
import { useAuth } from "../context/AuthContext.jsx";
import { ShieldCheck } from "lucide-react";

const demos = [
  ["customer@demo.com", "Customer"],
  ["officer@demo.com", "Claims Officer"],
  ["fraud@demo.com", "Fraud Investigator"],
  ["manager@demo.com", "Senior Manager"],
  ["admin@demo.com", "Admin"],
];

export default function Login() {
  const [email, setEmail] = useState("customer@demo.com");
  const [password, setPassword] = useState("demo123");
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  async function handleSubmit(e) {
    e.preventDefault();
    setLoading(true);
    try {
      await login(email, password);
      toast.success("Welcome back!");
      const dest = location.state?.from?.pathname || "/dashboard";
      navigate(dest, { replace: true });
    } catch (err) {
      toast.error(err.message || "Login failed");
    } finally { setLoading(false); }
  }

  return (
    <div className="min-h-screen grid lg:grid-cols-2">
      <div className="hidden lg:flex flex-col justify-between bg-brand-900 text-white p-12">
        <div className="flex items-center gap-2">
          <ShieldCheck className="w-8 h-8" />
          <span className="text-xl font-bold">ClaimGuard</span>
        </div>
        <div>
          <h2 className="text-4xl font-bold leading-tight">AI-powered fraud detection for modern insurers.</h2>
          <p className="mt-4 text-brand-100/80 max-w-md">Process claims faster with automated verification, ML risk scoring, and enterprise approval workflows.</p>
        </div>
        <div className="text-sm text-brand-100/60">© 2026 ClaimGuard Enterprise</div>
      </div>
      <div className="flex items-center justify-center p-6">
        <div className="w-full max-w-md">
          <h1 className="text-2xl font-bold text-slate-900">Sign in</h1>
          <p className="text-sm text-slate-500 mt-1">Access your insurance dashboard</p>
          <form onSubmit={handleSubmit} className="mt-6 space-y-4">
            <div>
              <label className="label">Email</label>
              <input className="input" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
            </div>
            <div>
              <label className="label">Password</label>
              <input className="input" type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
            </div>
            <button disabled={loading} className="btn-primary w-full">{loading ? "Signing in…" : "Sign in"}</button>
          </form>
          <div className="mt-6 p-4 rounded-lg bg-slate-50 border border-slate-200">
            <div className="text-xs font-semibold text-slate-500 uppercase mb-2">Demo accounts (password: demo123)</div>
            <div className="space-y-1">
              {demos.map(([e, r]) => (
                <button key={e} onClick={() => { setEmail(e); setPassword("demo123"); }} className="w-full text-left text-sm px-2 py-1 rounded hover:bg-white flex justify-between">
                  <span className="font-mono text-slate-700">{e}</span>
                  <span className="text-slate-500">{r}</span>
                </button>
              ))}
            </div>
          </div>
          <p className="mt-4 text-sm text-slate-500">No account? <Link className="text-brand-600 font-medium" to="/register">Register</Link></p>
        </div>
      </div>
    </div>
  );
}