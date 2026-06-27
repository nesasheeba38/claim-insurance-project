import { Routes, Route } from "react-router-dom";
import Layout from "./components/Layout.jsx";
import ProtectedRoute from "./components/ProtectedRoute.jsx";
import RoleRoute from "./components/RoleRoute.jsx";

import Landing from "./pages/Landing.jsx";
import Login from "./pages/Login.jsx";
import Register from "./pages/Register.jsx";
import Dashboard from "./pages/Dashboard.jsx";
import Policies from "./pages/Policies.jsx";
import PolicyDetails from "./pages/PolicyDetails.jsx";
import Claims from "./pages/Claims.jsx";
import ClaimDetails from "./pages/ClaimDetails.jsx";
import NewClaim from "./pages/NewClaim.jsx";
import Documents from "./pages/Documents.jsx";
import Analytics from "./pages/Analytics.jsx";
import AdminPanel from "./pages/AdminPanel.jsx";
import FraudInvestigation from "./pages/FraudInvestigation.jsx";
import Notifications from "./pages/Notifications.jsx";
import Profile from "./pages/Profile.jsx";
import NotFound from "./pages/NotFound.jsx";

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Landing />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />

      <Route element={<ProtectedRoute><Layout /></ProtectedRoute>}>
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/policies" element={<Policies />} />
        <Route path="/policies/:id" element={<PolicyDetails />} />
        <Route path="/claims" element={<Claims />} />
        <Route path="/claims/new" element={<NewClaim />} />
        <Route path="/claims/:id" element={<ClaimDetails />} />
        <Route path="/documents" element={<Documents />} />
        <Route path="/notifications" element={<Notifications />} />
        <Route path="/profile" element={<Profile />} />

        <Route element={<RoleRoute roles={["CLAIMS_OFFICER","SENIOR_MANAGER","ADMIN","FRAUD_INVESTIGATOR"]} />}>
          <Route path="/analytics" element={<Analytics />} />
        </Route>
        <Route element={<RoleRoute roles={["FRAUD_INVESTIGATOR","SENIOR_MANAGER","ADMIN"]} />}>
          <Route path="/fraud" element={<FraudInvestigation />} />
        </Route>
        <Route element={<RoleRoute roles={["ADMIN"]} />}>
          <Route path="/admin" element={<AdminPanel />} />
        </Route>
      </Route>

      <Route path="*" element={<NotFound />} />
    </Routes>
  );
}