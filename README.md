# Greek Gods: Hephaestus Prototype (fixed build)

A Fabric mod for Minecraft that adds Hephaestus's divine progression, metallurgy (bronze, steel, silver, electrum and more), an Alloy Forge, a custom Blast Furnace, a God Altar and metal arrows.

This repository hosts a **fixed build** of the original `0.1.0-hephaestus-prototype` jar, which crashed on startup.

## Download

Get **`greekgods-0.1.0-hephaestus-prototype-FIXED.jar`** from the [Releases](../../releases/latest) page.

## Requirements

| Needed | Version |
|---|---|
| Minecraft | **1.21.4** exactly (not 1.21.5+) |
| Fabric Loader | 0.16.10 or newer |
| [Fabric API](https://modrinth.com/mod/fabric-api/versions?g=1.21.4) | any build for 1.21.4 |

## Install

1. Create a Minecraft **1.21.4** profile with the **Fabric** loader (CurseForge, Modrinth App, Prism, or the Fabric installer).
2. Put the FIXED jar and Fabric API into that profile's `mods` folder.
3. Remove any older `greekgods` jar from the folder.

## What was fixed

- **Startup crash** (`NoSuchMethodError: class_2960.of`): the original jar was only half-remapped. Class names used Fabric's intermediary names, but every method and field kept its development (Yarn) name. It was remapped properly with Fabric's tiny-remapper and the official 1.21.4 Yarn mappings.
- **Recipes never loaded**: moved `data/*/recipes/` to `data/*/recipe/` (renamed in 1.21) and converted ingredients to the 1.21.2+ string format.
- **Items showed as missing textures**: added the `assets/greekgods/items/*.json` definitions that 1.21.4 requires.
- **Silent altar sound**: added `sounds.json` for `block.god_altar.blessing_complete`.

## Known issues

- The metal arrow on-hit effect never triggers.
- The mod has no icon in the mod list.

## License

MIT, as declared by the original mod (`fabric.mod.json`). See [LICENSE](LICENSE).
