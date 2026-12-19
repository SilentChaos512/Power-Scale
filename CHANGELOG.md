# Power Scale Changelog

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.21.1-0.4.0] - 2026-12-19
### Added
- Config option to turn off cursed heart drops from peaceful mobs (`item.bonus_drops.peaceful_mobs_drop_cursed_hearts`)
- `powerscale:start_crystal_cooldown` loot function, which starts the crystal drop cooldown for the killing player
- `powerscale:peaceful_heart_drops_config` loot condition
- `ADVANCEMENT_COUNT()` and `ADVANCEMENT_RATIO()` expression functions, for making difficulty depend on advancements unlocked. They can be used in any expression that has a player, such as `difficulty.player_difficulty.expression` (e.g. `value + 0.5 * ADVANCEMENT_COUNT()`). Only advancements shown on the advancement screen are counted, weighted by type with the new `difficulty.advancements.weight.*` configs (task 1, goal 2, challenge 5 by default). Default difficulty is unchanged.
- `difficulty.player_difficulty.expression_max` and `expression_min` configs, which cap the result of the player difficulty expression (default 250 and 0). This is the player difficulty used for mobs and shown by the difficulty meter.
### Changed
- Arrow damage bonuses are now added as a flat amount when the arrow hits, instead of changing the arrow's base damage. The old method scaled inconsistently with arrow speed, so bonuses are now smaller than before at full draw. You may want to adjust the arrow power tonic amount and arrow damage scaling expressions.
- The crystal drop cooldown is now only started by random crystal drops. Guaranteed drops from blights and bosses no longer trigger it. Data packs that override the `powerscale:bonus_drops/hostile` loot table must add the `powerscale:start_crystal_cooldown` function to their random crystal pool.
- Player bonus settings (`min_value` and `max_value`) are now enforced. A player's starting value plus their boost cannot go outside these limits. Tonics and crystals cannot be used when the boost is already at its limit.
- Inline expressions in scaling attribute data files can now use the custom functions (`REDUCED_SCALING`, `LUNAR_CYCLES`, etc.). Previously, only config references could use them.
- Mob levels are always at least 1, even if the minimum difficulty config is negative
- Mobs that get a level late (missed by the spawn events) now respect the difficulty quick toggle and fire `SetMobDifficultyEvent`
- `/ps_attributes <target> <attribute> set` now reports the value that was applied
- `difficulty.player_difficulty.max` and `min` now only describe the stored player difficulty. The difficulty meter's player mode now uses `expression_max` for its percentage.
### Fixed
- Players becoming idle while standing still when idling is disabled (`time_until_idle = 0`)
- Crash when resetting the difficulty of a giant blight. Re-rolled mobs also now lose their blight status correctly.
- Player attribute boosts being reset to zero if a mutator expression has an error
- Crash on kills, deaths, sleeping, or using items when a player has a boost for a scaling attribute that was removed by a data pack
- A single bad scaling attribute file preventing the entire data pack reload. Errors are now logged and reported to players, and other files still load.
- Removing all scaling attribute files not clearing the loaded scaling attributes
- Jade repeatedly requesting mob data (and never showing a level) for mobs with a difficulty of zero
- The power level display range config being ignored
- Arrow damage bonuses overwriting the Power enchantment and other changes to arrow damage
- Difficulty meter showing the wrong percentage in player mode
- `/ps_attributes <target> <attribute> get` erroring if the target has no boost for that attribute
- `/ps_player info` erroring when run from the server console
- Alchemy Set continuing to brew (and use fuel) after the flask or ingredient is removed
- Alchemy Set shift-clicking: fuel not moving correctly, and items not moving to or from the hotbar
- Missing translation for a network error message
- Difficulty meter not updating right away after `/ps_difficulty add` or `/ps_difficulty reset`
- Difficulty meter showing values from the previous world or server after switching
- Difficulty values sent to the client on login before starting attribute values were applied
- Stored player difficulty gained over time going past `difficulty.player_difficulty.max` (and below `min`)
- The player difficulty expression result not being capped at all

## [1.21.1-0.3.1.1] - 2026-04-24
### Fixed
- Usage of incorrect method to get the position of mobs [#16]

## [1.21.1-0.3.1] - 2026-04-07
### Added
- `SetMobDifficultyEvent`, which allows other mods to make changes to the difficulty a mob spawns with.

## [1.21.1-0.3.0] - 2025-09-07
### Added
- Scaling attributes now have a `player_bonus_settings` field which can be used to set a starting value and min/max values
  - Max health has a unique override option in the config. If set to anything other than zero, it overrides the scaling attribute's starting value for player max health. Any other changes will require a data pack.
- Options to display a mob's level from a distance. By default, levels are displayed only when looking through a spyglass.
  - `powerscale:power_level_detectors` item tag is used to determine which items detect levels
  - The server config contains options to change whether an item is required, whether the item must be used or not, or you can disable this feature completely.
### Fixed
- Some mobs not received a level and attribute bonuses. This should be fixed for most if not all mobs now. [#8]
- Alchemy Set now has a completed (albeit basic) model

## [1.21.1-0.2.5] - 2025-03-22
### Added
- Config options for tonic boost amounts
- Config options to turn off crystal drops from blights and bosses
### Changed
- Mobs are now determined to be bosses if they are in the `c:bosses` tag

## [1.21.1-0.2.4] - 2025-03-09
### Changed
- EvalEx library is now shadowed to a new package, which may help prevent mod conflicts

## [1.12.1-0.2.3] - 2025-02-23
### Added
- Scaling attributes now have separate expressions for determining the attribute bonuses of blights
- Two new tags and config options related to blights
  - `powerscale:blights/make_giant` - Causes the mob to double in size when becoming a blight, if the relevant config option is enabled.
  - `powerscale:blights/strike_with_lightning` - Simulates the mob being struck by lightning when becoming a blight, if the relevant config option is enabled. Creepers are in this tag, but there is also a separate config option that will strike all creepers (including modded ones, theoretically) with lightning.

## [1.21.1-0.2.2] - 2025-02-06
### Added
- Difficulty meter item
  - Detects and displays difficulty in the form of an animated texture and a message
  - Use while crouching to change between local and player difficulty detecting modes.
  - Use without crouching to display difficulty as a message in the action bar. By default, this displays a percentage rounded down to the nearest 5%. A config option can change it to display an exact value instead.
### Fixed
- Players with boosted health healing when killing mobs

## [1.21.1-0.2.1] - 2025-01-31
Blights are still pending a lot of work... Please be patient with me :)
### Added
- Blight creepers will now be supercharged by default
- Player difficulty expression config (`difficulty.player_difficulty.expression`). This allows the difficulty value stored on a player to be modified before being used in local difficulty calculations. It does not change the difficulty value stored on the player. It makes no modifications to the returned value by default.
- `ARMOR_VALUE()` function, which returns the total armor value of a player. This can be used either in the new player difficulty expression, or the player difficulty mutator. It is not used by default.
### Fixed
- Scaling Attributes not syncing from server to client, causing a disconnect error when drinking tonics on dedicated servers

## [1.21.1-0.2.0] - 2025-01-22
### Added
- Blights can now spawn (WIP). They currently have no special attributes or bonuses, just the purple fire effect. But that will change.
### Fixed
- Blight fires rendering incorrectly

## [1.21.1-0.1.4] - 2024-12-22
### Added
- Two config options to set a **drop chance for crystals** from hostile mobs, including a base chance and looting bonus. While this is far from a total substitute for editing the loot table with a data pack, it does allow for some quick and easy customization.
- A config option to set a **cooldown time for crystal drops**. Whenever a crystal drops, a cooldown timer is attached to the player. Random crystal drops are blocked while the cooldown timer is active, but guaranteed drops (like those from bosses) are still possible.
- New `custom` list to `mob_scaling` object in scaling attributes, which allows a scaling expression to be set for mobs in a given tag. Only a single tag is accepted currently; no entity IDs. See the new "Example" data pack under `optional_data_packs` on GitHub for a full example file.
    ```
    "custom": [
    {
      "entity_tag": "minecraft:skeletons",
      "expression": "base_value * 0.5 * FLOOR((level - 26) / 25)"
      }
    ]
    ```

## [1.21.1-0.1.3] - 2024-12-15
### Added
- Code to render blight fires (blights are still not truly in the mod yet...)
- Players will be notified (by default) when their attributes change (this can be configured per mutator category)
- Flasks can now be filled from a cauldron, in addition to water source blocks (like bottles)
- Jade plugin for alchemy set
### Fixed
- Players not having attribute bonuses reapplied after dying
- Attribute mutator configs now function

## [1.21.1-0.1.2] - 2024-12-12
### Changed
- Alchemy set now requires a pickaxe to mine
### Fixed
- Alchemy Set not dropping itself when broken

## [1.21.1-0.1.1] - 2024-12-09
### Fixed
- Build error which causes a crash on launch [#1]

## [1.21.1-0.1.0] - 2024-12-07
- First release
### Added
- Difficulty system (incomplete, but functioning)
- Scaling Attributes system
- Alchemy Set with brews and tonics
- Commands