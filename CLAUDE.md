# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Repository status

JetBrains sunsetted Kotlin Notebook as a supported product starting IntelliJ IDEA 2026.2. This
repo is the open-source continuation, but it is **not yet fully self-contained**: building the
plugin and running the test suite may not work out of the box after a clone, since two content
modules require JetBrains-internal test infrastructure that isn't publicly published:

- `tests/unitTests` (needs `JupyterBaseTestCase`, `IdeaTestUtil`, etc.)
- `tests/perfTests` (needs `ide-starter-extended`)

Both are commented out in `settings.gradle.kts`. Don't "fix" this by re-enabling them unless the
underlying dependency situation has actually changed — check with the user first.

## Commands

```sh
./gradlew build     # build the plugin distribution
./gradlew runIde    # launch a sandboxed IntelliJ IDEA with the plugin installed
./gradlew test      # run tests (currently limited — see Repository status above)
./gradlew :core:build   # build/test a single content module (substitute the module path)
```

JDK 25 is required (see `gradle.properties` — `jvmTarget = "25"`); CONTRIBUTING.md's JDK 25
requirement supersedes the older "JDK 21" line in README.md.

## Architecture

This is a multi-module Gradle build for an IntelliJ IDEA plugin. There is no single top-level
`src/` — the root project only holds the plugin descriptor (`plugin/resources/META-INF/plugin.xml`)
and Gradle wiring; each feature area is its own Gradle subproject, compiled to its own JAR, and
declared as a `pluginModule` dependency in the root `build.gradle.kts`.

Every module's `src/` and `resources/` are laid out to mirror the upstream JetBrains monorepo
(`plugins/kotlin/jupyter/...` in `ultimate`), which is why source roots look like
`core/src/com/intellij/kotlin/jupyter/core/...` even though this is a standalone repo. The root
`composedJar` task deliberately renames JARs to `intellij.kotlin.jupyter.<module>` (see the
comment block in `build.gradle.kts`) so that `<module name="...">` references inside
`plugin.xml` resolve correctly at runtime — don't rename modules without checking that file.

Content modules (see `settings.gradle.kts` for the authoritative include list):

| Module | Responsibility |
|--------|-------------|
| `core` | Notebook editor, REPL/kernel connectivity, file type, project model, everything else depends on this |
| `k2` | K2 (FIR frontend) specific analysis support |
| `debug` | Debugger integration (Debug Cell action, etc.) |
| `debug:renders` | Custom debugger renderers, depends on `debug` and the collections-visualizer plugin |
| `plots` | Let's Plot visualisation support (bundles `lets-plot-export-shadowed`/`lets-plot-kotlin-json`) |
| `tables` | DataFrame/table rendering, depends on the bundled `com.intellij.database` plugin |
| `sql` | SQL language injection inside notebook cells |
| `export:pdf` | PDF export of notebooks |
| `buildSystems:gradle` | Gradle project integration |
| `liveTemplates` | Kotlin Notebook live templates |
| `notekit` | Notekit API (`%use notekit`) — programmatic notebook access from kernel code |
| `performancePlugin` | Performance-testing commands, pairs with `tests/perfTests` |

Nearly every module depends on `core` (`implementation(projects.core)`); `debug:renders` depends
on `debug` instead. When changing shared editor/kernel behavior in `core`, check downstream
modules for usages rather than assuming isolation.

Modules pull IntelliJ platform APIs via the `intellijPlatform { ... }` DSL in their
`build.gradle.kts` (`bundledPlugin(...)`, `plugin(...)`, `bundledModule(...)`) — the comment above
each call documents *why* that dependency is needed (which APIs it provides), which is useful
context when a module fails to resolve a symbol.

Two non-bundled marketplace plugins are pulled from a JetBrains nightly monorepo build
(`nonBundledMonorepoPlugins` version in `gradle/libs.versions.toml`): `intellij.jupyter` and
`com.intellij.notebooks.core`. These provide the actual Jupyter protocol/kernel and notebook-core
APIs this plugin is a client for.

`cherry-pick-from-ultimate.sh` is the mechanism for pulling changes from the internal JetBrains
`ultimate` monorepo (expected as a sibling directory `../ultimate`, override with `ULTIMATE_DIR`)
into this standalone repo: it filters commits down to the `plugins/kotlin/jupyter/` subtree,
strips that path prefix, and replays them here with original authorship preserved.