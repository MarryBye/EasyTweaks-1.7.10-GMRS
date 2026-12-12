# EasyTweaks

Small quality-of-life fixes for Minecraft 1.7.10 on the GT New Horizons stack. EasyTweaks removes a handful of
long-standing placement annoyances and lets the game behave like modern Minecraft where that is possible without
replacing vanilla systems:

- chests can be placed next to any chest; only two chests with the same facing form a large chest, and sneaking keeps
  the new chest single;
- sugar cane accepts mycelium and modded soils registered as dirt or sand in the OreDictionary;
- flowers, saplings and tall grass accept mycelium and modded dirt;
- cactus no longer breaks when a block is placed next to it (a deliberate deviation: modern Minecraft still breaks it);
- trapdoors no longer pop off when their attachment block is removed, while redstone control still works;
- boats stop on landing instead of breaking into planks and sticks;
- doors and beds can be placed by clicking a side face;
- beds can float like in modern Minecraft, with an option to require a floor under both halves;
- a broken minecart with chest no longer drops an extra chest.

Every tweak has its own toggle in the in-game configuration screen.

## Requirements

EasyTweaks runs on Minecraft 1.7.10 with Forge 10.13.4.1614 and the GT New Horizons runtime stack. Every entry below is
mandatory: the mod does not work without it.

| Dependency | Minimum version | Manual download |
| --- | --- | --- |
| Minecraft Forge | 10.13.4.1614 | [Forge 1.7.10 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) |
| lwjgl3ify | 3.1.1 | [Modrinth](https://modrinth.com/mod/lwjgl3ify) |
| UniMixins | 0.3.2-all | [Modrinth](https://modrinth.com/mod/unimixins) |
| GTNHLib | 0.12.17 | [Modrinth](https://modrinth.com/mod/gtnhlib) |
| Hodgepodge | 2.8.23 | [Modrinth](https://modrinth.com/mod/hodgepodge) |
| Angelica | 2.2.52 | [Modrinth](https://modrinth.com/mod/angelica) |
| Config UI | 1.3.0 | [GitHub releases](https://github.com/MarryBye/ConfigUI-1.7.10-GMRS/releases) |

lwjgl3ify provides the Java 25 runtime and UniMixins provides Mixin; neither can be skipped. Config UI is our own
library, so download the release jar rather than adding it as a Gradle dependency.

## Installation

### From a release

1. Download `EasyTweaks-<version>-1.7.10-GMRS.jar` from
   [Releases](https://github.com/MarryBye/EasyTweaks-1.7.10-GMRS/releases). The plain jar is the playable one; the
   `-dev` and `-sources` jars are not.
2. Put it in the `mods/` folder of the instance.
3. Add every dependency from the table above to the same `mods/` folder.
4. Start the game with Forge 1.7.10.

### From source

1. Install JDK 25. The build pins it in `.java-version` and `gradle/gradle-daemon-jvm.properties`.
2. Build the mod:

   ```bash
   ./gradlew build
   ```

3. The playable jar is written to `build/libs/` as `EasyTweaks-<version>-1.7.10-GMRS.jar`. Gradle resolves the
   dependencies from `dependencies.gradle`; assets are part of the repository, so the build downloads nothing else.
   Do not place dependency jars in `libs/`.
4. `./gradlew runClient` starts a development client with the dependencies already on the classpath.

## Chests and large chests

Vanilla 1.7.10 refuses to place a chest next to a large chest or next to a chest with a different facing. EasyTweaks
relaxes the placement check and stores the pair explicitly in the chest tile entity. A chest merges only with one
same-facing chest on its left or right axis; a third chest stays single. Sneaking while placing stores a flag in the
high metadata bit, so the chest stays single after a reload. The renderer, bounds, GUI and comparator all use the
explicit pair, not raw block adjacency.

## Compatibility

Hodgepodge already covers fast block placement, pick block in survival, bed spawn messages and other tweaks.
Et Futurum Requiem already covers fence and wall connections, floor and ceiling buttons, bouncy beds, ladder and
trapdoor climbing, thin panes and several fixes. EasyTweaks does not duplicate them.

## License

See `LICENSE`.
