---
"stx-amqp": minor
"stx-common": minor
"stx-graphix": minor
"stx-i18n": minor
"stx-jpa": minor
"stx-kafka": minor
"stx-ktor": minor
"stx-material": minor
"stx-migrations": minor
"stx-mongo": minor
"stx-openapi-generator": minor
"stx-redis": minor
"stx-spring-boot": minor
"stx-storage": minor
"stx-telemetry": minor
"stx-testing": minor
"stx-workflow": minor
---

Built with Kotlin 2.5.0 (was 2.4.20). Every POM now declares `kotlin-stdlib` 2.5.0, and the class
files carry Kotlin 2.5 metadata. A JVM or Android consumer compiles against these artifacts with
Kotlin 2.4.0 or later, since a compiler reads metadata one version ahead. A multiplatform or iOS
consumer of stx-material needs Kotlin 2.5.0, because a klib is not guaranteed to be readable by an
older compiler. Kotlin 2.5.0 or later is recommended for everyone. No API changes.
