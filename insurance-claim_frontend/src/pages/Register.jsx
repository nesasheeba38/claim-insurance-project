import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import toast from "react-hot-toast";
import { useAuth } from "../context/AuthContext.jsx";

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: "", email: "", phone: "", password: "" });
  const [loading, setLoading] = useState(false);

  function update(k, v) { setForm((f) => ({ ...f, [k]: v })); }

  async function submit(e) {
    e.preventDefault();
    setLoading(true);
    try {
      await register(form);
      toast.success("Account created. Please sign in.");
      navigate("/login");
    } catch (err) {
      toast.error(err.message);
    } finally { setLoading(false); }
  }

  return (
    <div className="min-h-screen flex items-center justify-center p-6 bg-slate-100">
      <div className="card w-full max-w-md p-8">
        <h1 className="text-2xl font-bold">Create an account</h1>
        <p className="text-sm text-slate-500 mt-1">Register as a customer to manage your policies.</p>
        <form onSubmit={submit} className="mt-6 space-y-4">
          <div><label className="label">Full name</label><input required className="input" value={form.name} onChange={(e) => update("name", e.target.value)} /></div>
          <div><label className="label">Email</label><input required type="email" className="input" value={form.email} onChange={(e) => update("email", e.target.value)} /></div>
          <div><label className="label">Phone</label><input className="input" value={form.phone} onChange={(e) => update("phone", e.target.value)} /></div>
          <div><label className="label">Password</label><input required type="password" className="input" value={form.password} onChange={(e) => update("password", e.target.value)} /></div>
          <button disabled={loading} className="btn-primary w-full">{loading ? "Creating…" : "Create account"}</button>
        </form>
        <p className="mt-4 text-sm text-slate-500">Already have an account? <Link className="text-brand-600 font-medium" to="/login">Sign in</Link></p>
      </div>
    </div>
  );
}