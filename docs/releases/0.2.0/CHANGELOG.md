# The Quiet Below 0.2.0

For Minecraft Java 1.21.10 and Fabric. This is a beta release.

## Changes since public 0.1.0

- Require exactly Chronicle Core 0.4.0 on the server and every client. Core is installed separately.
- Register ecology and composed Altar setup tools only when their mechanics are selected, so inactive companions no longer exhaust Core's shared setup-tool registry.
- Deliver Quiet Below from its independent source repository with a check that required common/client sources are tracked.
- Update installation, migration and verification notes for Core 0.4.0, and use the normal 0.2.0 compatibility release number instead of the temporary migration suffix.

The Heart-connected ecology, vitality and visible sculk states, crop/healing benefits, contact costs, Forge, Altar, Heart defence and bundled narrative/audio remain implemented. This compatibility release does not rebalance those systems or add the optional purification, sound-trace or Relic Shard proposals.

## Installation and review status

Requires Chronicle Core 0.4.0, Fabric API, Fabric Loader 0.19.5+ and Java 21+. The tested Fabric API is 0.138.4+1.21.10. No handcrafted production map is bundled.

Automated/native system checks and synthetic full-capacity ecology tests exist. Handcrafted-map binding, discovery/audio/loot placement, map-specific balance and coherent group/voice/operations acceptance remain outstanding. Back up worlds and configuration before upgrading. Keep the included sound credits and license notices.
