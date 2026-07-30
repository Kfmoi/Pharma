"use client";

import { useState, FormEvent } from "react";
import Link from "next/link";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Card, CardHeader, CardTitle, CardDescription, CardContent } from "@/components/ui/card";
import { Table, TableHeader, TableBody, TableRow, TableHead, TableCell } from "@/components/ui/table";
import { api, ApiError } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";

export default function PatientsPage() {
  const { token } = useAuth();
  const queryClient = useQueryClient();

  const { data: patients, isLoading } = useQuery({
    queryKey: ["patients", token],
    queryFn: () => api.listPatients(token!),
    enabled: !!token,
  });

  const [name, setName] = useState("");
  const [dateOfBirth, setDateOfBirth] = useState("");
  const [phone, setPhone] = useState("");
  const [email, setEmail] = useState("");
  const [allergies, setAllergies] = useState("");

  const addPatient = useMutation({
    mutationFn: () =>
      api.createPatient(token!, {
        name,
        dateOfBirth: dateOfBirth || undefined,
        phone: phone || undefined,
        email: email || undefined,
        allergies: allergies || undefined,
      }),
    onSuccess: () => {
      toast.success("Patient added");
      queryClient.invalidateQueries({ queryKey: ["patients", token] });
      setName("");
      setDateOfBirth("");
      setPhone("");
      setEmail("");
      setAllergies("");
    },
    onError: (err) => {
      toast.error(err instanceof ApiError ? err.message : "Failed to add patient");
    },
  });

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    addPatient.mutate();
  }

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-semibold">Patients</h1>
        <p className="text-muted-foreground">Patients registered at your pharmacy.</p>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Add patient</CardTitle>
          <CardDescription>Creates a new patient record.</CardDescription>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit} className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
            <div className="space-y-2 sm:col-span-1 lg:col-span-2">
              <Label htmlFor="name">Name</Label>
              <Input id="name" required value={name} onChange={(e) => setName(e.target.value)} />
            </div>
            <div className="space-y-2">
              <Label htmlFor="dateOfBirth">Date of birth</Label>
              <Input id="dateOfBirth" type="date" value={dateOfBirth} onChange={(e) => setDateOfBirth(e.target.value)} />
            </div>
            <div className="space-y-2">
              <Label htmlFor="phone">Phone</Label>
              <Input id="phone" value={phone} onChange={(e) => setPhone(e.target.value)} />
            </div>
            <div className="space-y-2">
              <Label htmlFor="email">Email</Label>
              <Input id="email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} />
            </div>
            <div className="space-y-2">
              <Label htmlFor="allergies">Allergies</Label>
              <Input id="allergies" value={allergies} onChange={(e) => setAllergies(e.target.value)} />
            </div>
            <div className="flex items-end sm:col-span-3 lg:col-span-1">
              <Button type="submit" className="w-full" disabled={addPatient.isPending}>
                {addPatient.isPending ? "Adding..." : "Add patient"}
              </Button>
            </div>
          </form>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>All patients</CardTitle>
        </CardHeader>
        <CardContent>
          {isLoading ? (
            <p className="text-muted-foreground text-sm">Loading patients...</p>
          ) : !patients || patients.length === 0 ? (
            <p className="text-muted-foreground text-sm">No patients yet. Add your first patient above.</p>
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Name</TableHead>
                  <TableHead>Date of birth</TableHead>
                  <TableHead>Phone</TableHead>
                  <TableHead>Email</TableHead>
                  <TableHead>Allergies</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {patients.map((patient) => (
                  <TableRow key={patient.id}>
                    <TableCell>
                      <Link href={`/dashboard/patients/${patient.id}`} className="font-medium underline-offset-2 hover:underline">
                        {patient.name}
                      </Link>
                    </TableCell>
                    <TableCell>{patient.dateOfBirth ?? "–"}</TableCell>
                    <TableCell>{patient.phone ?? "–"}</TableCell>
                    <TableCell>{patient.email ?? "–"}</TableCell>
                    <TableCell>{patient.allergies ?? "–"}</TableCell>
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
