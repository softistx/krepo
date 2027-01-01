# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

**Read [AGENTS.md](AGENTS.md) first** — it holds the shared build commands, module layout, and catalog conventions. The notes below are Claude Code specific.

Skills live in `.agents/skills/` (the cross-client Agent Skills convention); `.claude/skills` is a symlink to that directory, so both this repo's other agents and Claude Code load the same files. Edit the real files under `.agents/skills/`.

Read the file below that matches the work, and the topic files `AGENTS.md` lists:

| You are about to | Read |
| --- | --- |
| pick a skill for the task | `docs/agents/claude-skills.md` |
| write code, a changeset, docs or a pull request here | `docs/agents/claude-working-here.md` |

## Traps

- Never pipe a `./kotlin` command into `tail`/`grep` — the pipeline reports the filter's exit code, so a failed build reads as success. Redirect to a file, echo `$?`, then read the file. A KSP or compile failure was masked this way twice in this repo.
- Check `docker ps` before starting a container, and stop what you start. These services do not all fit at once on a 16 GiB laptop — the Kafka cluster alone is ~1.9 GiB, and starting it alongside the rest once put one into the OOM killer, which killed the running IDE rather than anything of ours. `docs/agents/performance.md` has the rest.
- Give build and test commands a generous timeout. The first `./kotlin build`/`./kotlin test` after a toolchain change downloads the compiler, a JRE, and dependencies into `~/.cache/JetBrains/Kotlin`, which can far exceed the default two-minute Bash timeout.
- Never introduce Gradle files to "fix" a build. If something needs a build feature this repo lacks, it belongs in a toolchain plugin module under `plugins/`, not in a `build.gradle.kts`.
- Run `ktlint -F --relative "**/*.kt" "!build/**"` before committing Kotlin changes. The exclusion matters — without it ktlint lints generated output and reports thousands of violations in files nobody edits.
- The Maven group is `io.github.softistx`; the Kotlin package prefix is `com.softistx`. They are
  independent and both are correct — do not "fix" one to match the other.
