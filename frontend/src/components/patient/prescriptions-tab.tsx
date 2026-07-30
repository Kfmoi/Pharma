"use client";

import { useState, FormEvent } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Badge } from "@/components/ui/badge";
import { Card, CardHeader, CardTitle, CardDescription, CardContent } from "@/components/ui/card";
import { Table, TableHeader, TableBody, TableRow, TableHead, TableCell } from "@/components/ui/table";
import { api, ApiError } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";

export function PrescriptionsTab({ patientId }: { patientId: number }) {
  const { token, user } = useAuth();
  const canPrescribe = user?.role === "ADMIN" || user?.role === "PHARMACIST";
  const queryClient = useQueryClient();

  const { data: prescriptions, isLoading } = useQuery({
    queryKey: ["prescriptions", patientId, token],
    queryFn: () => api.listPrescriptions(token!, patientId),
    enabled: !!token,
  });

  const [medName, setMedName] = useState("");
  const [prescriberName, setPrescriberName] = useState("");
  const [dosageInstructions, setDosageInstructions] = useState("");
  const [quantity, setQuantity] = useState(30);
  const [refillsAllowed, setRefillsAllowed] = useState(0);
  const [startDate, setStartDate] = useState(() => new Date().toISOString().slice(0, 10));
  const [frequency, setFrequency] = useState("");
  const [times, setTimes] = useState("");

  const invalidatePrescriptions = () => queryClient.invalidateQueries({ queryKey: ["prescriptions", patientId, token] });

  const addPrescription = useMutation({
    mutationFn: async () => {
      const existing = await api.searchMedications(token!, medName);
      const match = existing.find((m) => m.name.toLowerCase() === medName.trim().toLowerCase());
      const medicationId = match ? match.id : (await api.createMedication(token!, { name: medName })).id;

      return api.createPrescription(token!, patientId, {
        medicationId,
        prescriberName: prescriberName || undefined,
        dosageInstructions: dosageInstructions || undefined,
        quantity,
        refillsAllowed,
        startDate,
        dosageSchedule: frequency || times ? { frequency: frequency || undefined, times: times || undefined } : undefined,
      });
    },
    onSuccess: () => {
      toast.success("Prescription added");
      invalidatePrescriptions();
      setMedName("");
      setPrescriberName("");
      setDosageInstructions("");
      setQuantity(30);
      setRefillsAllowed(0);
      setFrequency("");
      setTimes("");
    },
    onError: (err) => {
      toast.error(err instanceof ApiError ? err.message : "Failed to add prescription");
    },
  });

  const refill = useMutation({
    mutationFn: (prescriptionId: number) => api.refillPrescription(token!, prescriptionId),
    onSuccess: () => {
      toast.success("Refill recorded");
      invalidatePrescriptions();
    },
    onError: (err) => {
      toast.error(err instanceof ApiError ? err.message : "Failed to refill prescription");
    },
  });

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    addPrescription.mutate();
  }

  return (
    <div className="space-y-6">
      {canPrescribe && (
        <Card>
          <CardHeader>
            <CardTitle>Add prescription</CardTitle>
            <CardDescription>Prescribes a medication and, optionally, a dosage schedule.</CardDescription>
          </CardHeader>
          <CardContent>
            <form onSubmit={handleSubmit} className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
              <div className="space-y-2 sm:col-span-1 lg:col-span-2">
                <Label htmlFor="medName">Medication name</Label>
                <Input id="medName" required value={medName} onChange={(e) => setMedName(e.target.value)} />
              </div>
              <div className="space-y-2">
                <Label htmlFor="prescriberName">Prescriber</Label>
                <Input id="prescriberName" value={prescriberName} onChange={(e) => setPrescriberName(e.target.value)} />
              </div>
              <div className="space-y-2">
                <Label htmlFor="quantity">Quantity</Label>
                <Input
                  id="quantity"
                  type="number"
                  min={1}
                  required
                  value={quantity}
                  onChange={(e) => setQuantity(Number(e.target.value))}
                />
              </div>
              <div className="space-y-2">
                <Label htmlFor="refillsAllowed">Refills allowed</Label>
                <Input
                  id="refillsAllowed"
                  type="number"
                  min={0}
                  value={refillsAllowed}
                  onChange={(e) => setRefillsAllowed(Number(e.target.value))}
                />
              </div>
              <div className="space-y-2">
                <Label htmlFor="startDate">Start date</Label>
                <Input id="startDate" type="date" required value={startDate} onChange={(e) => setStartDate(e.target.value)} />
              </div>
              <div className="space-y-2 sm:col-span-1 lg:col-span-2">
                <Label htmlFor="dosageInstructions">Dosage instructions</Label>
                <Input
                  id="dosageInstructions"
                  placeholder="Take one tablet twice daily"
                  value={dosageInstructions}
                  onChange={(e) => setDosageInstructions(e.target.value)}
                />
              </div>
              <div className="space-y-2">
                <Label htmlFor="frequency">Frequency</Label>
                <Input id="frequency" placeholder="twice daily" value={frequency} onChange={(e) => setFrequency(e.target.value)} />
              </div>
              <div className="space-y-2">
                <Label htmlFor="times">Times</Label>
                <Input id="times" placeholder="08:00,20:00" value={times} onChange={(e) => setTimes(e.target.value)} />
              </div>
              <div className="flex items-end sm:col-span-3 lg:col-span-1">
                <Button type="submit" className="w-full" disabled={addPrescription.isPending}>
                  {addPrescription.isPending ? "Adding..." : "Add prescription"}
                </Button>
              </div>
            </form>
          </CardContent>
        </Card>
      )}

      <Card>
        <CardHeader>
          <CardTitle>Prescriptions</CardTitle>
        </CardHeader>
        <CardContent>
          {isLoading ? (
            <p className="text-muted-foreground text-sm">Loading prescriptions...</p>
          ) : !prescriptions || prescriptions.length === 0 ? (
            <p className="text-muted-foreground text-sm">No prescriptions yet. Add one above.</p>
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Medication</TableHead>
                  <TableHead>Dosage</TableHead>
                  <TableHead>Schedule</TableHead>
                  <TableHead>Quantity</TableHead>
                  <TableHead>Refills</TableHead>
                  <TableHead>Start date</TableHead>
                  {canPrescribe && <TableHead></TableHead>}
                </TableRow>
              </TableHeader>
              <TableBody>
                {prescriptions.map((prescription) => (
                  <TableRow key={prescription.id}>
                    <TableCell>
                      <div className="font-medium">{prescription.medication.name}</div>
                      <div className="text-muted-foreground text-xs">{prescription.prescriberName ?? "–"}</div>
                    </TableCell>
                    <TableCell>{prescription.dosageInstructions ?? "–"}</TableCell>
                    <TableCell>
                      {prescription.dosageSchedule
                        ? [prescription.dosageSchedule.frequency, prescription.dosageSchedule.times].filter(Boolean).join(" · ")
                        : "–"}
                    </TableCell>
                    <TableCell>{prescription.quantity}</TableCell>
                    <TableCell>
                      {prescription.refillsRemaining} / {prescription.refillsAllowed}
                      {prescription.refillsRemaining <= 0 && (
                        <Badge variant="destructive" className="ml-2">
                          None left
                        </Badge>
                      )}
                    </TableCell>
                    <TableCell>{prescription.startDate}</TableCell>
                    {canPrescribe && (
                      <TableCell>
                        <Button
                          size="sm"
                          variant="outline"
                          disabled={prescription.refillsRemaining <= 0 || refill.isPending}
                          onClick={() => refill.mutate(prescription.id)}
                        >
                          Refill
                        </Button>
                      </TableCell>
                    )}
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
