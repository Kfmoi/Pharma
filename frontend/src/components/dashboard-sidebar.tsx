"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import { LayoutDashboard, Package, Users, Bell, BarChart3, UserCog, LogOut, Pill } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { ThemeToggle } from "@/components/theme-toggle";
import { api } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";
import { cn } from "@/lib/utils";

const NAV_ITEMS = [
  { href: "/dashboard", label: "Overview", icon: LayoutDashboard, exact: true },
  { href: "/dashboard/inventory", label: "Inventory", icon: Package, exact: false },
  { href: "/dashboard/patients", label: "Patients", icon: Users, exact: false },
  { href: "/dashboard/alerts", label: "Alerts", icon: Bell, exact: false },
  { href: "/dashboard/analytics", label: "Analytics", icon: BarChart3, exact: false },
] as const;

export function DashboardSidebar() {
  const pathname = usePathname();
  const { token, user, logout } = useAuth();

  const { data: alerts } = useQuery({
    queryKey: ["alerts", token],
    queryFn: () => api.listAlerts(token!),
    enabled: !!token,
    refetchInterval: 60_000,
  });
  const openAlertCount = alerts?.length ?? 0;

  return (
    <aside className="bg-sidebar text-sidebar-foreground border-sidebar-border flex h-full w-60 shrink-0 flex-col border-r">
      <div className="flex items-center gap-2 px-5 py-5">
        <div className="bg-sidebar-primary text-sidebar-primary-foreground flex size-7 items-center justify-center rounded-md">
          <Pill className="size-4" />
        </div>
        <span className="text-base font-semibold tracking-tight">PharmaCore</span>
      </div>

      <nav className="flex-1 space-y-1 px-3">
        {NAV_ITEMS.map((item) => {
          const isActive = item.exact ? pathname === item.href : pathname.startsWith(item.href);
          const Icon = item.icon;
          return (
            <Link
              key={item.href}
              href={item.href}
              className={cn(
                "flex items-center justify-between rounded-md px-3 py-2 text-sm font-medium transition-colors",
                isActive
                  ? "bg-sidebar-accent text-sidebar-accent-foreground"
                  : "text-sidebar-foreground/70 hover:bg-sidebar-accent/60 hover:text-sidebar-accent-foreground"
              )}
            >
              <span className="flex items-center gap-2.5">
                <Icon className="size-4" />
                {item.label}
              </span>
              {item.href === "/dashboard/alerts" && openAlertCount > 0 && (
                <Badge variant="destructive" className="h-5 min-w-5 justify-center px-1">
                  {openAlertCount}
                </Badge>
              )}
            </Link>
          );
        })}

        {user?.role === "ADMIN" && (
          <Link
            href="/dashboard/team"
            className={cn(
              "flex items-center gap-2.5 rounded-md px-3 py-2 text-sm font-medium transition-colors",
              pathname.startsWith("/dashboard/team")
                ? "bg-sidebar-accent text-sidebar-accent-foreground"
                : "text-sidebar-foreground/70 hover:bg-sidebar-accent/60 hover:text-sidebar-accent-foreground"
            )}
          >
            <UserCog className="size-4" />
            Team
          </Link>
        )}
      </nav>

      <div className="border-sidebar-border space-y-3 border-t px-3 py-4">
        <div className="flex items-center justify-between px-2">
          <div className="min-w-0">
            <p className="truncate text-sm font-medium">{user?.name}</p>
            <p className="text-sidebar-foreground/60 truncate text-xs">{user?.pharmacyName}</p>
          </div>
          <ThemeToggle />
        </div>
        <Button variant="outline" size="sm" className="w-full justify-start gap-2" onClick={logout}>
          <LogOut className="size-4" />
          Log out
        </Button>
      </div>
    </aside>
  );
}
