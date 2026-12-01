# AGENTS.md

## Project Overview
- **Loader & Version:** NeoForge for Minecraft 1.21.1 (Java 21)
- **Mappings:** Mojang official mappings
- **Source Layout:** Main Java code lives under `src/main/java/`, and mod metadata/resources/mixins live under `src/main/resources/`.

## Scope & Boundaries
- **Stay focused:** Only modify code and files directly relevant to the current task.
- **Read-only directories:** Treat `build/`, `bin/`, `run/`, `api/`, `references/`, `.research/`, and `libs/` as read-only reference material unless a task explicitly calls for generating or inspecting them.
- **Reuse existing patterns:** Follow existing registration, networking, block/item, and datagen conventions in the repo before introducing new abstractions.

## Read-Before-Edit Workflow
- Read the target class, its direct callers/registrations, and any related tests or datagen providers before editing.
- Check `gradle.properties`, `build.gradle` (or `build.gradle.kts`), and `src/main/resources/META-INF/neoforge.mods.toml` before changing mod IDs, dependencies, or versions.
- Verify external NeoForge 1.21.1 APIs, events, or data component/recipe patterns against local references, official NeoForge docs, or verified sources rather than guessing.

## Build & Verification Commands
Run Gradle commands from the repository root:
- `./gradlew build` — Compile and build the mod JAR
- `./gradlew runData` — Run data generators (loot tables, blockstates/models, recipes, tags, lang)
- `./gradlew runClient` — Launch the dev Minecraft client
- `./gradlew runServer` — Launch a dev dedicated server
- `./gradlew clean` — Clean build outputs

## Modding Conventions (NeoForge 1.21.1)
- Keep client-only code (screens, client renderers, client-only event listeners) isolated from common/server logic so `./gradlew runServer` never crashes with client-class errors.
- When adding blocks, items, block entities, menus, recipes, or data components, wire up both registration and data generation consistently.
- Keep `neoforge.mods.toml`, mixin configs, and package names aligned with the configured `mod_id`.
