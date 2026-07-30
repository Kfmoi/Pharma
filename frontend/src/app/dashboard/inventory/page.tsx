"use client";

import { useState, FormEvent } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { Search } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Badge } from "@/components/ui/badge";
import { Card, CardHeader, CardTitle, CardDescription, CardContent } from "@/components/ui/card";
import { Table, TableHeader, TableBody, TableRow, TableHead, TableCell } from "@/components/ui/table";
import { api, ApiError } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";

export default function InventoryPage() {
  const { token } = useAuth();
  const queryClient = useQueryClient();

  const { data: batches, isLoading } = useQuery({
    queryKey: ["inventory", token],
    queryFn: () => api.listInventory(token!),
    enabled: !!token,
  });

  const [ndcQuery, setNdcQuery] = useState("");
  const [medName, setMedName] = useState("");
  const [form, setForm] = useState("");
  const [strength, setStrength] = useState("");
  const [manufacturer, setManufacturer] = useState("");
  const [ndcCode, setNdcCode] = useState("");
  const [lotNumber, setLotNumber] = useState("");
  const [quantity, setQuantity] = useState(0);
  const [reorderThreshold, setReorderThreshold] = useState(10);
  const [expirationDate, setExpirationDate] = useState("");

  const lookupNdc = useMutation({
    mutationFn: () => api.lookupDrugByNdc(token!, ndcQuery),
    onSuccess: (result) => {
      setMedName(result.name);
      setForm(result.form ?? "");
      setStrength(result.strength ?? "");
      setManufacturer(result.manufacturer ?? "");
      setNdcCode(result.ndcCode ?? ndcQuery);
      toast.success(`Found ${result.name}`);
    },
    onError: (err) => {
      toast.error(err instanceof ApiError ? err.message : "No drug found for that NDC");
    },
  });

  const addBatch = useMutation({
    mutationFn: async () => {
      const medication = await api.createMedication(token!, { name: medName, form, strength, manufacturer, ndcCode: ndcCode || undefined });
      return api.createInventoryBatch(token!, {
        medicationId: medication.id,
        lotNumber,
        quantity,
        reorderThreshold,
        expirationDate: expirationDate || undefined,
      });
    },
    onSuccess: () => {
      toast.success("Inventory batch added");
      queryClient.invalidateQueries({ queryKey: ["inventory", token] });
      setNdcQuery("");
      setMedName("");
      setForm("");
      setStrength("");
      setManufacturer("");
      setNdcCode("");
      setLotNumber("");
      setQuantity(0);
      setReorderThreshold(10);
      setExpirationDate("");
    },
    onError: (err) => {
      toast.error(err instanceof ApiError ? err.message : "Failed to add batch");
    },
  });

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    addBatch.mutate();
  }

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-semibold">Inventory</h1>
        <p className="text-muted-foreground">Medications and stock currently tracked at your pharmacy.</p>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Add medication &amp; batch</CardTitle>
          <CardDescription>Creates a new medication entry and its first inventory batch.</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="bg-muted/40 flex flex-wrap items-end gap-3 rounded-md border p-3">
            <div className="min-w-48 flex-1 space-y-2">
              <Label htmlFor="ndcQuery">Look up by NDC</Label>
              <Input
                id="ndcQuery"
                placeholder="e.g. 0069-3150"
                value={ndcQuery}
                onChange={(e) => setNdcQuery(e.target.value)}
              />
            </div>
            <Button
              type="button"
              variant="outline"
              disabled={!ndcQuery || lookupNdc.isPending}
              onClick={() => lookupNdc.mutate()}
            >
              <Search className="size-4" />
              {lookupNdc.isPending ? "Looking up..." : "Look up"}
            </Button>
            <p className="text-muted-foreground w-full text-xs">
              Pulls name, form, strength, and manufacturer from the FDA&apos;s public NDC directory.
            </p>
          </div>

          <form onSubmit={handleSubmit} className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
            <div className="space-y-2 sm:col-span-1 lg:col-span-2">
              <Label htmlFor="medName">Medication name</Label>
              <Input id="medName" required value={medName} onChange={(e) => setMedName(e.target.value)} />
            </div>
            <div className="space-y-2">
              <Label htmlFor="form">Form</Label>
              <Input id="form" placeholder="tablet" value={form} onChange={(e) => setForm(e.target.value)} />
            </div>
            <div className="space-y-2">
              <Label htmlFor="strength">Strength</Label>
              <Input id="strength" placeholder="200mg" value={strength} onChange={(e) => setStrength(e.target.value)} />
            </div>
            <div className="space-y-2">
              <Label htmlFor="manufacturer">Manufacturer</Label>
              <Input id="manufacturer" value={manufacturer} onChange={(e) => setManufacturer(e.target.value)} />
            </div>
            <div className="space-y-2">
              <Label htmlFor="lotNumber">Lot number</Label>
              <Input id="lotNumber" value={lotNumber} onChange={(e) => setLotNumber(e.target.value)} />
            </div>
            <div className="space-y-2">
              <Label htmlFor="expirationDate">Expiration date</Label>
              <Input
                id="expirationDate"
                type="date"
                value={expirationDate}
                onChange={(e) => setExpirationDate(e.target.value)}
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="quantity">Quantity</Label>
              <Input
                id="quantity"
                type="number"
                min={0}
                required
                value={quantity}
                onChange={(e) => setQuantity(Number(e.target.value))}
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="reorderThreshold">Reorder threshold</Label>
              <Input
                id="reorderThreshold"
                type="number"
                min={0}
                value={reorderThreshold}
                onChange={(e) => setReorderThreshold(Number(e.target.value))}
              />
            </div>
            <div className="flex items-end sm:col-span-3 lg:col-span-1">
              <Button type="submit" className="w-full" disabled={addBatch.isPending}>
                {addBatch.isPending ? "Adding..." : "Add batch"}
              </Button>
            </div>
          </form>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>Current stock</CardTitle>
        </CardHeader>
        <CardContent>
          {isLoading ? (
            <p className="text-muted-foreground text-sm">Loading inventory...</p>
          ) : !batches || batches.length === 0 ? (
            <p className="text-muted-foreground text-sm">No inventory yet. Add your first batch above.</p>
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Medication</TableHead>
                  <TableHead>Lot</TableHead>
                  <TableHead>Quantity</TableHead>
                  <TableHead>Reorder threshold</TableHead>
                  <TableHead>Expiration</TableHead>
                  <TableHead>Status</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {batches.map((batch) => (
                  <TableRow key={batch.id}>
                    <TableCell>
                      <div className="font-medium">{batch.medication.name}</div>
                      <div className="text-muted-foreground text-xs">
                        {[batch.medication.form, batch.medication.strength].filter(Boolean).join(" · ")}
                      </div>
                    </TableCell>
                    <TableCell>{batch.lotNumber ?? "–"}</TableCell>
                    <TableCell>{batch.quantity}</TableCell>
                    <TableCell>{batch.reorderThreshold}</TableCell>
                    <TableCell>{batch.expirationDate ?? "–"}</TableCell>
                    <TableCell>
                      {batch.lowStock ? <Badge variant="destructive">Low stock</Badge> : <Badge variant="secondary">OK</Badge>}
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
