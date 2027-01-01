# Module layout

## Module layout

Sources in `src/`, tests in `test/`, test-only resources in `testResources/`:

```yaml
# libs/<role>/<name>/module.yaml
product: jvm/lib          # or kmp/lib, jvm/app, ...

apply:
  - //common.module-template.yaml   # shared config, see below

dependencies:
  - //libs/core/stx-common          # another module — path from the project root
  - $libs.kotlinx.serialization     # project catalog alias

test-dependencies:
  - $libs.kotest.runner.junit5
```

**Local modules come first in every dependency list**, before any `$libs.*` or `$spring.*` alias.
A module's own composition — what it is built out of — reads before what it borrows from the
outside, and a `//libs/` entry buried between two catalog aliases is the one a reader misses when
asking what a module actually depends on.

Modules are registered in `project.yaml`, and this repo registers them **by glob**, so a new module under `libs/<role>/`, `libs/<role>/<family>/`, `plugins/`, `examples/<name>/` or `examples/<group>/<name>/` is picked up without editing the file:

```yaml
modules:
  - examples/*
  - examples/*/*
  - libs/*/*
  - libs/*/*/*
  - plugins/*
```

Only directories that directly contain a `module.yaml` are matched, so grouping directories — `examples/material-demo`, the role folders under `libs/`, a family such as `libs/api/stx-graphix` — and every `src/`, `test/` and `build/` are ignored. Two ways a glob goes wrong: `**` is rejected — express depth with successive `*` segments, which is why `examples/*` and `examples/*/*` are both listed — and a pattern matching *nothing* is reported (a weak warning, re-measured on 0.14.1, seen when `libs/*` outlived the last module directly under `libs/`), so don't add a line for a directory that doesn't exist yet. There is no nesting: one `project.yaml` defines the project root, it has no include directive, and module dependencies may not cross a project boundary.

**`libs/` is grouped by role, and a role folder is ownership, not a build boundary.** Six folders,
each with its own line in `.github/CODEOWNERS`:

| folder | libraries |
| --- | --- |
| `libs/core` | stx-common, stx-testing, stx-ktor, stx-spring-boot |
| `libs/data` | stx-jpa, stx-mongo, stx-redis, stx-storage, stx-migrations |
| `libs/messaging` | stx-amqp, stx-kafka, stx-workflow |
| `libs/api` | stx-graphix, stx-openapi-generator, stx-i18n |
| `libs/observability` | stx-telemetry |
| `libs/ui` | stx-material |

Nothing in the build knows about them. A module in `libs/data` depends on one in `libs/core` by `//`
path exactly as before, and families cross roles freely — `stx-workflow-db` needs jpa, mongo and
redis, `stx-spring-boot` needs i18n and mongo-spring. That is also why this is one repository:
splitting by role was weighed and rejected, because every such edge would become a published-version
hop and a change to `stx-common` a release in every other repository. A new library goes in the
folder of the role it serves; if none fits, add a folder, a `CODEOWNERS` line and a row here.

**A library with framework integrations is a family directory.** `libs/<role>/<name>/` then contains
no `module.yaml` of its own; the library itself is `libs/<role>/<name>/<name>/`, and each framework
integration is a sibling beside it — `libs/data/stx-jpa/stx-jpa`, `…/stx-jpa-ktor`,
`…/stx-jpa-spring`. That is what lets an integration be published, versioned and depended on without
the hub it used to live in. A library with none — `stx-common`, `stx-testing`, `stx-ktor`,
`stx-spring-boot`, `stx-openapi-generator`, `stx-material` — sits directly at `libs/<role>/<name>/`.
Either way a module's name is its own directory name, so neither the family nor the role folder
changes a coordinate: `libs/data/stx-jpa/stx-jpa` publishes as `io.github.softistx:stx-jpa`.

Rules that are easy to get wrong:

- **A module's name is its directory name, and it must be unique across the whole project.** There is no `name:` property in `module.yaml` (it fails with `Unknown property`), and a `modules:` entry is a path string, not a mapping — so two directories called `android` under different parents abort *every* command with `Module name 'android' is not unique`. `-m` takes the bare name only, never a path, so there is no way to disambiguate after the fact. Hence `md-catalog`/`md-desktop`/`md-android` rather than `catalog`/`desktop`/`android`: prefix a demo's modules so the next demo can have the same shapes. `description:` gives a module a readable label in `kotlin show modules`, but does not change its name.
- **Module dependency paths start with `//`** and are relative to the project root. A bare `libs/core/stx-common` is read as an *external* Maven coordinate; relative forms (`./nested`, `../sibling`) work but the docs warn they may be deprecated.
- `module.yaml` is schema-validated: an unknown property fails the command with a pointer to the offending line, so a passing `kotlin show modules` is a cheap syntax check after editing a manifest.
- Dependencies are **not transitive at compile time** — a dependent module sees a library only if the producing module marks it `exported: true` (Gradle's `api()`).
- Tests use kotlin-test with **JUnit 5** by default on JVM/Android; change via `settings.junit`.
