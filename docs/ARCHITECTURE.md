# Quiet Below architecture

This repository builds `quiet_below`. Its display name is The Quiet Below;
the `Quite` spelling in the local folder matches the supplied GitHub URL.

Common code is under `src/main/java/io/github/chronicle/quietbelow/`.
`QuietBelow.java` registers the campaign; `ecology/` owns the bounded sculk
network, journals, vitality and recovery; `content/` owns campaign content;
`stage/` preserves campaign stage support. Core supplies shared authoring,
sessions, holds, roles and scenario services through its versioned artifact.

`src/client` contains presentation and native test clients.
`src/main/resources` contains defaults, assets and audio attribution.
`scenario/` contains authored campaign material. Java tests live in `src/test`;
large ecology benchmarks are explicitly separate from the normal test task.

`importScenarioContent` consumes a portable Core export with an absolute input
path. `writeEcologyMaintenanceLaunch` prepares the offline maintenance entry
point. Maintenance requires a stopped world and a reviewed backup; the build
does not modify an installed world.
