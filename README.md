# SpiralPowerMod

My first mod, based on the anime Tengen Toppa Gurren Lagann.

Originally written for Forge in the 1.7.10 era (last release 0.1.10). This is
the NeoForge **1.21.1** port, version **0.2.0**. Mod id is still
`spiralpowermod`, author is still Rohzek.

## Content

- **Core Drill** — soulbound, glowing, stack of 1, returned by crafting
  recipes that use it. Breaking stone has a 1% chance to grant your one Core
  Drill, once per player, ever. Lose it and it's gone.
- **Mana** — every player starts at 50/50. No regen. Right-click Raw Spiral
  Power for +5. Mana pads fall damage (absorbs everything past 3 damage).
  Death keeps your max mana and Core Drill flag, current mana resets to 50.
  The mana bar sits in the top-left, like the original.
- **Raw Spiral Power** (spiral droplet), **Spiral Power Condensed Chunk**
  (9 droplets), **Condensed Block of Spiral Power** (9 chunks). The block
  generates underground in stone, glows, drops 4–8 droplets, and only a
  Spiral Drill can mine it.
- **Spiral Drill** — omni-tool (pickaxe/shovel/axe), 5004 uses, efficiency
  10. When it breaks you get a **Broken Spiral Drill** back.
- **Kamina's Nodachi**, **Simon's Katana**, **Viral's Cleaver** (crafted with
  Sharpness IV, like the original).
- **Yoko's Rifle** — sneak + right-click cycles Safe / Bullet (25 damage) /
  Power (15 damage, uses Raw Spiral Power) / Arrow (10 damage). Bullets
  return a Spent Shell Casing. Each mode has its own texture and the
  original firing sounds.
- **Ammo crafting** — bullets, tips, primers, casings, and boxes of each.
- **Armor** — Kamina, Simon (durability factor 40) and Digger (20) sets,
  all 3/8/6/3 armor, enchantability 10.
- **Spiral Furnace** — custom furnace GUI with the original texture. Burns
  Spiral Power Chunks (150 ticks) and Condensed Blocks (300) as fuel, plus
  normal fuels. Smelts spent casings into iron nuggets and Condensed Blocks
  back into 9 chunks, and (new) any vanilla smelting recipe.
- **Advancements** — Unlock Your Potential, What Is This Power!?, Power Up,
  replacing the three original achievements. Picking up a Core Drill unlocks
  all the mod's recipes in the recipe book.
- Four creative tabs: Spiral Power Items / Blocks / Tools / Armor.

## Building

Requires JDK 21.

```
./gradlew build        # jar lands in build/libs/
./gradlew runClient    # dev client
./gradlew runServer    # dev dedicated server
```

Single target: Minecraft 1.21.1, NeoForge 21.1.268, ModDevGradle, Parchment
2024.11.17 mappings. CI builds the jar and boot-smokes a dedicated server.

## Port notes and quirks

Faithful where it counts, pragmatic where the old code was broken. Things
that were **bugs in the original** and what the port does about them:

- `DEBUG` was hardcoded `true`, which made the Spiral Drill have **1 use**
  instead of 5004, and made the Core Drill drop from basically the first
  stone block (499/500) instead of the intended 1% (5/500). The port uses
  the intended numbers.
- Yoko's Rifle computed mode damage (25/15/10) but never passed it to the
  bullet entity, so every shot actually did 10. Creative mode set the
  rifle's max damage to 9999 instead of making shots stronger. The port
  deals the intended damage; creative fires the selected mode's projectile
  for free (originally creative always fired bullets, even in arrow mode).
  Bullets also despawn on block hit now; originally they flew through
  blocks until their 60-tick timer ran out. Mode switching works anywhere
  now (originally only while looking at a block) and shows the mode name.
- The "box of tips" recipe actually crafted a Box of Bullet Primers, leaving
  Box of Bullet Tips uncraftable. The port follows the recipe comment.
  Simon's chest/boots recipes defined an iron key the pattern never used;
  dropped.
- Fall-damage mana padding hooked all damage, not just falls. The port only
  pads fall damage, as the class name intended.
- Adding mana when current mana was below the amount added added your whole
  max instead (so a droplet at 0 mana filled the bar). Fixed to a plain +5.
- There was never a separate spiral **ore** block: worldgen placed Condensed
  Blocks directly — 20 vein attempts per chunk, veins of 10–19, y 5–99, in
  stone, overworld only. The port keeps those numbers (vein size 15). That
  is a *lot* of spiral power underground; it may want toning down.
- The **Spiral Smelter** was declared in code but never registered (its GUI
  texture exists). It is still not in the mod. The furnace's separate
  "active" block is now a `lit` blockstate property, like vanilla.
- The Spiral Furnace has **no crafting recipe** (it never did), and neither
  does the Bullet Tip. Both are creative-only until a recipe is designed.
  Boxes of ammo also can't be unpacked back into parts, like the original.
- Vanilla iron nuggets exist now. The mod's own Iron Nugget is kept, and
  recipes accept the `c:nuggets/iron` tag so either works. The old
  ingot → 9 nuggets recipe is vanilla's now (gives vanilla nuggets).
- The custom furnace originally rejected vanilla smelting recipes; the port
  accepts them. It gives no smelting XP (the original didn't either).
- Repair ingredients are new (originals had none): spiral tools repair with
  Raw Spiral Power, Kamina/Simon armor with Condensed Chunks, Digger with
  leather. Attack speeds are the modern sword/pickaxe speeds; damage totals
  match the original.
- Dropped entirely: the vendored aurelienribon tween engine, the custom
  packet pipeline, sided proxies, and the recipe remover utility. There was
  never a config file (`Settings.java` was empty), so there still isn't one.
- Textures are the originals, renamed to snake_case. The furnace GUI texture
  was downscaled 2048→256 (the size its UVs always assumed) and Simon's
  armor layer 512→64. The bullet renders as its item sprite; the original
  Techne model texture is kept in the assets but unused.
- Registry ids are snake_case versions of the original names
  (`coreDrill` → `core_drill`, `spiralBlock` → `spiral_power_block`, ...).
  Old saves/worlds will not carry over.

### Legacy files

The old 1.7.10 source files were emptied rather than deleted (the push tool
used for this port cannot delete files), and the old texture paths are
excluded from the jar in `build.gradle`. A cleanup commit can remove them:

```
git rm -r src/main/java/aurelienribon src/main/java/com/Rohzek
git rm -r src/main/resources/assets/spiralpowermod/textures/items \
          src/main/resources/assets/spiralpowermod/textures/blocks \
          src/main/resources/assets/spiralpowermod/textures/models/armor/Kamina1.png \
          src/main/resources/assets/spiralpowermod/textures/models/armor/Kamina2.png \
          src/main/resources/assets/spiralpowermod/textures/models/armor/Simon1.png \
          src/main/resources/assets/spiralpowermod/textures/models/armor/Simon2.png \
          src/main/resources/assets/spiralpowermod/textures/models/armor/Digger1.png \
          src/main/resources/assets/spiralpowermod/textures/models/armor/Digger2.png \
          src/main/resources/assets/spiralpowermod/textures/gui/container/furnace.png \
          src/main/resources/assets/spiralpowermod/textures/gui/container/smelter.png \
          src/main/resources/assets/spiralpowermod/textures/entity/bulletProjectile.png \
          src/main/resources/assets/spiralpowermod/lang/en_US.lang \
          src/main/resources/assets/spiralpowermod/logo.png
```
