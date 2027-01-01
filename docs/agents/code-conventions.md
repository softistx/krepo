# Code conventions

- **Keep files short and single-purpose.** One file holds one concern; when two things could be
  separated cleanly, separate them. A file growing past roughly 150 lines is a signal to split it,
  not a threshold to argue with — split by responsibility, never by line count.
- **Follow SOLID, strictly.** In practice, here:
  - *Single responsibility* — the parser reads the spec, an emitter shapes output, the plugin wires
    it into the build. None of them does another's job.
  - *Open/closed* — a new client style is a new `SourceEmitter` and one `ClientKind` value; it must
    not require editing the parser or the existing emitters.
  - *Liskov* — every `SourceEmitter` is usable wherever the interface is, including the models-only
    one; no implementation may need special handling by its caller.
  - *Interface segregation* — keep interfaces narrow. `SourceEmitter` is one method because that is
    all a caller needs.
  - *Dependency inversion* — depend on the abstraction: the plugin's task action talks to
    `SourceEmitter`, and picks the implementation in exactly one place.
- **Tests are kotest `FeatureSpec`, grouped by scenario.** Behaviour specs are kotest `FeatureSpec` (a Spring wiring spec may be a `StringSpec`),
  with `feature("...")` naming the behaviour under test and `scenario("...")` naming one case of it:

  ```kotlin
  class OpenApiParserTest :
      FeatureSpec({
          feature("grouping") {
              scenario("groups operations by tag, one interface per tag") { /* ... */ }
              scenario("falls back to the path segment when a tag is missing") { /* ... */ }
          }
      })
  ```

  Features are the unit of grouping, so a spec that would hold a single flat list of tests is
  telling you the feature names are missing, not that grouping does not apply. Nest a `feature`
  inside a `feature` when a case genuinely has sub-cases; do not reach for `context`, which belongs
  to the other spec styles. One spec class per file, named after the file.

  The exception is a Spring wiring spec, one that only checks beans are wired and configured: it has
  no behaviour to group, so it may be a `StringSpec` with flat `"..."` tests, as
  `libs/core/stx-spring-boot/test/data/mongo/config/MongoAutoConfigurationTest.kt` is. Any spec that
  tests behaviour stays a `FeatureSpec`.
- **Every module's packages start with `com.softistx`.** The rest follows the module: `com.softistx.openapi` for `libs/api/stx-openapi-generator`, `com.softistx.openapi.plugin` for `plugins/openapi`, `com.softistx.demo.api` for `examples/demo-api`. Generated code follows the same rule — the `openapi` plugin's `packageName` setting is set per module, and defaults to `generated.api` only when nobody sets it.
- **Organise by package, not as a flat pile of files — `test/` exactly as much as `src/`.** A module
  with more than one concern gets a directory per concern, and the directory matches the package —
  `src/parser/` is `com.softistx.openapi.parser`. The root package holds only what every package
  depends on: the shared contract, nothing else. When a file lands in the root because it did not
  obviously belong anywhere, that is the signal a package is missing.

  A test tree is not exempt, and it is where this slips: a fixture gets written beside whichever spec
  needed it first, and three specs later the fixtures are scattered across four packages with no rule
  anyone could state. **Test fixtures live in a package named for what they are, not for the spec that
  happened to need them first** — entities in `test/entity/`, and the same for any other family of
  fixture a module grows. A spec imports its fixtures; it does not host them. `stx-jpa` and
  `stx-jpa-ktor` both keep their JPA entities in `…entity`.

  One exception, and it has to be argued in the file: a spec that is *about* a package boundary owns
  the package it scans. `stx-jpa`'s `EntityScanTest` needs a package holding nothing but the
  classes it expects to find, which is why those fixtures sit in `test/entity/scan/` instead of
  beside the rest.
- `.gitignore` excludes `build`, `.idea`, and `.jbeval`; build output goes to `build/` under the project root unless `--build-dir` overrides it.
