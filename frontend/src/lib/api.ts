const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";
const AI_SERVICE_URL = process.env.NEXT_PUBLIC_AI_SERVICE_URL ?? "http://localhost:8000";

export class ApiError extends Error {
  status: number;
  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

async function request<T>(path: string, options: RequestInit = {}, token?: string | null): Promise<T> {
  const headers = new Headers(options.headers);
  headers.set("Content-Type", "application/json");
  if (token) headers.set("Authorization", `Bearer ${token}`);

  const res = await fetch(`${API_URL}${path}`, { ...options, headers });

  if (!res.ok) {
    const body = await res.json().catch(() => ({ message: res.statusText }));
    throw new ApiError(res.status, body.message ?? res.statusText);
  }

  if (res.status === 204) return undefined as T;
  return res.json() as Promise<T>;
}

export interface AuthResponse {
  token: string;
  userId: number;
  name: string;
  email: string;
  role: string;
  pharmacyId: number;
  pharmacyName: string;
}

export interface Medication {
  id: number;
  name: string;
  ndcCode: string | null;
  form: string | null;
  strength: string | null;
  manufacturer: string | null;
}

export interface InventoryBatch {
  id: number;
  medication: Medication;
  lotNumber: string | null;
  quantity: number;
  expirationDate: string | null;
  reorderThreshold: number;
  lowStock: boolean;
}

export interface Patient {
  id: number;
  name: string;
  dateOfBirth: string | null;
  allergies: string | null;
  phone: string | null;
  email: string | null;
}

export interface DosageSchedule {
  id: number;
  frequency: string | null;
  times: string | null;
  notes: string | null;
}

export interface Prescription {
  id: number;
  patientId: number;
  medication: Medication;
  prescriberName: string | null;
  dosageInstructions: string | null;
  quantity: number;
  refillsAllowed: number;
  refillsRemaining: number;
  startDate: string;
  dosageSchedule: DosageSchedule | null;
}

export interface Alert {
  id: number;
  type: "LOW_STOCK" | "EXPIRING" | "REFILL_DUE";
  referenceId: number;
  message: string;
  status: "OPEN" | "RESOLVED";
  createdAt: string;
}

export interface AnalyticsSummary {
  totalPatients: number;
  totalPrescriptions: number;
  totalInventoryBatches: number;
  lowStockCount: number;
  openAlertCount: number;
  topMedications: { name: string; count: number }[];
}

export interface TeamUser {
  id: number;
  name: string;
  email: string;
  role: "ADMIN" | "PHARMACIST" | "TECHNICIAN";
}

export interface DrugLookupResult {
  name: string;
  ndcCode: string | null;
  form: string | null;
  strength: string | null;
  manufacturer: string | null;
}

export interface PatientNote {
  id: number;
  authorName: string;
  category: "GENERAL" | "CONSULTATION" | "COUNSELING";
  content: string;
  createdAt: string;
}

export interface PatientDocument {
  id: number;
  type: "DOCTOR_LETTER" | "LAB_RESULT" | "INSURANCE_CARD" | "CONSENT_FORM" | "OTHER";
  filename: string;
  contentType: string | null;
  fileSize: number | null;
  uploadedByName: string;
  uploadedAt: string;
}

export const api = {
  register: (data: { pharmacyName: string; name: string; email: string; password: string }) =>
    request<AuthResponse>("/api/auth/register", { method: "POST", body: JSON.stringify(data) }),

  login: (data: { email: string; password: string }) =>
    request<AuthResponse>("/api/auth/login", { method: "POST", body: JSON.stringify(data) }),

  listInventory: (token: string) => request<InventoryBatch[]>("/api/inventory", {}, token),

  createMedication: (token: string, data: { name: string; ndcCode?: string; form?: string; strength?: string; manufacturer?: string }) =>
    request<Medication>("/api/medications", { method: "POST", body: JSON.stringify(data) }, token),

  createInventoryBatch: (
    token: string,
    data: { medicationId: number; lotNumber?: string; quantity: number; expirationDate?: string; reorderThreshold?: number }
  ) => request<InventoryBatch>("/api/inventory", { method: "POST", body: JSON.stringify(data) }, token),

  searchMedications: (token: string, q: string = "") =>
    request<Medication[]>(`/api/medications?q=${encodeURIComponent(q)}`, {}, token),

  listPatients: (token: string) => request<Patient[]>("/api/patients", {}, token),

  getPatient: (token: string, id: number) => request<Patient>(`/api/patients/${id}`, {}, token),

  createPatient: (
    token: string,
    data: { name: string; dateOfBirth?: string; allergies?: string; phone?: string; email?: string }
  ) => request<Patient>("/api/patients", { method: "POST", body: JSON.stringify(data) }, token),

  listPrescriptions: (token: string, patientId: number) =>
    request<Prescription[]>(`/api/patients/${patientId}/prescriptions`, {}, token),

  createPrescription: (
    token: string,
    patientId: number,
    data: {
      medicationId: number;
      prescriberName?: string;
      dosageInstructions?: string;
      quantity: number;
      refillsAllowed?: number;
      startDate: string;
      dosageSchedule?: { frequency?: string; times?: string; notes?: string };
    }
  ) => request<Prescription>(`/api/patients/${patientId}/prescriptions`, { method: "POST", body: JSON.stringify(data) }, token),

  refillPrescription: (token: string, prescriptionId: number) =>
    request<Prescription>(`/api/prescriptions/${prescriptionId}/refill`, { method: "POST" }, token),

  listAlerts: (token: string) => request<Alert[]>("/api/alerts", {}, token),

  resolveAlert: (token: string, alertId: number) =>
    request<Alert>(`/api/alerts/${alertId}/resolve`, { method: "POST" }, token),

  scanAlerts: (token: string) => request<Alert[]>("/api/alerts/scan", { method: "POST" }, token),

  getAnalyticsSummary: (token: string) => request<AnalyticsSummary>("/api/analytics/summary", {}, token),

  listUsers: (token: string) => request<TeamUser[]>("/api/users", {}, token),

  createUser: (token: string, data: { name: string; email: string; password: string; role: string }) =>
    request<TeamUser>("/api/users", { method: "POST", body: JSON.stringify(data) }, token),

  lookupDrugByNdc: (token: string, ndc: string) =>
    request<DrugLookupResult>(`/api/medications/lookup?ndc=${encodeURIComponent(ndc)}`, {}, token),

  listNotes: (token: string, patientId: number) => request<PatientNote[]>(`/api/patients/${patientId}/notes`, {}, token),

  createNote: (token: string, patientId: number, data: { content: string; category: string }) =>
    request<PatientNote>(`/api/patients/${patientId}/notes`, { method: "POST", body: JSON.stringify(data) }, token),

  listDocuments: (token: string, patientId: number) =>
    request<PatientDocument[]>(`/api/patients/${patientId}/documents`, {}, token),

  uploadDocument: async (token: string, patientId: number, file: File, type: string): Promise<PatientDocument> => {
    const formData = new FormData();
    formData.append("file", file);
    formData.append("type", type);
    const res = await fetch(`${API_URL}/api/patients/${patientId}/documents`, {
      method: "POST",
      headers: { Authorization: `Bearer ${token}` },
      body: formData,
    });
    if (!res.ok) {
      const body = await res.json().catch(() => ({ message: res.statusText }));
      throw new ApiError(res.status, body.message ?? res.statusText);
    }
    return res.json();
  },

  deleteDocument: (token: string, patientId: number, documentId: number) =>
    request<void>(`/api/patients/${patientId}/documents/${documentId}`, { method: "DELETE" }, token),

  downloadDocument: async (token: string, patientId: number, documentId: number, filename: string): Promise<void> => {
    const res = await fetch(`${API_URL}/api/patients/${patientId}/documents/${documentId}/download`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    if (!res.ok) {
      throw new ApiError(res.status, "Failed to download document");
    }
    const blob = await res.blob();
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = filename;
    link.click();
    URL.revokeObjectURL(url);
  },

  chat: async (token: string, message: string): Promise<string> => {
    const res = await fetch(`${AI_SERVICE_URL}/chat`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ message, token }),
    });
    if (!res.ok) {
      throw new ApiError(res.status, "The assistant is unavailable right now.");
    }
    const body = await res.json();
    return body.reply as string;
  },
};
