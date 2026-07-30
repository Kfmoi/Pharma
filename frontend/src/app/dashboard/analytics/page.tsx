"use client";

import { useQuery } from "@tanstack/react-query";
import { Bar, BarChart, CartesianGrid, LabelList, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { AlertTriangle, Bell } from "lucide-react";
import { Card, CardHeader, CardTitle, CardDescription, CardContent } from "@/components/ui/card";
import { api } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";

function StatTile({ label, value, tone }: { label: string; value: number; tone?: "warning" | "critical" }) {
  return (
    <Card>
      <CardHeader>
        <CardDescription className="flex items-center gap-1.5">
          {tone === "warning" && value > 0 && <AlertTriangle className="size-3.5 text-[#fab219]" />}
          {tone === "critical" && value > 0 && <Bell className="size-3.5 text-[#d03b3b]" />}
          {label}
        </CardDescription>
        <CardTitle className="text-3xl">{value.toLocaleString()}</CardTitle>
      </CardHeader>
    </Card>
  );
}

function ChartTooltip({ active, payload }: { active?: boolean; payload?: { payload: { name: string; count: number } }[] }) {
  if (!active || !payload?.length) return null;
  const { name, count } = payload[0].payload;
  return (
    <div className="bg-popover text-popover-foreground border-border rounded-md border px-3 py-2 text-sm shadow-md">
      <div className="font-medium">{name}</div>
      <div className="text-muted-foreground">{count} prescription{count === 1 ? "" : "s"}</div>
    </div>
  );
}

export default function AnalyticsPage() {
  const { token } = useAuth();

  const { data, isLoading } = useQuery({
    queryKey: ["analytics-summary", token],
    queryFn: () => api.getAnalyticsSummary(token!),
    enabled: !!token,
  });

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-semibold">Analytics</h1>
        <p className="text-muted-foreground">A snapshot of activity across your pharmacy.</p>
      </div>

      <div className="grid grid-cols-2 gap-4 lg:grid-cols-5">
        <StatTile label="Patients" value={data?.totalPatients ?? 0} />
        <StatTile label="Prescriptions" value={data?.totalPrescriptions ?? 0} />
        <StatTile label="Inventory batches" value={data?.totalInventoryBatches ?? 0} />
        <StatTile label="Low stock" value={data?.lowStockCount ?? 0} tone="warning" />
        <StatTile label="Open alerts" value={data?.openAlertCount ?? 0} tone="critical" />
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Top medications</CardTitle>
          <CardDescription>Most-prescribed medications by number of prescriptions.</CardDescription>
        </CardHeader>
        <CardContent>
          {isLoading ? (
            <p className="text-muted-foreground text-sm">Loading chart...</p>
          ) : !data || data.topMedications.length === 0 ? (
            <p className="text-muted-foreground text-sm">No prescriptions yet — the chart will populate as you add them.</p>
          ) : (
            <div className="h-72 w-full">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart
                  data={data.topMedications}
                  layout="vertical"
                  margin={{ top: 4, right: 32, bottom: 4, left: 4 }}
                  barSize={20}
                >
                  <CartesianGrid horizontal={false} stroke="var(--chart-grid)" />
                  <XAxis type="number" allowDecimals={false} tick={{ fill: "var(--muted-foreground)", fontSize: 12 }} axisLine={false} tickLine={false} />
                  <YAxis
                    type="category"
                    dataKey="name"
                    width={150}
                    tick={{ fill: "var(--muted-foreground)", fontSize: 12 }}
                    axisLine={false}
                    tickLine={false}
                  />
                  <Tooltip content={<ChartTooltip />} cursor={{ fill: "var(--muted)" }} />
                  <Bar dataKey="count" fill="var(--chart-1)" radius={[0, 4, 4, 0]}>
                    <LabelList dataKey="count" position="right" fill="var(--muted-foreground)" fontSize={12} />
                  </Bar>
                </BarChart>
              </ResponsiveContainer>
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
