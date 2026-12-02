# Greek Gods 1.1 — Design Decisions

This file records every decision made where the change list did not give an exact value, recipe or rule,
plus places where the request could not be done literally in Minecraft 1.21.4. Player-facing text
(Monster Book, altar, tooltips) is generated from the same code these values live in.

## Decisions confirmed by the owner

| Topic | Decision |
|---|---|
| Enchanting | Vanilla Enchanting Table + Anvil. They only offer the 1.1 enchantment set. Each enchantment is locked behind an Athena level. Anvil: no "Too Expensive", no prior-work penalty. |
| Vows | Opt-in. Completing a god's Level 8 makes that vow *available*; you then *take* it in the altar's Vows panel. One active vow at a time. |
| Switching vows | Switching away from a god resets that god to Level 7: you lose the vow hearts, the vow power and every Level 8–10 power of that god, and must redo 8, 9 and 10 to get them back. A 1 in-game-day cooldown applies between vow changes. |
| Economy | Emerald buy-trades are added to fitting vanilla villagers now (Hermes does not exist yet). |
| Textures | Generated 16x16 pixel art (recolours/composites in vanilla style). Replaceable later. |

## Shared rules (my proposals)

### Vow power button and cooldown
* Inventory screen: a **Vow Power** button (icon of the active god) next to the recipe-book button, with a small **?** button. Hovering **?** explains what the power does; the button is greyed out when no vow is active or it is on cooldown.
* Key binding **"Use Vow Power"** (default `V`, rebindable under Controls → Greek Gods). Demeter's Frost Wave (Level 6 ability) has its own key binding **"Frost Wave"** (default `G`) and its own inventory button.
* While a power is recharging the player has a status effect called **Vow Power Cooldown** (or **Frost Wave Cooldown**). Its timer in the inventory shows the time remaining. Milk and death cannot clear it early: the server re-applies it from the stored cooldown.

### Vow powers (active, one per god)
| God | Power | Effect | Cooldown |
|---|---|---|---|
| Hephaestus | **Forgeheart** | Flame burst (radius 5): 6 fire damage and 5 s burning to hostile mobs. You gain Fire Resistance and Strength I for 15 s, and melee hits set targets on fire. The old passive stays: full Hephaestus Divine armor gives Fire Resistance when you are hit. | 90 s |
| Athena | **Aegis Stance** | 10 s: Resistance II, every projectile that hits you from the front is reflected, and hostile mobs within 16 blocks glow and get Weakness I. | 120 s |
| Demeter | **Harvest Bloom** | Every crop, sapling and stem within 7 blocks advances 3 growth stages. You get Regeneration II for 8 s and Saturation. | 120 s |

While any vow is active it gives **+2 maximum hearts**, so the hearts come and go with the vow.
Levels 9 and 10 of a god can only be offered while sworn to that god. Switching vows (once per in-game day) resets the old god to Level 7 and removes everything its Levels 8-10 gave; Nectar already drunk is kept, but a repeated Level 10 never gives another Nectar.

### God Armor standard (Level 9 Divine Equipment)
The earlier standard was not available, so all God Armor uses the Hephaestus Divine numbers:
Protection 4/9/7/4 (helmet/chest/legs/boots), Toughness 3, Knockback Resistance 0.1, Enchantability 15, never breaks.
Each set has **a per-piece passive** and **a full-set bonus**. The full-set bonus and the god-specific passives
work only while that god's Level 9 is still held (it is lost on a vow switch until redone).
Recipe pattern: Smithing Table: `Ichor Forging Template` + base armor piece + `Divine Shard of <God>`.

| Set | Base | Per-piece passive | Full-set bonus |
|---|---|---|---|
| Hephaestus (existing) | Iron armor | — | Attackers are set on fire |
| Athena | Steel armor | −5 % projectile damage per piece | **Last Stand**: when you drop below 40 % health: Resistance II + 4 absorption hearts for 8 s (60 s cooldown) |
| Demeter | Silver armor | −10 % hunger drain per piece | **Verdant**: Regeneration I while standing on grass, farmland or moss in daylight; crops within 4 blocks get extra growth ticks |

### Nectar
Nectar is now a drink. Drinking it gives **+1 maximum heart permanently**, and the heart survives death.
Each god's Level 10 *first* completion gives 1 Nectar item. Doing the level again after a vow switch
does not give another Nectar, so switching back and forth can't be used to farm hearts.

### Crystallized Honey
It is removed from every offering and is reward-only. It is edible: 4 food points plus Absorption I for 60 s.

### Ichor Forging (Smithing Table)
`Ichor Forging Template` + any tool, weapon or armor piece + `Ichor`. The result is the same item with:
* its name in nether red,
* **×2 durability**, and
* everything else unchanged: enchantments stay, and it can still be enchanted.
Requires Hephaestus Level 7. An item can be Ichor-forged only once.

### Tooltips
Long material and enchantment explanations are hidden behind **Hold Shift for details**.

### Version
1.1.0, shown in the mod list and as "Greek Gods v1.1" in the title screen corner.

## Athena — Enchanting and Mastery

### Enchantment set
Vanilla enchantments not in this list are **disabled**: they cannot be applied, are never offered, never
appear in loot or trades, and do nothing on old items. This includes Sharpness, the Protection family's
plain Protection, Looting, Fortune, Infinity, Lure, Respiration, Aqua Affinity, Depth Strider, Feather Falling,
Thorns, Fire Aspect, Flame, Punch, Bane of Arthropods, Frost Walker, Soul Speed, Multishot, Impaling,
Mending, Density, Breach, Wind Burst and both curses.

Only two pairs stay mutually exclusive: **Silk Touch / Plunder** and **Riptide / Loyalty**.
There is no other count or compatibility limit.

The values below come from the change list. Values marked *proposal* were not specified.

| Enchantment | Applies to | Max | Athena level |
|---|---|---|---|
| Unbreaking | anything with durability | V | 1 |
| Efficiency / Momentum | tools | V | 1 |
| Projectile / Blast / Fire Protection | armor | V | 1 |
| Critical Chance | swords, axes, spear | V *(proposal: 5/10/15/20/25 %)* | 2 |
| Knockback / Wall Slam | swords, axes, spear, bows | V | 2 |
| Smite | swords, axes, spear | V | 2 |
| Sweeping Edge | swords | V | 2 |
| Bulwark | shields | V | 2 |
| Power / Perfect Shot | bows | V | 3 |
| Split Shot | bows, crossbows | III | 3 |
| Piercing | crossbows | IV | 3 |
| Quick Charge | crossbows | III | 3 |
| Deflection | shields | III | 3 |
| Afterburn | swords, axes, spear | III *(proposal)* | 4 |
| Amphibious | helmets (only one piece, so it cannot stack) | III *(proposal)* | 4 |
| Swift Sneak | leggings | III | 4 |
| Loyalty / Riptide / Channeling | trident (+ spear); Riptide also boots | III / III / I | 5 |
| Angler / Luck of the Sea | fishing rods | III | 6 |
| Plunder / Silk Touch | weapons + tools / tools | V / I | 6 |

Athena **Level 7 (Mastery)** is needed before the table or anvil will produce ranks IV and V.

Mechanics where the change list left a gap:
* **Critical Chance:** the roll is per hit, and a crit deals 3× damage. Steel weapons now have a built-in **10 %** chance of the same 3× crit, replacing their old 20 % "+2 damage", and it stacks with the enchantment.
* **Afterburn** *(proposal)*: each hit burns for 2 s + 1 s per level and adds 1 Heat. At 5 Heat (4 at II, 3 at III) a burst deals 4 + 2×level fire damage and Heat resets. Hitting a different target resets Heat. Fire-immune mobs get no burning or burst.
* **Amphibious** *(proposal)*, per level: +1 breath bonus (same as Respiration), underwater mining speed 40 / 60 / 80 % of land speed (vanilla without it is 20 %), and +33 % water movement per level.
* **Projectile / Blast / Fire Protection:** the highest level worn on any piece applies (not summed). Blast's knockback reduction and Fire's shorter burning stack per piece.
* **Perfect Shot:** applies to Power bows. A tick plays at the 1.5 s mark. Releasing within ±0.15 s of it is a Perfect Shot: the arrow gets crit particles and the Perfect Shot bonus. Holding past the mark ramps the normal bonus by up to +25 % at 3 s.
* **Sweeping Edge:** unenchanted swords keep vanilla sweeping. Enchanted swords sweep a larger area, and the number of extra enemies hit is capped at the "Additional targets" value (*proposal*: so the stat means something).
* **Loyalty:** the trident still returns. The next throw after it returns deals more damage.
* **Riptide (boots):** double jump in the rain. Press jump again in mid-air while rain is falling on you, once per jump. The jump heights are approximated with Minecraft's jump physics.
* **Unbreaking:** at 0 durability an item stays in your inventory but is **Broken**: no armor value, no damage bonus, mines like a bare hand, and it can't be drawn or blocked with. Repairing at an anvil with materials costs no XP. Mod metal gear already behaves this way without the enchantment.
* **Plunder** is applied wherever Minecraft would use Looting (mobs) or Fortune (blocks), at the same level. The resulting yields are close to the table's +25 % per level.
* **Luck of the Sea:** raises the treasure chance, and adds a separate roll from a "divine treasure" table that can give stacks of Diamonds, Emeralds, Gold or Lapis (Enchanted Books always come singly).
* **Bulwark:** a vanilla shield already blocks 100 % of frontal melee. Bulwark reduces whatever damage still gets through while you are blocking (hits from the side or back, magic, explosions).

### Athena levels
| Lv | Name | Offering | Reward |
|---|---|---|---|
| 1 | Owl's Insight | 16 Lapis, 8 Book, 8 Emerald, 4 Monster Essence | Enchanting Table works for you. Tier-1 enchantments unlocked. |
| 2 | Tactics | 1 Shield, 32 Lapis, 16 Iron Ingot, 16 Emerald, 8 Monster Essence | Tier-2 enchantments |
| 3 | Marksmanship | 1 Bow, 1 Crossbow, 64 Arrow, 32 Lapis, 16 Bronze Ingot, 24 Emerald, 12 Monster Essence | Tier-3 enchantments |
| 4 | The Aegis | 24 Steel Ingot, 32 Lapis, 32 Emerald, 16 Monster Essence | Aegis (shield) recipe; tier-4 enchantments |
| 5 | Spear of Athena | 16 Steel Ingot, 8 Refined Diamond, 1 Trident, 40 Emerald, 16 Monster Essence | Spear of Athena recipe; tier-5 enchantments |
| 6 | Owl's Sight | 64 Lapis, 32 Book, 48 Emerald, 20 Monster Essence | Tier-6 enchantments. **Owl's Sight**: hold sneak to make hostile mobs within 16 blocks glow. |
| 7 | Mastery | 16 Diamond, 32 Steel Ingot, 64 Emerald, 24 Monster Essence | Enchantment ranks IV–V. Anvil enchanting costs halved. |
| 8 | Athena's Vow | 32 Steel Ingot, 16 Refined Diamond, 64 Lapis, 64 Emerald, 24 Monster Essence, 4 Ichor | Vow becomes available (Aegis Stance) |
| 9 | Divine Equipment | 4 steel armor pieces, 16 Diamond, 80 Emerald, 24 Monster Essence, 4 Ichor | 6 Divine Shards of Athena: 4 armor, 1 Divine Spear, 1 Divine Aegis. A repeat gives 1 more. |
| 10 | Final Ascension | 32 Refined Diamond, 32 Steel Ingot, 64 Lapis, 128 Emerald, 40 Monster Essence, 8 Ichor | **Wisdom of War**: every 4th consecutive hit on the same target is a guaranteed 3× critical, and all damage you take is reduced by 10 %. 1 Nectar on first completion. |

### Signature items
* **Spear of Athena** (Lv 5): crafted with 2 Steel Ingot, 1 Refined Diamond and 2 Stick. 9 melee damage, +1 block reach. It can be thrown like a trident and takes trident enchantments. *Discrepancy:* 1.21.4 has no spear entity, so a thrown spear looks like a trident in flight.
* **Aegis** (Lv 4): a shield crafted from 6 Steel Ingot + 1 Shield + 1 Refined Diamond. It has 3× shield durability and built-in 15 % Bulwark, and it stacks with the enchantment. When held by an Athena-vowed player, attackers it blocks are slowed for 2 s. It is designed so Zeus could share it later.
* **Divine Spear / Divine Aegis** (Lv 9): stronger versions with 11 damage and 25 % built-in Bulwark, made at the Smithing Table with a Divine Shard of Athena.

## Demeter — Agriculture, Food and Nature

### Cotton
* **Wild Cotton** generates in plains, sunflower plains, savanna and meadow (patches like sweet berry bushes).
* Breaking wild cotton gives Cotton + Cotton Seeds. Seeds plant on farmland and grow through 8 stages like wheat (hoppers and villagers can't harvest it, but water-flush and observer farms work).
* **Fabric**: 4 Cotton → 1 Fabric (crafting). Requires Demeter Level 1.
* Cotton, Fabric, flour, dishes and other farm goods are bought by villagers (see Economy).

### Food effects
New status effects:
* **Restoration**: instant heal of 1 heart per level.
* **Insight**: +10 % XP from all sources (Apple Pie, Apple Salad, Golden Apple).

All durations are short, following the balance guide. In the table, "Restoration I/II/III" means 1, 2 or 3 hearts.

| Item | How made | Effect |
|---|---|---|
| Baked Potato | vanilla | Restoration I |
| Roasted Beetroot | smelt Beetroot | Regeneration I 8 s |
| Roasted Pumpkin | smelt Pumpkin | Resistance I 6 s |
| Sweet Berries (raw) | — | Speed I 5 s |
| Glow Berries (raw) | — | Night Vision 15 s |
| Flour | 1 Wheat → 1 Flour (crafting) | ingredient |
| Dough | 2 Flour + Water Bucket (bucket returned) → 2 Dough | ingredient |
| Bread | smelt Dough (the 3-Wheat recipe is removed) | Restoration I |
| Cake | Flour ×3, Sugar ×2, Milk ×3, Egg | Restoration I per slice |
| Sweet Roll | Flour ×2, Sugar | Restoration I |
| Sugar Cookie (×4) | Flour ×2, Sugar | Restoration I |
| Cookie (×8) | Flour ×2, Cocoa, Sugar | Restoration I |
| Apple Pie | Flour, Sugar, Apple, Egg | Restoration I + Insight 60 s |
| Pumpkin Pie | Flour, Sugar, Pumpkin, Egg | Restoration I + Resistance I 8 s |
| Sweet Berry Tart | Flour, Sugar, Sweet Berries ×3 | Restoration I + Speed I 20 s |
| Glow Berry Tart | Flour, Sugar, Glow Berries ×3 | Restoration I + Night Vision 60 s |
| Chocolate Cake (placeable, 7 slices) | Milk ×3, Sugar ×2, Cocoa ×2, Egg, Flour ×1 *(the list has 11 ingredients; a 3x3 grid holds 9, so Flour was cut to 1)* | Restoration II + Absorption I (2 hearts) 30 s per slice |
| Chocolate Pastry | Flour, Sugar, Cocoa ×2 | Restoration II + Strength I 15 s |
| Melon Tart | Flour, Sugar, Melon Slice ×3 | Restoration I + Regeneration I 8 s |
| Honey Pastry | Flour, Sugar, Honey Bottle | Restoration II + Resistance I 15 s |
| Mushroom Stew | vanilla | Restoration I + Regeneration I 5 s |
| Beetroot Soup | vanilla | Regeneration I 10 s |
| Rabbit Stew | vanilla | Restoration II + Regeneration I 10 s |
| Pumpkin Stew | Pumpkin, Potato, any Mushroom, Bowl | Restoration I + Resistance I 30 s, more food than Roasted Pumpkin |
| Hearty Mushroom Stew | Brown + Red Mushroom, Potato, Bowl | Regeneration I 15 s |
| Vegetable Stew | Carrot, Potato, Beetroot, any Mushroom, Bowl | Restoration I + Regeneration I 8 s |
| Mushroom & Beetroot Soup | any Mushroom, Beetroot, Bowl | Regeneration I 15 s |
| Spiced Mushroom Stew | any Mushroom, Cocoa, Sugar, Bowl | Strength I 10 s |
| Golden Vegetable Stew | Carrot, Potato, Beetroot, Golden Carrot, Bowl | Restoration III + Absorption I 60 s |
| Berry Salad | Sweet Berries, Apple, Melon Slice, Bowl | Restoration I + Speed I 20 s |
| Glow Berry Salad | Glow Berries, Melon Slice, Apple, Bowl | Restoration I + Night Vision 60 s |
| Melon Salad | Melon Slice ×2, Sweet Berries, Bowl | Regeneration I 10 s |
| Apple Salad | Apple, Melon Slice, Sweet Berries, Bowl | Insight 120 s |
| Golden Apple | vanilla | vanilla + Insight 120 s |
| Enchanted Golden Apple | vanilla | Regeneration III 25 s, Absorption IV 3 min, Resistance I 5 min, Fire Res 5 min, + Insight 5 min |
| Suspicious Stew, Glistering Melon | vanilla | unchanged |

*Discrepancies resolved:* Pumpkin Pie, Cake and Mushroom Stew were each listed twice with different
ingredients or effects. I used the more complete version. Cocoa Beans give **no Speed effect** because the list says that must be finalized first. "Bread: flour, water" is done as Flour + Water → Dough, then smelt.

### Demeter levels
| Lv | Name | Offering | Reward |
|---|---|---|---|
| 1 | First Harvest | 32 Wheat, 16 Carrot, 16 Potato, 8 Emerald | Fabric crafting unlocked. **Green Thumb**: 25 % chance of +1 crop when harvesting mature crops. |
| 2 | Bountiful Fields | 32 Cotton, 16 Beetroot, 8 Pumpkin, 16 Emerald | Bone meal you use affects a 3x3 area |
| 3 | Husbandry | 16 Leather, 16 Egg, 16 White Wool, 16 Emerald, 8 Monster Essence | Animals you breed have a 30 % chance of twins |
| 4 | Baker's Gift | 32 Flour, 16 Sugar, 8 Bread, 8 Pumpkin Pie, 24 Emerald | Effects from food last 50 % longer for you |
| 5 | Ichor Agriculture | 64 Wheat, 32 Fabric, 4 Ichor, 32 Emerald, 16 Monster Essence | Right-click farmland with Ichor to treat a 3x3 area. Crops on treated soil grow about 4x faster and drop 3x. Treatment stays until the farmland stops being farmland. |
| 6 | Demeter's Frost | 32 Snowball, 16 Ice, 16 Fabric, 48 Emerald, 20 Monster Essence | **Frost Wave** ability (radius 8, 45 s cooldown): 4 damage + Slowness II 5 s to hostile mobs, puts out fires and burning entities, turns surface water into Frosted Ice that melts on its own |
| 7 | Golden Orchard | 16 Golden Apple, 8 Gold Block, 32 Fabric, 64 Emerald, 24 Monster Essence | 2 Golden Apple Saplings + Golden Apple Sapling recipe |
| 8 | Demeter's Vow | 64 Bread, 32 Golden Carrot, 32 Fabric, 64 Emerald, 24 Monster Essence, 4 Ichor | Vow becomes available (Harvest Bloom) |
| 9 | Divine Equipment | 4 silver armor pieces, 16 Diamond, 80 Emerald, 24 Monster Essence, 4 Ichor | 5 Divine Shards of Demeter: 4 armor + 1 Divine Sickle. A repeat gives 1 more. |
| 10 | Final Ascension | 64 Golden Apple, 64 Fabric, 128 Emerald, 40 Monster Essence, 8 Ichor | **Eternal Harvest**: crops within 16 blocks of you get extra growth ticks, and your hunger never drops below 3 drumsticks. 1 Nectar on first completion. |

### Golden Apple Tree
* **Golden Apple Sapling**: from Level 7, and craftable after it from Oak Sapling + 4 Gold Block + 4 Golden Apple. It grows (random ticks or bone meal) into a tree with an oak trunk and **Golden Apple Leaves**.
* Golden Apple Leaves don't decay. They ripen through 4 visible stages, about 20–25 minutes per fruit. Right-clicking a ripe leaf drops a Golden Apple and resets it. Leaves drop themselves with Shears, and otherwise a sapling 2.5 % of the time.

### Divine Sickle (Demeter Lv 9)
It replaces the hoe. It harvests and replants mature crops in a 3x3 area with one swing, and counts as a Plunder V tool for crop drops.

## Fixes
* Fine Silver: chestplate, leggings and boots added.
* Silver weapons: the extra damage against undead is now really added on top of the hit. Before, it was applied as a separate hit and swallowed by invulnerability frames. Silver swords and tools deal +40 % to undead, with a chime and blue soul particles.
* Anvil "no XP repair" mixin was never registered; now registered.
* The altar shows a description of each level's power. A **Vows** button opens the vow panel.

## Economy (vanilla villagers buy for Emeralds)
* Farmer: Cotton, Flour, Bread, dishes
* Butcher: stews
* Shepherd: Fabric
* Armorer / Weaponsmith / Toolsmith: Bronze, Steel, Silver, Electrum ingots, Zinc
* Mason: Limestone
* Cleric: Monster Essence
* Fletcher: metal arrows
* Fisherman: Angler-caught fish (vanilla)

Ichor, Nectar, divine items and Crystallized Honey are too rare to sell.
