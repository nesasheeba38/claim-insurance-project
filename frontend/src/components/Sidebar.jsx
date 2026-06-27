import { NavLink } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";
import {
  LayoutDashboard, FileText, ShieldCheck, FolderOpen,
  BarChart3, Users, AlertTriangle, Bell, User, ScrollText,
} from "lucide-react";

const links = [
  { to: "/dashboard", label: "Dashboard", icon: LayoutDashboard, roles: ["*"] },
  { to: "/policies", label: "Policies", icon: ScrollText, roles: ["*"] },
  { to: "/claims", label: "Claims", icon: FileText, roles: ["*"] },
  { to: "/documents", label: "Documents", icon: FolderOpen, roles: ["*"] },
  { to: "/fraud", label: "Fraud Investigation", icon: AlertTriangle, roles: ["FRAUD_INVESTIGATOR","SENIOR_MANAGER","ADMIN"] },
  { to: "/analytics", label: "Analytics", icon: BarChart3, roles: ["CLAIMS_OFFICER","SENIOR_MANAGER","ADMIN","FRAUD_INVESTIGATOR"] },
  { to: "/admin", label: "Admin Panel", icon: Users, roles: ["ADMIN"] },
  { to: "/notifications", label: "Notifications", icon: Bell, roles: ["*"] },
  { to: "/profile", label: "Profile", icon: User, roles: ["*"] },
];

export default function Sidebar() {
  const { user } = useAuth();
  const visible = links.filter((l) => l.roles.includes("*") || l.roles.includes(user?.role));

  return (
    <aside className="hidden md:flex w-64 shrink-0 bg-brand-900 text-white flex-col">
      <div className="px-6 py-5 flex items-center gap-2 border-b border-white/10">
        <ShieldCheck className="w-7 h-7 text-brand-100" />
        <div>
          <div className="font-bold text-lg leading-none">ClaimGuard</div>
          <div className="text-xs text-brand-100/70 mt-0.5">Enterprise Edition</div>
        </div>
      </div>
      <nav className="flex-1 px-3 py-4 space-y-1 overflow-y-auto">
        {visible.map((l) => {
          const Icon = l.icon;
          return (
            <NavLink
              key={l.to}
              to={l.to}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2 rounded-md text-sm transition ${
                  isActive ? "bg-white/10 text-white" : "text-brand-100/80 hover:bg-white/5 hover:text-white"
                }`
              }
            >
              <Icon className="w-4 h-4" />
              {l.label}
            </NavLink>
          );
        })}
      </nav>
      <div className="px-4 py-3 border-t border-white/10 text-xs text-brand-100/60">
        v1.0.0 • Mock API
      </div>
    </aside>
  );
}