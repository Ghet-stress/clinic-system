# Clinic Agents Kit (OpenCode + local Ollama)

## Setup
1. Copy this folder's contents into your new project folder (the one with docs/SPEC.md).
2. Save your full spec as `docs/SPEC.md`.
3. Make sure Ollama is running with `qwen3.6:35b` pulled (`ollama pull qwen3.6:35b`).
4. `git init`, then run `opencode` in the project folder.
   OpenCode reads `AGENTS.md` and `opencode.json` automatically.

## Using the agents
- Press **Tab** to cycle agents, or use the agent selector in OpenCode. The agents are: architect, security-engineer, db-engineer, service-engineer, ui-developer, api-engineer, web-ui-developer, pdf-engineer, test-engineer, reviewer, docs-writer, release-engineer.
- Prompt template (copy/paste):

  `Do task T1.2 from docs/TASKS.md. Read only AGENTS.md and what the task needs.`

- Work in this loop for every task:
  1. Start a NEW session (keeps the 32k context clean).
  2. Select the agent named in the task.
  3. Give the prompt above with the task ID.
  4. Check the result, run `mvn -q test`, then `git commit -am "T1.2 done"`.
  5. If it loops or gets confused: `git checkout .`, new session, retry with a more specific prompt.

## Tips for the local model
- If a task is too big, ask the agent to split it into sub-steps and do only the first.
- Name the exact files in your prompt when you can.
- Tasks marked 🔒 are security-critical: run the `reviewer` agent, and get an independent review (Claude or a professional) before using real patient data.
- Slow reasoning? In plain `ollama run`, `/set nothink` disables thinking; for agents, keep thinking on for security tasks.

## Folder layout
- `AGENTS.md`: rules loaded every session (kept short on purpose)
- `opencode.json`: provider + the 12 agents
- `agents/*.md`: each agent's instructions
- `docs/TASKS.md`: the ordered task list

- `docs/MOBILE_ACCESS_DESIGN.md`: design of the phone/tablet access (read by the api/web agents)
