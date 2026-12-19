package com.tetanusmod.test;

import com.tetanusmod.client.FieldGuideScreen;
import com.tetanusmod.registry.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.concurrent.CompletableFuture;

final class GraphicalFieldGuideAudit {
    private final int width, height, scale;
    private final boolean unicode;
    private final int slot;
    private CompletableFuture<?> inventoryUpdate;
    private ItemStack originalStack;
    private int ticks, phase, phaseTicks;

    GraphicalFieldGuideAudit(MinecraftClient client) {
        var window = client.getWindow();
        width = window.getWidth();
        height = window.getHeight();
        scale = client.options.getGuiScale().getValue();
        unicode = client.options.getForceUnicodeFont().getValue();
        slot = client.player.getInventory().selectedSlot;
        client.options.getForceUnicodeFont().setValue(false);
        window.setWindowedSize(960, 720);
        inventoryUpdate = setGuide(client);
    }

    boolean tick(MinecraftClient client) {
        require(++ticks < 600, "Field Guide audit timed out at phase " + phase);
        phaseTicks++;
        if (inventoryUpdate.isCompletedExceptionally()) inventoryUpdate.join();
        switch (phase) {
            case 0 -> {
                var window = client.getWindow();
                if (!inventoryUpdate.isDone() || window.getWidth() != 960 || window.getHeight() != 720
                        || window.getFramebufferWidth() != 960 || window.getFramebufferHeight() != 720
                        || !client.player.getMainHandStack().isOf(ModItems.FIELD_GUIDE)) return false;
                client.options.getGuiScale().setValue(3);
                client.onResolutionChanged();
                require(window.getScaledWidth() == 320 && window.getScaledHeight() == 240,
                        "Minimum viewport was not active. Actual " + window.getScaledWidth()
                                + " by " + window.getScaledHeight() + " at scale " + window.getScaleFactor());
                require(client.interactionManager.interactItem(client.player, Hand.MAIN_HAND).isAccepted(),
                        "Using the guide in the main hand failed");
                next(1);
            }
            case 1 -> {
                if (phaseTicks < 6) return false;
                FieldGuideScreen guide = guide(client);
                List<ButtonWidget> controls = controls(guide);
                require(controls.size() == 13, "Guide controls are missing");
                for (var button : controls) {
                    require(button.getX() >= 0 && button.getY() >= 0
                                    && button.getX() + button.getWidth() <= guide.width
                                    && button.getY() + button.getHeight() <= guide.height,
                            "Guide button clipped at 320 by 240: " + button.getMessage().getString());
                }
                var crafting = controls.get(4);
                require(guide.mouseClicked(crafting.getX() + 5, crafting.getY() + 5, GLFW.GLFW_MOUSE_BUTTON_LEFT),
                        "Crafting chapter was not clickable");
                require(guide.body().getString().contains("Prescription Writer"), "Click selected the wrong chapter");
                next(2);
            }
            case 2 -> {
                if (phaseTicks < 6) return false;
                FieldGuideScreen guide = guide(client);
                var controls = controls(guide);
                require(!controls.get(11).active && controls.get(12).active, "Page controls misreported the first page");
                capture(client, "guide-320x240-start");
                require(guide.keyPressed(GLFW.GLFW_KEY_PAGE_DOWN, 0, 0) && readScroll(guide) > 0,
                        "Page Down did not move the guide");
                require(guide.keyPressed(GLFW.GLFW_KEY_END, 0, 0), "End did not select the last page");
                next(3);
            }
            case 3 -> {
                if (phaseTicks < 6) return false;
                FieldGuideScreen guide = guide(client);
                var controls = controls(guide);
                require(controls.get(11).active && !controls.get(12).active, "Page controls misreported the last page");
                int last = readScroll(guide);
                require(last > 0, "Long chapter did not scroll");
                capture(client, "guide-320x240-end");
                var previous = controls.get(11);
                require(guide.mouseClicked(previous.getX() + 5, previous.getY() + 5, GLFW.GLFW_MOUSE_BUTTON_LEFT)
                        && readScroll(guide) < last, "Previous page button did not go back");
                require(guide.keyPressed(GLFW.GLFW_KEY_HOME, 0, 0) && readScroll(guide) == 0, "Home did not reset the page");
                require(guide.mouseScrolled(210, 110, -1) && readScroll(guide) == 3, "Wheel did not scroll the text");
                guide.mouseScrolled(25, 110, -1);
                require(readScroll(guide) == 3, "Scrolling over the chapter list moved the text");
                client.options.getGuiScale().setValue(2);
                client.options.getForceUnicodeFont().setValue(true);
                client.onResolutionChanged();
                next(4);
            }
            case 4 -> {
                if (phaseTicks < 6) return false;
                FieldGuideScreen guide = guide(client);
                require(guide.width == 480 && guide.height == 360 && readScroll(guide) == 3,
                        "Resizing lost the page or opened the wrong viewport");
                require(guide.body().getString().contains("Prescription Writer"), "Resizing lost the selected chapter");
                capture(client, "guide-480x360-unicode");
                require(guide.keyPressed(GLFW.GLFW_KEY_ESCAPE, 0, 0) && client.currentScreen == null,
                        "Escape did not close the guide");
                client.options.getGuiScale().setValue(scale);
                client.options.getForceUnicodeFont().setValue(unicode);
                client.getWindow().setWindowedSize(width, height);
                client.onResolutionChanged();
                inventoryUpdate = restoreInventory(client);
                next(5);
            }
            case 5 -> {
                return inventoryUpdate.isDone() && client.getWindow().getWidth() == width
                        && client.getWindow().getHeight() == height
                        && ItemStack.areEqual(client.player.getInventory().getStack(slot), originalStack);
            }
            default -> throw new IllegalStateException("Unknown Field Guide audit phase " + phase);
        }
        return false;
    }

    private CompletableFuture<Void> setGuide(MinecraftClient client) {
        var result = new CompletableFuture<Void>();
        var id = client.player.getUuid();
        var server = client.getServer();
        server.execute(() -> {
            try {
                var player = server.getPlayerManager().getPlayer(id);
                originalStack = player.getInventory().getStack(slot).copy();
                player.getInventory().setStack(slot, new ItemStack(ModItems.FIELD_GUIDE));
                player.playerScreenHandler.sendContentUpdates();
                result.complete(null);
            } catch (RuntimeException failure) {
                result.completeExceptionally(failure);
            }
        });
        return result;
    }

    private CompletableFuture<Void> restoreInventory(MinecraftClient client) {
        var id = client.player.getUuid();
        var server = client.getServer();
        return server.submit(() -> {
            var player = server.getPlayerManager().getPlayer(id);
            player.getInventory().setStack(slot, originalStack);
            player.playerScreenHandler.sendContentUpdates();
        });
    }

    private static FieldGuideScreen guide(MinecraftClient client) {
        if (client.currentScreen instanceof FieldGuideScreen screen) return screen;
        throw new IllegalStateException("The held guide did not open its native screen");
    }

    private static List<ButtonWidget> controls(FieldGuideScreen guide) {
        return guide.children().stream().filter(ButtonWidget.class::isInstance).map(ButtonWidget.class::cast).toList();
    }

    private static int readScroll(FieldGuideScreen guide) {
        try {
            var field = FieldGuideScreen.class.getDeclaredField("scroll");
            field.setAccessible(true);
            return field.getInt(guide);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the guide's scroll position", failure);
        }
    }

    private static void capture(MinecraftClient client, String name) {
        ScreenshotRecorder.saveScreenshot(client.runDirectory, "quality-" + name + ".png",
                client.getFramebuffer(), message -> {});
    }

    private void next(int value) {
        phase = value;
        phaseTicks = 0;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
