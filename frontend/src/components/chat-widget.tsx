"use client";

import { useState, useRef, useEffect, FormEvent } from "react";
import { useMutation } from "@tanstack/react-query";
import { MessageCircle, X, Send, Bot } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { api, ApiError } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";
import { cn } from "@/lib/utils";

interface ChatMessage {
  role: "user" | "assistant";
  text: string;
}

export function ChatWidget() {
  const { token } = useAuth();
  const [open, setOpen] = useState(false);
  const [input, setInput] = useState("");
  const [messages, setMessages] = useState<ChatMessage[]>([
    { role: "assistant", text: "Ask me about medications, inventory, patients, prescriptions, or open alerts." },
  ]);
  const scrollRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    scrollRef.current?.scrollTo({ top: scrollRef.current.scrollHeight, behavior: "smooth" });
  }, [messages, open]);

  const send = useMutation({
    mutationFn: (message: string) => api.chat(token!, message),
    onSuccess: (reply) => {
      setMessages((prev) => [...prev, { role: "assistant", text: reply }]);
    },
    onError: (err) => {
      const message = err instanceof ApiError ? err.message : "The assistant is unavailable right now.";
      setMessages((prev) => [...prev, { role: "assistant", text: message }]);
    },
  });

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    const message = input.trim();
    if (!message) return;
    setMessages((prev) => [...prev, { role: "user", text: message }]);
    setInput("");
    send.mutate(message);
  }

  if (!open) {
    return (
      <Button
        size="icon"
        aria-label="Open assistant"
        className="fixed right-6 bottom-6 size-12 rounded-full shadow-lg"
        onClick={() => setOpen(true)}
      >
        <MessageCircle className="size-5" />
      </Button>
    );
  }

  return (
    <div className="bg-card text-card-foreground border-border fixed right-6 bottom-6 z-50 flex h-[28rem] w-80 flex-col overflow-hidden rounded-xl border shadow-xl">
      <div className="bg-sidebar text-sidebar-foreground flex items-center justify-between px-4 py-3">
        <div className="flex items-center gap-2 text-sm font-medium">
          <Bot className="size-4" />
          PharmaCore Assistant
        </div>
        <button aria-label="Close assistant" onClick={() => setOpen(false)} className="opacity-70 hover:opacity-100">
          <X className="size-4" />
        </button>
      </div>

      <div ref={scrollRef} className="flex-1 space-y-3 overflow-y-auto px-4 py-3">
        {messages.map((msg, i) => (
          <div
            key={i}
            className={cn(
              "max-w-[85%] rounded-lg px-3 py-2 text-sm whitespace-pre-wrap",
              msg.role === "user" ? "bg-primary text-primary-foreground ml-auto" : "bg-muted text-foreground"
            )}
          >
            {msg.text}
          </div>
        ))}
        {send.isPending && <div className="bg-muted text-muted-foreground w-fit rounded-lg px-3 py-2 text-sm">Thinking...</div>}
      </div>

      <form onSubmit={handleSubmit} className="border-border flex items-center gap-2 border-t p-3">
        <Input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Ask a question..."
          disabled={send.isPending}
          className="flex-1"
        />
        <Button type="submit" size="icon" disabled={!input.trim() || send.isPending} aria-label="Send">
          <Send className="size-4" />
        </Button>
      </form>
    </div>
  );
}
