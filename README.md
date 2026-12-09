# Create: Frontier Harvest

An add-on mod for NeoForge 1.21.1, built around [Create](https://github.com/Creators-of-Create/Create) and
[Farmer's Delight](https://github.com/vectorwing/FarmersDelight), set in a world of floating islands.

The mod is developed alongside the *Aeroginner* modpack. It provides the Java-side content that KubeJS cannot
express: custom machines, Ponder scenes, GUIs and deep integration with Create and Farmer's Delight.

## Environment

| Item | Value |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.250 |
| Java | 21 |
| Create | 6.0.10-280 |
| Farmer's Delight | 1.21.1-1.3.4 |
| Mod id | `frontier_harvest` |
| Package | `io.github.rinfox0422.frontier_harvest` |

## Building

```bash
./gradlew build
```

The first build downloads the NeoForge userdev artifacts and decompiles Minecraft, which takes a while.
The resulting jar is written to `build/libs/`.

To launch a development client:

```bash
./gradlew runClient
```

## License

All Rights Reserved.
