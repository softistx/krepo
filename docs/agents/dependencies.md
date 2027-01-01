# Dependency reuse

## Dependency reuse

`libs.versions.toml` at the repo root is the project catalog and **the single place where dependency versions live**. Any dependency used by more than one module — and by default any dependency at all — goes in the catalog and is referenced from modules as `$libs.<alias>`; do not paste versioned Maven coordinates into a `module.yaml`. Alias keys map with dashes becoming dots: `kotest-runner-junit5` → `$libs.kotest.runner.junit5`. Toolchain-provided catalogs (`$kotlin.*`, `$compose.*`) need no catalog entry.

**The toolchain does not read `[bundles]`** — `$libs.bundles.<name>` fails with `No catalog value for the key`. The bundles in this catalog only document which stack a dependency belongs to (nothing in the repo consumes them), and modules must list individual aliases. The catalog serves this repo's own modules and nothing else; an alias no module, template, script or doc example names is deleted rather than kept for a hypothetical consumer.

**The 17 `stx-*` keys in `[versions]` are one per library family, and a script owns them.** Every
`stx-*` alias in `[libraries]` takes `version.ref = "<its family>"` — `stx-jpa-ktor` and
`stx-jpa-spring` both point at `stx-jpa` — so that an example resolves the same version the family
publishes under. `scripts/sync-version.ts` writes every one from the families' `package.json`; never
edit one by hand, and when you add an alias for an artifact that had none, give it its **family's**
ref rather than a version of its own. A family's name is also a `[libraries]` alias, which is why
the script scopes its rewrite to the `[versions]` table.

To share a dependency *set* or settings across modules, use a **module template**: a `<name>.module-template.yaml` with the same shape as `module.yaml` (minus `product:`), pulled in with `apply: [ //name.module-template.yaml ]`. Templates merge dependencies, settings, and repositories, and can apply other templates; check the result with `kotlin show settings -m <module>`.

The catalog's `[bundles]` groupings map to the intended consumer surfaces of this library, which is the fastest way to see which stack a new module belongs to:

- **`compose`** / `compose-test` / `compose-android-test` / `compose-ksp` — Android + Compose client: Material3, Navigation Compose, Room, DataStore, WorkManager, Koin, kotlinx-rpc client.
- **`ktor`** / `ktor-mix` / `ktor-test` — server: Ktor, kotlinx-rpc server, MongoDB Kotlin coroutine driver, Koin, Konform validation, Nimbus JOSE JWT, Spring Security crypto, simple-java-mail, Kotest.
- **`shared`** / `shared-test` — code common to both: kotlinx-serialization, kotlinx-rpc client, bson-kotlinx.
- **`kotlinx`** — coroutines/datetime.

**A module that turns on `settings.ktor` pins the version to the catalog's.** `ktor: enabled` gives
`$ktor.server.core` and the rest from the toolchain's *own* default version, which matched
`ktor = "3.5.2"` in the catalog on 0.12.x by coincidence rather than by construction. Toolchain
0.13.0 moved the default to 3.6.0 while the catalog was still on 3.5.2 — exactly the upgrade this
rule was written for (the catalog has since moved ahead of it, to 3.6.2): without the pin, an artifact this repo names itself (`ktor-server-di`, on
`version.ref = "ktor"`) would now be a different Ktor from `ktor-server-core`. So:

```yaml
settings:
  ktor:
    enabled: true
    version: 3.6.2   # matches `ktor` in libs.versions.toml
```

`./kotlin show settings -m <module>` says which one is in force: `# module.yaml` when it is pinned,
`# default` when the toolchain is choosing. Eighteen modules enable it — `stx-ktor`, every `*-ktor`
integration beside its library, the five Ktor examples and `server/oauth` — and every one of them carries the pin.

**`kotlinx-serialization` follows the toolchain the same way.** `settings.kotlin.serialization: enabled` plus `$kotlin.serialization.json` (0.14 deprecated the old `serialization: json` format value, which added the same artifacts) makes the toolchain add `kotlinx-serialization-core` at its own default (1.11.0 on 0.14.1), so the catalog's `kotlinx-serialization` (the `-json` artifact) stays at that version: a higher one would put `json-jvm:1.12.0` next to `core-jvm:1.11.0` in the POMs, and Maven's nearest-wins rule would keep core 1.11 under json 1.12. Check `./kotlin show settings -m stx-common` and `./kotlin show dependencies -m stx-common` on every toolchain bump.

**Kafka's `lz4-java` is excluded where Kafka resolves** (stx-kafka and its integrations, stx-testing, the two artifacts examples): 0.14 reports a transitive the toolchain cannot use (KTC-6037) and `lz4-java` 1.11.2 uses Gradle capability variants (KTC-5532). `settings.internal.excludeDependencies` is an undocumented, internal setting: drop it once KTC-5532 is fixed. The published POMs are identical with and without it.

**The Kotlin compiler is set by `kotlin.module-template.yaml`** (2.5.0; the toolchain's own default is 2.4.20 on CLI 0.14.1), applied by the publishing and artifacts templates and by every module that applies neither. A template cannot read the catalog, so the catalog's `kotlin = "2.5.0"` entry repeats the number for consumers that need an explicit Kotlin version, and the two move together. It is also what this repo publishes: every POM declares `kotlin-stdlib` at the compiler's version, so moving the template moves that line in every family's next release, and a consumer needs a Kotlin that reads the new metadata (one version back at most). Spring Boot is the same — `springBoot: enabled` without a `version` imports the toolchain's default `spring-boot-dependencies` BOM into the POM (4.1.1 on 0.13.0 and 0.14.1, 4.1.0 on 0.12.2).

A compiler plugin is tied to the compiler, and a bump can break it where no source changed. 0.13.0's Kotlin 2.4.20 failed `server/oauth` inside the Koin compiler plugin 1.1.0 — an `IrGenerationExtensionException` on a removed `getValueArgument` overload, preceded by Koin's own warning that 2.4.20 is newer than it was tested on. `koin-compiler` 1.2.1 fixed that, and Kotlin 2.5.0 broke 1.2.4 the same way (`NoSuchMethodError IrUtilsKt.hasDefaultValue`) with only a beta supporting it, so `server/oauth` now wires Koin with the DSL and no compiler plugin is used. Read that warning as the failure's first line, not as noise.

**No third-party compiler plugin or KSP processor in a published module** (owner, 2026-12-11).
The core stack stays: what JetBrains ships with or for the compiler — kotlinx (serialization,
coroutines, rpc…), Ktor, Compose, and the `allOpen`/`noArg` plugins `stx-jpa` and
`stx-workflow-db` need — moves in step with Kotlin and is used freely. A plugin or processor from
anyone else hooks into compiler internals that change with every Kotlin release, and Koin's broke
two bumps in a row, so a module under `libs/` reaches that library through its runtime API instead
(Koin's DSL, not its annotations). Behind the `stx-*` wrappers a library that keeps breaking is
replaced in one place, and only then does an in-house replacement for a small brick make sense —
never in-house by principle. An example may show a consumer's choice: `examples/demo-client` runs
`ktorfit-ksp` because the OpenAPI generator's Ktorfit client needs it, and that client stays a
consumer's option, not a dependency of any family.
