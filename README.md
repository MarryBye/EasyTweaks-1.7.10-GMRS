# EasyTweaks

Small quality-of-life fixes for Minecraft 1.7.10 on the GT New Horizons stack. EasyTweaks removes a handful of
long-standing placement annoyances and lets the game behave like modern Minecraft where that is possible without
replacing vanilla systems:

- chests can be placed next to any chest; only two chests with the same facing form a large chest, and sneaking keeps
  the new chest single;
- sugar cane accepts mycelium and modded soils registered as dirt, grass or sand in the OreDictionary, including
  metadata variants;
- flowers, saplings, tall grass and double flowers accept mycelium and modded dirt, including metadata variants;
- cactus no longer breaks when a block is placed next to it, a deliberate deviation because modern Minecraft still
  breaks it;
- Biomes O' Plenty leaves survive up to six blocks from a log, like modern leaves, so the wide crowns of its cherries
  no longer fall apart after generation;
- trapdoors no longer pop off when their attachment block is removed, while redstone control still works;
- boats stop on landing instead of breaking into planks and sticks;
- doors and beds can be placed by clicking a side face;
- beds can float like in modern Minecraft, with an option to require a floor under both halves;
- a broken minecart with chest drops one chest minecart with all of its contents instead of a plain minecart and a
  separate chest;
- natural spawning respects the mob cap of modern Minecraft: 1.7.10 checks the cap once and then fills every chunk,
  which can double the number of monsters in large caves;
- one kind of mob cannot take the whole mob cap, so the mobs of all mods get their share;
- champions and furious zombies of Thaumcraft 4 are closer to ordinary mobs, bosses stay as they are;
- very long potion effects are infinite and show ∞ instead of a time like 29826:09:42;
- `/sleeppercentage` sets how many players must sleep to skip the night;
- `/easytweaks` helps to test a world: faster growth and machines, faster mob spawning, removal of mobs.

Every tweak has its own toggle in the in-game configuration screen; the sleep share is set by the command.

## Requirements

EasyTweaks runs on Minecraft 1.7.10 with Forge 10.13.4.1614. Every entry below is mandatory: the mod does not work
without it.

| Dependency | Minimum version | Manual download |
| --- | --- | --- |
| Minecraft Forge | 10.13.4.1614 | [Forge 1.7.10 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) |
| UniMixins | 0.3.2 | [GitHub releases](https://github.com/LegacyModdingMC/UniMixins/releases) |
| MBUI | 2.1.0 | [GitHub releases](https://github.com/MarryBye/MBUI-1.7.10-GMRS/releases) |

Install MBUI together with any additional dependencies listed on its release page.

## Installation

### From a release

1. Download `EasyTweaks-<version>-1.7.10-GMRS.jar` from
   [Releases](https://github.com/MarryBye/EasyTweaks-1.7.10-GMRS/releases). The plain jar is the playable one; the
   `-dev` and `-sources` jars are not.
2. Put it in the `mods/` folder of the instance.
3. Add UniMixins and MBUI from the table above to the same `mods/` folder.
4. Start the game with Forge 1.7.10.

### From source

1. Install JDK 25. The build pins it in `.java-version` and `gradle/gradle-daemon-jvm.properties`.
2. Build the mod:

   ```bash
   ./gradlew build
   ```

3. The playable jar is written to `build/libs/` as `EasyTweaks-<version>-1.7.10-GMRS.jar`. Gradle resolves MBUI and
   UniMixins from JitPack using `dependencies.gradle`; assets are part of the repository, so the build downloads
   nothing else. Do not place dependency jars in `libs/`.
4. `./gradlew runClient` starts a development client with the dependencies already on the classpath.

## Configuration

All options are available in the in-game configuration screen opened from the Forge mod list. The screen is built on
MBUI, stages changes until you press Apply, and saves the configuration file after applying. Debug Logging is off by
default and writes diagnostic messages to the log when enabled.

On a dedicated server the server sends its gameplay settings to each joining client. The client uses those effective
values for the session so placement checks and rendering match the server, then restores its own local settings after
disconnecting. The local configuration file is not overwritten. Debug Logging stays client-local. Sneak To Keep Chests
Single works together with Place Chests Side By Side and has no effect while that option is off. Beds Need A Floor and
Place Beds From The Side are independent toggles.

## Mob cap

With Modern Mob Cap enabled a natural spawn needs a player within 128 blocks who has fewer mobs of that type around
them than the vanilla cap: 70 monsters, 10 animals, 15 ambient and 5 water creatures. The rule applies to the mobs of
every mod, including mobs that belong to no vanilla category. Hostile mobs always count as monsters, even when a mod
lists them among animals or bats. Named, riding and leashed mobs take no place, as in modern versions. Mob spawner
blocks, spawn eggs, raids and other direct spawns are never refused, but their mobs count towards the cap.

Fair Mob Shares adds a rule that modern Minecraft does not have. One kind of mob takes at most twice the part of the cap
that its weight in the spawn list gives it, and always at least one full pack. In the plains a zombie has 100 of 544, so
up to 26 of the 70 monsters can be zombies. Without the rule the mobs that do not die by day, such as flying ones,
slowly take the places of all others. Variants that replace a listed mob, such as husks, share its part. A place where
only one or two kinds spawn, like the End or a Nether fortress, is not limited.

## Thaumcraft mobs

Thaumcraft 4 turns some ordinary mobs into champions such as an Undying Skeleton. They have 30 extra health and three
times the damage, the Mighty ones twelve times. With Softer Thaumcraft Mobs enabled they have 10 extra health, a quarter
more damage and Mighty ones almost twice the damage; their special abilities stay. The Furious Zombie that dark nodes
summon has half its health and less than half its damage. Bosses and mobs that never despawn, like the guards of the Outer Lands key rooms,
are not changed.

Thaumcraft can also switch them off in `Thaumcraft.cfg`: `champion_mobs=false` leaves only a few champions in
dangerous places, and `hard_mode_nodes=false` stops dark nodes from summoning zombies along with the other effects of
that mode.

## Infinite potion effects

Mods for 1.7.10 imitate permanent effects with a huge duration. With Infinite Potion Effects enabled an effect of 10
hours or more (configurable) never runs out and shows ∞, like infinite effects of modern Minecraft. This works for the
effects of every mod, in the inventory, in tooltips and wherever a mod uses the vanilla duration text. Milk and other
cures still remove the effect. `/effect <player> <id> 1000000` gives an infinite one. Shorter effects keep their timer.

For effects longer than 27 minutes 1.7.10 does not send the real duration to the client. Hodgepodge fixes that
(`fixLongPotionDuration`, on by default); without it the client shows `**:**`.

## Sleeping

`/sleeppercentage <percent>` (operators only) sets the share of players in a dimension who must sleep to skip the
night, like the modern game rule `playersSleepingPercentage`, under which it is saved with the world. The default is
100. At 0 one sleeping player is enough, above 100 the night cannot be skipped. Without an argument the command shows
the current value.

## Test commands

`/easytweaks` is for operators only. The speeds are not saved: a restart of the server or world sets them back to 1.

| Command | Effect |
| --- | --- |
| `/easytweaks status` | Shows both speeds and how much of the extra work the server has time for. |
| `/easytweaks tickspeed <1-1000>` | Repeats random block ticks (crops, saplings, grass, snow, ice) and updates of tile entities such as furnaces. The world clock, scheduled block ticks, mobs and players keep their speed. |
| `/easytweaks spawnspeed <1-1000>` | Repeats natural spawning and mob spawner blocks. Light, biome and mob cap rules still apply, so a full area stays full. |
| `/easytweaks clearmobs [radius] [all]` | Removes mobs around you, without drops. The default radius is 128 blocks, any height. Farm animals go too. Villagers, bosses, pets, leashed and named mobs stay unless `all` is given. |

The speeds apply to every dimension with players. Extra ticks take at most 35 ms of a server tick, so a speed that is too
high for the machine is not reached in full, and `status` shows that. Rain and thunder run faster with `tickspeed` as
well: lightning strikes more often.

## Chests and large chests

Vanilla 1.7.10 refuses to place a chest next to a large chest or next to a chest with a different facing. EasyTweaks
relaxes the placement check and stores the pair explicitly in the chest tile entity, including the partner side in NBT
and synced to clients. A new non-sneaking chest merges with the clockwise same-facing single neighbour first, otherwise
the other side. A neighbour that is already part of a pair is skipped, so a third chest next to a pair stays single
while a fourth chest next to it can form a second large chest right beside the first. Sneaking keeps the new chest
single for that placement only; a later normal chest can still merge with it. The renderer, bounds, GUI and comparator
all use the explicit pair, not raw block adjacency.

## Compatibility

Hodgepodge already covers fast block placement, pick block in survival, bed spawn messages and other tweaks.
Et Futurum Requiem already covers fence and wall connections, floor and ceiling buttons, bouncy beds, ladder and
trapdoor climbing, thin panes and several fixes. EasyTweaks does not duplicate them.

## License

EasyTweaks is released under the MIT License. See [LICENSE](src/main/resources/LICENSE).
