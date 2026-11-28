# RoseKingdom modernization

The new framework is built from rose-api, rose-core and rose-paper. Root src is retained as legacy migration reference and is not compiled. The former build.gradle is removed on this branch to avoid ambiguous Gradle configuration.

Requirements: Java 25, Gradle 9.2.1, Paper 26.3. Run gradle build; install only rose-paper/build/libs/RoseKingdom-0.1.0-SNAPSHOT.jar on a fresh test server. API artifact is compile-only for consumers; gradle :rose-api:publishToMavenLocal publishes it locally.

Consumers declare depend: [RoseKingdom] in plugin.yml, then call RoseAPI.require(this) and api.context(this) in onEnable. Use context.registerService and context.onClose on the server thread. Feature-specific service interfaces belong to their owning plugin, not core. Optional dependencies require explicit classloader visibility.

Foundation only: database, migrations, player identities, GUI and mannequin services will be implemented in later milestones. Legacy gameplay is intentionally not active in this build. Do not deploy as a drop-in replacement on production. Preserve the existing database and worlds; no schema changes are made here. Graves, Kingdoms and Economy will be independent plugins, and Tab owns virtual list entries.

Testing: unit tests cover cleanup ordering and failure handling. Live startup/shutdown and integration with a consumer remain required. No Folia support is claimed.
