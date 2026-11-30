# OAD2: Ores Above Diamonds 2

Successor to [Ores Above Diamonds](https://www.curseforge.com/minecraft/mc-mods/ores-above-diamonds). Adds Amethyst and Black Opal, two ores rarer and stronger than diamond.

Built for Minecraft 26.3 on Fabric and NeoForge from one codebase, based on the [MultiLoader Template](https://github.com/jaredlll08/MultiLoader-Template).

## Layout

- `common/` holds the mod itself. Vanilla code only, so it compiles for both loaders.
- `fabric/` and `neoforge/` hold loader entry points and anything loader specific.

## Development

Requires Java 25.

```sh
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
./gradlew build    # jars land in fabric/build/libs and neoforge/build/libs
python3 tools/generate_resources.py .    # regenerates models, recipes, tags and lang
```

Iterate on one loader. Smoke test the other before releasing.

## Roadmap

1. Items, blocks, tools and armor
2. Netherite Opal smithing upgrade
3. Research table
4. Ore generation

## Credits

Textures by CriativeMan1.
