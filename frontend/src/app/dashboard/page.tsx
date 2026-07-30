"use client";

import { useQuery } from "@tanstack/react-query";
import { Card, CardHeader, CardTitle, CardDescription, CardContent } from "@/components/ui/card";
import { api } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";

export default function DashboardOverviewPage() {
  const { token, user } = useAuth();

  const { data: batches } = useQuery({
    queryKey: ["inventory", token],
    queryFn: () => api.listInventory(token!),
    enabled: !!token,
  });

  const lowStockCount = batches?.filter((b) => b.lowStock).length ?? 0;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold">Welcome back, {user?.name}</h1>
        <p className="text-muted-foreground">Here&apos;s what&apos;s happening at {user?.pharmacyName}.</p>
      </div>
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <Card>
          <CardHeader>
            <CardDescription>Inventory batches</CardDescription>
            <CardTitle className="text-3xl">{batches?.length ?? "–"}</CardTitle>
          </CardHeader>
        </Card>
        <Card>
          <CardHeader>
            <CardDescription>Low stock alerts</CardDescription>
            <CardTitle className="text-3xl">{lowStockCount}</CardTitle>
          </CardHeader>
          <CardContent className="text-muted-foreground text-sm">
            Batches at or below their reorder threshold.
          </CardContent>
        </Card>
        <Card>
          <CardHeader>
            <CardDescription>Role</CardDescription>
            <CardTitle className="text-3xl">{user?.role}</CardTitle>
          </CardHeader>
        </Card>
      </div>
    </div>
  );
}
