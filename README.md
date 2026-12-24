<p align="center"><img src="docs/branding/logo.png" width="200" alt="Rust & Ruin logo"></p>

# Rust & Ruin

Throw nails, set rusty traps, take cases from village medics and fight Tetanized bosses in **Minecraft 1.20.1**.

[Download 0.1.5-beta](https://github.com/vipgabe09267/rust-and-ruin/releases/download/v0.1.5-beta/rust-and-ruin-0.1.5-beta.jar) · [Modrinth](https://modrinth.com/mod/rust-ruin) · [Recipes](docs/RECIPES.md) · [Advancements](docs/ADVANCEMENTS.md) · [Changelog](CHANGELOG.md)

## Install

Use **Java 17**, **Fabric Loader 0.16.14 or newer** and **Fabric API for Minecraft 1.20.1**. Put `rust-and-ruin-0.1.5-beta.jar` in the `mods` folder on both the client and server. Remove older copies first. JEI and REI are optional recipe viewers.

## Getting started

- **Collect Rust.** Drop nails or another rustable item into water for five seconds or leave them in exposed rain for fifteen seconds. Hold a Wire Brush in one hand and the rusty stack in the other. In Survival you need one point of brush durability per item. Each item has a separate 65% chance to give one Rust.
- **Protect your gear.** Use honeycomb with clean equipment in your other hand. One honeycomb per item buys ten minutes of exposure by default. Spending one point of durability uses one second of coating.
- **Craft the Field Guide** with a book, Rust and a feather. It includes the server's prevention settings. Scroll with the wheel or Page Up and Page Down. Home and End jump to the top and bottom of the chapter.
- **Track progress** in the Rust & Ruin tab under Advancements. Drag or scroll to pan, hold Shift to scroll sideways, or press Home to return to the start. The [advancement guide](docs/ADVANCEMENTS.md) lists each unlock.

## Weapons and traps

Nails deal one heart per throw. Use an Iron Spear to thrust up to 4.5 blocks or a Rusty Hookline to pull a creature up to twelve blocks. To find a Rusty Fishing Hook, leave a fishing rod in water. It breaks into two sticks and two string with a 15% chance to drop a hook. A Rust Magnet pulls loose metal salvage from within seven blocks.

Caltrops and barbed wire hurt creatures on contact. Bear Traps snap shut once. Use a Trap Reset Tool to free the victim and give them three seconds to move clear. Rusty traps can spread Tetanus.

Craft **Tetanus TNT** with TNT in the center, Rust in the corners and gunpowder in the four remaining slots. It has twice the blast power of regular TNT and leaves a cosmetic rust cloud for 5–15 seconds.

At a smithing table, leave the template slot empty and combine up to 64 arrows with one Rust. Tetanized Arrows cause one minute of Tetanus and consume ammunition even with Infinity. A Tetanus-enchanted bow or crossbow inflicts a full infection, extended by 25% with Tetanized Arrows. Tetanus II adds a four-second dizzy spell and half a heart of nonlethal damage every 20 seconds. Disoriented mobs have a 25% chance to miss a melee attack.

## Disease and protection

| Condition | Symptoms | Treatment |
| --- | --- | --- |
| Tetanus | Progressive weakness, stiffness, spasms and rust-colored sparks for 5–10 minutes | Tetanus Antitoxin. A Field Splint eases spasms for 90 seconds. |
| Lockjaw Sonata | Prevents eating during the final 2–4 minutes of Tetanus or for one minute from a potion | Tetanus Antitoxin |
| Salmonella | Nausea, cosmetic vomiting, hunger loss and mild nonlethal damage | Milk or natural recovery |
| Rabies | Loses one heart of maximum health per minute down to two hearts, then periodic nausea | Rabies Cure from a medic or death |

Tetanus progresses in three equal stages. Armor still protects you against ordinary attacks, but wearing more of it makes walking harder. Taking it off relieves the extra slowdown. Antitoxin restores normal movement and melee strength.

| Stage | Melee damage lost | Slowdown with no armor | Slowdown with 20 armor points | Default infection damage |
| --- | --- | --- | --- | --- |
| Early | 10% | 15% | 20% | None |
| Middle | 20% | 25% | 35% | 1 heart every 20 seconds |
| Late | 30% | 35% | 50% | 1½ hearts every 10 seconds |

Infection damage bypasses armor. By default it leaves at least half a heart. Set `tetanusCanKill` to `true` to allow fatal infections. Set `periodicDamage` to `0` to disable the regular infection damage. A Field Splint eases spasms while the infection continues.

Vaccines protect against new infections for twenty minutes. The Tetanus Vaccine offers 80% protection, rising to 90% against rusty contact with Protective Gloves. The Rabies Vaccine offers 90% protection. Milk removes vaccine effects and leaves Tetanus, Lockjaw and Rabies intact.

Right-click to equip gloves or use the slot above the offhand in Survival. In Creative, the Inventory tab shows a glove badge while you’re wearing them. Open it to remove or replace the same pair. Gloves halve rusty-contact risk on their own, have 192 durability and support Unbreaking and Mending. A held shield with Tetanus Protection adds 65% prevention against Tetanus I or 40% against Tetanus II.

For brewing, bottle cow manure and brew it with water for Nausea. Add Rust for Tetanus, Infected Meat for Salmonella or Rabid Meat for Rabies. Add a pufferfish to a Tetanus potion for Lockjaw Sonata. See the [crafting and brewing guide](docs/RECIPES.md) for the layouts and variants.

## Medics and cases

Look for a clinic in a newly generated village or a fenced, torchlit camp in a roomy Overworld cave. A Medicine Cabinet can give an unemployed villager the medic profession. Village medics stock clinic and brewing supplies. Field medics buy Rust and sell cave gear.

Treatment requires emeralds and a **Medical Prescription**. Use paper and an ink sac at a **Prescription Writer**. You can craft the table, buy it from a medic who stocks it or find one in a clinic or camp.

1. Open a Clinic Notice Board. Hover over a case or use Tab and the arrow keys to preview both objectives and the reward. Click or press Enter to accept. You can also sneak and right-click a medic for their rotating case.
2. Hold the requested item in your main hand. Sneak and right-click a Village Medic for clinic cases or a Field Medic for camp cases. Partial deliveries count. For fieldwork, return to the same kind of medic to collect the reward.
3. Reopen the board or use `/mediccase` to check progress. Use `/mediccase abandon` to drop the case. Progress survives respawns and reloads.

## Creatures and exploration

Permanently Tetanized animals drop Infected Meat. Rabid animals drop Rabid Meat. Cook either before eating, or use a Veterinary Kit on a sick animal to restore its normal behavior and drops. Tetanized hostiles have 50% more health and drop Rust and salvage. Wild variants follow their species' usual despawn rules.

| Difficulty | Natural Tetanized | Spawner Tetanized | Eligible Rabid | Armed skeletons and zombies |
| --- | --- | --- | --- | --- |
| Peaceful | 0% | 0% | 0% | 0% |
| Easy | 0.5% | 3% | 0.3% | 2% |
| Normal | 1% | 5% | 0.6% | 4% |
| Hard | 2% | 8% | 1% | 6% |

Look for salvage, worn weapons, rusty traps and occasional medicine in abandoned workshops. Skeletons can throw rusty nails. Zombies can carry rebar, rusty pipes or rusty spears. Using Rust on an iron golem has an 18% chance to turn it into a 200-health guardian.

## Bosses and rewards

**Tetanized Wither.** Build the usual Wither ritual with four Tetanized Soul Sand blocks for a 75% chance. Replace the upper center block with netherite to guarantee the special fight at default settings. The Wither has 650 health and summons up to six minions. Watch for orange rings before Rustquake or a three-skull barrage.

The Wither drops a Tetanized Wither Star and one Tetanus I or II book. Brush the star for a Nether Star, use it to craft a forging table or save it for a beacon upgrade.

**Tetanized Beacon.** Build the pyramid entirely from Rusted Iron Blocks. An active beam grants Tetanus Resistance. Its effects reach **80, 120, 160, or 200 blocks** with one to four pyramid layers. Pay a netherite ingot to select an effect. A full pyramid supports Regeneration II or a level III primary effect. Each level IV selection also costs one Tetanized Wither Star.

**Tetanized Ender Dragon.** At a Tetanus Wither Forging Table, combine an End Crystal, one Rust and a netherite ingot. Place four Tetanized End Crystals around the exit portal. Mixing in ordinary crystals respawns an ordinary dragon.

The dragon has 1,100 health. Purple rings warn of Rustfire or Wingstorm. A close pass has a 15% chance to catch an exposed Survival player, lift them ten blocks and drop them. A successful grab starts a two-minute cooldown. Both bosses deal double damage with their attacks and use special abilities more often below half health.

With mob loot enabled, a special dragon drops twice the usual XP, one Tetanized Dragon Egg and one Tetanus Overload Sword outside the exit fountain. The shared trophies glow and never despawn. Repair the sword with netherite blocks at an anvil or use Mending.

## Server settings and commands

Launch once to create `config/tetanusmod.json`. Stop the instance before changing the file and restart to apply changes. You can adjust infection duration, rust and coating timers, sound levels, protection and mutation rates by difficulty.

Operators with permission level 2 can use the following commands. The locate shortcuts report entrance coordinates.

```mcfunction
/rustandruin locate medic
/rustandruin locate tent
/rustandruin inspect @s
/rustandruin population 64
/rustandruin summon minecraft:spider ~ ~ ~
/rustandruin tetanize @e[type=minecraft:zombie,distance=..10]
/give @s tetanusmod:iron_spear
```

## Build and test

From the project root with JDK 17, run `.\gradlew.bat build` on Windows or `./gradlew build` on macOS or Linux.

The installable JAR is **`build/libs/rust-and-ruin-0.1.5-beta.jar`**. The `-sources.jar` contains source code.

```powershell
.\gradlew.bat runGameTest
.\tools\Audit-Files.ps1
.\tools\Audit-Release.ps1
```

For client tests, run GameTest first and copy its world once into the client test directory. Use a disposable test world. Run each viewer separately.

```powershell
$world = 'build/client-smoke/saves/smoke-world-final'
if (!(Test-Path -LiteralPath $world)) {
    New-Item -ItemType Directory -Force -Path 'build/client-smoke/saves' | Out-Null
    Copy-Item -LiteralPath 'build/gametest/world' -Destination $world -Recurse
}
.\gradlew.bat runClientSmoke
.\gradlew.bat -PwithJei runClientSmoke
.\gradlew.bat -PwithRei runClientSmoke
```
