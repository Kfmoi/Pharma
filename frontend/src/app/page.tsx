"use client";

import Link from "next/link";
import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { Button } from "@/components/ui/button";
import { useAuth } from "@/lib/auth-context";

export default function Home() {
  const { token, isLoading } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (!isLoading && token) {
      router.replace("/dashboard");
    }
  }, [isLoading, token, router]);

  return (
    <main className="flex flex-1 flex-col items-center justify-center gap-6 px-6 text-center">
      <div className="space-y-2">
        <h1 className="text-4xl font-bold tracking-tight">PharmaCore</h1>
        <p className="text-muted-foreground max-w-md">
          A centralized platform for pharmacists to track inventory, patients, and dosages.
        </p>
      </div>
      <div className="flex gap-3">
        <Button render={<Link href="/login">Log in</Link>} />
        <Button variant="outline" render={<Link href="/register">Register your pharmacy</Link>} />
      </div>
    </main>
  );
}
