package com.softistx.oauth

import com.softistx.graphix.koin.GraphixResolver
import com.softistx.oauth.controllers.PermissionController
import com.softistx.oauth.plugins.oauthModule
import io.kotest.core.spec.style.FeatureSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.types.shouldBeInstanceOf
import org.koin.dsl.koinApplication

/**
 * The Koin module is written with the DSL, where a single is found by `getAll<GraphixResolver>()`
 * only when it is bound to that type. Dropping the `bind` still compiles and boots, and leaves the
 * schema without its resolvers; this spec is what notices.
 */
class OauthModuleTest :
    FeatureSpec({
        feature("the oauth Koin module") {
            scenario("exposes the permission controller as a GraphixResolver") {
                val koin = koinApplication { modules(oauthModule) }.koin

                val resolvers = koin.getAll<GraphixResolver>()

                resolvers shouldHaveSize 1
                resolvers.single().shouldBeInstanceOf<PermissionController>()
            }
        }
    })
