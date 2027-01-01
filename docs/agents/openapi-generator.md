# The OpenAPI generator

## The OpenAPI generator

**How a document is authored and laid out is the `openapi-spec-first` skill** — the split under
`<module>/openapi/`, the redocly commands, and what a controller built from the output looks like.
This section is the generator itself.

Two modules and one reference document — read those before changing either module:

- [`docs/openapi-support.md`](../../docs/openapi-support.md) — what the generator understands of a
  document, and what each part becomes in Kotlin. This is the file that grows.

- [`libs/api/stx-openapi-generator`](../../libs/api/stx-openapi-generator/README.md) — the generator. swagger-parser reads
  the spec into an intermediate representation, and a `SourceEmitter` turns that into KotlinPoet
  files. The root package holds only that IR; `parser` reads, `emit` holds the emitter contract and
  what every emitter shares, `models` emits the schemas, and `ktorfit` and `spring` are the two
  client styles — the parser knows about none of them. The type layer models `allOf`, `oneOf`/`anyOf`
  (discriminated or deduced), enums, `nullable`, `default`, typed `additionalProperties` and the
  common `format`s; inline schemas are promoted to named components in a pass that runs before
  anything else reads the document, so every later stage only ever resolves a name.
- [`plugins/openapi`](../../plugins/openapi/README.md) — the toolchain plugin around it:
  typed `@Configurable` settings, one `@TaskAction`, and a `generated.sources` entry so the output
  compiles into the consuming module.

A module opts in from its own `module.yaml`:

```yaml
plugins:
  openapi:
    enabled: true
    client: Ktorfit                       # or Spring, or None for models only
    specFile: ../demo-api/openapi.yaml
    packageName: com.softistx.demo.client.api
```

Nothing is written to `packageName` itself: interfaces go to `<packageName>.apis`, schemas to
`.models`, and the client machinery — the operation annotation, the exception hierarchy, the plugins
and filters — to `.utils`. Fixed, not configurable, and the reason a document can have both a `tags`
endpoint group and a `Tag` schema.

Everything else has a default: `groupBy: Tag`, `models: Auto`, `interfacePrefix: ""`,
`interfaceSuffix: "Api"`. Grouping by tag turns `categories-controller` into `CategoriesApi`. The
spec's schemas are always generated; only the API surface is optional. `models` decides what binds
them — `Auto` follows the client, and a Ktorfit client is always kotlinx.serialization.

For Ktorfit the generated interfaces are then picked up by `ktorfit-ksp`, which generates the
`createXxxApi()` builders — plugin-generated sources do reach KSP. For Spring there is no
processing step; the interfaces go to `HttpServiceProxyFactory` at runtime.

Both demo apps drive their generated client against the real `demo-api` server over HTTP:
`examples/demo-client` through Ktorfit and kotlinx.serialization, `examples/demo-spring-client` through a
`HttpServiceProxyFactory` proxy and Jackson 3 — which also pins down that a Jackson client and a
kotlinx server read the same document the same way. `HttpServiceProxyFactory` builds an AOP proxy
and formats argument values, so a Spring client module needs `spring-aop` and `spring-context`
alongside `spring-web`; neither arrives transitively. Its conversion service also writes an enum
argument with `Enum.name()`, so a Spring client registers the generated `ApiEnumConverters.kt` with
the factory — without it every enum path, query or header parameter goes out as the Kotlin name.

The generator also reads vendor extensions: `x-kotlin-name` renames anything it would otherwise
derive, `x-kotlin-type` binds a schema to a type the consumer owns, `x-kotlin-value-class` turns a
scalar alias into a `@JvmInline value class`, and `x-kotlin-skip`/`x-internal`,
`x-enum-varnames`/`x-enumNames`, `x-enum-descriptions`, `x-deprecated-reason` and `x-nullable` do
what their names say. **An unrecognised `x-kotlin-*` key fails the parse**, naming the nearest key
that exists; everything outside that namespace is ignored, because it belongs to another toolchain.

It also reads the half of an operation that is not the happy path. Every non-2xx response becomes
a typed failure: one generated exception per error *schema*, so `ErrorResponseException` carries a
parsed `ErrorResponse`, with a base `ApiException(status, rawBody)` for a status the document did
not declare, one it declared without a body, and a body that does not parse. `securitySchemes` and
`security` become `ApiAuthConfig`, one suspending credential slot per declared scheme, resolved
against the document root — `security: []` on an operation means *no* credential, not the root's.
An operation's `security` stays a list of *alternatives* (OR, each an AND of schemes) all the way to
the client, which sends the first alternative it holds every credential for, none when `{}` is
allowed, and otherwise throws before sending; `docs/openapi-support.md` has the rules.

Both need the same thing: the operation has to reach the HTTP layer, where the status and the body
live but the operation is anonymous. Every generated function therefore carries `@ApiOperation(id,
security)`, added once in `emit/ApiFile.kt`, and each style reads it its own way — Ktorfit through
`HttpRequest.annotations` in a client plugin, Spring through an `HttpRequestValues.Processor` that
reads the reflective `Method` and puts the operation in a request attribute. **Both were proved
against the running demo server before being written**, which is also how the Spring default mapper
turned out to need `findAndAddModules()`: without it Jackson binds a generated data class to an
object whose every property is null.

The wiring is generated but installed by the consumer, because the consumer owns the HTTP client —
`install(ApiErrors)` / `install(ApiAuth)` for Ktorfit, `apiErrorFilter()` / `apiAuthFilter()` plus
`apiOperationProcessor()` for Spring. The same split as `ApiEnumConverters.kt`.
