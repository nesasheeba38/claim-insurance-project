import axios from "axios";

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_URL || "http://localhost:8080/api",
  timeout: 15000,
});

const STORAGE = {
  token: "icp_token",
  currentUser: "icp_user",
  audit: "icp_audit",
};

// Request Interceptor to automatically add JWT Token to headers
http.interceptors.request.use((config) => {
  const token = localStorage.getItem(STORAGE.token);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
}, (error) => {
  return Promise.reject(error);
});

// Response Interceptor to extract detailed error messages from backend responses
http.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.data) {
      const apiResponse = error.response.data;
      if (apiResponse.error) {
        // Handle validation errors list
        if (apiResponse.data && typeof apiResponse.data === "object") {
          const details = Object.entries(apiResponse.data)
            .map(([field, msg]) => `${field}: ${msg}`)
            .join(", ");
          return Promise.reject(new Error(`${apiResponse.error} - ${details}`));
        }
        return Promise.reject(new Error(apiResponse.error));
      }
    }
    return Promise.reject(error);
  }
);

// Helper: Map Backend User Role to Frontend expected role
function mapUser(user) {
  if (!user) return null;
  let role = user.role;
  if (role === "AGENT") role = "CLAIMS_OFFICER";
  else if (role === "ADJUSTER") role = "FRAUD_INVESTIGATOR";
  return {
    ...user,
    role,
    name: user.fullName || `${user.firstName} ${user.lastName}`
  };
}

// Helper: Map Claim Status
function mapStatusFrontendToBackend(status) {
  if (status === "Fraud Check Pending") return "FRAUD_CHECK";
  if (status === "Under Review") return "UNDER_REVIEW";
  return status.toUpperCase();
}

function mapStatusBackendToFrontend(status) {
  if (status === "FRAUD_CHECK") return "Fraud Check Pending";
  if (status === "UNDER_REVIEW") return "Under Review";
  return status.charAt(0).toUpperCase() + status.slice(1).toLowerCase();
}

// Helper: Map Document Response
function mapDocument(d) {
  if (!d) return null;
  return {
    id: d.id,
    claimId: d.claimId,
    name: d.originalFileName || d.fileName,
    type: d.contentType,
    size: d.fileSize ? `${Math.round(d.fileSize / 1024)} KB` : "0 KB",
    uploadedAt: d.createdAt ? d.createdAt.slice(0, 10) : "",
  };
}

// Local mock audit logs generator
const seedAuditLogs = [
  { id: 1, at: "2026-06-25 10:15", actor: "admin@insurance.com", action: "SYSTEM_BOOT", target: "Production" },
  { id: 2, at: "2026-06-25 14:30", actor: "agent@insurance.com", action: "POLICY_CREATED", target: "POL-001" },
];

function loadLocal(key, seed) {
  const raw = localStorage.getItem(key);
  if (raw) return JSON.parse(raw);
  localStorage.setItem(key, JSON.stringify(seed));
  return seed;
}

function saveLocal(key, value) {
  localStorage.setItem(key, JSON.stringify(value));
}

function audit(entry) {
  const list = loadLocal(STORAGE.audit, seedAuditLogs);
  const next = [{ id: Date.now(), at: new Date().toISOString().slice(0, 16).replace("T", " "), ...entry }, ...list];
  saveLocal(STORAGE.audit, next);
}

// ---------- AUTH ----------
export const authApi = {
  async login(email, password) {
    const res = await http.post("/auth/login", { email, password });
    const { accessToken, user } = res.data.data;
    const mappedUser = mapUser(user);
    localStorage.setItem(STORAGE.token, accessToken);
    localStorage.setItem(STORAGE.currentUser, JSON.stringify(mappedUser));
    audit({ actor: mappedUser.email, action: "LOGIN", target: mappedUser.role });
    return { user: mappedUser, token: accessToken };
  },
  async register(payload) {
    // Split full name into firstName and lastName for the backend DTO validation
    const nameParts = (payload.name || "").trim().split(/\s+/);
    const firstName = nameParts[0] || "First";
    const lastName = nameParts.slice(1).join(" ") || "Last";

    const backendPayload = {
      email: payload.email,
      password: payload.password,
      phone: payload.phone,
      firstName: firstName,
      lastName: lastName,
      role: "CUSTOMER",
    };

    const res = await http.post("/auth/register", backendPayload);
    const { accessToken, user } = res.data.data;
    const mappedUser = mapUser(user);
    localStorage.setItem(STORAGE.token, accessToken);
    localStorage.setItem(STORAGE.currentUser, JSON.stringify(mappedUser));
    audit({ actor: mappedUser.email, action: "REGISTER", target: "CUSTOMER" });
    return mappedUser;
  },
  async logout() {
    const user = JSON.parse(localStorage.getItem(STORAGE.currentUser) || "null");
    if (user) audit({ actor: user.email, action: "LOGOUT", target: "" });
    localStorage.removeItem(STORAGE.token);
    localStorage.removeItem(STORAGE.currentUser);
  },
  current() {
    const token = localStorage.getItem(STORAGE.token);
    const user = JSON.parse(localStorage.getItem(STORAGE.currentUser) || "null");
    return token && user ? { token, user } : null;
  },
};

// ---------- POLICIES ----------
export const policyApi = {
  async list(customerId) {
    const user = JSON.parse(localStorage.getItem(STORAGE.currentUser) || "{}");
    let res;
    if (user.role === "CUSTOMER") {
      res = await http.get("/policies/my?size=100");
    } else {
      res = await http.get("/policies?size=100");
    }
    const list = res.data.data.content || [];
    return list.map(p => ({
      ...p,
      type: p.policyType,
    }));
  },
  async get(id) {
    const res = await http.get(`/policies/${id}`);
    const p = res.data.data;
    return {
      ...p,
      type: p.policyType,
    };
  },
};

// ---------- CLAIMS ----------
export const claimApi = {
  async list({ customerId, status } = {}) {
    const user = JSON.parse(localStorage.getItem(STORAGE.currentUser) || "{}");
    let res;
    if (user.role === "CUSTOMER") {
      res = await http.get("/claims/my?size=100");
    } else if (user.role === "FRAUD_INVESTIGATOR" || user.role === "ADJUSTER") {
      res = await http.get("/claims/adjuster?size=100");
    } else {
      res = await http.get(`/claims?size=100${status ? `&status=${status}` : ""}`);
    }
    const list = res.data.data.content || [];
    return list.map(c => ({
      ...c,
      claimAmount: c.claimedAmount,
      riskLevel: c.fraudRiskLevel,
      status: mapStatusBackendToFrontend(c.status),
      category: c.policy?.policyType || "General",
      submissionDate: c.submittedAt ? c.submittedAt.slice(0, 10) : c.createdAt ? c.createdAt.slice(0, 10) : "",
    }));
  },
  async get(id) {
    const res = await http.get(`/claims/${id}`);
    const c = res.data.data;
    return {
      ...c,
      claimAmount: c.claimedAmount,
      riskLevel: c.fraudRiskLevel,
      status: mapStatusBackendToFrontend(c.status),
      category: c.policy?.policyType || "General",
      submissionDate: c.submittedAt ? c.submittedAt.slice(0, 10) : c.createdAt ? c.createdAt.slice(0, 10) : "",
    };
  },
  async create(payload, user) {
    const req = {
      title: payload.category + " Claim",
      description: payload.description,
      incidentDate: payload.incidentDate,
      incidentLocation: "Not Specified",
      claimedAmount: Number(payload.claimAmount),
      policyId: Number(payload.policyId)
    };
    const res = await http.post("/claims", req);
    const c = res.data.data;
    audit({ actor: user.email, action: "CLAIM_SUBMITTED", target: c.claimNumber });
    return {
      ...c,
      claimAmount: c.claimedAmount,
      riskLevel: c.fraudRiskLevel,
      status: mapStatusBackendToFrontend(c.status),
      category: c.policy?.policyType || "General",
      submissionDate: c.submittedAt ? c.submittedAt.slice(0, 10) : c.createdAt ? c.createdAt.slice(0, 10) : "",
    };
  },
  async updateStatus(id, status, actor) {
    const backendStatus = mapStatusFrontendToBackend(status);
    const res = await http.patch(`/claims/${id}/status?status=${backendStatus}`);
    const c = res.data.data;
    audit({ actor: actor.email, action: `STATUS_${status.toUpperCase().replace(/ /g, "_")}`, target: `claim:${id}` });
    return {
      ...c,
      claimAmount: c.claimedAmount,
      riskLevel: c.fraudRiskLevel,
      status: mapStatusBackendToFrontend(c.status),
      category: c.policy?.policyType || "General",
      submissionDate: c.submittedAt ? c.submittedAt.slice(0, 10) : c.createdAt ? c.createdAt.slice(0, 10) : "",
    };
  },
};

// ---------- DOCUMENTS ----------
export const documentApi = {
  async list(claimId) {
    const url = claimId ? `/documents/claims/${claimId}` : "/documents";
    const res = await http.get(url);
    const list = res.data.data || [];
    return list.map(mapDocument);
  },
  async upload(claimId, file) {
    const formData = new FormData();
    formData.append("file", file);
    formData.append("documentType", "CLAIM_FORM");
    formData.append("description", "Uploaded via frontend");
    const res = await http.post(`/documents/claims/${claimId}/upload`, formData, {
      headers: { "Content-Type": "multipart/form-data" }
    });
    return mapDocument(res.data.data);
  },
  async remove(id) {
    await http.delete(`/documents/${id}`);
  },
};

// ---------- NOTIFICATIONS ----------
export const notificationApi = {
  async list(userId) {
    const res = await http.get("/portal/notifications?size=100");
    const list = res.data.data.content || [];
    return list.map(n => ({
      ...n,
      createdAt: n.createdAt ? n.createdAt.slice(0, 16).replace("T", " ") : "",
    }));
  },
  async markRead(id) {
    await http.patch(`/portal/notifications/${id}/read`);
  },
};

// ---------- ADMIN / AUDIT ----------
export const adminApi = {
  async users() {
    const res = await http.get("/admin/users?size=100");
    const list = res.data.data.content || [];
    return list.map(mapUser);
  },
  async audit() {
    return loadLocal(STORAGE.audit, seedAuditLogs);
  },
};

// ---------- FRAUD ----------
export const fraudApi = {
  async predict(features) {
    return {
      fraudScore: 25,
      riskLevel: "LOW"
    };
  },
  async highRiskClaims() {
    const res = await http.get("/claims?size=100");
    const list = res.data.data.content || [];
    return list
      .filter((c) => c.fraudRiskLevel === "HIGH" || c.fraudRiskLevel === "CRITICAL")
      .map(c => ({
        ...c,
        claimAmount: c.claimedAmount,
        riskLevel: c.fraudRiskLevel,
        status: mapStatusBackendToFrontend(c.status),
      }));
  },
};