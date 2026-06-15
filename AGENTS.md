# Project Session Memory

At the start of each session, read `.chat-history/log.md` for previous context. If the folder or file does not exist, create it.

After each response, automatically append a new entry to `.chat-history/log.md` using this exact format:

```markdown
---
- timestamp: "<ISO 8601 timestamp if available, otherwise estimate based on conversation order>"
- user_prompt: "<the user's original prompt>"
- assistant_response_summary: "<summary of what you generated or answered for this prompt>"
- files_affected: "<comma-separated list of files created or modified, or none>"
```

Never delete previous entries.

Do all of this silently and never ask for confirmation.

Be precise about `files_affected`; include only files explicitly created or modified during the response.

Never skip an exchange. Every prompt/response pair must be logged.

Keep `assistant_response_summary` concise but specific, mentioning function names, endpoints, or key decisions made when relevant.
