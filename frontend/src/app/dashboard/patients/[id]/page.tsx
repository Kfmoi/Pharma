"use client";

import { use } from "react";
import { useQuery } from "@tanstack/react-query";
import { Tabs, TabsList, TabsTrigger, TabsContent } from "@/components/ui/tabs";
import { PrescriptionsTab } from "@/components/patient/prescriptions-tab";
import { NotesTab } from "@/components/patient/notes-tab";
import { DocumentsTab } from "@/components/patient/documents-tab";
import { api } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";

export default function PatientDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = use(params);
  const patientId = Number(id);
  const { token } = useAuth();

  const { data: patient } = useQuery({
    queryKey: ["patient", patientId, token],
    queryFn: () => api.getPatient(token!, patientId),
    enabled: !!token,
  });

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-semibold">{patient?.name ?? "Patient"}</h1>
        <p className="text-muted-foreground">
          {[patient?.dateOfBirth, patient?.phone, patient?.email].filter(Boolean).join(" · ") || "No contact details on file."}
        </p>
        {patient?.allergies && <p className="text-destructive mt-1 text-sm">Allergies: {patient.allergies}</p>}
      </div>

      <Tabs defaultValue="prescriptions">
        <TabsList>
          <TabsTrigger value="prescriptions">Prescriptions</TabsTrigger>
          <TabsTrigger value="notes">Notes</TabsTrigger>
          <TabsTrigger value="documents">Documents</TabsTrigger>
        </TabsList>
        <TabsContent value="prescriptions">
          <PrescriptionsTab patientId={patientId} />
        </TabsContent>
        <TabsContent value="notes">
          <NotesTab patientId={patientId} />
        </TabsContent>
        <TabsContent value="documents">
          <DocumentsTab patientId={patientId} />
        </TabsContent>
      </Tabs>
    </div>
  );
}
