# Documentation

- **Documentation is written in the same change as the code**, not collected at the end. A branch
  that adds a capability adds its paragraph; a branch that changes a behaviour edits the paragraph
  that described the old one. A "what it does not handle" list that still describes a previous
  phase is worse than no list.
- **Each documentation file has one audience, and they do not mix.**

  | File | Answers |
  | --- | --- |
  | `README.md` | What is this repo, and where do I read next? Stays short. |
  | `CONTRIBUTING.md` | How does someone who is not a maintainer set up, open a pull request, and pass review? The short form of `AGENTS.md`. |
  | `docs/consuming.md` | How do I depend on `io.github.softistx:stx-*` from Gradle, Maven or the toolchain? **This is where a new repository, credential mechanism or packaging caveat is documented.** |
  | `docs/releasing.md` | How is a version cut and published? The per-family circuit, the changeset rules, and the publishing behaviours that are not guessable. |
  | `docs/openapi-support.md` | What does the generator understand of an OpenAPI document? **This is where support for a new keyword, format or extension is documented** — it is the part that grows every phase. |
  | `libs/api/stx-openapi-generator/README.md` | How is the module shaped, what does each emitter produce, how do I add one? Roughly constant in size. |
  | `plugins/openapi/README.md` | How do I turn this on in a module, and what does that need on its classpath? |
  | `plugins/dgs-codegen/README.md` | How do I generate DGS types from SDL in a toolchain module |
  | `plugins/apollo/README.md` | How do I generate Apollo models and `OPERATION_DOCUMENT` from schema + documents |
  | `libs/core/stx-common/README.md` | What belongs in the shared module, which concurrency type a given caller wants, the `getOrPut` trap, and the table of what the standard library already covers so nothing here wraps it twice |
  | `libs/messaging/stx-amqp/stx-amqp/README.md` | The same, for AMQP — topology, confirms, prefetch, and why a retry is a queue nobody consumes |
  | `libs/messaging/stx-amqp/stx-amqp-ktor/README.md` | The Ktor plugin for it — the connection/channel split that decides its shape, and the blocking connect |
  | `libs/messaging/stx-amqp/stx-amqp-spring/README.md` | The Spring auto-configuration for it — the same connection/channel split, from the container's side |
  | `libs/api/stx-i18n/stx-i18n/README.md` | The same, for i18n — the locale walk, what eager compilation buys, and why `ResourceBundle` is not underneath it |
  | `libs/api/stx-i18n/stx-i18n-spring/README.md` | The Spring auto-configuration for it — why narrowing the locale resolver is the half that matters, and why Boot's own property wins |
  | `libs/api/stx-i18n/stx-i18n-ktor/README.md` | The Ktor plugin for it — the one that owns nothing and resolves per request, and why `?lang=` is a decision rather than a default |
  | `libs/core/stx-ktor/README.md` | The Ktor seam — the four lifecycle verbs and the one rule behind them, the two facts about Ktor's container that unconditional injection rests on, and why no integration lives here |
  | `libs/data/stx-jpa/stx-jpa/README.md` | The same, for Postgres — the confinement rule the library is built around, and why entities need two compiler plugins. Roughly constant in size |
  | `libs/data/stx-jpa/stx-jpa-ktor/README.md` | The Ktor plugin for it — the factory/session split, the blocking bootstrap, and why the `stx-jpa` edge is `exported` here where the hub had it `compile-only` |
  | `libs/data/stx-jpa/stx-jpa-spring/README.md` | The Spring auto-configuration for it — the two beans, the required `packages`, and why `SchemaMode` defers to stx-migrations |
  | `docs/jpa-criteria.md` | What a stx-jpa query may say — the operators, joins, fetch joins, entity graphs, projections, function vocabulary and the two escapes. **This is where a new operator or function is documented** |
  | `docs/jpa-mapping.md` | What a stx-jpa entity may say — the database, column naming, identifiers, `Instant`/`Uuid`, JSON columns, validation. **This is where a new `SqlTypes` code, strategy or converter is documented** |
  | `docs/examples-in-docker.md` | How do I run an example in a container, on the workspace's databases, behind Traefik? The dev container, the `-prod` profile per example, the `db-init` services, and what has to be up first. **This is where a new example's compose service is documented** |
  | `docs/graphix.md` | What a stx-graphix schema may say — roots, types, scalars, field directives, validation. **This is where a new annotation, scalar or directive is documented** |
  | `docs/graphix-resolvers.md` | What a resolver may be and see — `@Argument`, registered context types, DataLoaders, interceptors, exception handlers, `fromKoin()` |
  | `docs/graphix-serving.md` | Serving a schema — SDL scan, `execute`, HTTP, SSE, graphql-ws |
  | `libs/api/stx-graphix/stx-graphix/README.md` | How the GraphQL engine is shaped, why SerialDescriptor and not Jackson, why there is no class scan in core |
  | `libs/api/stx-graphix/stx-graphix-ktor/README.md` | The Ktor plugin — path, `instance` vs `schema { }`, the call on every operation, and the engine it registers with the container |
  | `libs/api/stx-graphix/stx-graphix-spring/README.md` | The Spring Boot plugin — `stx.graphix.enabled`, `@GraphQLController` scan |
  | `libs/api/stx-graphix/stx-graphix-koin/README.md` | Building the schema from a Koin container — `fromKoin()`, `GraphixResolver` |
  | `docs/telemetry.md` | What a stx-telemetry call may say — the root's settings, every log and span verb, the severities, the attribute conversions, `traceparent` and the signal model. **This is where a new verb, severity, span kind or exporter is documented** |
  | `libs/observability/stx-telemetry/stx-telemetry/README.md` | How the telemetry library is shaped — why a coroutine context element and not an MDC, why the thread-local mirror is not a contradiction, why writing a signal never waits |
  | `libs/observability/stx-telemetry/stx-telemetry-otlp/README.md` | The OTLP exporter — why not the Java SDK, the encoding details a receiver is strict about, what is retried and why a partial success is not |
  | `libs/observability/stx-telemetry/stx-telemetry-slf4j/README.md` | The SLF4J bridge — which direction to pick, why reading a third-party MDC is not a contradiction, and why both at once is refused |
  | `libs/observability/stx-telemetry/stx-telemetry-mongo/README.md` | The MongoDB exporter — the document's shape, the dates, and retention as a TTL index |
  | `libs/observability/stx-telemetry/stx-telemetry-ktor/README.md` | The Ktor plugin — why the span wraps the pipeline, why the name is fixed after routing, and why a thrown handler leaves no status code |
  | `libs/observability/stx-telemetry/stx-telemetry-spring/README.md` | The Spring auto-configuration — why `CoWebFilter` and not `WebFilter`, and the 200 WebFlux never sets |
  | `docs/workflow.md` | What a stx-workflow declaration may say — every verb and every annotation, the step scope. **This is where a new verb, annotation or retry policy is documented** |
  | `docs/workflow-runtime.md` | Running a stx-workflow — starting, the statuses and their transitions, the persisted record, the store contract, the Ktor and Spring wiring, the worker. **This is where a new status is documented** |
  | `libs/messaging/stx-workflow/stx-workflow/README.md` | How the workflow engine is shaped — why checkpointing and not replay, what at-least-once asks of a step, why a fan-out needs an explicit merge |
  | `libs/messaging/stx-workflow/stx-workflow-db/README.md` | Where instances live — why one module and not three, and per store: the index, the conditional write, the lease and retention |
  | `docs/migrations.md` | What a stx-migrations migration may say — the version, the statuses and their transitions, the runner's order, the ledger contract, the lock, and what a killed process leaves per store. **This is where a new status, ledger method or store is documented** |
  | `libs/data/stx-migrations/stx-migrations/README.md` | How the migration library is shaped — why the version is declared and not parsed, why a gate throws where the prior art logged, and why neither Flyway nor Liquibase is underneath it |
  | `libs/data/stx-migrations/stx-migrations-db/README.md` | Where the ledger lives — why one module and not two, and per store: the uniqueness, the lock, the instants, and how DDL reaches the database |
  | `libs/data/stx-migrations/stx-migrations-ktor/README.md` | The Ktor plugin — why `runBlocking` in `install` is the gate, why it goes after the connection plugin, why it owns and closes nothing, and why the `sql { }` / `mongo { }` DSL ends in `gate` |
  | `libs/data/stx-migrations/stx-migrations-spring/README.md` | The Spring auto-configuration — `stx.migrations.*`, why an `InitializingBean` and not a suspending listener, and why nothing is inferred about where the ledger goes |
  | `libs/messaging/stx-kafka/stx-kafka/README.md` | The same, for Kafka — the publisher, the poll loop, and why the loop is shaped the way it is |
  | `libs/messaging/stx-kafka/stx-kafka-ktor/README.md` | The Ktor plugin for it — why it owns nothing, and why that is the correct shape rather than a gap |
  | `libs/messaging/stx-kafka/stx-kafka-spring/README.md` | The Spring auto-configuration for it — the one whose context holds no open resource, and why |
  | `libs/data/stx-mongo/stx-mongo/README.md` | How is the Mongo library shaped, and why is each non-obvious part the way it is? |
  | `libs/data/stx-mongo/stx-mongo-ktor/README.md` | The Ktor plugin for it — why construction stays in the library and only the lifecycle is here, and why two handles rather than one |
  | `libs/data/stx-mongo/stx-mongo-spring/README.md` | The Spring auto-configuration for it — and the cross-module ordering that decides which `MongoDatabase` an application gets |
  | `libs/core/stx-spring-boot/README.md` | The Spring integrations — the opt-in `stx.*` model, why the configuration metadata is hand-written, why the locale comes off the exchange, and what `compile-only` buys a consumer |
  | `docs/spring-mongo-queries.md` | What a stx-spring-boot Mongo query may say — the predicate operators, the filter and sort grammars, and the keyset paging rules. **This is where a new operator or filter token is documented** |
  | `docs/spring-configuration.md` | Every `stx.*` key, its default and what enabling it costs. **This is where a new configuration key is documented** |
  | `docs/spring-web.md` | What the stx-spring-boot web layer may say — routes, typed clients for other services, and the annotations that say who is calling. **This is where a new route extension, client factory or security annotation is documented** |
  | `docs/shared-code.md` | What belongs in `stx-common` and what does not, the concurrency types, extensions rather than a base class, how a framework integration is a sibling module, `exported` against `compile-only`, and `CloseGuard`. |
  | `docs/local-services.md` | How specs and examples find Postgres, Mongo, Redis, Kafka, AMQP and MinIO: the resolution order, CI, the Docker workspace, credentials and `/etc/hosts`. |
  | `docs/spring-testing.md` | What an application's specs write on stx-spring-boot's test harness, and why `MongoSpec` finds Mongo, the database and the port the way it does |
  | `libs/data/stx-redis/stx-redis/README.md` | The same, for Redis — including what each layer deliberately does not do |
  | `libs/data/stx-redis/stx-redis-ktor/README.md` | The Ktor plugin for it — why the connection is shared, why `config` is defaulted where `MongoDB`'s `uri` is not, and the double close |
  | `libs/data/stx-redis/stx-redis-spring/README.md` | The Spring auto-configuration for it — the opt-in rule, and what deliberately is not a property |
  | `libs/data/stx-storage/stx-storage/README.md` | The same, for object storage — and what a presigned URL can and cannot promise |
  | `libs/data/stx-storage/stx-storage-ktor/README.md` | The Ktor plugin for it — and why a credential with a default is a credential in source control |
  | `libs/data/stx-storage/stx-storage-spring/README.md` | The Spring auto-configuration for it — the same credential rule, asserted from both sides by its wiring spec |
  | `libs/ui/stx-material/README.md` | How is the UI library shaped, how does `StxTheme` slot into an application that already uses Material 3, and how do I add a component? |
  | `libs/ui/stx-material/docs/tokens.md` | What a token may say — the colour roles, spacing, durations and easings, and why shapes and elevation are M3's. **This is where a new token is documented** |
  | `libs/ui/stx-material/docs/components.md` | Every component, its parameters, and its story in the catalogue. **This is where a new component is documented** |
  | `libs/ui/stx-material/docs/troubleshooting.md` | What a consumer hits and the fix, one entry per symptom (today: animations that differ between machines, from the OS "Reduce motion" setting) |
  | `examples/material-demo/md-school/README.md` | What the School app is, how to run and test it, and where its README lives (the demo README holds the rest) |
  | `examples/material-demo/md-school/docs/design-grid.md` | How a visual slice of the School app is scored: the criteria, the 1 to 5 scale, and the bench it is read against |
  | `libs/ui/stx-material/docs/roadmap.md` | Where the library is — the phases and what each delivered. **A box is ticked in the change that delivers it, never after** |
  | `examples/artifacts-ktor/README.md` | Why two modules exist that demonstrate nothing: the nine coordinates of `stx-amqp`, `stx-kafka` and `stx-storage` that no other module resolves, and what the compile and the spec each prove about a POM |
  | `examples/artifacts-spring/README.md` | What booting a context proves that loading a class cannot — and the two things that bit while writing it |
  | `examples/spring-orders/README.md` | What each file in the Spring demo is there to show, how to run it, and what it deliberately leaves out |
  | `examples/graphix-shop/README.md` | What the GraphQL catalogue shows — split SDL, annotated DataFetchers, how to run it |
  | `examples/graphix-codegen/README.md` | The two GraphQL codegen plugins on one schema |
  | `examples/workflow-checkout/README.md` | What the checkout saga shows — the journal each run leaves, and the window between an effect and its checkpoint that the idempotency key exists to cover |
  | `examples/material-demo/README.md` | Why the demo is four modules, how to run it, and how a story is registered |
  | `libs/core/stx-testing/README.md` | Where an integration spec's server comes from, how a container declared there is cleaned up, and the two conventions every harness follows — `requireEndpoint()` and `TestNames` |
  | `AGENTS.md` | How do I work in this repo? One paragraph per capability, never the detail. |

  When a README section starts growing every phase, that is the signal it belongs in `docs/`, not
  the signal to keep appending. `libs/api/stx-openapi-generator/README.md` reached 394 lines before its
  reference half moved out; splitting on *audience* rather than on length is what made the seam
  obvious. `libs/data/stx-jpa/stx-jpa/README.md` reached 921 and split the same way, into the query vocabulary
  and the mapping vocabulary — the two halves that grow — leaving the reasoning behind.
