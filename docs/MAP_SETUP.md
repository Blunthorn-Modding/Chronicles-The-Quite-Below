# Preparing a Quiet Below map

This guide describes Quiet Below 0.2.2 with Chronicle Core 0.4.2. Install matching client/server builds for the same Minecraft target. Earlier releases do not contain the new subtype commands or Heart-binding action.

## Prepare the campaign and build window

Select Quiet Below before creating a world when several companions are installed; see [scenario selection](SCENARIO_SELECTION.md). Existing worlds retain their scenario identity.

Pause or stop Chronicle play and enable **Editing** to change map metadata:

```text
/chronicle editing on
/chronicle session building on
```

Building Mode permits physical construction during non-active play. Editing alone does not grant a paused block-placement bypass. Building Mode runs normal world simulation while keeping player survival held; turn it off when construction is finished. Review the **Death** page before active testing: new Quiet Below maps default to permanent death for deaths on sculk surfaces. A saved map policy takes precedence.

## Source city and Heart

1. Create a normal saved Region around the source city through **Regions**, or `/chronicle regions create City`, `pos1`, `pos2`, and `save`. Include the actual sculk you intend to own and the final Heart position.
2. Select the saved Region, open **Choose subtypes**, select **Source city**, then **Apply**. Selecting this purpose does not scan, change terrain or enable growth. It can coexist with independent subtypes on the same Region.
3. Place the physical **Relic Heart** using its item. Ordinary item placement registers and binds it automatically. If a command or paste created the block, select its physical entry under **Locations Ã¢â€ â€™ Block sites**, choose **Use as Relic Heart**, review the exact block, then confirm. There must be exactly one known physical Heart; remove unintended duplicates deliberately and let verification finish.
4. Finalize the source bounds and Heart position before indexing. The Heart must be inside the source Region and in the same dimension. Source/takeover scans support at most 256 intersected chunks and 16,777,216 blocks; total campaign ownership supports 131,072 cells.

The region command counterparts are:

```text
/chronicle regions subtypes list city
/chronicle regions subtypes add city "quiet_below:source_city"
/chronicle regions subtypes remove city "quiet_below:source_city"
/chronicle regions subtypes update city "quiet_below:source_city"
```

Use the actual saved ID shown by `/chronicle regions list` or tab completion. If a purpose is assigned to another Region, remove it there first. Before indexing, an edit can make its assignment stale; use **Refresh Source city assignment** or `subtypes update` deliberately. A no-op geometry save preserves the current revision.

To bind a looked-at command-created Heart through commands:

```text
/chronicle locations blocks setup inspect
/chronicle locations blocks setup review "quiet_below:bind_heart"
/chronicle locations blocks setup confirm
```

Reviews expire after 30 seconds, belong to the issuing player and are single-use. A changed/unloaded block or changed authority requires a new review. `setup cancel` cancels it without changes. These commands do not place a block or consume an item.

## Index, check and enable

Open **Game setup Ã¢â€ â€™ Sculk ecology**. Read the source/Heart status and commitment warning, then choose **Index source city** and confirm. Keep play non-active and visit the remaining source chunks; indexing never force-loads terrain. Check progress on this page or the Game setup overview.

**Starting indexing fixes the source Region and Heart for this network.** Source replacement/deletion/unassignment and changed bounds are refused, including through commands. Disabling growth does not unlock setup or erase ownership. Exact original-position Heart repair remains supported; a destroyed campaign Heart cannot be replaced to restart an ended network.

After the index finishes, choose **Enable growth**. The command routes are:

```text
/chronicle setup check
/chronicle setup tool "quiet_below:ecology" index
/chronicle setup tool "quiet_below:ecology" enable
```

The check reports required missing/stale setup and indexing progress. Deliberately disabled growth is a warning; paused play, no eligible participant and connection assessment are waiting conditions. Optional takeover, Altar/Forge references and optional benefit/cost settings are not required assignments. Checks do not alter the world or start play.

## Additional sculk ownership and empty-index recovery

Select a saved Region and enable **Sculk takeover** through **Choose subtypes**. Then use **Game setup Ã¢â€ â€™ Sculk ownership Ã¢â€ â€™ Take over region**. Selection alone adopts nothing. The scan adopts existing sculk during non-active play as its chunks load. Detached adopted sculk stays dormant until physically connected to the Heart.

```text
/chronicle regions subtypes add annex "quiet_below:sculk_takeover"
/chronicle setup tool "quiet_below:ownership" claim
/chronicle setup tool "quiet_below:ownership" cancel
```

A running takeover protects its selected Region/assignment from edits. **Stop region takeover** retains cells already adopted. After stopping or completing it, remove that subtype before choosing another region.

If the completed source index owns no sculk, adding sculk alone cannot enable growth. Add the intended sculk during Building Mode, select **Sculk takeover** on the same source Region alongside **Source city**, run takeover, let it finish, then enable growth. This uses the existing index and history; no reset, journal deletion or reconfiguration is needed.

**Delete non-campaign sculk** is an optional, separate operation. It permanently deletes non-owned sculk throughout normally loaded chunks in the Heart's dimension, continuing as other chunks load. It is not limited to the selected takeover Region. Adopt every area you want to retain first. A running takeover blocks cleanup. Stopping cleanup prevents future deletion and does not undo prior deletion.

## Stations and gameplay testing

Altar and Forge functionality is intrinsic to their physical blocks; neither needs a manual campaign-reference assignment. Their default placement limits are one each; adjust **Game setup Ã¢â€ â€™ Block limits** when the map needs more. Known unloaded instances still count. The Heart has a fixed limit of one.

Usable stations need direct contact with connected living sculk at 25% vitality or above, and an Established/Extensive network. The Forge can show a halfway kindling state before it becomes usable. Test with an eligible Survival/Adventure participant during occupied active play, with Editing off. Creative/paused inspection is not a gameplay test. Set actual starting/respawn Points through Players/Player Roles; packaged roles do not supply world coordinates.

Ingredient-enchanting recipes and Altar prices retain their existing server JSON configuration and Reload controls. Invalid files are preserved and reported instead of replaced. This setup integration does not change station balance, crop/healing/cost rules, cleanup scope or death policy.

If an existing save already has ecology pins that disagree with its saved source revision, preserve the journal and use a verified setup backup for recovery. Reassigning or recreating a region does not reconstruct the old pinned geometry; the editor will not reset that history automatically.
