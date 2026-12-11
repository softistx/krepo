# stx-graphix-koin

Builds a `stx-graphix` schema from what a Koin container holds.

**`io.github.softistx:stx-graphix-koin`** — [how to depend on it](../../../../docs/consuming.md).

```kotlin
class ProductQueries(private val store: Store) : GraphixResolver {
    @QueryMapping
    suspend fun products(): List<Product> = store.all()
}

class Authentication : GraphixInterceptor {
    override suspend fun GraphixChain.intercept(): Flow<GraphixResult> {
        put(Caller(call.principal<UserIdPrincipal>()?.name ?: "anonymous"))
        return proceed()
    }
}

val appModule = module {
    singleOf(::ProductQueries) bind GraphixResolver::class
    singleOf(::Authentication) bind GraphixInterceptor::class
}

install(GraphQL) {
    schema { fromKoin() }
}
```

The `bind` is what makes `fromKoin()` find a single: `getAll<T>()` sees only what is bound to `T`,
and a bare `singleOf(::ProductQueries)` is bound to `ProductQueries` alone. With koin-annotations a
`@Singleton` on the class binds its interfaces for you. That path needs Koin's compiler plugin,
which crashes on Kotlin 2.5.0 up to its stable 1.2.4; use koin-compiler 1.3.0 or later there.

`fromKoin()` is a `GraphixBuilder` extension, not a plugin flag, so it is the same call under Ktor,
under Spring, or in a plain `Graphix { }`. This module depends on `koin-core` and `stx-graphix` and
on no server.

## Why collection needs Koin rather than a DI lookup

Assembling a schema asks the container *"give me every `GraphixInterceptor`"*. That is a different
question from *"give me the `Store`"*, and most containers only answer the second. Koin answers both:
`Koin.getAll<T>()` enumerates every single bound to `T`: with the DSL that is what `bind T::class`
declares, and koin-annotations binds a `@Singleton` to the interfaces it implements on its own.

## Why a marker interface and not `@GraphQLController`

Six of the seven things collected here are **already types** — `GraphixCustomizer`,
`GraphixDirective`, `GraphixInterceptor`, `GraphixExceptionHandler`, `GraphQLScalarType`,
`GraphQLEngineCustomizer` — so the type is the marker and no annotation would add anything. Only a resolver is an ordinary class carrying `@QueryMapping`
functions, with nothing in common with the next one, and Koin cannot be queried by annotation.
Hence `GraphixResolver`, implemented rather than annotated.

An annotation would have been nicer still — `@Singleton annotation class GraphQLController`, one
mark instead of two. **It does not work.** Koin's compiler plugin matches direct annotations only,
so a meta-annotated class compiles and is then silently absent from the container; measured on Koin
4.2.2 with koin-compiler-plugin 1.1.0, where a meta-annotated single resolved to zero definitions
while a directly annotated one resolved to one. Spring's `@GraphQLController` works because Spring
reads annotation metadata at runtime, where meta-annotations are visible; a compile-time processor
sees only what is written on the class.

## Ordering

`getAll` returns definitions in declaration order, and interceptors run outermost-first in the order
they were added — so an interceptor declared before another in the Koin module wraps it. Mixing
`fromKoin()` with explicit registration is ordinary; whichever call comes first is outermost.

The same order decides among `GraphixExceptionHandler` singles: each is asked in turn and the first
to answer wins, so a handler for a specific exception is declared before a broader one that would
also claim it. A `fallback { }` is asked last whatever the order — it has to be, since nothing
decides the order a container's singles were declared in across modules.

[`docs/graphix-resolvers.md`](../../../../docs/graphix-resolvers.md) has the interceptor and exception-handler reference,
and the table of what a resolver may see.

---

Apache-2.0 · [Contributing](../../../../CONTRIBUTING.md) · [All the libraries](../../../../README.md)
