import { useEffect, useState } from "react";
import { notificationApi } from "../api/client.js";
import { useAuth } from "../context/AuthContext.jsx";
import { Bell } from "lucide-react";

export default function Notifications() {
  const { user } = useAuth();
  const [items, setItems] = useState([]);

  async function load() { setItems(await notificationApi.list(user.id)); }
  useEffect(() => { load(); }, [user]);

  async function markRead(id) { await notificationApi.markRead(id); load(); }

  return (
    <div className="space-y-4">
      <h2 className="text-2xl font-bold">Notifications</h2>
      <div className="card divide-y divide-slate-100">
        {items.map((n) => (
          <div key={n.id} className={`p-4 flex justify-between items-start ${!n.read ? "bg-brand-50/40" : ""}`}>
            <div className="flex gap-3">
              <Bell className={`w-5 h-5 ${!n.read ? "text-brand-600" : "text-slate-400"}`} />
              <div>
                <div className="font-medium">{n.title}</div>
                <div className="text-sm text-slate-600">{n.message}</div>
                <div className="text-xs text-slate-400 mt-1">{n.date}</div>
              </div>
            </div>
            {!n.read && <button onClick={() => markRead(n.id)} className="text-xs text-brand-600 font-medium">Mark read</button>}
          </div>
        ))}
        {items.length === 0 && <div className="p-6 text-center text-slate-500">No notifications.</div>}
      </div>
    </div>
  );
}