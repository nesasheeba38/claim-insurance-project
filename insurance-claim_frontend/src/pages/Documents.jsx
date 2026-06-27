import { useEffect, useState } from "react";
import { documentApi, claimApi } from "../api/client.js";
import { useAuth } from "../context/AuthContext.jsx";
import { FileText } from "lucide-react";

export default function Documents() {
  const { user } = useAuth();
  const [docs, setDocs] = useState([]);
  const [claims, setClaims] = useState([]);

  useEffect(() => {
    Promise.all([
      documentApi.list(),
      claimApi.list(user.role === "CUSTOMER" ? { customerId: user.id } : {}),
    ]).then(([d, c]) => {
      const ids = new Set(c.map((x) => x.id));
      setDocs(d.filter((x) => user.role !== "CUSTOMER" || ids.has(x.claimId)));
      setClaims(c);
    });
  }, [user]);

  const cmap = Object.fromEntries(claims.map((c) => [c.id, c.claimNumber]));

  return (
    <div className="space-y-4">
      <h2 className="text-2xl font-bold">Documents</h2>
      <div className="card overflow-x-auto">
        <table className="w-full">
          <thead className="bg-slate-50"><tr>
            <th className="table-th">File</th><th className="table-th">Claim</th><th className="table-th">Type</th>
            <th className="table-th">Size</th><th className="table-th">Uploaded</th>
          </tr></thead>
          <tbody className="divide-y divide-slate-100">
            {docs.map((d) => (
              <tr key={d.id} className="hover:bg-slate-50">
                <td className="table-td"><div className="flex items-center gap-2"><FileText className="w-4 h-4 text-slate-400" />{d.name}</div></td>
                <td className="table-td font-mono">{cmap[d.claimId] || d.claimId}</td>
                <td className="table-td">{d.type}</td>
                <td className="table-td">{d.size}</td>
                <td className="table-td text-slate-500">{d.uploadedAt}</td>
              </tr>
            ))}
            {docs.length === 0 && <tr><td colSpan={5} className="table-td text-center py-8 text-slate-500">No documents.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}