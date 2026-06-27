// Mock dataset simulating Spring Boot + PostgreSQL backend.

export const ROLES = ["CUSTOMER","CLAIMS_OFFICER","FRAUD_INVESTIGATOR","SENIOR_MANAGER","ADMIN"];

export const seedUsers = [
  { id: 1, name: "Aarav Sharma", email: "customer@demo.com", password: "demo123", role: "CUSTOMER", phone: "+91 98765 43210", verified: true },
  { id: 2, name: "Priya Officer", email: "officer@demo.com", password: "demo123", role: "CLAIMS_OFFICER", phone: "+91 99999 11111", verified: true },
  { id: 3, name: "Rahul Investigator", email: "fraud@demo.com", password: "demo123", role: "FRAUD_INVESTIGATOR", phone: "+91 88888 22222", verified: true },
  { id: 4, name: "Meera Manager", email: "manager@demo.com", password: "demo123", role: "SENIOR_MANAGER", phone: "+91 77777 33333", verified: true },
  { id: 5, name: "Admin Root", email: "admin@demo.com", password: "demo123", role: "ADMIN", phone: "+91 66666 44444", verified: true },
];

export const seedPolicies = [
  { id: 101, policyNumber: "POL-2024-0001", customerId: 1, type: "Health", coverageAmount: 500000, premiumAmount: 12000, effectiveDate: "2024-01-15", expiryDate: "2026-01-14", status: "Active" },
  { id: 102, policyNumber: "POL-2024-0002", customerId: 1, type: "Motor", coverageAmount: 300000, premiumAmount: 8500, effectiveDate: "2024-03-01", expiryDate: "2025-02-28", status: "Active" },
  { id: 103, policyNumber: "POL-2023-0099", customerId: 1, type: "Home", coverageAmount: 1500000, premiumAmount: 22000, effectiveDate: "2023-06-10", expiryDate: "2024-06-09", status: "Expired" },
  { id: 104, policyNumber: "POL-2025-0011", customerId: 1, type: "Life", coverageAmount: 2500000, premiumAmount: 35000, effectiveDate: "2025-02-01", expiryDate: "2045-01-31", status: "Active" },
];

export const seedClaims = [
  { id: 5001, claimNumber: "CLM-2025-0001", policyId: 101, customerId: 1, incidentDate: "2025-05-10", description: "Hospitalization for appendicitis surgery at Apollo.", claimAmount: 85000, category: "Medical", status: "Approved", submissionDate: "2025-05-12", documents: 3, fraudScore: 18, riskLevel: "LOW" },
  { id: 5002, claimNumber: "CLM-2025-0002", policyId: 102, customerId: 1, incidentDate: "2025-06-01", description: "Minor collision at intersection, rear bumper damage.", claimAmount: 42000, category: "Motor", status: "Under Review", submissionDate: "2025-06-02", documents: 4, fraudScore: 47, riskLevel: "MEDIUM" },
  { id: 5003, claimNumber: "CLM-2025-0003", policyId: 101, customerId: 1, incidentDate: "2025-06-15", description: "Emergency room visit, suspected fracture.", claimAmount: 620000, category: "Medical", status: "Fraud Check Pending", submissionDate: "2025-06-16", documents: 2, fraudScore: 82, riskLevel: "HIGH" },
  { id: 5004, claimNumber: "CLM-2025-0004", policyId: 104, customerId: 1, incidentDate: "2025-04-22", description: "Critical illness claim - diagnosed condition.", claimAmount: 1200000, category: "Life", status: "Approved", submissionDate: "2025-04-25", documents: 6, fraudScore: 12, riskLevel: "LOW" },
  { id: 5005, claimNumber: "CLM-2025-0005", policyId: 102, customerId: 1, incidentDate: "2025-06-18", description: "Theft of vehicle from parking lot.", claimAmount: 290000, category: "Motor", status: "Submitted", submissionDate: "2025-06-19", documents: 5, fraudScore: 55, riskLevel: "MEDIUM" },
  { id: 5006, claimNumber: "CLM-2025-0006", policyId: 101, customerId: 1, incidentDate: "2025-03-08", description: "Outpatient diagnostics and follow-up.", claimAmount: 15000, category: "Medical", status: "Settled", submissionDate: "2025-03-10", documents: 2, fraudScore: 8, riskLevel: "LOW" },
  { id: 5007, claimNumber: "CLM-2025-0007", policyId: 102, customerId: 1, incidentDate: "2025-06-20", description: "Suspicious total loss claim, third party involvement.", claimAmount: 280000, category: "Motor", status: "Rejected", submissionDate: "2025-06-21", documents: 1, fraudScore: 91, riskLevel: "HIGH" },
];

export const seedDocuments = [
  { id: 9001, claimId: 5001, name: "discharge-summary.pdf", type: "Medical Report", size: "412 KB", uploadedAt: "2025-05-12" },
  { id: 9002, claimId: 5001, name: "hospital-bill.pdf", type: "Medical Report", size: "318 KB", uploadedAt: "2025-05-12" },
  { id: 9003, claimId: 5002, name: "fir-copy.pdf", type: "Police Report", size: "220 KB", uploadedAt: "2025-06-02" },
  { id: 9004, claimId: 5002, name: "vehicle-damage.jpg", type: "Accident Photo", size: "1.2 MB", uploadedAt: "2025-06-02" },
  { id: 9005, claimId: 5003, name: "xray.png", type: "Medical Report", size: "850 KB", uploadedAt: "2025-06-16" },
  { id: 9006, claimId: 5004, name: "diagnosis-report.pdf", type: "Medical Report", size: "640 KB", uploadedAt: "2025-04-25" },
  { id: 9007, claimId: 5005, name: "fir-theft.pdf", type: "Police Report", size: "190 KB", uploadedAt: "2025-06-19" },
];

export const seedNotifications = [
  { id: 1, userId: 1, title: "Claim CLM-2025-0001 Approved", message: "Your medical claim has been approved for ₹85,000.", date: "2025-05-15", read: false },
  { id: 2, userId: 1, title: "Fraud check in progress", message: "CLM-2025-0003 is undergoing fraud verification.", date: "2025-06-17", read: false },
  { id: 3, userId: 1, title: "Policy renewal due", message: "POL-2024-0002 expires in 60 days.", date: "2025-06-10", read: true },
];

export const seedAuditLogs = [
  { id: 1, actor: "officer@demo.com", action: "VERIFIED_CLAIM", target: "CLM-2025-0001", at: "2025-05-13 10:21" },
  { id: 2, actor: "system", action: "FRAUD_SCORE_GENERATED", target: "CLM-2025-0003 score=82", at: "2025-06-16 14:08" },
  { id: 3, actor: "fraud@demo.com", action: "MARKED_FRAUDULENT", target: "CLM-2025-0007", at: "2025-06-22 09:44" },
  { id: 4, actor: "manager@demo.com", action: "APPROVED_CLAIM", target: "CLM-2025-0004", at: "2025-04-27 16:30" },
];

// Simulated ML fraud-detection (mirrors Python RandomForest microservice contract).
export function mockFraudPredict(features) {
  const {
    customerAge = 35,
    claimAmount = 0,
    policyDuration = 12,
    previousClaimsCount = 0,
    documentCount = 1,
    coverageAmount = 1,
    claimFrequency = 1,
  } = features;

  let score = 10;
  score += Math.min(40, (claimAmount / Math.max(coverageAmount, 1)) * 50);
  score += previousClaimsCount * 6;
  score += claimFrequency * 4;
  if (policyDuration < 3) score += 15;
  if (documentCount < 2) score += 12;
  if (customerAge < 22 || customerAge > 70) score += 5;
  score = Math.max(0, Math.min(100, Math.round(score)));
  const riskLevel = score <= 30 ? "LOW" : score <= 70 ? "MEDIUM" : "HIGH";
  return { fraudScore: score, riskLevel };
}