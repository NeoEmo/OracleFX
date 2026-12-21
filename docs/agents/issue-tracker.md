# Issue tracker: GitHub

Issues live in the repo's GitHub Issues (NeoEmo/OracleFX). Use the `gh` CLI for all operations.

## Conventions

- **Create an issue**: `gh issue create --title "..." --body "..."`.
- **Read an issue**: `gh issue view <number> --json number,title,body,labels,comments`.
- **List issues**: `gh issue list --state open --json number,title,body,labels` with appropriate filters.
- **Blocking**: GitHub native issue dependencies. Add an edge with `gh issue create --blocked-by <n>,<n>` or `gh issue edit <child> --add-blocked-by <blocker>`. Fall back to a `Blocked by: #<n>` line in the body when dependencies are unavailable.
- **Comment on an issue**: `gh issue comment <number> --body "..."`.
- **Apply / remove labels**: `gh issue edit <number> --add-label "..."` / `--remove-label "..."`.
- **Close**: comment with the explanation, then `gh issue close <number>`.

## Pull requests as a request surface

**PRs as a request surface: no.**

## When a skill says "publish to the issue tracker"

Create a GitHub issue.

## When a skill says "fetch the relevant ticket"

Read the issue as described above.
