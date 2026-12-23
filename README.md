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
  separate chest.

Every tweak has its own toggle in the in-game configuration screen.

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
