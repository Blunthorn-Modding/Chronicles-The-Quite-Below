# Migration

This companion was split from the Chronicle monorepo at source commit `5b472b54bc4fe6ec2f0abdcdbf752b6649b07243`. `migration-source.json` records source hashes and provenance; the full bundle is at `../archive/migration-2026-12-05` in the workspace.

Core is installed separately at `io.github.chronicle:chronicle_core:0.4.0`. The original module history is recoverable from `../archive/migration-2026-12-05/chronicles-all-refs.bundle`; this companion retains its starter repository history. Preserve campaign briefs, audio attribution, and historical evidence. Do not move worlds, runtime data, generated output, or secrets into this repository.

The original repository split used Core `0.3.4-split.1`. The 19 December 2026 compatibility update moves both build and runtime requirements to exactly `0.4.0`, matching Core main and Journey. Install the matching Core on clients and servers; this metadata update does not migrate installed worlds. Historical split evidence remains in [VERIFICATION.md](VERIFICATION.md).
