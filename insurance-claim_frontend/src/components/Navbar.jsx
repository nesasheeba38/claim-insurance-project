import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";
import { LogOut, ChevronDown } from "lucide-react";
import { useState } from "react";

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);

  async function handleLogout() {
    await logout();
    navigate("/login", { replace: true });
  }

  return (
    <header className="bg-white border-b border-slate-200 px-6 h-16 flex items-center justify-between">
      <h1 className="text-base font-semibold text-slate-700">Insurance Claim Processing & Fraud Detection</h1>
      <div className="relative">
        <button onClick={() => setOpen((v) => !v)} className="flex items-center gap-2 text-sm">
          <div className="w-8 h-8 rounded-full bg-brand-600 text-white flex items-center justify-center font-semibold">
            {user?.name?.[0]}
          </div>
          <div className="text-left hidden sm:block">
            <div className="font-medium text-slate-700">{user?.name}</div>
            <div className="text-xs text-slate-500">{user?.role}</div>
          </div>
          <ChevronDown className="w-4 h-4 text-slate-400" />
        </button>
        {open && (
          <div className="absolute right-0 mt-2 w-48 card py-1 z-20">
            <button onClick={handleLogout} className="w-full px-3 py-2 text-sm text-left flex items-center gap-2 hover:bg-slate-50">
              <LogOut className="w-4 h-4" /> Logout
            </button>
          </div>
        )}
      </div>
    </header>
  );
}