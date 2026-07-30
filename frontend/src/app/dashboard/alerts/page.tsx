"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { RefreshCw, CheckCircle2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Card, CardHeader, CardTitle, CardDescription, CardContent } from "@/components/ui/card";
import { api, ApiError, Alert } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";

const TYPE_LABEL: Record<Alert["type"], string> = {
  LOW_STOCK: "Low stock",
  EXPIRING: "Expiring soon",
  REFILL_DUE: "No refills left",
};

const TYPE_VARIANT: Record<Alert["type"], "destructive" | "outline" | "secondary"> = {
  LOW_STOCK: "destructive",
  EXPIRING: "outline",
  REFILL_DUE: "secondary",
};

export default function AlertsPage() {
  const { token } = useAuth();
  const queryClient = useQueryClient();

  const { data: alerts, isLoading } = useQuery({
    queryKey: ["alerts", token],
    queryFn: () => api.listAlerts(token!),
    enabled: !!token,
  });

  const invalidate = () => queryClient.invalidateQueries({ queryKey: ["alerts", token] });

  const scan = useMutation({
    mutationFn: () => api.scanAlerts(token!),
    onSuccess: () => {
      toast.success("Scan complete");
      invalidate();
    },
    onError: (err) => toast.error(err instanceof ApiError ? err.message : "Scan failed"),
  });

  const resolve = useMutation({
    mutationFn: (alertId: number) => api.resolveAlert(token!, alertId),
    onSuccess: () => {
      toast.success("Alert resolved");
      invalidate();
    },
    onError: (err) => toast.error(err instanceof ApiError ? err.message : "Failed to resolve alert"),
  });

  return (
    <div className="space-y-8">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-semibold">Alerts</h1>
          <p className="text-muted-foreground">Low stock, expiring inventory, and exhausted refills.</p>
        </div>
        <Button variant="outline" onClick={() => scan.mutate()} disabled={scan.isPending}>
          <RefreshCw className={`size-4 ${scan.isPending ? "animate-spin" : ""}`} />
          Scan now
        </Button>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Open alerts</CardTitle>
          <CardDescription>Alerts are also scanned automatically once an hour.</CardDescription>
        </CardHeader>
        <CardContent>
          {isLoading ? (
            <p className="text-muted-foreground text-sm">Loading alerts...</p>
          ) : !alerts || alerts.length === 0 ? (
            <div className="text-muted-foreground flex items-center gap-2 py-6 text-sm">
              <CheckCircle2 className="size-4" />
              No open alerts. Everything looks good.
            </div>
          ) : (
            <ul className="divide-border divide-y">
              {alerts.map((alert) => (
                <li key={alert.id} className="flex items-center justify-between gap-4 py-3">
                  <div className="flex items-center gap-3">
                    <Badge variant={TYPE_VARIANT[alert.type]}>{TYPE_LABEL[alert.type]}</Badge>
                    <span className="text-sm">{alert.message}</span>
                  </div>
                  <Button
                    size="sm"
                    variant="ghost"
                    disabled={resolve.isPending}
                    onClick={() => resolve.mutate(alert.id)}
                  >
                    Resolve
                  </Button>
                </li>
              ))}
            </ul>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
