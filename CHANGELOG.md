# Changelog

## 3.2.0 - Malice Guardian

### Added
- **Malice Guardian (Nether Boss)**: Added a charred, crimson-glowing Nether variant of the Guardian Stalker with full fire and lava immunity, floating ember particles, a fiery parryable crimson laser that ignites impact zones, a boss title card, custom Ask Navi tips, spawn egg, Cloth Config options, advancement, and Nether boss loot (Ancient Core, Netherite Scrap, Ancient Arrows, and Ancient Parts).
- **Malice Citadel (Nether Structure)**: Added a ruined Blackstone, Crying Obsidian, and Basalt boss arena that generates in Soul Sand Valleys and Nether Wastes with a dormant Malice Guardian and three loot chests.

## 3.1.2 - Weapon Visual Polish

### Improved
- **Spiked Moblin Club**: Reworked the model and texture with cleaner wood grain, rope wraps, copper hook pommel, and sharper ivory bone spikes.
- **Forest Dweller's Bow**: Reworked the bow and arrow textures across all draw stages with warm cedar wood, a moss-and-flax grip, sculpted Korok leaves, and cleaner triple-shot arrows.

## 3.1.1 - Boss Model & Texture Overhaul

### Improved
- **Red Hinox Model & Texture Cleanup**: reworked the **Red Hinox** geometry and texture while keeping its iconic silhouette, animations, and hand-painted eye & medallion artwork (`109 → 59` clean integer cubes, zero mixels).
  - Eliminated all fractional cube dimensions and `2×` mixel faces (`snout` and chest trinket now match strict `1:1` pixel density across the entire model).
  - Simplified overly fragmented micro-parts (multi-jointed fingers, separate toes/claws, segmented chest rope, horn slabs, and sub-tusks) into cleaner Minecraft-native Blockbench shapes, converted thin hanging cloth into single-face flat loincloth panels and seamless open-bottom shoulder drapes, and stripped harsh cube-edge outlines while preserving rich volume gradients.
  - Realigned the **Red Hinox** eye glowmask, calibrated the blinking/sleeping eyelids to seal cleanly, angled the ears forward to prevent chest clipping during head turns, tilted the medallion onto the braided necklace rope, and adjusted the shins and feet to prevent leg clipping.
- **Guardian Stalker Jomon-Urn Model & Texture Redesign**: rebuilt the **Guardian Stalker** in authentic BotW Jomon-urn style (`50 → 44` clean integer elements, compact `128×128` atlas & aligned emissive glowmask, zero mixels, all 6 severable legs and 8 animations preserved).
  - Replaced the boxy brown-framed head and corner filler blocks with a tall dark obsidian turret head, outward-flaring Jomon loop-ear crown handles (single-face flat cutouts), a sleek `4×4` glowing cyan eye framed by a carved magenta arch, a warm clay-taupe bell wrapped in sweeping hand-drawn magenta Jomon spirals, and 6 scalloped cutout hip lobes tucked cleanly between the legs.
  - Repainted all 6 severable `4×4` legs in a smooth Minecraft blue-silver steel gradient with warm antique-bronze joint cuffs, glowing cyan knee gems, and micro-inflate joint offsets to eliminate knee and ankle Z-fighting.
- **Master Kohga & Wearable Kohga's Mask Rework**: rebuilt **Master Kohga** (`134 → 46` clean integer elements, compact `128×64` strict `1:1` atlas, zero mixels) and the wearable **Kohga's Mask** (`37 → 9` clean integer elements, `64×64` strict `1:1` atlas + refreshed `16×16` item icon) to match his iconic BotW design in outline-free painterly Minecraft gradients.
  - Added rich 6-step painterly shading across his rounded 2-tier pear potbelly, cool blue-slate iron chest X-harness & pauldrons, clip-free triple-eye front belt + back belt medallion, full 4-side scalloped periwinkle-gold shoulder capelet, jagged forearm ninja fins, deep shadowed burgundy hood cowl, sculpted porcelain `9×11` curved-eye Yiga Mask, sweeping red-veined flame crown, grand flared ivory-gold Kabuki standing collar, and taller wrapped topknot stalk + fluffy bun.
  - Polished the `float` meditation animation leg pose and thigh/cuff proportions to eliminate leg, pelvis, belt, and raised-wrist cuff clipping.
- **Stalmoblin Spawning, Reach & Attack Animation Sync Fixes**:
  - Fixed Stalmoblins rarely appearing at night by expanding `stalmoblin_spawn_in` with explicit vanilla biomes/tags plus optional `#c:*` / `#forge:is_*` entries, adding dedicated night-surface & dark-cave spawn rules (`checkStalmoblinSpawnRules`), and raising default spawn weight (`4 → 18`).
  - Fixed Stalmoblins failing to attack players standing beneath their hunched torso or slightly below them by calibrating hitbox/eye height (`0.95 × 2.45`, eye `1.95`, step height `1.0`) and replacing vanilla `MeleeAttackGoal` with a custom Moblin melee goal with generous forward + underfoot vertical reach.
  - Synchronized Stalmoblin damage delivery with the `0.50s` (tick `10`) visual club-slam frame (instead of instant tick-0 hits before windup), locked weapons to the right hand to match the right-arm smash, and spaced swings across the full 24-tick animation window so AzureLib's `PLAY_ONCE` attack controller never silently skips repeat swings.

## 3.1.0 - Navi, Ocarina of Time & Great Fairy Sanctuary Update

### New
- **Navi — Floating Fairy Companion & Fairy Charm**: craft a **Fairy Charm** (Gold Ingot + 2 Feathers + Lapis Lazuli + Glass Bottle, or shapelessly from Bottled Blue Fairy + Gold Ingot), buy one from a Wandering Trader, or enable **Start With Navi On First Join** in config. Right-click to summon or tuck away **Navi**, a glowing shoulder-orbiting blue fairy who never blocks your crosshair or combat swings.
  - **Color-Shifting Aura Radar**: shifts glow & sparkles dynamically between **Blue** (calm), **Green** (nearby hidden Korok puzzle or Great Fairy Fountain), **Yellow** (hostiles locking on / awakened Master Sword), and **Crimson-Rose** (boss nearby).
  - **Ask Navi (`N`, rebindable)**: look at any Hyrule mob, boss, NPC, Cooking Pot, Great Fairy Fountain, or Korok puzzle and press `N` to send Navi darting over the target with a tailored tactical tip in the lower-screen BotW dialogue box.
  - **Non-Annoying Smart Triggers & Audio Controls**: strictly cooldown-gated contextual alerts (Blood Moon, sleeping Hinoxes, dormant Guardians, low health, Korok finds, boss kills, eating Dubious Food, and Ocarina melodies) with **Normal / Helpful Only / Quiet** chatter modes and a voice vs. chime-only toggle in Cloth Config.
  - **Optional Trinkets (Fabric) & Curios (Forge) Charm Slot Support**: equip the **Fairy Charm** in a dedicated Charm slot to summon Navi hands-free (zero runtime dependency required if neither mod is installed).
- **Ocarina of Time & Interactive Musical Staff**: craft the sacred cobalt **Ocarina of Time** (Gold Ingot + 4 Lapis Lazuli + Note Block + Amethyst Shard), buy one from a Wandering Trader, or discover it in dungeon and temple chests. Right-click to open a transparent 5-line **OoT Musical Staff HUD** keeping the live world visible behind it, play the 5 canonical pitches (`D4, F4, A4, B4, D5`) live with **Space + Arrow Keys / WASD**, **1–5**, or clicks (heard live by nearby players!), and perform 4 server-friendly melodies:
  - **Zelda's Lullaby** (`◀ ▲ ▶ ◀ ▲ ▶`): heals and blesses nearby allies, pets, and villagers, calms angered neutral mobs, and resonates with **Great Fairy Fountains** to refill hunger and summon a fresh wild Fairy.
  - **Sun's Song** (`▶ ▼ ▲ ▶ ▼ ▲`): freezes and sears nearby Undead and Stalmoblins, grants Night Vision, and shifts Overworld **Day ↔ Night** (resisted by active Blood Moons).
  - **Song of Storms** (`A ▼ ▲ A ▼ ▲`): douses nearby fires, hydrates dry farmland, zaps nearby hostile monsters, and toggles Overworld **Clear ↔ Thunderstorm** (pairs directly with **Hylian Shield** lightning).
  - **Song of Soaring** (`▼ ◀ ▲ ▼ ◀ ▲`): 3-second combat-interruptible owl-wing windup that warps you safely home to your Bed, Respawn Anchor, or Overworld spawn.
  - **Server-Safe World Song Controls**: configurable **Global Server Cooldown + Broadcast** (default 10 min, persisted across restarts), **Majority Multiplayer Vote** (`/hyruleterrors ocarina vote` with clickable `[Agree]` chat prompt), or **Local Effects Only**, plus full **Ocarina of Time** Cloth Config options and the *Hero of Time* advancement.

### Improved
- **Subterranean Ocarina of Time Great Fairy Sanctuary Overhaul**: rebuilt the **Great Fairy Fountain** structure into a hidden underground classical temple sanctuary tucked beneath untouched forest, cherry grove, meadow, and mountain terrain (`grove`, `windswept_hills`, `windswept_forest`, `taiga`, `#c:is_mountain`, `#forge:is_mountain`). Enter through an overgrown mossy Hylian hillside grotto portal crowned with a Golden Triforce and Soul Lanterns, descend an 18-step vaulted staircase, and step onto the **Golden Royal Triforce viewing landing** overlooking 6 fluted Ionic columns, a glowing circular stone entablature ring, and a luminous turquoise spring.
- **Cleaner Dialogue & HUD Presentation**: removed redundant vanilla actionbar success toasts when summoning/dismissing Navi, casting Ocarina melodies, triggering Blood Moons, solving Korok puzzles, whistling for your Ancient Horse, or using Bottled Fairies, and lifted the lower-screen BotW/Navi dialogue box above the vanilla actionbar zone so messages never overlap.

### Credits
- Sound effects from https://quicksounds.com

## 3.0.0 - Master Kohga & Yiga Clan Update

### New
- **Master Kohga Boss & Yiga Hideout Canyon Arena**: face the Leader of the Yiga Clan inside newly generated `35 × 16 × 35` **Yiga Hideout Canyon Arenas** across deserts, badlands, and savannas (with Yiga loot chests and persistent boss spawning).
  - **3-Phase Boss Fight**: fights behind an invincible Crimson Yiga Barrier with decoy smoke-bomb teleports, conjured glowing **Yiga Iron Orbs** (Phase 1 & 2), and his Phase 3 **Giant Spiked Iron Ball** (*"The Big One!"*). Interrupt his casts with projectiles to bonk the orb onto his own head, **timed-parry** hurled orbs back with a shield, or toss **Mighty Bananas** to lure him out of his barrier. Includes Blood Moon resurrection and full Cloth Config controls.
  - **BotW-Style Boss Title Cards & Lower-Screen Dialogue HUD**: cinematic boss encounter banners for **Master Kohga**, **Red Hinox**, and **Guardian Stalker**, plus a custom lower-screen typewriter dialogue box for Master Kohga.
  - **Original Note Block Boss Music & Jukebox Disc**: adaptive streamer-safe Minecraft Note Block boss theme during combat (with comic stun/banana breaks, Phase 3 tempo surge, and victory fanfare), plus the playable 45-second **Master Kohga Music Disc** (`hyrule_terrors:music_disc_master_kohga`) as a guaranteed boss drop.
- **Boss Loot & Yiga Relics**:
  - **Windcleaver**: 3D curved Yiga katana (with Better Combat attributes) that fires piercing horizontal **Crimson Wind-Slash** crescents on right-click.
  - **Yiga Earthwake Scroll**: unleashes a ground-tracking seismic **Earthwake** wave that erupts beneath foes, launching and slowing them.
  - **Kohga's Mask**: wearable 3D trophy helm granting passive **Speed I**, **Mighty Banana Mastery** (eating Mighty Bananas grants Strength II, Speed I, and `+2` bonus hearts), and **Yiga Technique Synergy** empowering both the Windcleaver and Yiga Earthwake Scroll.
- **Mighty Bananas**: drops from Jungle Leaves, Jungle/Desert/Yiga Hideout chests, Master Kohga, and Wandering Traders. Eat raw for Strength, toss to bait Master Kohga mid-fight, cook into **Mighty Meat Skewers**, or brew into **Mighty Elixirs**.
- **New Advancement**: *Glory to Master Kohga!*

### Updated
- **README**: updated [README.md](README.md) with full documentation for Master Kohga, Yiga relics, Mighty Bananas, the Master Kohga Music Disc, Boss Title Cards, and Koroks & Hestu.

## 2.8.0 - Korok & Hestu Update

### New
- **Koroks (4 Animated Variants)**: meet the **Maple Korok**, **Heart Korok**, **Tall Korok**, and **Backpack Korok**, each with custom models, leaf masks, animations, and gentle woodland companion behavior. Offer any discovered Korok an Apple, Golden Apple, or Simmered Fruit to befriend it and invite it home, right-click to toggle **Follow / Stay**, let staying Koroks nurture nearby crops and saplings, watch Maple Koroks hover on spinning leaf propellers, and hear them celebrate together at sunrise.
- **Hidden Woodland Korok Puzzles & Lost Backpack Quest**:
  - **Suspicious Leaf Pile**: warm autumn leaf heaps topped with a sprouting leaf crest — right-click or break them to scatter the leaves, uncover a hidden Korok, and earn a **Korok Seed**.
  - **Korok Flower Ring**: complete the 8-flower ring around the sparkling Korok Flower Bud (or hand any flower directly to the bud) to bloom it and uncover a Korok.
  - **Korok Pinwheel Stump**: right-click the mossy pinwheel stump to spin it up or shoot it from afar with any arrow/projectile to pop out a Korok.
  - **Lost Backpack Korok Camp**: spot a smoke signal from a waiting Korok friend, pick up the nearby exhausted Backpack Korok (piggyback or lead it), and reunite them for **2× Korok Seeds** and a Rupee reward.
- **Hestu & Korok Groves**: find **Hestu** dancing with his red maracas in newly generated **Korok Groves** (or rarely wandering forests and meadows). Trade **Korok Seeds** in **Hestu's Korok Shop**, or hand him your **Korok Satchel** to trigger his celebratory maraca dance and expand its storage tier by tier (**9 → 18 → 27 → 36 → 54 slots**).
- **3D Korok Satchel**: portable leather-and-leaf woodland pouch rendered in full 3D in hand and inventory, expandable up to 54 slots with Hestu.
- **Forest Dweller's Gear & Hestu's Gift**:
  - **Forest Dweller's Sword**: nimble Korok-carved blade (with Better Combat attributes) whose **Woodland Flourish** bursts with leaves on every 3rd strike for `+3` magic damage and brief Slowness.
  - **Forest Dweller's Bow**: 3D oak recurve bow with full 4-stage pulling animations (flexing limbs, taut bowstring, and fanned arrows) that fires a **Triple-Shot** woodland spread while consuming only 1 arrow.
  - **Hestu's Gift**: a placeable gleaming golden 3D trophy on a fresh leaf plate earned from Hestu.
- **Dry-Land Structure Placement**: added a custom dry-surface jigsaw structure type (`hyrule_terrors:dry_jigsaw`) for all Korok puzzles, camps, and groves so they verify solid, dry terrain before placing and no longer spawn in water.
- **4 new advancements**: *Yahaha! You Found Me!*, *I Need to Reach My Friend!*, *Shaka-laka!*, and *A Distinct Smell*, plus full **Koroks & Hestu** Cloth Config options.

### Improved
- **Stalmoblin Visual & Animation Overhaul**: rebuilt the **Stalmoblin** model, bone texture, hunched neck/skull proportions, curved horn, and animations to match the rest of the pack's art style.

### Fixed
- **Fairy Wing Orientation**: corrected Fairy wing alignment and flutter direction.

## 2.7.3 - Bokoblin Camp Spawning & Boss Spacing Fix

### Fixed
- **Empty Bokoblin camp structures**: updated all embedded Bokoblins in `bokoblin_fort`, `bokoblin_fort_tree_1`, and `bokoblin_fort_tree_2` to `PersistenceRequired: 1b` (and marked `MobSpawnType.STRUCTURE` Bokoblins persistent in `Bokoblin.finalizeSpawn`) so camp defenders no longer immediately despawn before players arrive.
- **Bokoblin camp campfire respawn block**: allowed Bokoblins spawning inside `#hyrule_terrors:bokoblin_camp` structures to bypass the `blockLight > 4` check so camp `spawn_overrides` work even around lit campfires; also moved Bokoblin forts to `top_layer_modification` so trees no longer grow inside them.
- **Hinox Clearing & Guardian Ruins separation**: added a 10-chunk (160-block) `exclusion_zone` between `guardian_ruins` and `hinox_clearing` (plus 6 chunks for `great_fairy_fountain`) and focused `hinox_spawn_in` on forests, taigas, jungles, swamps, and meadows while keeping `guardian_spawn_in` on plains, meadows, and savannas so the two bosses don't spawn on top of each other while still allowing occasional encounters in the same region.

## 2.7.2 - Boss Clearing Sanitation & Guardian Leg Collapse Physics

### Fixed
- **Obstructing trees & canopies in boss structures**: moved `hinox_clearing`, `guardian_ruins`, and `great_fairy_fountain` to the `top_layer_modification` generation step so forests can no longer sprout inside newly placed clearings, and added a one-time clearing sanitizer on structure-spawned Hinoxes and Guardian Stalkers that trims overhanging canopies, trunks, vines, and huge mushrooms while preserving decorative fallen logs, rim stumps, and ruin stonework.
- **Guardian Stalker leg-severing tilt & ground collapse**: Guardians no longer float in mid-air as their legs are severed. Severing 1–2 legs keeps them upright, severing half or more (3–5 legs gone) makes them slump and lean toward the missing legs' side while procedurally flexing surviving legs onto the ground, and severing all 6 legs crashes the hull flush onto the ground with synced hitbox height, eye weak-spot, laser origin, and stump spark particles.

## 2.7.1 - Structure Spawning & Biome Tag Fix

### Fixed
- **Hinox Clearings not spawning on 1.20.1**: `hyrule_terrors:hinox_spawn_in` referenced 1.21-only required tags (`#c:is_forest`, `#c:is_plains`, `#c:is_swamp`), causing the biome tag to fail to load and preventing Hinox Clearings from generating or being found with `/locate`. Replaced with vanilla 1.20.1 biomes/tags plus optional (`required: false`) 1.20.1 Fabric (`#c:*`) and Forge (`#forge:is_*`) modded-biome tags.
- **Ancient Guardian Ruins & Great Fairy Fountain biome coverage and placement**: added optional 1.20.1 Fabric and Forge modded-biome tags to `guardian_spawn_in`, `great_fairy_spawn_in`, and `fairy_spawn_in`, raised `max_distance_from_center` to `32` on `guardian_ruins` and `hinox_clearing`, and tuned Overworld structure spacing/frequency (`guardian_ruins` 34/14 @ 0.65, `hinox_clearing` 32/14 @ 0.65, `great_fairy_fountain` 36/16 @ 0.65) so all three structures reliably generate and locate during exploration.

## 2.7.0 - Guardian Stalker & Ancient Armory Update

### New
- **Guardian Stalker Boss & Ancient Guardian Ruins**: a towering 6.5-block six-legged Sheikah war machine that generates dormant inside newly added **Ancient Guardian Ruins** (plains, sunflower plains, meadows, and savannas) with ruin loot chests. Awakens when approached or struck, tracks targets with an independent 360° rotating head/eye turret, and fires a two-stage plasma laser (targeting lock-on beam followed by an explosive laser bolt).
  - **Perfect Shield Parry**: raising a shield right before impact reflects the Guardian's laser straight back into its eye with zero durability loss (3 reflected shots defeat it; Hylian Shield grants a wider parry window).
  - **6 Severable Legs & Eye Stun**: damage each spider leg individually to sever it with sparks, stagger the Guardian, pop out bonus Ancient Parts, and immobilize it once all 6 legs are gone. Shooting its glowing eye stuns it — or vaporizes it instantly with an Ancient Arrow.
  - **Blood Moon Resurrection & Custom Audio**: defeated ruin Guardians respawn dormant during Blood Moons; includes custom awakening, targeting, laser firing, parry reflection, leg break, Ancient Arrow discharge, and horse whistle audio.
- **Ancient Parts & Wandering Trader Integration**: **Ancient Screw**, **Ancient Spring**, **Ancient Gear**, and **Ancient Core** drop from Guardian Stalkers, severed legs, and ruin chests, power all Ancient crafting and repairs, and trade with Wandering Traders for Rupees and Ancient Arrows.
- **3D Ancient Shield**: zero-mixel Sheikah hard-light shield crafted from Ancient Parts (repaired with Ancient Gears). Automatically reflects Guardian lasers straight back into the Guardian's eye while raised (zero durability on a timed Perfect Parry).
- **3D Ancient Bow & Reworked Ancient Arrows**: sculpted compound recurve Sheikah bow with a smooth electric-blue hard-light bowstring and 3 draw stages (+35% base damage, faster flatter trajectory, pinpoint accuracy, full bow enchantment support, repaired with Ancient Gears), paired with high-velocity **Ancient Arrows** that instantly vaporize Guardian Stalkers on a direct eye hit.
- **Ancient Horse Armor (Ancient Bridle & Ancient Saddle)**: `+14` Armor barding with 3D carved brow horn and mane crests, fullbright glowing cyan neck cores and fiery-orange saddle runes, `+22%` mounted speed, `+18%` jump strength, `+0.5` step height, and fall resilience. Mount your Ancient-armored steed to attune it, then press the configurable whistle keybind (default `H`, rebindable under *Options → Controls → Key Binds → Hyrule Terrors*) to play the whistle call and warp your horse right beside you from anywhere (even unloaded chunks or across dimensions).
- **3 new advancements**: *Calamity Scrapper*, *Right Back At You*, and *Akkala Tech Lab*, plus full **Guardian Stalker** Cloth Config options and English/Simplified Chinese translations.

## 2.6.0 - Sheikah Stealth & Cooking Update

### New
- **Sheikah Stealth Armor Set** (*Stealth Mask*, *Stealth Chest Guard*, *Stealth Tights*, *Stealth Boots*): lightweight shinobi armor with glowing cyan Sheikah Eye accents, fully enchantable and upgradeable up to `★★★★` at a Great Fairy Fountain. Wearing the full set grants **Shadow Step** — **Night Speed Up** (Speed II after sunset, plus nimble Speed I while crouching during the day) and **silent footsteps** so you can walk right up to shy Fairies and sleeping Hinoxes (and pilfer Hinox necklace weapons with zero chance to stir them awake).
- **BotW Cooking Pot**: craftable cast-iron pot hung over a cozy stone-ring campfire. Right-click to toss in **1–5 ingredients** (fruits, meats, seafood, mushrooms, Golden Apples, Chuchu Jellies, Hinox/monster parts, or Bottled Fairies), watch them bounce and swirl with steam, note particles, and custom cooking chimes, and collect hot 3D cooked dishes. Larger batches yield bonus servings (3–4 items = 2×, 5 items = 3×), and meals cooked during a **Blood Moon** always trigger a **Critical Cook** for extra output (configurable).
- **9 3D BotW Cooked Foods**: every dish renders as a full 3D model in-hand, in the inventory, and on the ground — **Simmered Fruit**, **Meat Skewer**, **Seafood Skewer**, **Mushroom Skewer**, **Hearty Simmered Fruit**, **Mighty Meat Skewer**, **Tough Meat & Mushroom Skewer**, **Fairy Tonic**, and **Dubious Food**.
- **Recipe Viewer Integration**: optional built-in **JEI** support on Forge and **EMI** support on Fabric for the Hyrule Cooking Pot (with animated cooking timer, flame, workstation catalyst, and ingredient group cycling).
- **2 new advancements**: *Shadow of Kakariko* (collect the full Sheikah Stealth Set) and *Wilderness Chef* (cook a hot meal in a Cooking Pot), plus English and Simplified Chinese translations.

## 2.5.0 - Hinox & Great Fairy Update

### New
- **Red Hinox boss**: a towering ~6.4-block Overworld cyclops boss that sleeps in newly generated **Hinox Clearings** across forests, jungles, meadows, and taigas. Sneak past or steal weapons off its necklace while it snores, wake it for a full boss fight (hand slam, clap smash, stomp, belly flop, and boulder/log throws), or shoot its glowing eye with a projectile to stun it for critical melee punishes. Counts as an evil mob for Master Sword awakening.
- **Hinox monster parts & recipes**: drops **Hinox Toenails**, **Hinox Teeth**, and **Hinox Guts** (plus fruits, Rupees, and its necklace weapons). Craft double-yield Hearty, Mighty, and Tough Elixirs or Bone Meal, sell parts to the Wandering Trader, or spend them on armor upgrades.
- **Blood Moon**: configurable crimson night event in the Overworld with a tinted red moon, crimson sky/clouds/fog, and drifting embers. Spawns extra Hyrule ambush packs, grants bonus Rupee drops, and resurrects defeated Hinoxes asleep in their clearings. Includes `/hyruleterrors bloodmoon start|stop|status` and full AutoConfig controls.
- **Great Fairy Fountain**: new sanctuary structure generating in forests, meadows, cherry groves, and flower forests. Rest near the spring for gentle Regeneration and proximity note-block fountain music, and right-click with any Hyrule armor set piece (Zora, Hero, Barbarian, Knight, Evil Spirit, or Phantom) to upgrade it from `★` up to `★★★★` for extra Armor and Toughness. Pickaxe-mineable so you can relocate it.
- **Great Fairy Fountain Music Disc**: 54-second jukebox disc obtainable as a rare Hinox drop, from the Wandering Trader, or gifted on your first `★★★★` armor upgrade.
- **Catchable Fairies & Bottled Fairies**: glowing fairies in 5 colors (**Pink**, **Blue**, **Yellow**, **Green**, **Purple**) spawn around Great Fairy Fountains and rarely in Cherry Groves, Flower Forests, and Meadows. Fairies dart away unless you sneak or use a Sneaky Elixir; right-click with a Glass Bottle to catch their matching **Bottled Fairy**. Keep any Bottled Fairy in your inventory to passively auto-revive from fatal damage, right-click while injured to heal, or Sneak + Right-Click to release it back into the world.
- **4 new advancements**: *Hinox Slayer*, *Crimson Night*, *Great Fairy's Blessing*, and *Fairy in a Bottle*.
- **Full Cloth Config options** for the Hinox, Blood Moon, Great Fairy Fountain, and Catchable Fairies, plus English and Simplified Chinese translations.

## 2.4.1

### Fixed
- **Mod weapons could not hit anything with Better Combat installed.** The Master Sword, Silver Longsword, Knight's Claymore, Boulder Breaker, Lizal Spear, Lizalfos Horn Dagger, Bokoblin Arm and Spiked Moblin Club swung but never connected, because their Better Combat attack range was read as 0. Their ranges now match Better Combat's own defaults for each weapon type.

## 2.4.0 - Breath of the Wild Update

Brings the 1.20.1 version up to date with the 1.21.1 release.

### New
- **Stalmoblin**: a hunched skeletal Moblin that spawns at night in plains, forests, savannas and taigas. It is undead (Smite hurts it, healing harms it), burns in daylight (configurable), and counts as an evil mob for the Master Sword. Drops bones and Rupees.
- **Spiked Moblin Club**: a slow, heavy two-handed club. Hits knock targets back and can briefly slow them. Stalmoblins usually carry one. Repaired with planks; takes sword enchantments; includes Better Combat attributes.
- **Phantom armor set**: armor modeled after Ganon's phantom knights. Full set grants Strength and Resistance.
- **Hero armor set**.
- **White (Ice) Chuchu**: spawns in snowy and icy biomes, freezes on touch, and bursts into frost on death. Drops **White Chuchu Jelly**, which you can right-click for a freezing frost burst.
- **Yellow (Electric) Chuchu**, dropping **Yellow Chuchu Jelly**.
- **Elemental Chuchus**: Blue Chuchus now turn Red when set on fire, White when frozen, and Yellow when struck by lightning. Fire melts White Chuchus back to Blue.
- **Fire, Ice and Electric Keese**, each with an elemental bite and a death burst.
- **Red Chuchus now spawn naturally** in deserts, badlands and savannas.
- **Master Sword Sword Beam**: at full health, right-click to fire a beam of light (configurable).
- **8 Elixirs** (Hearty, Mighty, Tough, Hasty, Sneaky, Fireproof, Electro, Chilly), brewed from Chuchu jelly and monster parts.
- New effects: **Shock Resistance** and **Frost Resistance**. A raised Hylian Shield also protects its bearer from the lightning it calls down.
- **Blue and Red Rupees**, convertible with Green Rupees at a crafting table. Rupees are now currency instead of a food item.
- **Wandering Trader overhaul**: buys monster parts for Rupees, sells elixirs, and rarely offers the Hylian Shield and Master Sword.
- **Legendary chest loot**: the Master Sword in Ancient Cities, the Hylian Shield in Strongholds, and Rupees and elixirs in dungeons and temples (can be disabled in the config).
- Bokoblins now spawn carrying crude weapons.
- 10 advancements.

### Fixed
- **Weapon bonus damage never applied.** The Master Sword's bonus vs evil, the Silver Longsword's wet bonus, the Knight's Claymore set bonus and the Boulder Breaker's armor-crush bonus were swallowed by vanilla's post-hit invulnerability window. They now work.
- **Looting reduced drop chances** on every mob instead of increasing them.
- Red Chuchus killed in melee dropped nothing (no jelly, rupees or XP).
- Boulder Breaker mined stone quickly but dropped nothing.
- Lizal Spear lunge dealt its full damage twice.
- Blue Chuchu Jelly gave no hunger or saturation when eaten.
- Zora armor's swim boost compounded each tick and rubber-banded. It now uses Dolphin's Grace.
- Armor set bonuses ran from every piece every tick; they now refresh once per second.
- Hylian Shield constantly rewrote its item data while on cooldown, making it bob in your hand.
- Master Sword's knockback-resistance bonus could stick around after you dropped the sword.
- Hyrule monsters didn't despawn on Peaceful, didn't stop you sleeping, and dropped XP even when not killed by a player.
- Keese's bat AI fought its own attack AI; Keese now dive properly while hunting.
- Keese wings (and ears and tail) were invisible from some angles.
- Low-health Lizalfos repathed every tick (a server lag source).
- Bokoblin horn-blowers forgot their role after a world reload.
- Bokoblin Arm sent an animation packet every tick while held, and had a faint white outline around its fingers.
- Forge: AzureLib item identities were only registered client-side, which broke item animations on dedicated servers.
- Tooltips referenced a client-only class from common code (a dedicated-server crash risk).

### Changed
- Zora Chestplate recipe uses a Nautilus Shell instead of a Netherite Ingot (it gives iron-tier protection).
- Armor enchantability tuned per set (Hero/Evil Spirit 15, Zora/Barbarian/Phantom 12, Knight 10).
- Armor repair materials: Hero (Leather/Green Wool), Knight and Phantom (Steel), Evil Spirit (Steel/Red Jelly), Barbarian (Bokoblin Fang/Horn).
- Mob spawn biomes reworked; each mob has its own biome tag (`data/hyrule_terrors/tags/worldgen/biome/*_spawn_in.json`).
- **Now requires AzureLib 3.2.8 or newer.** Cloth Config is now declared as a required dependency on Forge (it was already needed).
- License clarified as All Rights Reserved.
