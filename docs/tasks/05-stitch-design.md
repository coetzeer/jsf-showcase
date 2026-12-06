# 05 - Stitch MCP design generation

**Source:** TASKS_REMAINING section 7. Low priority; blocked on an API key.

## Current state

- `docs/STITCH_DESIGN_BRIEF.md` exists with screen prompts.
- `setup-stitch.sh` exists at the repo root.
- `.vscode/mcp.json` does **not** exist. The earlier TASKS_REMAINING text that it was
  "already configured" was wrong.
- No Stitch-generated HTML or screenshots are committed.

## Tasks

- [ ] Obtain a Stitch API key (stitch.withgoogle.com) — user action
- [ ] Review `setup-stitch.sh`: confirm it reads the key from the environment and does not write it into the repo
- [ ] Create `.vscode/mcp.json` with the Stitch server entry; reference the key by env var, never inline
- [ ] Add `.vscode/mcp.json` to `.gitignore` if it will hold any secret, or commit only the env-var form
- [ ] Generate dashboard, kanban, BuJo daily/monthly, and settings screens from `STITCH_DESIGN_BRIEF.md`
- [ ] Apply the "Editorial Efficiency" design system (DESIGN_SYSTEM.md tokens) to all generated screens
- [ ] Export HTML/CSS and reconcile with `main.css` tokens; record deltas in the brief
- [ ] Store exported screens under `docs/design/stitch/` with a README mapping screen → JSF view

## Acceptance

- Each screen in STITCH_DESIGN_BRIEF has an exported artifact and a mapping to a JSF view.
- No secret is committed.
