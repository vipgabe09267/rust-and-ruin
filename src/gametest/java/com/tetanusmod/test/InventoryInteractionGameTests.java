package com.tetanusmod.test;

import com.tetanusmod.beacon.TetanizedBeaconScreenHandler;
import com.tetanusmod.dragon.DragonContent;
import com.tetanusmod.dragon.WitherForgingScreenHandler;
import com.tetanusmod.expansion.GloveInventory;
import com.tetanusmod.medical.MedicalWorkstations;
import com.tetanusmod.medical.PrescriptionWriterScreenHandler;
import com.tetanusmod.registry.ModItems;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SmithingScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;

/** Exercise full slot-click and death paths, including the native callbacks around the mod. */
public final class InventoryInteractionGameTests implements FabricGameTest {
    private static ServerPlayerEntity survival(TestContext ctx) {
        var player = ctx.createMockCreativeServerPlayerInWorld();
        player.changeGameMode(GameMode.SURVIVAL);
        player.getAbilities().invulnerable = false;
        player.getInventory().clear();
        player.setPosition(ctx.getAbsolute(new Vec3d(3, 4, 3)));
        return player;
    }

    private static void remove(ServerPlayerEntity player) {
        player.getServer().getPlayerManager().remove(player);
        player.discard();
    }

    private static void checkDeath(TestContext ctx, boolean keep, boolean vanishing) {
        var old = survival(ctx);
        var replacement = survival(ctx);
        var rule = ctx.getWorld().getGameRules().get(GameRules.KEEP_INVENTORY);
        boolean original = rule.get();
        try {
            rule.set(keep, old.getServer());
            var gloves = new ItemStack(ModItems.PROTECTIVE_GLOVES);
            gloves.setDamage(41);
            gloves.setCustomName(Text.literal("Workshop pair"));
            gloves.addEnchantment(Enchantments.MENDING, 1);
            if (vanishing) gloves.addEnchantment(Enchantments.VANISHING_CURSE, 1);
            ((GloveInventory) old).rustruin$gloves().setStack(0, gloves.copy());
            old.getInventory().setStack(0, new ItemStack(Items.EMERALD, 3));
            old.damage(ctx.getWorld().getDamageSources().genericKill(), 10000);
            ctx.assertFalse(old.isAlive(), "Expected a real death before respawn");
            replacement.copyFrom(old, false);
            var equipped = GloveInventory.equipped(replacement);
            var drops = ctx.getWorld().getEntitiesByClass(ItemEntity.class, old.getBoundingBox().expand(3),
                    item -> item.getStack().isOf(ModItems.PROTECTIVE_GLOVES));
            ctx.assertTrue(replacement.getInventory().count(Items.EMERALD) == (keep ? 3 : 0),
                    "Ordinary inventory did not follow keepInventory");
            ctx.assertTrue(keep ? ItemStack.areEqual(equipped, gloves) : equipped.isEmpty(),
                    "Wrong respawned gloves with keepInventory=" + keep + ", vanishing=" + vanishing);
            ctx.assertTrue(keep || vanishing ? drops.isEmpty()
                    : drops.size() == 1 && ItemStack.areEqual(drops.get(0).getStack(), gloves),
                    "Unexpected glove drops with keepInventory=" + keep + ", vanishing=" + vanishing);
        } finally {
            rule.set(original, old.getServer());
            ctx.getWorld().getEntitiesByClass(ItemEntity.class, old.getBoundingBox().expand(3),
                    item -> item.getStack().isOf(ModItems.PROTECTIVE_GLOVES) || item.getStack().isOf(Items.EMERALD))
                    .forEach(Entity::discard);
            remove(old);
            remove(replacement);
        }
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "glove_death")
    public void keepInventoryRetainsWornGlovesAfterActualDeath(TestContext ctx) { checkDeath(ctx, true, false); }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "glove_death")
    public void keepInventoryRetainsCursedGlovesAfterActualDeath(TestContext ctx) { checkDeath(ctx, true, true); }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "glove_death")
    public void cursedGlovesVanishOnDeathWithDrops(TestContext ctx) { checkDeath(ctx, false, true); }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "glove_death")
    public void namedGlovesDropOnceWithoutKeepInventory(TestContext ctx) { checkDeath(ctx, false, false); }

    private static void checkPayment(TestContext ctx, Item item, int source, int destination) {
        var player = ctx.createMockSurvivalPlayer();
        var menu = new TetanizedBeaconScreenHandler(1, player.getInventory());
        var stack = new ItemStack(item, 5);
        stack.setCustomName(Text.literal("Reserve"));
        menu.getSlot(source).setStack(stack.copy());
        menu.onSlotClick(source, 0, SlotActionType.QUICK_MOVE, player);
        ctx.assertTrue(ItemStack.areEqual(menu.getSlot(destination).getStack(), stack.copyWithCount(1)),
                "Payment did not contain a single item");
        ctx.assertTrue(ItemStack.areEqual(menu.getSlot(source).getStack(), stack.copyWithCount(4)),
                "Shift-click moved the rest of the stack away from its original slot");
        menu.onSlotClick(destination, 0, SlotActionType.QUICK_MOVE, player);
        ctx.assertTrue(!menu.getSlot(destination).hasStack() && player.getInventory().count(item) == 5,
                "Retrieving the payment changed the total");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void beaconShiftClickKeepsSpareStarsInPlace(TestContext ctx) {
        checkPayment(ctx, ModItems.TETANIZED_WITHER_STAR, 1, TetanizedBeaconScreenHandler.STAR_SLOT);
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void beaconShiftClickKeepsSpareIngotsInHotbar(TestContext ctx) {
        checkPayment(ctx, Items.NETHERITE_INGOT, 30, 0);
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void beaconReturnsStackWhenMenuClosesWithoutASelection(TestContext ctx) {
        var player = survival(ctx);
        try {
            var menu = new TetanizedBeaconScreenHandler(1, player.getInventory());
            var spare = new ItemStack(ModItems.TETANIZED_WITHER_STAR, 4);
            spare.setCustomName(Text.literal("Stars"));
            menu.getSlot(2).setStack(spare.copy());
            menu.getSlot(32).setStack(new ItemStack(Items.NETHERITE_INGOT, 5));
            menu.onSlotClick(2, 0, SlotActionType.QUICK_MOVE, player);
            menu.onSlotClick(32, 0, SlotActionType.QUICK_MOVE, player);
            ctx.assertTrue(menu.hasStar() && menu.getSlot(0).hasStack(), "Could not place both payments");
            menu.onClosed(player);
            int stars = player.getInventory().count(ModItems.TETANIZED_WITHER_STAR);
            int ingots = player.getInventory().count(Items.NETHERITE_INGOT);
            var drops = ctx.getWorld().getEntitiesByClass(ItemEntity.class, player.getBoundingBox().expand(3),
                    entity -> entity.getStack().isOf(Items.NETHERITE_INGOT) || entity.getStack().isOf(ModItems.TETANIZED_WITHER_STAR));
            for (var drop : drops) {
                if (drop.getStack().isOf(Items.NETHERITE_INGOT)) ingots += drop.getStack().getCount();
                else stars += drop.getStack().getCount();
                drop.discard();
            }
            ctx.assertTrue(stars == 4 && ingots == 5 && !menu.hasStar() && !menu.getSlot(0).hasStack(),
                    "Interrupted payment lost or duplicated items");
        } finally {
            remove(player);
        }
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void smithingHotbarAndCursorTransfersDebitExactlyTheClaimedBatch(TestContext ctx) {
        for (int size : new int[]{1, 2, 17, 63, 64}) {
            for (var action : new SlotActionType[]{SlotActionType.PICKUP, SlotActionType.SWAP, SlotActionType.QUICK_MOVE}) {
                var player = ctx.createMockSurvivalPlayer();
                var menu = new SmithingScreenHandler(1, player.getInventory());
                menu.getSlot(1).setStack(new ItemStack(Items.ARROW, size));
                menu.getSlot(2).setStack(new ItemStack(ModItems.RUST, 3));
                menu.onSlotClick(3, 0, action, player);
                int result = player.getInventory().count(ModItems.TETANIZED_ARROW);
                if (menu.getCursorStack().isOf(ModItems.TETANIZED_ARROW)) result += menu.getCursorStack().getCount();
                ctx.assertTrue(result == size && !menu.getSlot(1).hasStack() && !menu.getSlot(3).hasStack()
                                && menu.getSlot(2).getStack().getCount() == 2,
                        "Arrow accounting failed for " + action + " on a batch of " + size);
            }
        }
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void interruptedWriterAndForgeReturnCursorAndInputs(TestContext ctx) {
        var player = survival(ctx);
        var world = ctx.getWorld();
        var position = ctx.getAbsolutePos(new BlockPos(3, 3, 3));
        var context = ScreenHandlerContext.create(world, position);
        try {
            for (boolean forge : new boolean[]{true, false}) {
                player.getInventory().clear();
                world.setBlockState(position, (forge ? DragonContent.FORGE : MedicalWorkstations.WRITER).getDefaultState());
                net.minecraft.screen.ScreenHandler menu = forge
                        ? new WitherForgingScreenHandler(1, player.getInventory(), context)
                        : new PrescriptionWriterScreenHandler(2, player.getInventory(), context);
                player.currentScreenHandler = menu;
                Item[] inputs = forge ? new Item[]{Items.END_CRYSTAL, ModItems.RUST, Items.NETHERITE_INGOT}
                        : new Item[]{Items.PAPER, Items.INK_SAC};
                Item output = forge ? DragonContent.CRYSTAL : MedicalWorkstations.PRESCRIPTION;
                for (int i = 0; i < inputs.length; i++) menu.getSlot(i).setStack(new ItemStack(inputs[i], 4));
                menu.onSlotClick(inputs.length, 0, SlotActionType.PICKUP, player);
                ctx.assertTrue(menu.getCursorStack().isOf(output) && menu.getSlot(inputs.length).hasStack(), "Expected next preview");
                world.setBlockState(position, Blocks.AIR.getDefaultState());
                ctx.assertFalse(menu.getSlot(inputs.length).canTakeItems(player), "Preview stayed usable on removal");
                player.closeHandledScreen();
                ctx.assertTrue(menu.getCursorStack().isEmpty() && player.getInventory().count(output) == 1,
                        "Close did not return exactly the paid result");
                for (var input : inputs) ctx.assertTrue(player.getInventory().count(input) == 3, "Unused material count changed");
            }
        } finally {
            remove(player);
        }
        ctx.complete();
    }

    private static int crafted(ServerPlayerEntity player, Item item) {
        return player.getStatHandler().getStat(Stats.CRAFTED.getOrCreateStat(item));
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void fullAndPartialArrowBatchesCountOnlyTransferredArrows(TestContext ctx) {
        var player = survival(ctx);
        try {
            var menu = new SmithingScreenHandler(1, player.getInventory());
            var arrow = ModItems.TETANIZED_ARROW;
            int before = crafted(player, arrow);
            menu.getSlot(1).setStack(new ItemStack(Items.ARROW, 64));
            menu.getSlot(2).setStack(new ItemStack(ModItems.RUST, 2));
            for (int i = 0; i < 36; i++) player.getInventory().setStack(i, new ItemStack(Items.STONE, 64));
            player.getInventory().setStack(0, new ItemStack(arrow, 61));
            menu.onSlotClick(3, 0, SlotActionType.QUICK_MOVE, player);
            ctx.assertTrue(menu.getSlot(1).getStack().getCount() == 61 && player.getInventory().count(arrow) == 64,
                    "Unexpected partial batch size");
            ctx.assertTrue(crafted(player, arrow) == before + 3, "Partial smithing did not credit three crafted arrows");
            menu.onSlotClick(3, 0, SlotActionType.QUICK_MOVE, player);
            ctx.assertTrue(crafted(player, arrow) == before + 3, "A full inventory awarded additional credit");
            player.getInventory().setStack(1, ItemStack.EMPTY);
            menu.onSlotClick(3, 0, SlotActionType.QUICK_MOVE, player);
            ctx.assertTrue(crafted(player, arrow) == before + 64 && player.getInventory().count(arrow) == 125
                    && !menu.getSlot(1).hasStack() && !menu.getSlot(2).hasStack(), "Last batch miscounted");
        } finally {
            remove(player);
        }
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void forgeCraftedStatsMatchResultAndIgnorePreview(TestContext ctx) {
        var player = survival(ctx);
        var position = ctx.getAbsolutePos(new BlockPos(3, 3, 3));
        ctx.getWorld().setBlockState(position, DragonContent.FORGE.getDefaultState());
        try {
            var menu = new WitherForgingScreenHandler(1, player.getInventory(), ScreenHandlerContext.create(ctx.getWorld(), position));
            int before = crafted(player, DragonContent.CRYSTAL);
            menu.getSlot(0).setStack(new ItemStack(Items.END_CRYSTAL, 3));
            menu.getSlot(1).setStack(new ItemStack(ModItems.RUST, 3));
            menu.getSlot(2).setStack(new ItemStack(Items.NETHERITE_INGOT, 3));
            ctx.assertTrue(crafted(player, DragonContent.CRYSTAL) == before, "Forge preview gave credit");
            menu.onSlotClick(3, 0, SlotActionType.PICKUP, player);
            ctx.assertTrue(crafted(player, DragonContent.CRYSTAL) == before + 1, "Ordinary forge click missing crafted stat");
            menu.onSlotClick(3, 0, SlotActionType.QUICK_MOVE, player);
            menu.onClosed(player);
            ctx.assertTrue(crafted(player, DragonContent.CRYSTAL) == before + 3
                    && player.getInventory().count(DragonContent.CRYSTAL) == 3, "Shift-click or closing miscounted forged crystals");
        } finally {
            remove(player);
        }
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void brokenWriterCannotPayOutAnOldPreview(TestContext ctx) {
        var player = survival(ctx);
        var position = ctx.getAbsolutePos(new BlockPos(3, 3, 3));
        var world = ctx.getWorld();
        world.setBlockState(position, MedicalWorkstations.WRITER.getDefaultState());
        try {
            var menu = new PrescriptionWriterScreenHandler(1, player.getInventory(), ScreenHandlerContext.create(world, position));
            menu.getSlot(0).setStack(new ItemStack(Items.PAPER, 4));
            menu.getSlot(1).setStack(new ItemStack(Items.INK_SAC, 3));
            ctx.assertTrue(menu.getSlot(2).canTakeItems(player), "Valid preview was blocked");
            world.setBlockState(position, Blocks.AIR.getDefaultState());
            menu.onSlotClick(2, 0, SlotActionType.PICKUP, player);
            ctx.assertTrue(menu.getCursorStack().isEmpty(), "Removed writer allowed an out-of-date result");
            menu.onClosed(player);
            ctx.assertTrue(player.getInventory().count(Items.PAPER) == 4 && player.getInventory().count(Items.INK_SAC) == 3
                    && player.getInventory().count(MedicalWorkstations.PRESCRIPTION) == 0, "Failed to return unspent supplies");
        } finally {
            remove(player);
        }
        ctx.complete();
    }
}
