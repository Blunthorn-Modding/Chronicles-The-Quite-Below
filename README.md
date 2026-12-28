# The Quiet Below

[Prepare a map](docs/MAP_SETUP.md): Source city and takeover subtypes, physical Heart binding, indexing, checks and safe recovery in Quiet Below 0.2.3.

The Quiet Below is a Chronicle companion campaign about exploring and surviving a living underground world, with ecological pressure, stations, and recovery choices.

- Minecraft 1.21.1 and 1.21.10, Fabric Loader 0.19.5, Java 21. Fabric API is pinned separately for each target.
- Version: `0.2.3` with Core `0.4.3`.
- Source: `src/main` (common/server), `src/client` (client-only), tests under `src/test`.
- Build: `./gradlew build` or Windows `./gradlew.bat build`.
- Optional helper: `.\dev.ps1 -Task build -Offline`.

Fresh checkout: clone [Chronicle Core](https://github.com/Blunthorn-Modding/Chronicles) beside this repository, run `cd ../Chronicle; .\gradlew.bat publishMavenJavaPublicationToWorkspaceRepository`, then return here and run `.\gradlew.bat build`. For a hosted artifact, configure `-Pchronicle_maven_url`; no hosted artifact is assumed.

Requires separately installed Core `io.github.chronicle:chronicle_core-mc<minecraft>:0.4.3`; Core is not bundled. Install the matching Core version on clients and servers. Upgrades require explicit compatibility verification. See [`docs/README.md`](docs/README.md) and [`docs/MIGRATION.md`](docs/MIGRATION.md).

New Quiet Below maps register a permanent-death rule for deaths on sculk surfaces, with ordinary respawn for other causes. Organizers can edit the rule in Chronicle's Death page. Saved map policies take precedence.

[Chronicle Core](https://github.com/Blunthorn-Modding/Chronicles) · [The Last Council](https://github.com/Blunthorn-Modding/Chronicles-The-Last-Council) · [Journey](https://github.com/Blunthorn-Modding/Chronicles-Journey)

[Automated releases](docs/AUTOMATED_RELEASES.md): publish this mod independently for both Minecraft targets. [Release-note guidelines](docs/RELEASE_NOTES.md).

[Contribution workflow](CONTRIBUTING.md): use pull requests into `main` and delete merged branches.

[Installing multiple companions](docs/SCENARIO_SELECTION.md): select the campaign before creating its world.

[Release changelog](docs/releases/0.2.3/CHANGELOG.md) and [Modrinth upload guide](docs/releases/0.2.3/PUBLISHING.md).

## Multi-version development

Both Minecraft targets live in this repository. `src/` holds shared source and the 1.21.10 baseline. `versions/1.21.1/src/` overrides only files that require older Minecraft/Fabric APIs; `versions/<minecraft>/gradle.properties` pins target dependencies. `gradle/minecraft.gradle` configures both Loom subprojects. Mod versions are declared once in root `gradle.properties` and stay the same between Minecraft releases.

- `./gradlew build`: build and test both targets.
- `./gradlew :1.21.1:build`: build and test Minecraft 1.21.1.
- `./gradlew :1.21.10:build`: build and test Minecraft 1.21.10.
- `./gradlew buildAndCollect`: collect Minecraft-qualified release and source jars in `build/libs`.
- Core only: `./gradlew publishMavenJavaPublicationToWorkspaceRepository` stages both matching Maven artifacts; `:1.21.1:publishMavenJavaPublicationToWorkspaceRepository` stages one.

Companions resolve `io.github.chronicle:chronicle_core-mc<minecraft>:0.4.3` from the staged repository. Install matching Minecraft targets for Core and every companion. Existing 1.21.10 release jars and their staged artifact remain available.

Use a fresh 1.21.1 world or a verified 1.21.1 backup. Minecraft 1.21.10 worlds are not a supported downgrade path. See [multi-version architecture](docs/MULTIVERSION.md).

[Minecraft 1.21.1 release notes](docs/releases/0.2.3/mc-1.21.1/CHANGELOG.md) and [upload settings](docs/releases/0.2.3/mc-1.21.1/PUBLISHING.md).
