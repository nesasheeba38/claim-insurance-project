import { Link } from "react-router-dom";

export default function NotFound() {
  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50">
      <div className="text-center">
        <div className="text-7xl font-bold text-brand-900">404</div>
        <p className="text-slate-500 mt-2">Page not found</p>
        <Link to="/dashboard" className="btn-primary mt-4 inline-flex">Go to dashboard</Link>
      </div>
    </div>
  );
}