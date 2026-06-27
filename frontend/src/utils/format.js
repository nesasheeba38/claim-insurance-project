export const inr = (n) => "₹" + Number(n || 0).toLocaleString("en-IN");

export const statusColor = (status) => ({
  "Submitted": "bg-slate-100 text-slate-700",
  "Verification Pending": "bg-amber-100 text-amber-700",
  "Fraud Check Pending": "bg-orange-100 text-orange-700",
  "Under Review": "bg-blue-100 text-blue-700",
  "Approved": "bg-emerald-100 text-emerald-700",
  "Rejected": "bg-red-100 text-red-700",
  "Settled": "bg-teal-100 text-teal-700",
  "Active": "bg-emerald-100 text-emerald-700",
  "Expired": "bg-slate-200 text-slate-700",
  "Cancelled": "bg-red-100 text-red-700",
  "Pending": "bg-amber-100 text-amber-700",
}[status] || "bg-slate-100 text-slate-700");

export const riskColor = (level) => ({
  LOW: "bg-emerald-100 text-emerald-700",
  MEDIUM: "bg-amber-100 text-amber-700",
  HIGH: "bg-red-100 text-red-700",
}[level] || "bg-slate-100 text-slate-700");