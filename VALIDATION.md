# Rust & Ruin validation

## 0.1.4-beta (December 19, 2026)

`rust-and-ruin-0.1.4-beta.jar` · SHA-256 `1b462c78b935c8cf63670f664977d8d3aacc8046e82a3e91a3b93d36fd058f66`

The versioned release differed from the tested candidate only in the version field of `fabric.mod.json`. It passed another **464/464** installed-server tests, graphical checks on plain Fabric, JEI and REI, and a three-launch upgrade from 0.1.3-beta.

- **464/464** Fabric GameTests passed in four consecutive runs with the final test setup. Two ran from source in the existing development world. The installed JAR passed in a fresh world and again in that same saved world. An additional package check passed **120/120** tests, with some overlap.
- **Inventory and workstations.** Death and respawn checks covered both values of keepInventory, Curse of Vanishing, and named, damaged gloves. Shift-click tests covered spare beacon payments, blocked and partial arrow batches, interrupted menus, and crafted item statistics.
- **Saved worlds.** Three consecutive client launches verified a partial Camp Rations delivery, a death with inventory retention, separate glove pairs, and one reward. The same check passed when the first save came from the earlier 0.1.3-beta JAR.
- **Client screens.** Plain Fabric, JEI and REI each completed 35 ordinary recipe transactions, 15 potion forms, nine weathering and brushing pairs, and 28 base advancement entries. Each installed client measured 169 tooltip samples in each of two fonts at 320 × 240 GUI units. Separate runs covered both workstations, case selection with the mouse and keyboard, and glove rendering with opaque sleeves.
- **Wither.** Six installed-client rituals verified the first wave in Creative and Survival, minion cleanup, 50 XP, one special star and no ordinary star. All 48 repeated timing checks passed inside an enclosed arena. Separate tests cover loaded terrain without entity ticks and chunks where entity tracking has stopped.
- **Dragon.** Mixed crystals summoned the normal dragon. Four live special crystals produced the 1,100-health variant. Removing one or all four offerings before dragon recovery kept the replacement at 200 health. The player rose 10 blocks during the grab. The repeat fight yielded 1,000 XP, one sword, and an egg that the player placed. The client displayed 30 advancement nodes at GUI scales 2, 3, 4, and 6.
- **World generation.** Seed 0 produced a cave camp and clinics in plains, desert, savanna, snowy and taiga villages. Checks covered location commands, entrances, native residents, both cabinet halves, and opening supply chests.
- **Endurance.** The final JAR ran for 35 minutes (43,217 game ticks). Each of 73 cycles accepted four live ritual crystals, rejected the group after each removal, and checked Wither waves through the six-minion cap. The server verified 438 minion spawns and removals, 4,672 smithed arrows, 1,189 prescriptions and 1,487 Rust recovered from 2,325 nails (64.0%).
- **Earlier endurance run.** Before the dragon recovery fix, a 100-minute run completed 205 cycles over 122,444 game ticks. The server checked 1,230 minion spawns and removals, 13,120 smithed arrows, 3,343 prescriptions, item saves, and vaccine expiry. Brushing 6,647 nails recovered 4,330 Rust (65.1%).
- **Hookline.** A saved target overlapped the new cow in the development world. In 400 controlled repetitions the older cow intercepted every cast. Removing overlapping test dummies fixed all 400 repetitions. Another 64 paired checks at the same chunk boundary confirmed that an untracked target cost no durability or cooldown and a tracked one took a single hit.
- **Test isolation.** The advancement journey runs before incidental unlocks. Beacon fixtures remove their powered blocks so a later potion check does not inherit Tetanus resistance. The completed dragon fight fixture skips the legacy world scan that could remove a neighboring test’s dragon.

These are scripted local checks on Minecraft 1.20.1, Fabric Loader 0.16.14 and Java 17. Boss tests use controlled arenas and finishing hits. They do not measure fight difficulty or public multiplayer performance.

## Earlier local build (December 19, 2026)

- **447/447** native Minecraft GameTests passed on the final sources. **65/65** tests passed with the packaged JAR installed. The published beta reproduced the End-return treatment and off-axis reward failures.
- Graphical runs passed with plain Fabric, JEI, and REI on local disposable saves. They checked the Field Guide at 320×240, workstation transactions, Creative and Survival glove equipment, and the beacon and 30 advancement nodes at four GUI scales.
- The plain-client journey verified 35 recipe transactions. The dragon replays confirmed the mouth carry, drop, 1,000 XP, trophy pickup, and egg placement. The boss tests used scripted finishing positions and health after verifying the native rituals.
- Normal-terrain client runs found five clinic variants and a cave camp, including their entrances, residents, and loot. The package audit found only the expected changes to ten existing entries.
- The same JAR passed a 100-minute run on an isolated Fabric GameTest server. It completed 102 cycles across 121,235 game ticks, checking compressed player saves, forging, Wire Brush accounting, trap release, and vaccine expiration.

## 0.1.3-beta

- **442/442** native Minecraft GameTests passed. **63/63** tests passed against the release JAR.
- Graphical client runs passed for Creative and Survival glove equipment, REI workstations, and the full dragon ritual with JEI. The dragon run verified the ten-block lift, drop, 1,000 repeat-fight XP, trophy pickup, positional victory sound, and egg placement.
- **Release JAR** `rust-and-ruin-0.1.3-beta.jar` · 3,628,428 bytes · SHA-256 `0675c7cb127e11e6a6a2cbf078db7a8dc8d6f35f36dcd447b76e0f911dd6ff23` [Changelog](CHANGELOG.md)

## 0.1.1-beta readiness rerun (November 14, 2026)

The final complete native server suite passed **423/423 tests**, including five new regressions for Tetanus-enchanted bows/crossbows breaking on their firing shot and for every projectile in a Multishot volley. The fix preserves the actual firing weapon's retained enchantment data without a global shot cache; plain and saved-projectile controls are included.

Artifact for this run: `rust-and-ruin-0.1.1-beta.jar`, **3,557,756 bytes**, SHA-256 **`E83241B111FEB09F36DF8601247174CA54142372F3DFD4363F0DDA03070608FC`**. Replace the older JAR on both client and server. The [final evidence gallery](validation/release-ready-2026-11-14/index.html) and [readiness scope and limits](docs/RELEASE_READINESS_0.1.1-beta.md) distinguish the current candidate from earlier artifacts.

All **16 final visible-client reports passed**: the plain baseline, 31-recipe crafting session, causal advancement journey, forging, layout, actual mixed/special Dragon rituals, six interaction modules, and medical/forge flows in both JEI and REI. The linked gallery retains their original screenshots and disclosed fixtures. The packaged-server probe stopped at the EULA=false guard and did not create a production world. Remote multiplayer/modpack endurance and a full Survival balance playthrough remain outside this pass.

The sections below are historical snapshots for their own artifacts and run stages. Their older hashes, counts, and then-pending checks are retained as history, not the current verdict.

---
# Historical boss/medical patch snapshot (before the final readiness rerun)

The boss/medical patch passed **418/418 native server tests** after the reported fixes and additional source review. **Eight fresh graphical reports and 81 original screenshots** cover the redesigned beacon, medical trades, actual Wither/Dragon encounters and JEI/REI workstation flows. The [patch gallery](validation/boss-fixes-2026-11-14/index.html) preserves the evidence; the [patch review](docs/PATCH_REVIEW_0.1.1-beta.md) maps all twelve requests to behavior and verification.

Archived artifact: `rust-and-ruin-0.1.1-beta.jar`, **3,557,371 bytes**, SHA-256 **`D287996D5E8E73CE7C4C75CDEB186677EF4B3B328A5B779073505FF744A9348D`**. The [release receipt](validation/boss-fixes-2026-11-14/final-release-verification.json) identifies this rebuilt gameplay patch. All **409 generated resources** were regenerated with identical bytes. Controlled graphical fixtures are disclosed; this is not a Survival balance playthrough.

The evidence below describes earlier artifacts and remains historical, including the earlier metadata-only rebuild with this same version number.

---

# Historical boss/medical patch snapshot (before the final readiness rerun)

The boss/medical patch passed **418/418 native server tests** after the reported fixes and additional source review. Its current graphical checks and original screenshots are in the [patch gallery](validation/boss-fixes-2026-11-14/index.html); the [patch review](docs/PATCH_REVIEW_0.1.1-beta.md) maps all twelve requests to behavior and verification. REI final confirmation is pending.

Archived artifact: `rust-and-ruin-0.1.1-beta.jar`, **3,557,371 bytes**, SHA-256 **`D287996D5E8E73CE7C4C75CDEB186677EF4B3B328A5B779073505FF744A9348D`**. The [release receipt](validation/boss-fixes-2026-11-14/final-release-verification.json) identifies this rebuilt gameplay patch. All **409 generated resources** were regenerated with identical bytes. Controlled graphical fixtures are disclosed; this is not a Survival balance playthrough.

The evidence below describes earlier artifacts and remains historical, including the earlier metadata-only rebuild with this same version number.

---

# Expansion verification — November 14, 2026

**Historical version-only verification, superseded by the patch above.** The [metadata-only rebuild is verified](validation/version-0.1.1-beta/verification.json): only the version in `fabric.mod.json` changed; all **267 compiled classes** and every other resource entry are byte-identical to the tested **0.1.0-beta baseline**. Archived artifact: `rust-and-ruin-0.1.1-beta.jar`, **3,501,095 bytes**, SHA-256 **`957F54966E70FFA9B3B27136D337EBF3D9A1E6551DF112D13DA39A7BC808BE2A`**. The original 399-test and graphical receipts retain their original metadata and hashes; no additional gameplay rerun was performed for this version change.

The graphical expansion checks passed: **12 fresh reports, 318 original PNGs, all 30 visible advancement nodes at GUI scales 2/3/4/6, all 31 ordinary recipes, and both dedicated workstations**. The same saved actor earned the 28 existing advancement actions plus all three new forge/dragon milestones without direct grants or revocations. Plain, JEI, and REI workstation/category flows passed.

The actual native End ritual produced a 200-health ordinary dragon from mixed crystals and a 1,100-health Tetanized Dragon from four special crystals. Native ticks recorded automatic mouth carry/lift/drop, real head-attack contribution of at least 20 damage, the full 200-tick death, 500 respawn-fight XP, exactly one Overload Sword and one special egg, and placement of the earned egg. The fixture used controlled invulnerability, seeded approaches, supplied ingredients, and a one-HP finisher; it was not a Survival balance playthrough. Earlier failed composite fixtures remain disclosed in the evidence.

See the [graphical gallery](validation/expansion-2026-11-14/index.html), [exact manifest](validation/expansion-2026-11-14/manifest.json), [findings and methods](docs/REVIEW_FINDINGS_2026-11-14.md), and [bounded source-review snapshots](validation/expansion-2026-11-14/reviews/README.md).

**The final native suite passed all 399 cases with zero failures.** The complete rerun finished successfully in 9 minutes 24 seconds; its [399-case JUnit receipt](validation/expansion-2026-11-14/reports/native-final.xml) and [full server log](validation/expansion-2026-11-14/reports/server-final-repeat.log) are preserved. Earlier runs were 365/378 passing (13 failures), 383/391 (eight failures), then 398/399 (one fixture failure). The third run's new positive-contact test still had Minecraft's 60-tick join immunity active. The corrected fixture first verifies that protected negative case, clears only its native test timer, then performs the positive damage/infection case. Production spawn immunity was retained. The earlier failures included both confirmed defects and obsolete fixture expectations, not 13 proven product bugs.

[Packaging](validation/expansion-2026-11-14/reports/release-final.json) and [resource-refresh](validation/expansion-2026-11-14/reports/refresh-final.json) checks passed for the **0.1.0-beta gameplay baseline JAR**: **3,501,095 bytes**, SHA-256 **`7F1D6F6AB1C4001A7C09EFF7D3CD839345BB4F4CE2B9D56D494D4BD714B8AA25`**. An automated file-format/integrity checkpoint passed for **1,844 files**, before the final review copies and receipts. It separately listed 276 Java files for automated encoding/static-key checks; this is not a claim that every line of all 276 was manually reviewed. The independent new-dragon review covered 24 files/696 lines in its recorded snapshot.

The final [file audit](validation/expansion-2026-11-14/reports/file-audit-final.json) passed for **1,854 files** after the final receipts. Regenerating all **408 resources** reproduced identical bytes, with no changed or missing files.

The tested gameplay baseline is ready for owner playtesting; the corrected-version release artifact is tracked separately above. Current behavior and copy: [release notes](docs/RELEASE_NOTES_2026-11-14.md), [recipes](docs/RECIPES.md), and [Modrinth about](docs/MODRINTH_ABOUT_2026-11-14.md). Remote-server endurance and arbitrary modpack combinations remain outside this pass.

The records below are preserved as dated history for their own artifacts.

# Clinic and advancement verification - October 25, 2026

The clinic/advancement follow-up passed **two complete 341-test server runs**, including a forced rebuild that produced the identical JAR. Genuine native generation and an actual visible client verified **all five village themes** in fresh seed-0 normal terrain: complete foundations, exact walkable entrances, cabinet POIs, stable themed medics and opened native loot chests. The client issued **10 locate commands** and saved **25 original screenshots**, without inserting buildings or residents manually.

The advancement client earned the existing journey normally, then verified **27 visible mod nodes** at actual GUI scales **2, 3, 4 and 6** in a real 1920-by-1440 framebuffer. The final pass saved **140 post-render screenshots**, including 108 matching same-frame tooltips inside screen bounds, preserved **91 existing criterion dates**, and restored window/cursor/GUI/key settings. All five vanilla tabs unlocked through normal pickups, eating, a kill and dimension travel. No criteria were granted or revoked by the layout test. Root navigation, wheel/drag controls and a Home-key rebinding conflict were checked. Special Delivery's formerly clipped tooltip is fully readable at GUI 6.

All **382 resources regenerated identically twice**. Release/source agreement, dependency declarations, official Gradle checksums and three malformed-package controls passed. Final JAR: **3,372,740 bytes**, SHA-256 `734287F34713BB1DDA09EB83B024DBFE32D13678EE836D9FDA35A89F6721CC36`.

See the [38-frame gallery](validation/clinic-advancements-2026-10-25/index.html), [findings and methods](docs/CLINIC_ADVANCEMENT_FIXES_2026-10-25.md), and [final verification records](validation/clinic-advancements-2026-10-25/verification/results.json). These tested changes are included in the October 25 GitHub update. Clinic safeguards apply to newly generated terrain; no retrogen was added. The deleted reported world could not be reproduced, so the actual five-theme placements and two-seed planning are independent coverage. Prior camp/audio and recipe-viewer records below remain dated evidence; this pass does not claim universal seed/modpack coverage or complete bug freedom.

The dated snapshots below preserve earlier results and counts.

# Camp and audio verification snapshot - October 25, 2026

The camp/audio follow-up passed **two final 335-test server runs**, including a forced rebuild with an identical JAR. A full visible JEI client crafted all **29 recipes**, brewed **15 potion forms**, rusted/cleaned **nine pairs**, earned all **28 active advancements**, and checked native automatic despawning with six unnamed hostile specimens and four retained named/livestock controls. The current full run saved **150 fresh screenshots** locally.

Focused visible clients verified near/far infection audio, silent procedural mutations and the original medic work sound, then found a genuinely generated seed-0 cave camp using branded commands. The final camp retained all **169 foundation blocks**, eight wheat plants at minimum light 12, two residents, separate beds and a persistent 200-HP guardian. No camp templates, structure starts, POIs or residents were inserted manually; the Creative observer position and other fixtures are documented. The [16-frame evidence gallery](validation/camp-audio-2026-10-25/index.html), [findings and methods](docs/CAMP_AUDIO_FIXES_2026-10-25.md), and [final verification records](validation/camp-audio-2026-10-25/verification/results.json) preserve the current results.

All **382 resources regenerated identically twice**. Release/source agreement, official Gradle checksums, three malformed archive controls and full decoding of the four source/packaged audio files passed. Final JAR: **3,368,181 bytes**, SHA-256 `1D7879422A5CB27CEF1CEC38E5842191F24E05494BBE4927F467AD8C6F9253D9`.

Version remains **0.1.0-beta**. These latest camp/audio changes are local and uncommitted for owner playtesting. New camp layouts and wider site searches apply to newly generated chunks; existing camps are not rebuilt or rerolled. Six-seed planning is a sample, not a guaranteed discovery radius; native locate uses its first successful grid ring. Current graphical coverage is full JEI and focused plain clients. The earlier REI records below remain historical. Long-running remote-server/modpack stress testing is outside this pass.

The dated snapshots below preserve earlier results and counts.

# Current graphical verification - October 25, 2026

The latest follow-up passed **two complete 322-test server runs**, including a forced rebuild that produced the same JAR. An actual visible JEI client crafted all **29 recipes**, brewed **15 potion forms**, acquired and cleaned **nine rusting pairs**, and earned all **28 active advancements**. Native distance-based despawning removed six unnamed hostile variants while retaining the named mob and three livestock controls. The full run produced **150 fresh screenshots**; the [gallery](validation/playtest-2026-10-25/index.html) includes 134 original frames and 105 check receipts.

Focused visible clients verified Survival walking/jumping restraint, top/side/captive-body reset clicks and Creative immunity; 11 real projectile scenes produced exactly six expected infection voice events; five clinic themes now face the cabinet into the aisle. A fresh normal seed-0 Overworld generated a real cave camp 435 blocks from spawn, with its medic, friendly 200-HP defender, cabinet POI and working loot chest. No camp structure, POI or residents were inserted manually in that discovery test. See the [focused evidence](validation/playtest-2026-10-25/focused/index.html), [findings and methods](docs/PLAYTEST_FIXES_2026-10-25.md), and [final verification records](validation/playtest-2026-10-25/verification/results.json).

All **375 resources regenerated identically twice**. Release/source agreement, official Gradle checksums, dependency declarations, three malformed-package controls and full source/packaged infection-audio decoding passed. JAR SHA-256: `E009BD1E5F88FAFD4E1253562D2F184D68BD3FD68E22DDE8FAAC5010351906D6` (3,341,616 bytes).

Version remains **0.1.0-beta**. The owner authorized a local commit on October 25 while continuing playtesting; pushing remains deferred. Cave/clinic generation fixes need newly generated terrain; existing cabinet orientations remain saved until replaced. Current graphical coverage is one full JEI run plus focused plain clients. The October 24 four-profile/REI results below remain historical. These development-client and GameTest checks do not establish complete bug freedom or long-running remote multiplayer/modpack stability.

The dated snapshots below preserve earlier results and counts.
# Current graphical verification - October 24, 2026

The October 24 playtest fixes passed **two final 303-test server runs**, with the same JAR produced by both forced rebuilds. Four actual Minecraft clients were opened visibly on the owner's desktop: no recipe viewer, JEI, REI Light and REI Dark. Each client crafted all **29 recipes**, brewed all **15 potion forms**, acquired and brushed all **nine weathering pairs**, and earned all **28 active advancements**. The returning-nail death and native client completion frames were included; the journey does not grant criteria directly.

Native automatic despawning was tested at 160 blocks while chunks remained loaded and entity-ticking: six unnamed infected hostile variants disappeared with native removal reason DISCARDED. The named zombie and three livestock controls remained. Livestock keep their normal vanilla rules.

A separate opaque-sleeve graphical comparison reproduced a glove visibility defect and verified its correction in all eight standard/slim, left/right, first/third-person views. There are **595 fresh full-profile captures**, plus **32 original glove A/B captures**. The [interactive gallery](validation/playtest-2026-10-24/index.html), [glove comparison](validation/playtest-2026-10-24/gloves/index.html), [findings and methods](docs/PLAYTEST_FIXES_2026-10-24.md), and [final run records](validation/playtest-2026-10-24/verification/results.json) distinguish gameplay fixes from test-fixture repairs and document Creative setup and accelerated native waits.

All **375 resources regenerated identically twice**. Release/source agreement, official Gradle checksums, malformed archive rejections, audio decoding, native recipe-viewer integration, and original REI configuration restoration passed. Final JAR SHA-256: `C87F9F9DBEE462B889702D92B13B2082C1C62324649A4C46F3BDF103C61A76E4`.

Version remains **0.1.0-beta**. These follow-up changes are uncommitted for owner testing. Clinic floor changes apply to newly generated buildings. The checks cover native development clients and a dedicated GameTest server; long-running remote multiplayer and whole-modpack stress testing remain outside this pass.

The dated snapshots below preserve earlier results and counts.

# Current full reaudit - October 23, 2026

A fresh manual review covered **193 executable files and 10,632 lines**. It reproduced and fixed **17 defects**, including pack-animal cargo loss, End-return disease loss, trap contact errors, cabinet pathfinding, glove synchronization/animation, and native Wither ritual incompatibilities. The [complete findings](docs/REAUDIT_2026-10-23.md) link to before-fix evidence and the [per-file review manifest](validation/reaudit-2026-10-23/line-review.json).

The final **251-test server suite passed twice**, including a forced rebuild. Final no-viewer, JEI, REI LIGHT and REI DARK clients passed; all 357 resources regenerated identically twice, and the forced rebuild produced the same JAR hash. Package, negative archive, audio, file and whitespace checks passed. See [current results](validation/reaudit-2026-10-23/results.json). The owner authorized a local commit on October 24, 2026 while continuing Survival/multiplayer testing; pushing remains deferred. These checks do not guarantee the absence of every bug or replace a remote multiplayer playtest.

The sections below preserve earlier snapshots and their historical counts.
# Current refresh verification - October 23, 2026

The latest 24-request refresh has its own [change matrix and review](docs/REFRESH_2026-10-23.md) and [evidence directory](validation/refresh-2026-10-23/line-review.json). The full 231-test server suite passed twice; JEI, REI light/dark and no-viewer clients passed. All 357 resources regenerated identically. Package and whitespace checks passed. Owner survival/multiplayer testing remains required before release; no commit or push was made for this refresh.

The sections below preserve earlier validation snapshots and their historical counts.

# Rust & Ruin 0.1 validation
Validated October 23, 2026 with Minecraft 1.20.1, Java 17, Fabric Loader 0.16.14, Fabric API 0.92.6+1.20.1, **Loom 1.10.5 and Gradle 8.14.6**. Version remains **0.1.0-beta**. Changes are local and uncommitted for owner testing.

## October 23 results

- Fresh manual numbered review: **167 source/build/test/generator files, 9,159 lines**. All 128 production Java files were read anew. Final hashes match complete read ranges; every modified source file was reread. See [per-file coverage](validation/line-review-2026-10-23.json) and [findings, fixes, remaining risks, and feature suggestions](docs/AUDIT_2026-10-23.md).
- Added **13 regression/boundary tests**. The first eight reproduced failures before fixes; the prior 192 tests passed in that run. The corrected expanded suite passes **205/205**, including repeated full task execution with zero failures or skips.
- Graphical client runs: **PASS** without viewers, with JEI 15.3.0.4, and with REI 12.1.725 in LIGHT and DARK themes. Verified synchronized diseases/gloves, 78 mutation render layers, 22 rabid skins, 12 potion tooltips, guide, advancements, beacon, creative inventory, structures, and viewer recipe registration. Inspected fresh recipe screens and representative HUD, beacon and glove screens; this is not a claim that every captured image was manually examined.
- All **330 resources regenerate byte for byte** and match the release package. Strict file/encoding/translation/image/link checks, source MP3 and packaged OGG decoding, official wrapper/distribution checksums, and release packaging checks pass. Altered resources, duplicate archive entries, and unsafe paths are rejected by three negative package tests.
- The build helper's invalid-JAVA_HOME fallback passed its isolated PATH-Java fixture. The REI theme configuration was restored byte for byte after the dark run. The final metadata-expansion build deprecation was removed.

The artifact is `build/libs/rust-and-ruin-0.1.0-beta.jar`, **3,187,130 bytes**, SHA256 `15F6584359F5B19529680AF35C256EDFFDBEE849A8551A8A7037DDE04E8D471B`. Repeated full builds produced the same hash.

Evidence: [failed regressions before fixes](validation/audit-2026-10-23/regressions-red.xml), [expanded server run](validation/audit-2026-10-23/server-first.xml), [final server repeat](validation/audit-2026-10-23/server-repeat.xml), [plain client](validation/audit-2026-10-23/client-plain.txt), [JEI](validation/audit-2026-10-23/client-jei.txt), [REI LIGHT](validation/audit-2026-10-23/client-rei.txt), [REI DARK](validation/audit-2026-10-23/client-rei-dark.txt), [release integrity](validation/audit-2026-10-23/release.json), and [negative package tests](validation/audit-2026-10-23/package-negative.json). The dated evidence directory contains nine fresh viewer screenshots. Full logs, numbered source-read receipts, and the remaining smoke screenshots are retained locally under ignored tool/build directories.

This audit exercises a dedicated GameTest server and integrated clients. It does not prove the absence of every bug or compatibility with every modpack, resource pack, permissions extension, or long-running public server. The report identifies those limits separately from reproduced defects.

## Earlier validation: October 21

Validated October 21, 2026 with Minecraft 1.20.1, Java 17, Fabric Loader 0.16.14, Fabric API 0.92.6+1.20.1, Loom 1.6.12, and Gradle 8.6. Version remains **0.1.0-beta**. The expansion was committed on October 18; the October 19 stability fixes, maintenance additions and October 21 REI display fixes remain uncommitted for owner testing.

## Results

- Dedicated server: **192 required GameTests passed in each of six fresh October 21 runs**, with zero failures or skips. Run 1 forced all tasks; run 6 follows the final REI fixes.
- Graphical clients: **PASS** without a recipe viewer, with JEI 15.3.0.4, and with REI 12.1.725. The final REI instructions were also checked in both LIGHT and DARK themes.
- Release build and resource validation: **PASS**. All source resources match the packaged artifact, including the redesigned medic and clinic.
- File audit: all tracked and new nonignored project files pass their applicable format, encoding, image, translation-reference, or local-link checks. All 597 files passed; the complete inventory is retained locally at `.tools/recheck-2026-10-21-final-files.json`.
- Package auditor rejects deliberately altered resources, duplicate entries, and absolute archive paths. No test classes, recipe-viewer implementations, private files, or unsafe paths are bundled.

Evidence: [October 21 recheck](validation/recheck-2026-10-21.json), [first server run](validation/gametest-results.xml), [final server run](validation/gametest-results-repeat.xml), [server summary](validation/server-runs.txt), [client results](validation/client-results.txt), [release integrity](validation/release-audit.json), and [negative package tests](validation/package-negative.json). Fresh logs remain under ignored `.tools/recheck-2026-10-21-*.log` files; earlier audit logs are retained.

## October 19 source and despawn follow-up

The follow-up removes forced persistence from both mutation paths and repairs affected older saves. Added checks cover native despawning, mob-cap eligibility, preservation of player-kept creatures, weaker/infinite infection handling, duration limits, invalid movement during spasms, and command counts. See the [complete findings](docs/DESPAWN_AUDIT.md) and [source inventory](validation/source-review.json).

## Functional coverage

The 192 tests cover diseases, treatment, protection, item use, damage, rusting, recipes, variants, loot, projectiles, advancements, commands, saved state, traps, villagers, and beacon behavior. Specific expansion regressions include:

- Native anvil application of Tetanus I/II to combat weapons; rejection of nails, hooklines, and mining tools. Actual bow, crossbow, and trident projectiles retain the weapon infection level.
- Tetanus II symptoms throughout the infection, antitoxin cleanup, milk resistance, standalone Lockjaw persistence, Rabies progression/cure/vaccination, and infected versus permanently mutated animal loot.
- Actual shield prevention, glove prevention, antitoxin recovery, and upward rusty-nail death advancement conditions, including negative cases.
- Batch arrow smithing for 1, 16, and 64 arrows; partial and full inventory handling without duplication or undeserved ingredient consumption.
- Dedicated glove-slot synchronization, persistence, death handling, and validation of native Creative inventory packets. Incorrect items, counts, and player modes are rejected.
- Bear-trap capture/reset, captured-victim persistence across rusting, and spectator exclusion from barbed-wire effects.
- Natural mutation difficulty rates, initialization, variant eggs, attributes, drops, saved state, native mob conversion, and Rabid attacks against a real server-player fixture.
- Clinic template loading and placement, road-connector replacement, workstation and medic presence, profession retention after 160 AI ticks, village pool entries, and trades.
- A physically built full beacon, level III selection, automatic resistance, payment and base rules, and separate mod advancements.

Earlier regression coverage remains for bounded configuration and network messages, malformed payloads, command permissions, prevention boundaries, vaccine bottles, damage attribution, scoped callbacks, recipe outputs, salvage, vomiting, floating nails, interrupted water/rain exposure, and item-data preservation.

## Graphical verification

Each client harness enters a real integrated-server world, checks synchronized state, opens relevant screens, captures images, and exits with a fresh assertion result. Gradle removes stale result files before launch and rejects missing or failed results. Queued server-task failures propagate into the harness result.

Checks include nine Rusting displays, crafting and brewing, caltrops, batch arrow smithing, 78 vanilla mob base skin layers, 22 Rabid skins, twelve disease potion tooltips, rusty and Rabies HUD/tab hearts, Lockjaw, the custom beacon, advancements, the dedicated glove slot, Creative item coverage and synchronization, vaccination, and all ten field-guide chapters. Deliberately malformed custom messages are rejected while subsequent checks continue.

The redesigned medic and clinic were inspected in-game. The medic has a white coat, green cuffs/gloves and a cap, with visible eyes. The clinic has a timber gable roof, covered porch, lanterns, chimney, glazed windows, a medical banner, beds, a basin, and medicine storage.

Screenshots:

- [Medic](validation/screenshots/rust-and-ruin-plain-medic.png)
- [Clinic exterior](validation/screenshots/rust-and-ruin-plain-clinic-traps.png)
- [Clinic interior](validation/screenshots/rust-and-ruin-plain-clinic-interior.png)
- [JEI arrow smithing](validation/screenshots/rust-and-ruin-jei-arrow-smithing.png)
- [REI arrow smithing](validation/screenshots/rust-and-ruin-rei-arrow-smithing.png)
- [Beacon](validation/screenshots/rust-and-ruin-rei-beacon.png)
- [Creative glove slot](validation/screenshots/rust-and-ruin-plain-creative-gloves.png)
- [Rabies hearts](validation/screenshots/rust-and-ruin-plain-rabies-hud.png)
- [Advancements](validation/screenshots/rust-and-ruin-rei-advancements.png)
- [Field guide](validation/screenshots/rust-and-ruin-jei-field-guide.png)

## Reproduce

With JDK 17 from the project root:

```powershell
.\gradlew.bat --offline build runGameTest --console plain
.\gradlew.bat --offline build runGameTest --console plain
.\gradlew.bat --offline runClientSmoke --console plain
.\gradlew.bat --offline -PwithJei runClientSmoke --console plain
.\gradlew.bat --offline -PwithRei runClientSmoke --console plain
.\tools\Audit-Release.ps1
.\tools\Audit-Files.ps1 -Report .tools/expansion-file-audit.json
```

Offline commands require cached dependencies; omit `--offline` for an initial setup. Run viewers sequentially. The harness uses `build/client-smoke/saves/smoke-world-final`; if absent, first copy the generated GameTest world there.

## Artifact

`build/libs/rust-and-ruin-0.1.0-beta.jar`:

- Size: **3,185,156 bytes**.
- SHA-256: `646183D6A2927002DA5707AD4F042BBC781432731E31BA81919224DDEADB4CD6`.
- Includes 62 PNGs, audio, recipes, advancements, tags, item/block models, the clinic and workshop structures, and required mixins.
- Requires Minecraft 1.20.1, Java 17, Fabric Loader 0.16.14+, and Fabric API on both client and server. JEI and REI are optional.
- Runtime item/status sprites have transparent margins. Editable expansion artwork and building sources are documented in [art provenance](assets-source/art/EXPANSION_ART.md).

## Limits and next testing

These are dedicated/integrated-server functional tests, source/protocol review, adversarial packet tests, and separate release-package checks. They do not establish 100% correctness, arbitrary modpack compatibility, every village terrain layout, or long-running public-server stability. Development runtime tests and the packaged release audit serve different purposes; owner playtesting of this JAR is still required.

Prioritize multiplayer combat, full-duration diseases, glove logout/death handling, naturally generated clinics, trap reset/rusting, partial-inventory smithing, and beacon payment. Subjective appearance, sound volume, and difficulty balance also benefit from playtesting.

See [request audit](docs/REQUEST_AUDIT.md), [security review](docs/SECURITY_AUDIT.md), and [complete audit](docs/FULL_AUDIT.md).

## Earlier requested complete verification repeat (before maintenance features)

The earlier 173-test check set was run again at the owner's request on October 19: a forced rebuild, three additional 173-test dedicated-server runs, plain/JEI/REI clients, all reviewed source hashes, the file audit, release/resource checks, three intentionally damaged archives, and the Git whitespace check passed. Both audio files decoded without errors, and the C# sprite helper compiled and extracted a real atlas sprite successfully. No gameplay source changed during this repeat. The rebuilt artifact retained its recorded SHA-256.

## October 19 numbered audit and maintenance features

All six additions are implemented: separate animal/other-mob/spawner settings, daily medic supply requests, bounded operator diagnostics, honeycomb coating, veterinary treatment, and abandoned workshops. See [LINE_AUDIT.md](docs/LINE_AUDIT.md) for the exact behavior, fixes, fixture corrections and remaining limits. The [per-file review](validation/line-review.json) records 166 source/build files and 8,950 lines, with hashes, ranges and review notes. Automated file auditing is recorded separately.

Added coverage includes actual medic price reductions, saved cooldown and repeat-delivery rejection, wrong/insufficient materials, per-item honeycomb consumption, coating save/load/use/weather expiry, cure goal/attribute cleanup, restored ordinary cow loot, treatment advancement, operator permission/radius bounds, native workshop world-generation starts and template placement, and long/infinite Salmonella symptom ticks. Both recipe viewers also open the actual coating display and expose the Veterinary Kit recipe. Full resource regeneration exercises the C# sprite helper; repeat expansion generation yields 330 byte-identical resources.

## October 21 complete check

Rebuilt the project, repeated the full server suite six times, and completed ten graphical client runs while checking the recipe viewers. All 16 Gradle runtime runs succeeded without error-level/fatal log entries. Both audio files decoded without errors. Full resource regeneration exercised the C# helper; all 330 resources remained byte-identical after both full and repeated expansion generation. The isolated build-helper fallback and three damaged-archive rejection checks passed again.

Fresh screenshots revealed low-contrast REI rusting/arrow instructions and clipped rusting/coating text. Custom labels now use separate light/dark colors; long instructions wrap inside their panels, with extra height for rusting. The final edited REI class passed compilation, both theme runs and another full server suite. See [light rusting](validation/screenshots/rust-and-ruin-rei-rusting.png), [dark rusting](validation/screenshots/rust-and-ruin-rei-dark-rusting.png), and [dark coating](validation/screenshots/rust-and-ruin-rei-dark-wax-coating.png). Fifty-five fresh screenshots are fingerprinted in the dated report.

This repeat verified all 166 original source hashes before testing. After the REI-only fixes, 165 files still match the October 19 review. The complete changed file, now 118 lines, was read in two numbered sections; its final hash and receipt are recorded in the [October 21 supplement](validation/recheck-2026-10-21.json). The older 8,950-line review remains a historical snapshot; current source totals 8,958 lines. This check does not claim a new full manual reread of every unchanged file.

No new gameplay failure was identified. Logs contain nonfatal vanilla sound/shader warnings, brief test-world setup lag, and expected rejection warnings from malformed-packet tests. Long-running multiplayer, unrelated modpacks and a current third-party dependency advisory scan remain outside this check.
