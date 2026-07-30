"use client";

import { useState, FormEvent } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Textarea } from "@/components/ui/textarea";
import { Label } from "@/components/ui/label";
import { Badge } from "@/components/ui/badge";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Card, CardHeader, CardTitle, CardDescription, CardContent } from "@/components/ui/card";
import { api, ApiError, PatientNote } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";

const CATEGORY_LABEL: Record<PatientNote["category"], string> = {
  GENERAL: "General",
  CONSULTATION: "Consultation",
  COUNSELING: "Counseling",
};

const CATEGORY_VARIANT: Record<PatientNote["category"], "default" | "secondary" | "outline"> = {
  GENERAL: "outline",
  CONSULTATION: "secondary",
  COUNSELING: "default",
};

export function NotesTab({ patientId }: { patientId: number }) {
  const { token } = useAuth();
  const queryClient = useQueryClient();

  const { data: notes, isLoading } = useQuery({
    queryKey: ["patient-notes", patientId, token],
    queryFn: () => api.listNotes(token!, patientId),
    enabled: !!token,
  });

  const [content, setContent] = useState("");
  const [category, setCategory] = useState<PatientNote["category"]>("GENERAL");

  const addNote = useMutation({
    mutationFn: () => api.createNote(token!, patientId, { content, category }),
    onSuccess: () => {
      toast.success("Note added");
      queryClient.invalidateQueries({ queryKey: ["patient-notes", patientId, token] });
      setContent("");
      setCategory("GENERAL");
    },
    onError: (err) => toast.error(err instanceof ApiError ? err.message : "Failed to add note"),
  });

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    addNote.mutate();
  }

  return (
    <div className="space-y-6">
      <Card>
        <CardHeader>
          <CardTitle>Add note</CardTitle>
          <CardDescription>Visible to everyone with access to this patient.</CardDescription>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit} className="space-y-4">
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-4">
              <div className="space-y-2 sm:col-span-3">
                <Label htmlFor="noteContent">Note</Label>
                <Textarea id="noteContent" required rows={3} value={content} onChange={(e) => setContent(e.target.value)} />
              </div>
              <div className="space-y-2">
                <Label htmlFor="noteCategory">Category</Label>
                <Select value={category} onValueChange={(value) => setCategory(value as PatientNote["category"])}>
                  <SelectTrigger id="noteCategory" className="w-full">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="GENERAL">General</SelectItem>
                    <SelectItem value="CONSULTATION">Consultation</SelectItem>
                    <SelectItem value="COUNSELING">Counseling</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </div>
            <Button type="submit" disabled={!content.trim() || addNote.isPending}>
              {addNote.isPending ? "Adding..." : "Add note"}
            </Button>
          </form>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>Note history</CardTitle>
        </CardHeader>
        <CardContent>
          {isLoading ? (
            <p className="text-muted-foreground text-sm">Loading notes...</p>
          ) : !notes || notes.length === 0 ? (
            <p className="text-muted-foreground text-sm">No notes yet.</p>
          ) : (
            <ul className="divide-border divide-y">
              {notes.map((note) => (
                <li key={note.id} className="space-y-1.5 py-3 first:pt-0">
                  <div className="text-muted-foreground flex items-center gap-2 text-xs">
                    <Badge variant={CATEGORY_VARIANT[note.category]}>{CATEGORY_LABEL[note.category]}</Badge>
                    <span>{note.authorName}</span>
                    <span aria-hidden>·</span>
                    <span>{new Date(note.createdAt).toLocaleString()}</span>
                  </div>
                  <p className="text-sm whitespace-pre-wrap">{note.content}</p>
                </li>
              ))}
            </ul>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
