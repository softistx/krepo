package com.softistx.oauth.plugins

import com.softistx.graphix.koin.GraphixResolver
import com.softistx.oauth.controllers.PermissionController
import com.softistx.oauth.di.Properties
import io.ktor.server.application.*
import org.koin.core.logger.Level
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.environmentProperties
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

// The DSL rather than Koin's annotations: its compiler plugin is tied to the Kotlin compiler, and
// no stable release of it supported Kotlin 2.5.0 when this repository moved to it. The `bind` is
// what lets `fromKoin()` find the controller: `getAll<GraphixResolver>()` sees only what is bound
// to that type. `OauthModuleTest` holds it.
val oauthModule =
    module {
        singleOf(::PermissionController) bind GraphixResolver::class
    }

fun Application.configureDependencyInjection() {
    install(Koin) {
        environmentProperties()
        properties(mapOf(Properties.ENVIRONMENT to environment, Properties.APPLICATION to this))
        slf4jLogger(level = Level.INFO)
        bridge {
            koinToKtor()
            ktorToKoin()
        }
        modules(oauthModule)
    }
}
