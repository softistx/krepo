package com.softistx.graphix.koin

/**
 * Marks a class as a Graphix resolver so [fromKoin] can find it.
 *
 * ```kotlin
 * class ProductQueries(private val store: Store) : GraphixResolver {
 *     @QueryMapping
 *     suspend fun products(): List<Product> = store.all()
 * }
 *
 * val appModule = module { singleOf(::ProductQueries) bind GraphixResolver::class }
 * ```
 *
 * The `bind` is what makes it findable: `getAll<GraphixResolver>()` sees only singles bound to this
 * type. A `@Singleton` from koin-annotations binds it on its own, through Koin's compiler plugin
 * (1.3.0 or later on Kotlin 2.5.0).
 *
 * **Why an interface and not an annotation.** Spring finds its controllers with
 * `getBeansWithAnnotation<GraphQLController>()`; Koin has no equivalent — a container that resolves
 * by type can only be asked for a type. `Koin.getAll<T>()` does enumerate every single bound to `T`,
 * so implementing this, and binding to it, is what makes a resolver findable.
 *
 * A meta-annotation would have been nicer — `@Singleton annotation class GraphQLController`, one
 * mark instead of two. It does not work: Koin's compiler plugin matches direct annotations only, so
 * a meta-annotated class compiles and is then **silently absent** from the container. Measured on
 * Koin 4.2.2 with koin-compiler-plugin 1.1.0.
 *
 * Everything else this module collects is already a type — `GraphixCustomizer`, `GraphixDirective`,
 * `GraphixInterceptor`, `GraphixExceptionHandler`, `GraphQLScalarType`, `GraphQLEngineCustomizer` —
 * and needs no marker at all. Only a resolver, which is an ordinary class carrying `@QueryMapping`
 * functions, has nothing in common with the next one.
 */
interface GraphixResolver
