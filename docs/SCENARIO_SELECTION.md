# Selecting a scenario

If several companion mods are installed, choose the scenario before creating
the world. For Quiet Below, create `config/chronicle/scenario-selection.json`:

```json
{"schema":1,"scenarioId":"quiet_below:scenario"}
```

The saved world retains this identity. Core rejects a conflicting selection
instead of changing an existing world into another campaign.

Ecology and Altar setup controls are registered only when Quiet Below mechanics
are active, including custom profiles that select those mechanics. The controls
and their guards are unchanged for an active Quiet Below campaign. Inactive
companions do not consume Core's bounded setup-tool registry. This fixes multi-mod
startup without raising Core's limits or changing its compatibility version.
