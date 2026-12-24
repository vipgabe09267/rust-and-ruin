package com.tetanusmod.test;

import com.tetanusmod.expansion.GloveInventory;
import com.tetanusmod.registry.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.GameMode;

import java.util.function.Consumer;

final class GraphicalGloveInventoryAudit {
    private static final int DAMAGE = 17;
    private int phase;
    private int ticks;
    private ItemStack original;
    private GameMode originalMode;
    private volatile boolean serverReady;
    private volatile Throwable failure;

    boolean tick(MinecraftClient client) throws ReflectiveOperationException {
        if (failure != null) throw new IllegalStateException("Glove inventory server fixture failed", failure);
        if (++ticks > 500) throw new IllegalStateException("Glove inventory probe timed out at phase " + phase);

        switch (phase) {
            case 0 -> {
                // Wait for the join screen to close before inspecting the player's inventory.
                if (client.currentScreen != null || client.player.age < 30) return false;
                server(client, player -> {
                    original = player.playerScreenHandler.getSlot(GloveInventory.slotId(player)).getStack().copy();
                    originalMode = player.interactionManager.getGameMode();
                    if (player.currentScreenHandler != player.playerScreenHandler) player.closeHandledScreen();
                    player.changeGameMode(GameMode.CREATIVE);
                    player.playerScreenHandler.getSlot(GloveInventory.slotId(player)).setStack(ItemStack.EMPTY);
                    player.playerScreenHandler.sendContentUpdates();
                });
                next();
            }
            case 1 -> {
                if (!serverReady || !client.interactionManager.hasCreativeInventory()) return false;
                client.setScreen(new InventoryScreen(client.player));
                next();
            }
            case 2 -> {
                if (!(client.currentScreen instanceof CreativeInventoryScreen screen)) return false;
                select(screen, ItemGroup.Type.CATEGORY);
                require(!screen.isInventoryTabSelected(), "The Creative catalog was not open");
                server(client, player -> {
                    var gloves = new ItemStack(ModItems.PROTECTIVE_GLOVES);
                    gloves.setDamage(DAMAGE);
                    player.playerScreenHandler.getSlot(GloveInventory.slotId(player)).setStack(gloves);
                    player.playerScreenHandler.sendContentUpdates();
                });
                next();
            }
            case 3 -> {
                if (!serverReady || !receivedGloves(client)) return false;
                var screen = (CreativeInventoryScreen) client.currentScreen;
                capture(client, "catalog");
                int x = (screen.width - 195) / 2 + 182;
                int y = (screen.height - 136) / 2 + 148;
                screen.mouseClicked(x, y, 0);
                screen.mouseReleased(x, y, 0);
                require(screen.isInventoryTabSelected(), "Glove badge did not open the normal inventory tab");
                var slot = screen.getScreenHandler().getSlot(GloveInventory.slotId(client.player));
                require(equipped(slot), "A native glove update was lost while the Creative catalog was open");
                next();
            }
            case 4 -> {
                if (ticks < 8) return false;
                var screen = (CreativeInventoryScreen) client.currentScreen;
                var slot = screen.getScreenHandler().getSlot(GloveInventory.slotId(client.player));
                capture(client, "creative");
                click(screen, slot);
                require(slot.getStack().isEmpty(), "Creative gloves could not be picked up");
                next();
            }
            case 5 -> {
                if (ticks < 8) return false;
                server(client, player -> require(player.playerScreenHandler.getSlot(GloveInventory.slotId(player)).getStack().isEmpty(),
                        "Removing the gloves in Creative did not update the server"));
                next();
            }
            case 6 -> {
                if (!serverReady) return false;
                var screen = (CreativeInventoryScreen) client.currentScreen;
                var slot = screen.getScreenHandler().getSlot(GloveInventory.slotId(client.player));
                click(screen, slot);
                require(equipped(slot), "Creative gloves could not be put back");
                next();
            }
            case 7 -> {
                if (ticks < 8) return false;
                server(client, player -> {
                    require(equipped(player.playerScreenHandler.getSlot(GloveInventory.slotId(player))),
                            "Re-equipping gloves in Creative did not update the server");
                    player.changeGameMode(GameMode.SURVIVAL);
                });
                next();
            }
            case 8 -> {
                if (!serverReady || client.interactionManager.hasCreativeInventory()) return false;
                client.setScreen(new InventoryScreen(client.player));
                next();
            }
            case 9 -> {
                if (!(client.currentScreen instanceof InventoryScreen screen) || ticks < 8) return false;
                capture(client, "survival");
                require(equipped(screen.getScreenHandler().getSlot(GloveInventory.slotId(client.player))),
                        "The equipped gloves or their durability changed in Survival");
                // Simulate a lost client slot update. The server still has the original pair.
                client.player.playerScreenHandler.getSlot(GloveInventory.slotId(client.player)).setStack(ItemStack.EMPTY);
                server(client, player -> player.changeGameMode(GameMode.CREATIVE));
                next();
            }
            case 10 -> {
                if (!serverReady || !client.interactionManager.hasCreativeInventory() || !receivedGloves(client)) return false;
                if (!(client.currentScreen instanceof CreativeInventoryScreen screen)) {
                    client.setScreen(new InventoryScreen(client.player));
                    return false;
                }
                select(screen, ItemGroup.Type.INVENTORY);
                require(equipped(screen.getScreenHandler().getSlot(GloveInventory.slotId(client.player))),
                        "The equipped gloves changed after returning to Creative");
                client.player.closeHandledScreen();
                server(client, player -> {
                    player.playerScreenHandler.getSlot(GloveInventory.slotId(player)).setStack(original);
                    player.changeGameMode(originalMode);
                    player.playerScreenHandler.sendContentUpdates();
                });
                next();
            }
            case 11 -> { return serverReady; }
            default -> throw new IllegalStateException("Invalid glove inventory probe phase");
        }
        return false;
    }

    private void capture(MinecraftClient client, String mode) {
        ScreenshotRecorder.saveScreenshot(client.runDirectory, "glove-inventory-" + mode + ".png",
                client.getFramebuffer(), message -> {});
    }

    private boolean receivedGloves(MinecraftClient client) {
        // Server task completion can precede packet delivery by several client ticks.
        if (equipped(client.player.playerScreenHandler.getSlot(GloveInventory.slotId(client.player)))) return true;
        require(ticks < 100, "Timed out waiting for the server glove stack in phase " + phase);
        return false;
    }

    private boolean equipped(Slot slot) {
        return slot.getStack().isOf(ModItems.PROTECTIVE_GLOVES) && slot.getStack().getDamage() == DAMAGE;
    }

    private void next() {
        phase++;
        ticks = 0;
    }

    private void select(CreativeInventoryScreen screen, ItemGroup.Type type) throws ReflectiveOperationException {
        var method = CreativeInventoryScreen.class.getDeclaredMethod("setSelectedTab", ItemGroup.class);
        method.setAccessible(true);
        var tab = ItemGroups.getGroups().stream().filter(group -> group.getType() == type && group.shouldDisplay())
                .findFirst().orElseThrow();
        method.invoke(screen, tab);
    }

    private void click(CreativeInventoryScreen screen, Slot slot) throws ReflectiveOperationException {
        var method = CreativeInventoryScreen.class.getDeclaredMethod("onMouseClick", Slot.class, int.class,
                int.class, SlotActionType.class);
        method.setAccessible(true);
        method.invoke(screen, slot, slot.id, 0, SlotActionType.PICKUP);
    }

    private void server(MinecraftClient client, Consumer<ServerPlayerEntity> action) {
        serverReady = false;
        var server = client.getServer();
        server.execute(() -> {
            try {
                action.accept(server.getPlayerManager().getPlayerList().get(0));
                serverReady = true;
            } catch (Throwable error) {
                failure = error;
            }
        });
    }

    private static void require(boolean condition, String error) {
        if (!condition) throw new IllegalStateException(error);
    }
}
