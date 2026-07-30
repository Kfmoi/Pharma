"use client";

import { useState, useRef, FormEvent } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { Download, Trash2, FileText } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Label } from "@/components/ui/label";
import { Badge } from "@/components/ui/badge";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Card, CardHeader, CardTitle, CardDescription, CardContent } from "@/components/ui/card";
import { Table, TableHeader, TableBody, TableRow, TableHead, TableCell } from "@/components/ui/table";
import { api, ApiError, PatientDocument } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";

const TYPE_LABEL: Record<PatientDocument["type"], string> = {
  DOCTOR_LETTER: "Doctor letter",
  LAB_RESULT: "Lab result",
  INSURANCE_CARD: "Insurance card",
  CONSENT_FORM: "Consent form",
  OTHER: "Other",
};

function formatBytes(bytes: number | null) {
  if (!bytes) return "–";
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / 1024 / 1024).toFixed(1)} MB`;
}

export function DocumentsTab({ patientId }: { patientId: number }) {
  const { token, user } = useAuth();
  const canDelete = user?.role === "ADMIN" || user?.role === "PHARMACIST";
  const queryClient = useQueryClient();
  const fileInputRef = useRef<HTMLInputElement>(null);

  const { data: documents, isLoading } = useQuery({
    queryKey: ["patient-documents", patientId, token],
    queryFn: () => api.listDocuments(token!, patientId),
    enabled: !!token,
  });

  const [type, setType] = useState<PatientDocument["type"]>("OTHER");
  const [selectedFile, setSelectedFile] = useState<File | null>(null);

  const invalidate = () => queryClient.invalidateQueries({ queryKey: ["patient-documents", patientId, token] });

  const upload = useMutation({
    mutationFn: () => api.uploadDocument(token!, patientId, selectedFile!, type),
    onSuccess: () => {
      toast.success("Document uploaded");
      invalidate();
      setSelectedFile(null);
      setType("OTHER");
      if (fileInputRef.current) fileInputRef.current.value = "";
    },
    onError: (err) => toast.error(err instanceof ApiError ? err.message : "Failed to upload document"),
  });

  const remove = useMutation({
    mutationFn: (documentId: number) => api.deleteDocument(token!, patientId, documentId),
    onSuccess: () => {
      toast.success("Document deleted");
      invalidate();
    },
    onError: (err) => toast.error(err instanceof ApiError ? err.message : "Failed to delete document"),
  });

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!selectedFile) return;
    upload.mutate();
  }

  async function handleDownload(doc: PatientDocument) {
    try {
      await api.downloadDocument(token!, patientId, doc.id, doc.filename);
    } catch {
      toast.error("Failed to download document");
    }
  }

  return (
    <div className="space-y-6">
      <Card>
        <CardHeader>
          <CardTitle>Upload document</CardTitle>
          <CardDescription>PDF, JPEG, or PNG, up to 10MB.</CardDescription>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit} className="grid grid-cols-1 gap-4 sm:grid-cols-4 sm:items-end">
            <div className="space-y-2 sm:col-span-2">
              <Label htmlFor="docFile">File</Label>
              <input
                ref={fileInputRef}
                id="docFile"
                type="file"
                required
                accept=".pdf,.jpg,.jpeg,.png"
                onChange={(e) => setSelectedFile(e.target.files?.[0] ?? null)}
                className="border-input file:bg-secondary file:text-secondary-foreground w-full rounded-md border bg-transparent text-sm file:mr-3 file:rounded-md file:border-0 file:px-3 file:py-1.5 file:text-sm"
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="docType">Type</Label>
              <Select value={type} onValueChange={(value) => setType(value as PatientDocument["type"])}>
                <SelectTrigger id="docType" className="w-full">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {Object.entries(TYPE_LABEL).map(([value, label]) => (
                    <SelectItem key={value} value={value}>
                      {label}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <Button type="submit" disabled={!selectedFile || upload.isPending}>
              {upload.isPending ? "Uploading..." : "Upload"}
            </Button>
          </form>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>Documents</CardTitle>
        </CardHeader>
        <CardContent>
          {isLoading ? (
            <p className="text-muted-foreground text-sm">Loading documents...</p>
          ) : !documents || documents.length === 0 ? (
            <p className="text-muted-foreground text-sm">No documents yet.</p>
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>File</TableHead>
                  <TableHead>Type</TableHead>
                  <TableHead>Size</TableHead>
                  <TableHead>Uploaded by</TableHead>
                  <TableHead>Uploaded</TableHead>
                  <TableHead></TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {documents.map((doc) => (
                  <TableRow key={doc.id}>
                    <TableCell className="font-medium">
                      <div className="flex items-center gap-2">
                        <FileText className="text-muted-foreground size-4 shrink-0" />
                        <span className="truncate">{doc.filename}</span>
                      </div>
                    </TableCell>
                    <TableCell>
                      <Badge variant="outline">{TYPE_LABEL[doc.type]}</Badge>
                    </TableCell>
                    <TableCell>{formatBytes(doc.fileSize)}</TableCell>
                    <TableCell>{doc.uploadedByName}</TableCell>
                    <TableCell>{new Date(doc.uploadedAt).toLocaleDateString()}</TableCell>
                    <TableCell>
                      <div className="flex justify-end gap-1">
                        <Button size="icon-sm" variant="ghost" aria-label="Download" onClick={() => handleDownload(doc)}>
                          <Download className="size-4" />
                        </Button>
                        {canDelete && (
                          <Button
                            size="icon-sm"
                            variant="ghost"
                            aria-label="Delete"
                            disabled={remove.isPending}
                            onClick={() => remove.mutate(doc.id)}
                          >
                            <Trash2 className="size-4" />
                          </Button>
                        )}
                      </div>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
