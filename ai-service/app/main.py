import logging

import anthropic
from anthropic import Anthropic
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel

from .config import settings
from .tools import build_tools

logger = logging.getLogger(__name__)

app = FastAPI(title="PharmaCore AI Service")

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.cors_allowed_origins,
    allow_methods=["*"],
    allow_headers=["*"],
)

client = Anthropic(api_key=settings.anthropic_api_key)

SYSTEM_PROMPT = (
    "You are PharmaCore's assistant for pharmacists. Answer questions about "
    "medications, current inventory, patients, prescriptions, and open alerts "
    "using the tools available to you. Be concise and factual, and say so "
    "plainly if a tool call fails or a question is outside what the "
    "available tools can answer. Never invent medication, dosage, or refill "
    "information that isn't returned by a tool call."
)


class ChatRequest(BaseModel):
    message: str
    token: str | None = None


class ChatResponse(BaseModel):
    reply: str


@app.get("/health")
def health() -> dict:
    return {"status": "ok"}


@app.post("/chat", response_model=ChatResponse)
def chat(request: ChatRequest) -> ChatResponse:
    tools = build_tools(request.token)
    try:
        runner = client.beta.messages.tool_runner(
            model="claude-opus-5",
            max_tokens=1024,
            system=SYSTEM_PROMPT,
            tools=tools,
            messages=[{"role": "user", "content": request.message}],
        )
        final_message = runner.until_done()
    except anthropic.AuthenticationError:
        logger.error("Anthropic API authentication failed; check ANTHROPIC_API_KEY")
        raise HTTPException(status_code=502, detail="The assistant is not configured correctly.")
    except anthropic.APIError:
        logger.exception("Anthropic API request failed")
        raise HTTPException(status_code=502, detail="The assistant is temporarily unavailable.")

    reply = "\n".join(block.text for block in final_message.content if block.type == "text")
    return ChatResponse(reply=reply)
