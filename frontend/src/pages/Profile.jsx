import { useAuth } from "../context/AuthContext.jsx";

export default function Profile() {
  const { user } = useAuth();
  return (
    <div className="max-w-2xl space-y-4">
      <h2 className="text-2xl font-bold">Profile</h2>
      <div className="card p-6">
        <div className="flex items-center gap-4">
          <div className="w-16 h-16 rounded-full bg-brand-600 text-white flex items-center justify-center text-2xl font-bold">{user.name[0]}</div>
          <div>
            <div className="text-xl font-semibold">{user.name}</div>
            <div className="text-sm text-slate-500">{user.role.replace("_", " ")}</div>
          </div>
        </div>
        <div className="grid grid-cols-2 gap-4 mt-6">
          <Field label="Email" value={user.email} />
          <Field label="Phone" value={user.phone || "—"} />
          <Field label="Status" value={user.verified ? "Verified" : "Pending"} />
          <Field label="User ID" value={user.id} />
        </div>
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