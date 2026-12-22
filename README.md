# The Quiet Below

The Quiet Below is a Chronicle companion campaign about exploring and surviving a living underground world, with ecological pressure, stations, and recovery choices.

- Minecraft 1.21.10, Fabric Loader 0.19.5, Fabric API 0.138.4+1.21.10, Java 21.
- Development version `0.2.1-dev.1` with Core `0.4.1-dev.4`; the previous prepared public beta is `0.2.0` on Core 0.4.0.
- Source: `src/main` (common/server), `src/client` (client-only), tests under `src/test`.
- Build: `./gradlew build` or Windows `./gradlew.bat build`.
- Optional helper: `.\dev.ps1 -Task build -Offline`.

Fresh checkout: clone [Chronicle Core](https://github.com/Blunthorn-Modding/Chronicles) beside this repository, run `cd ../Chronicle; .\gradlew.bat publishMavenJavaPublicationToWorkspaceRepository`, then return here and run `.\gradlew.bat build`. For a hosted artifact, configure `-Pchronicle_maven_url`; no hosted artifact is assumed.

Requires separately installed Core `io.github.chronicle:chronicle_core:0.4.1-dev.4`; Core is not bundled. Install the matching Core version on clients and servers. Upgrades require explicit compatibility verification. See [`docs/README.md`](docs/README.md) and [`docs/MIGRATION.md`](docs/MIGRATION.md).

New Quiet Below maps register a permanent-death rule for deaths on sculk surfaces, with ordinary respawn for other causes. Organizers can edit the rule in Chronicle's Death page. Saved map policies take precedence.

[Chronicle Core](https://github.com/Blunthorn-Modding/Chronicles) · [The Last Council](https://github.com/Blunthorn-Modding/Chronicles-The-Last-Council) · [Journey](https://github.com/Blunthorn-Modding/Chronicles-Journey)

[Contribution workflow](CONTRIBUTING.md): use pull requests into `main` and delete merged branches.

[Installing multiple companions](docs/SCENARIO_SELECTION.md): select the campaign before creating its world.

[Release changelog](docs/releases/0.2.0/CHANGELOG.md) and [Modrinth upload guide](docs/releases/0.2.0/PUBLISHING.md).
