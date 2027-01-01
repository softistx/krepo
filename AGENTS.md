# AGENTS.md

Shared guidance for any coding agent working in this repository.

## What this repo is

`nxgt-krepo` is a multi-module Kotlin library repository built with the **JetBrains Kotlin Toolchain 0.14+** (the `kotlin` CLI, formerly Amper) — *not* Gradle and *not* Maven. There is no `build.gradle.kts`, no `settings.gradle.kts`, and no `gradlew`.

Directories with a `module.yaml` are modules, registered by glob in `project.yaml`:
`libs/<role>/` (core, data, messaging, api, observability, ui), `plugins/` (toolchain plugins) and
`examples/` (they consume published artifacts). Versions live in `libs.versions.toml`, build scripts
in `scripts/` (TypeScript, run by bun), skills in `.agents/skills/`. Every module's packages start
with `com.softistx`; the Maven group is `io.github.softistx`.

## Read before you work

| You touch | Read |
| --- | --- |
| you need to know what a module or library is for | `docs/agents/module-map.md` |
| the OpenAPI generator, `plugins/openapi` or a module that turns it on | `docs/agents/openapi-generator.md` |
| a skill under `.agents/skills/` or an instruction file (`AGENTS.md`, `CLAUDE.md`, `.grok/`) | `docs/agents/skills.md` |
| a component or a style in `libs/ui/stx-material` | `docs/agents/compose-components.md` |
| anything under `libs/`, `examples/` or `server/` (publish to `mavenLocal` is part of the change) | `docs/agents/examples-and-publishing.md` |
| the `./kotlin` wrapper, the toolchain version, or a build failing on macOS | `docs/agents/toolchain-wrapper.md` |
| a `module.yaml`, `project.yaml`, a new module or library family | `docs/agents/module-layout.md` |
| `libs.versions.toml`, a module template, Ktor, serialization, the compiler or a compiler plugin | `docs/agents/dependencies.md` |
| suspending code, a blocking client, a callback, a lock or a thread | `docs/agents/coroutines.md` |
| a client's lifetime, batching, backpressure, a JPA query or a spec against a container | `docs/agents/performance.md` |
| a README, `docs/` or any other documentation (every behaviour change) | `docs/agents/documentation.md` |
| a new file, package or spec (size, SOLID, `FeatureSpec`, package layout) | `docs/agents/code-conventions.md` |
| a branch, a pull request, a changeset or the `main` fast-forward | `docs/agents/git-and-releases.md` |

Claude Code also has `docs/agents/claude-skills.md` and `docs/agents/claude-working-here.md`, listed in `CLAUDE.md`.

## Traps

- Every pull request targets `develop`; `main` is fast-forwarded to it after each merge.
- A change under `libs/` carries a changeset naming its family, or `bun changeset --empty`.
- Never pipe a `./kotlin` command into `tail` or `grep`: redirect to a file and echo `$?`.
- Check Material 3 before writing a `libs/ui/stx-material` component.

## Commands

The toolchain finds the project by walking up from the working directory, so these work anywhere inside the repo.

```bash
./kotlin build                      # compile + link everything
./kotlin build -m <module>          # one module (repeatable)
./kotlin build -v release           # debug is the default variant
./kotlin test                       # run all tests
./kotlin check                      # run all checks; ./kotlin show checks lists them
./kotlin run -m <module>            # run an application module
./kotlin publish -m stx-mongo mavenLocal   # publish one library; see Publishing below for why -m
                                           # run this in every change that touches libs/
./kotlin clean                      # drop build/ and project caches
```

## Publishing

Every module under `libs/` publishes as `io.github.softistx:<module-name>:<version>` to Maven Central.
[`docs/releasing.md`](docs/releasing.md) owns the whole circuit; what an agent has to do is:

- **A change under `libs/` carries a changeset naming the family it releases** (`bun changeset`,
  or `bun changeset --empty` when nothing published changes). A `major` also names its dependents.
- **Never edit a version by hand** — not a family's `version:` in its `<family>.module-template.yaml`,
  not its key in `[versions]` of `libs.versions.toml`. `scripts/sync-version.ts` writes both from the
  family's `package.json`.
- **A new `module.yaml` under `libs/` applies its family's template**, never
  `//publishing.module-template.yaml` directly, and a new `//libs/...` dependency across families is
  also an edit to that family's `package.json` (`bun scripts/graph.ts --check`).
- **Publishing runs from the "Version Packages" PR**: merge it and the Release workflow publishes what
  moved, tags each family `<family>@<version>`, and cuts one GitHub release. Nobody publishes by hand,
  and the Portal's `manual` mode means a human releases the upload.
- **`main` is fast-forwarded to `develop`** after the merge; a release is never cut from `main`.
- **Maven Central and signing stay out of the committed template** (`scripts/enable-central.ts` adds
  them in the release job), so the `publish mavenLocal` every contributor runs keeps working.
- `scripts/` is TypeScript run by bun: `bun run typecheck` as well as `bun test scripts/`.
- The publish-to-`mavenLocal` commands, `scripts/modules.ts`, and the things about `kotlin publish`
  that are not guessable (no `-m` fails, the publish cache, `- bom:` entries) are in
  `docs/releasing.md`; the mavenLocal step each change owes is in `docs/agents/examples-and-publishing.md`.


Running a single test:

```bash
# A filter needs -m: without it the CLI refuses ("required to use --include-module").
./kotlin test -m my-module --include-classes 'com.example.MyTest'       # one class: exact FQN, repeatable
./kotlin test -m my-module --include-test com.example.MyTest.myTestMethod   # one method; a bare class name finds nothing
# Do not use a wildcard in --include-classes: here it did not narrow, even a pattern matching
# nothing ran the whole module. Name each class in full.
```

Inspecting the resolved project model — cheap, and it catches manifest errors without a compile:

```bash
./kotlin show modules                    # module names accepted by -m
./kotlin show settings -m <module>       # effective config after templates merge
./kotlin show dependencies -m <module>   # proves a dependency actually resolves
./kotlin show tasks
```


### Shared code

Everything reusable lives in `libs/core/stx-common` (kotlinx only, no other dependency), and a helper
moves there when a *second* caller appears, not before. A data-access library offers extensions, not a
base class. Anything `AutoCloseable` closes idempotently through `CloseGuard`. A library edge in an
integration module is `exported`, not `compile-only`. The reasoning, the concurrency types
(`Mutex`, `Mailbox`, ...) and the integration-module layout are in [`docs/shared-code.md`](docs/shared-code.md).

### Local services

Nothing needs a service running and nothing finds one by guessing: Docker containers start per run, or
the exported variables point at a server you already have. **Run `docker ps` before pulling an image or
starting a container, and stop what you start**: the services do not all fit on a 16 GiB laptop. A spec
never flushes or touches what it did not create. Resolution order, CI, the Kafka cluster, credentials and
`/etc/hosts` are in [`docs/local-services.md`](docs/local-services.md).


## Formatting

- **Formatting is ktlint's job**, configured by `.editorconfig` at the repo root (wildcard imports
  are allowed there; everything else is ktlint's `ktlint_official` style). `./kotlin check` does
  *not* run it — `./kotlin show checks` lists only `tests` — so run it yourself before committing,
  excluding generated output:

  ```bash
  ktlint --relative "**/*.kt" "!build/**"        # report
  ktlint -F  --relative "**/*.kt" "!build/**"    # fix what it can
  ```

  Without the `!build/**` exclusion it lints KSP and plugin output and drowns you in thousands of
  violations in files nobody edits. The `filename` rule is the one `-F` cannot fix: a file's name
  must be PascalCase, so `Main.kt`/`DemoServer.kt`, never `main.kt`.
