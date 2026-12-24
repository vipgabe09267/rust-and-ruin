# 0.1.5-beta

## Tetanus and Disoriented

- Tetanus now weakens melee attacks by 10%, 20%, then 30%. Rust-colored particles appear more often as the infection progresses.
- Wearing more armor slows you down further. In the final stage, you move 35% slower without armor and 50% slower with 20 armor points. Removing armor immediately eases the extra slowdown.
- By default, Tetanus costs one heart every 20 seconds in the middle stage and one and a half hearts every 10 seconds in the final stage. It leaves you at half a heart unless the server enables `tetanusCanKill`.
- Tetanus II gives four seconds of nausea every 20 seconds, with a gentler camera twitch. Disoriented deals half a heart of nonlethal damage every 20 seconds. Affected mobs wander less and have a 25% chance to miss a melee attack.

## Beacons and gloves

- Tetanized Beacons now reach four times as far. One to four pyramid layers give 80, 120, 160, or 200 blocks of range for Tetanus Resistance and selected powers.
- Switching between Survival and Creative refreshes the equipped gloves from the server. A glove badge on the Creative Inventory tab shows when a pair is equipped. Open the tab to remove or replace them.
- Protective Gloves now find their own slot when another mod adds equipment slots first.

# 0.1.4-beta

## Clinics and crafting

- The Clinic Notice Board previews both objectives and the exact reward. Reopen it to check your remaining deliveries and which medic to visit. Use the mouse or navigate with Tab and the arrow keys, then press Enter.
- The forging table previews ingredients and the finished crystal in empty slots. Forging and batch smithing now count the items you actually craft.
- Closed or removed workstations can no longer consume ingredients or hand out stale results. Shift-clicking a stack into a beacon leaves spare payments in the original slot.

## Equipment and survival

- Equipped gloves survive death with `keepInventory` enabled. A spare pair in your offhand stays there after a reload. Older saves still move equipped gloves into the dedicated slot.
- Returning from the End alive preserves the time left on vaccines and Field Splints. Escaping a bear trap preserves Slowness from other sources.
- Long tooltips wrap on small screens. The action bar shows how much brush durability or honeycomb a stack needs and how much you have.
- The Field Guide shows your reading position and supports Page Up, Page Down, Home, and End.

## Boss fights

- Spent crystals can no longer turn a replacement Ender Dragon into a Tetanized one.
- Dragon rewards can land on nearby bridges and platforms when the usual ground is missing.
- Wither minions only spawn where they can act. Only tracked minions count toward the limit of six.

# 0.1.3-beta

- Wire-brushing rolls a 65% chance of one Rust per item, even when brushing a full stack of nails.
- Rustfire, Wingstorm, and Rustquake land on solid terrain and cancel if their marked surface is destroyed or covered.
- The Tetanized Ender Dragon carries caught players in its mouth, lifts them ten blocks, then drops them. Solid cover blocks grabs.
- The dragon plays at half volume and drops twice the usual XP. XP and trophies land outside the exit portal.
- Fixed the forging table's see-through faces and repainted the Tetanized Dragon Egg.
- Lockjaw interrupts eating and blocks bites from placed cake. Salmonella vomiting uses particles and sound without dropping food.
- Protective Gloves stay equipped when switching between Creative and Survival.

Build tooling now uses Gradle 8.14.8 for its security fixes.

# 0.1.2-beta

- Remove Medical Prescription sales from current and saved medic catalogues. Write prescriptions at a Prescription Writer and use them to pay for treatment.
- Add six personal, two-stage medic cases across village clinics and cave camps. Deliver in partial stacks, complete fieldwork, and report back for supplies, emeralds, a reputation discount, and Special Delivery.
- Give field medics their own gear and salvage trades. Village medics focus their supply trades on clinic, brewing, and higher-rank provisions.
- Add Tetanus TNT with twice the blast power of vanilla TNT, the Tetanus. Nice One! sound, and a cosmetic rust cloud that lasts 5–15 seconds.
- Let spreading fire prime Tetanus TNT using its own fuse and blast.
- Add craftable Clinic Notice Boards that let players choose and preview village or cave cases.
- Add the Rust Magnet for collecting loose metal salvage and the Field Splint for temporary Tetanus spasm relief.
- Fix lost medic rewards when an inventory could only fit part of a stack.
- Fix cave-camp villagers getting stuck on the raised Prescription Writer while walking to their beds.
- Double boss-attributed damage from the Tetanized Wither and Ender Dragon. Add Wither III skull hits, Rustquake, a three-skull barrage, Rustfire pools, and Wingstorm. Both bosses enrage at half health and cast more often.
- Add advancement unlock steps to the Modrinth description and a complete advancement guide.

# 0.1.1-beta

- The final shot from a breaking bow or crossbow keeps its Tetanus enchantment, including all Multishot projectiles.
- Tetanized Withers drop one special star. Brush it to get an ordinary Nether Star. The first wave of 20-health minions arrives 10–15 seconds after the spawn shield ends, with later waves every 30–60 seconds.
- Added Prescription Writers to clinics, camps and medic stock. Medic ranks have distinct treatment and supply offers.
- Forge four Tetanized End Crystals to summon the Tetanized Ender Dragon. The ritual converts all ten healing crystals. Their explosions can infect creatures that take blast damage.
- Added a custom dragon boss bar, a 15% grab chance and a two-minute cooldown. Shared rewards glow and stay outside the exit fountain.
- The beacon menu shows the cost of each upgrade and separate controls for levels II, III and IV.

# 0.1.0-beta

- Added weathering weapons, iron spears, hooklines, caltrops, barbed wire, bear traps and a Wire Brush for recovering Rust.
- Added Tetanus, Lockjaw Sonata, Salmonella and Rabies, along with brewing recipes, protective gloves, vaccines and a Field Guide.
- Added infected creatures, spawn eggs, the Veterinary Kit, village clinics, cave camps, medic trades, abandoned workshops and supply requests.
- Added the Tetanized Wither ritual, special drops and a beacon powered by Rusted Iron Blocks.
- Added advancements and optional JEI and REI recipe displays.
