# Claude Code: working here

## Working here

- **Every PR targets `develop`, never `main`.** Branch off `develop`, `gh pr create --base develop`,
  merge it there. The one exception is a feature too large for a single PR: its slices target that
  feature's integration branch and the integration branch targets `develop` —
  `large-feature-branch-workflow` owns that shape. `main` is fast-forwarded to `develop` right after
  every merge into `develop` — a fast-forward only, never a feature branch merged into it. Check the
  base before opening a PR. The repo's default branch is now `develop`, so `gh pr create` picks the right base on
  its own — pass `--base develop` anyway rather than trusting a setting a fork or a stale clone may
  not share. `git-and-releases.md` has the repair if `main` has been written to directly.
- Prefer `./kotlin show modules` / `show settings -m <module>` / `show dependencies -m <module>` over reading manifests and inferring. They resolve the real model in seconds and surface manifest errors with a line pointer, without a compile.
- Verify load-bearing toolchain claims against the CLI before writing them into docs or skills. Build a throwaway project in the session scratchpad — never inside `libs/` or `plugins/` — and confirm with `./kotlin show`.
- The same rule applies to a library's runtime behaviour, and it is cheaper than it sounds: when a design turns on how a client behaves — which thread a callback arrives on, whether two calls may overlap — write the spec that asks it before writing the design. `ConsumerConfinementTest` and `ConfirmThreadsTest` each need no server, run in milliseconds, and each replaced a confident wrong answer. `coroutines.md` has the two they corrected.

- Document a capability in the same change that adds it, in the file that owns that audience —
  support for a new OpenAPI keyword, format or extension goes in `docs/openapi-support.md`, a new
  `stx.*` property in `docs/spring-configuration.md`, a new Mongo operator or filter token in
  `docs/spring-mongo-queries.md` — not in a module README. A README answers *why the library is
  shaped this way* and stays roughly the size it is; the reference half is the one that grows.
  `documentation.md` has the table.
- Keep files short and single-purpose and follow SOLID — `code-conventions.md` spells out what each principle means in this repo. If a change makes a file mix two concerns, split the file in the same change rather than leaving it for later.
- Coroutines first; when a Java API leaves no choice but an actual thread — `Runtime.addShutdownHook` takes one — write `Thread.ofVirtual().unstarted { }`, never `Thread(…)` and never `startVirtualThread` for a hook. The latter starts immediately, so the hook is registered dead or refused, and the JVM swallows either outcome silently. `coroutines.md` has the reasoning and `ContainerService` the spec.
- A `stx-jpa` query says what it loads. Associations are annotated `LAZY` — Hibernate Reactive
  has no transparent lazy loading, so an unfetched one throws rather than costing a second select —
  and the query names what the caller needs with `fetch` / `fetchEach`, or projects the columns and
  loads no entity. `EAGER` is not the shortcut it looks like: it is the N+1, measured at three
  secondary fetches for three rows in `FetchJoinTest`. `performance.md` has the rule
  and `docs/jpa-criteria.md` the vocabulary. `fetch`/`fetchEach` are for a query; an
  `entityGraph<T>()` is for a `find` or a `get` by identifier, which has no query to join
  on, and for nesting more than one level. Either way `limit`/`offset` silently truncate once a collection is being loaded — only `findPage` refuses
  the combination; on `select(...).limit(...)` and a graph on a query it is on the caller to page owners and
  collections separately.
- A data-access library here offers extensions, not a base class: there is no repository or CRUD
  service in `stx-mongo` or `stx-jpa`, because a class cannot have a `reified` type parameter
  and an extension can — `session.findAll<Purchase>()` needs no `KClass` and no object to construct.
  What a base class used to earn is kept explicitly, in `insertAndRead`, the transaction guard on
  every JPA write verb, and `stampedBy`/`touchedBy`. `docs/shared-code.md` has the rest.
- Look in `libs/core/stx-common` before writing a helper, and move one there when a second module wants it — it holds what is reusable across libraries and apps, and depends on nothing but kotlinx. `docs/shared-code.md` explains which of its three concurrency types fits a given caller; the short version is that a Java callback cannot take a `Mutex`, so it gets a `Mailbox`.
- A Ktor integration assumes the resource is not its own: it takes an `instance` as well as a config, the plugin closes only what it opened (Ktor's DI still closes an adopted `instance` it has resolved; the way out is replacing `onShutdown` in `install(DI)`, shown in the `stx-ktor` README), and registers what it installed with the DI container — unconditionally, no flag, `provideX` is `internal` — so a class built by that container is not forced through `call.x`. Anything `AutoCloseable` closes through `CloseGuard` — Ktor's DI closes what it hands out and a library cannot tell it not to (only the application can, through `onShutdown`), so a second close has to be harmless. `docs/shared-code.md` has all three rules.
- New code goes under `com.softistx.*` — see the package rule in `code-conventions.md`. Nothing new should use the old `dev.nxgt` prefix.
- **A change under `libs/` carries a changeset, and the changeset names the family**: `bun
  changeset`, pick the families, commit the `.changeset/*.md` it writes. A *family* is a directory
  under `libs/<role>/` — a library and its framework integrations share one version, so a change to
  `stx-jpa-spring` releases `stx-jpa`. CI fails a PR without one, naming the families you changed
  and did not declare; `bun changeset --empty` is the explicit "nothing published changes". A
  `major` also has to name its dependents — the guard prints the lines, and `unaffected: <names>`
  in the prose is the way out when the break cannot reach them. Never
  edit a family's `version:` in its `<family>.module-template.yaml` or its key in `[versions]` of
  `libs.versions.toml` by hand — `scripts/sync-version.ts` writes both from the family's
  `package.json`, and moving one without the other leaves an example resolving a coordinate nobody
  published. A new `module.yaml` under `libs/` applies its **family** template, never
  `//publishing.module-template.yaml` directly — that one carries no `version:` on purpose, so a
  module wired wrong fails at publish rather than publishing under someone else's version.
  `docs/releasing.md` owns the circuit. And **a new `//libs/...` dependency across families is also
  an edit to that family's `package.json`** — those `dependencies` are the propagation graph, and
  `bun scripts/graph.ts --check` derives it from the manifests and fails when the two disagree.

- **`scripts/` is TypeScript, run by bun.** No build step and no emitted JavaScript — but bun strips
  types rather than checking them, so run `bun run typecheck` as well as `bun test scripts/` before
  committing a change there. CI runs both.
- Add dependencies by adding a catalog alias to `libs.versions.toml` and referencing `$libs.<alias>` from the module — never paste raw versioned coordinates into a `module.yaml`, and remember `$libs.bundles.*` does not work here.
