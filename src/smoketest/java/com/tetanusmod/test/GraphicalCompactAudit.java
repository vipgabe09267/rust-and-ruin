package com.tetanusmod.test;

import com.tetanusmod.client.ClinicNoticeBoardScreen;
import com.tetanusmod.expansion.MedicCases;
import com.tetanusmod.expansion.MedicTradeOffers;
import com.tetanusmod.expansion.MedicVillage;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import com.tetanusmod.medical.ClinicNoticeBoardScreenHandler;
import com.tetanusmod.medical.MedicalWorkstations;
import com.tetanusmod.registry.ModBrewing;
import com.tetanusmod.registry.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.navigation.GuiNavigationType;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtil;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import org.lwjgl.glfw.GLFW;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/** Connected inventory and case selection with the smallest supported GUI and both fonts. */
final class GraphicalCompactAudit {
    private final List<String> failures = new ArrayList<>();
    private final BlockPos board = new BlockPos(2, 4, 2);
    private int phase, ticks, width, height, scale;
    private boolean unicode;
    private CompletableFuture<Void> action;

    boolean tick(MinecraftClient client) {
        if (++ticks > 500) throw new IllegalStateException("Compact GUI timeout at phase " + phase);
        if (action != null) {
            if (!action.isDone()) return false;
            action.join();
            action = null;
        }
        var window = client.getWindow();
        switch (phase) {
            case 0 -> {
                if (client.currentScreen != null || client.player.age < 30) return false;
                width = window.getWidth();
                height = window.getHeight();
                scale = client.options.getGuiScale().getValue();
                unicode = client.options.getForceUnicodeFont().getValue();
                client.options.getForceUnicodeFont().setValue(false);
                window.setWindowedSize(960, 720);
                server(client, player -> {
                    player.changeGameMode(GameMode.SURVIVAL);
                    player.getInventory().clear();
                    player.setNoGravity(true);
                    player.teleport(player.getServerWorld(), 2.5, 4, 0.5, 0, 0);
                    player.getServerWorld().setBlockState(board, MedicalWorkstations.BOARD.getDefaultState());
                    var brush = new ItemStack(ModItems.WIRE_BRUSH);
                    brush.setDamage(brush.getMaxDamage() - 7);
                    player.getInventory().setStack(0, brush);
                    player.setStackInHand(Hand.OFF_HAND, new ItemStack(ModItems.RUSTED_NAIL, 64));
                    player.playerScreenHandler.sendContentUpdates();
                });
                next();
            }
            case 1 -> {
                if (window.getWidth() != 960 || window.getHeight() != 720 || client.interactionManager.hasCreativeInventory()
                        || !client.player.getInventory().getStack(0).isOf(ModItems.WIRE_BRUSH) || ticks < 10) return false;
                client.options.getGuiScale().setValue(3);
                client.onResolutionChanged();
                client.player.getInventory().selectedSlot = 0;
                client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
                next();
            }
            case 2 -> {
                if (ticks < 15) return false;
                require(client.player.getOffHandStack().getCount() == 64 && client.player.getOffHandStack().isOf(ModItems.RUSTED_NAIL)
                        && client.player.getMainHandStack().getDamage() == ModItems.WIRE_BRUSH.getMaxDamage() - 7,
                        "Insufficient durability changed the stack or brush");
                checkMessage(client, "brush_worn", 64, 7);
                capture(client, "short-brush");
                client.setScreen(new InventoryScreen(client.player));
                next();
            }
            case 3, 5 -> {
                if (ticks < 12) return false;
                require(window.getScaledWidth() == 320 && window.getScaledHeight() == 240, "Expected a 320 by 240 GUI");
                measure(client);
                require(client.currentScreen instanceof InventoryScreen, "Native inventory was closed");
                var slot = client.player.playerScreenHandler.getSlot(36);
                point(client, (320 - 176) / 2 + slot.x + 7, (240 - 166) / 2 + slot.y + 7);
                next();
            }
            case 4 -> {
                if (ticks < 12) return false;
                capture(client, "brush");
                client.options.getGuiScale().setValue(2);
                client.options.getForceUnicodeFont().setValue(true);
                window.setWindowedSize(640, 480);
                next();
            }
            case 6 -> {
                if (ticks < 12) return false;
                capture(client, "brush-unicode");
                client.player.closeHandledScreen();
                server(client, player -> {
                    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.HONEYCOMB, 3));
                    player.setStackInHand(Hand.OFF_HAND, new ItemStack(ModItems.NAIL, 12));
                    player.playerScreenHandler.sendContentUpdates();
                });
                next();
            }
            case 7 -> {
                if (ticks < 10 || !client.player.getMainHandStack().isOf(Items.HONEYCOMB)) return false;
                client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
                next();
            }
            case 8 -> {
                if (ticks < 12) return false;
                checkMessage(client, "short_wax", 12, 3);
                require(client.player.getMainHandStack().getCount() == 3 && client.player.getOffHandStack().getCount() == 12
                        && com.tetanusmod.rust.RustCoating.remaining(client.player.getOffHandStack()) == 0, "Short coating used materials");
                capture(client, "short-wax");
                next();
            }
            case 9 -> {
                if (ticks < 8) return false;
                server(client, this::openBoard);
                next();
            }
            case 10 -> {
                if (!(client.currentScreen instanceof ClinicNoticeBoardScreen screen) || ticks < 15) return false;
                require(screen.width == 320 && screen.height == 240, "Board opened at wrong GUI scale");
                point(client, 2, 2);
                var controls = screen.children().stream().filter(ButtonWidget.class::isInstance).map(ButtonWidget.class::cast).toList();
                require(controls.size() == 6, "Case files missing");
                for (var control : controls) {
                    require(control.active && control.getX() >= 0 && control.getY() >= 0
                            && control.getX() + control.getWidth() <= screen.width
                            && control.getY() + control.getHeight() <= screen.height, "Case button unavailable or clipped");
                }
                var resting = controls.get(2);
                point(client, resting.getX() + 8, resting.getY() + 9);
                client.setNavigationType(GuiNavigationType.MOUSE);
                require(preview(screen, resting) == 2, "Hovering did not show Herd Checkup");
                client.setNavigationType(GuiNavigationType.KEYBOARD_TAB);
                screen.keyPressed(GLFW.GLFW_KEY_TAB, 0, 0);
                require(screen.getFocused() instanceof ButtonWidget, "Tab did not select a case");
                client.setNavigationType(GuiNavigationType.KEYBOARD_ARROW);
                screen.keyPressed(GLFW.GLFW_KEY_RIGHT, 0, 0);
                var focused = ((ButtonWidget) screen.getFocused()).getMessage().getString();
                require(focused.equals(MedicCases.CaseFile.CAMP_RATIONS.title().getString()), "Right selected the wrong case: " + focused);
                require(preview(screen, resting) == ClinicNoticeBoardScreenHandler.CASES.indexOf(MedicCases.CaseFile.CAMP_RATIONS),
                        "A resting pointer overrode the keyboard case preview");
                screen.mouseMoved(resting.getX() + 9, resting.getY() + 8);
                require(preview(screen, resting) == 2, "Moving the mouse did not restore the hovered preview");
                screen.keyPressed(GLFW.GLFW_KEY_LEFT, 0, 0);
                screen.keyPressed(GLFW.GLFW_KEY_RIGHT, 0, 0);
                next();
            }
            case 11 -> {
                if (ticks < 15) return false;
                capture(client, "case-preview");
                client.currentScreen.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0);
                next();
            }
            case 12 -> {
                if (!(client.currentScreen instanceof ClinicNoticeBoardScreen screen) || ticks < 15
                        || screen.getScreenHandler().selection() != ClinicNoticeBoardScreenHandler.CASES.indexOf(MedicCases.CaseFile.CAMP_RATIONS))
                    return false;
                require(screen.children().stream().noneMatch(node -> node instanceof ButtonWidget button && button.active),
                        "A second case was selectable");
                checkProgress(screen, 0, 6);
                capture(client, "case-accepted");
                client.player.closeHandledScreen();
                next();
            }
            case 13 -> {
                if (ticks < 10) return false;
                server(client, player -> {
                    deliver(player, Items.GLOW_BERRIES, 2);
                    openBoard(player);
                });
                next();
            }
            case 14 -> {
                if (!(client.currentScreen instanceof ClinicNoticeBoardScreen screen) || ticks < 15) return false;
                checkProgress(screen, 0, 4);
                capture(client, "case-partial");
                server(client, player -> deliver(player, Items.GLOW_BERRIES, 4));
                next();
            }
            case 15 -> {
                if (!(client.currentScreen instanceof ClinicNoticeBoardScreen screen) || ticks < 15) return false;
                checkProgress(screen, 1, 6);
                capture(client, "case-next-step");
                server(client, player -> deliver(player, Items.BAKED_POTATO, 6));
                next();
            }
            case 16 -> {
                if (!(client.currentScreen instanceof ClinicNoticeBoardScreen screen) || ticks < 15) return false;
                require(screen.getScreenHandler().selection() == ClinicNoticeBoardScreenHandler.COMPLETED_TODAY
                        && screen.getScreenHandler().progress() == null, "Completed case retained an objective");
                server(client, player -> require(player.getInventory().count(Items.EMERALD) == 3
                        && player.getInventory().count(Items.LANTERN) == 2, "Wrong case rewards"));
                capture(client, "case-complete");
                client.player.closeHandledScreen();
                client.setNavigationType(GuiNavigationType.MOUSE);
                client.options.getForceUnicodeFont().setValue(unicode);
                client.options.getGuiScale().setValue(scale);
                window.setWindowedSize(width, height);
                client.onResolutionChanged();
                next();
            }
            case 17 -> {
                if (ticks < 15 || window.getWidth() != width || window.getHeight() != height) return false;
                require(failures.isEmpty(), "Tooltip overflow at minimum GUI: " + failures);
                return true;
            }
            default -> throw new IllegalStateException("Unknown compact GUI phase");
        }
        return false;
    }

    private static int preview(ClinicNoticeBoardScreen screen, ButtonWidget hovered) {
        try {
            var method = ClinicNoticeBoardScreen.class.getDeclaredMethod("previewAt", int.class, int.class);
            method.setAccessible(true);
            return (int) method.invoke(screen, hovered.getX() + 8, hovered.getY() + 9);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }

    private void openBoard(ServerPlayerEntity player) {
        var world = player.getServerWorld();
        var hit = new BlockHitResult(Vec3d.ofCenter(board), Direction.NORTH, board, false);
        world.getBlockState(board).onUse(world, player, Hand.MAIN_HAND, hit);
    }

    private static void deliver(ServerPlayerEntity player, Item item, int amount) {
        var medic = EntityType.VILLAGER.create(player.getServerWorld());
        medic.setPosition(player.getPos());
        medic.setVillagerData(medic.getVillagerData().withProfession(MedicVillage.MEDIC));
        MedicTradeOffers.markField(medic);
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(item, amount));
        player.setSneaking(true);
        try {
            UseEntityCallback.EVENT.invoker().interact(player, player.getWorld(), Hand.MAIN_HAND, medic, null);
        } finally {
            player.setSneaking(false);
            medic.discard();
        }
    }

    private static void checkProgress(ClinicNoticeBoardScreen screen, int step, int count) {
        var progress = screen.getScreenHandler().progress();
        require(progress != null && progress.step() == step && progress.remaining() == count,
                "Wrong objective, expected step " + step + " with " + count + " remaining, got " + progress);
    }

    private static void checkMessage(MinecraftClient client, String key, int needed, int have) {
        try {
            var field = net.minecraft.client.gui.hud.InGameHud.class.getDeclaredField("overlayMessage");
            field.setAccessible(true);
            var message = (Text) field.get(client.inGameHud);
            var expected = Text.translatable("message.tetanusmod." + key, needed, have);
            require(message != null && message.getString().equals(expected.getString())
                    && client.textRenderer.getWidth(message) <= 304, "Missing or clipped feedback for " + key + " got " + message);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }

    private static void checkCaseText(MinecraftClient client) {
        String key = "gui.tetanusmod.notice_board.";
        var font = client.textRenderer;
        require(font.getWidth(Text.translatable(key + "completed")) <= 256, "Completion message clipped");
        require(font.wrapLines(Text.translatable(key + "help"), 256).size() <= 5, "Instructions clipped");
        for (var file : ClinicNoticeBoardScreenHandler.CASES) {
            require(font.getWidth(file.payout()) <= 256, "Reward clipped for " + file);
            require(font.wrapLines(file.preview(), 256).size() <= 3, "Preview clipped for " + file);
            require(font.getWidth(file.title()) <= 116, "Title clipped for " + file);
            int label = font.getWidth(Text.translatable(key + "active", file.title()));
            require(label + font.getWidth(Text.translatable(key + "report")) <= 250, "Report heading overlapped for " + file);
            var report = Text.translatable(key + (file.isField() ? "visit_field" : "visit_village"));
            require(font.wrapLines(report, 256).size() <= 3, "Hand-in instructions clipped for " + file);
            for (int index = 0; index < file.steps().size(); index++) {
                var step = file.steps().get(index);
                var status = Text.translatable(key + "step", index + 1, file.steps().size());
                require(label + font.getWidth(status) <= 250, "Step heading overlapped for " + file);
                for (int left = 1; left <= step.amount(); left++) {
                    var details = file.describe(index, left).copy();
                    if (step.delivery() != null) details.append("\n").append(report);
                    require(font.wrapLines(details, 256).size() <= 3, "Objective clipped for " + file + " at " + left);
                }
            }
        }
    }

    private void measure(MinecraftClient client) {
        var stacks = new ArrayList<ItemStack>();
        for (var item : Registries.ITEM) {
            if (Registries.ITEM.getId(item).getNamespace().equals("tetanusmod")) stacks.add(new ItemStack(item));
        }
        for (var item : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION)) {
            for (var potion : List.of(ModBrewing.TETANUS, ModBrewing.SALMONELLA, ModBrewing.RABIES, ModBrewing.LOCKJAW)) {
                stacks.add(PotionUtil.setPotion(new ItemStack(item), potion));
            }
        }
        checkCaseText(client);
        int widest = 0;
        for (var stack : stacks) {
            for (Text line : stack.getTooltip(client.player, TooltipContext.BASIC)) {
                int pixels = client.textRenderer.getWidth(line);
                widest = Math.max(pixels, widest);
                if (pixels > client.getWindow().getScaledWidth() - 16) failures.add(stack.getName().getString() + " " + pixels + "px");
            }
        }
        LoggerFactory.getLogger("tetanusmod").info("COMPACT_TOOLTIPS unicode={} stacks={} maxWidth={} overflow={}",
                client.options.getForceUnicodeFont().getValue(), stacks.size(), widest, failures);
    }

    private void server(MinecraftClient client, Consumer<ServerPlayerEntity> task) {
        var server = client.getServer();
        var id = client.player.getUuid();
        action = server.submit(() -> task.accept(server.getPlayerManager().getPlayer(id)));
    }

    private static void point(MinecraftClient client, int x, int y) {
        var window = client.getWindow();
        double scale = window.getScaleFactor();
        GLFW.glfwSetCursorPos(window.getHandle(), x * scale, y * scale);
        try {
            var callback = net.minecraft.client.Mouse.class.getDeclaredMethod("onCursorPos", long.class, double.class, double.class);
            callback.setAccessible(true);
            callback.invoke(client.mouse, window.getHandle(), x * scale, y * scale);
        } catch (ReflectiveOperationException problem) {
            throw new IllegalStateException(problem);
        }
    }

    private void next() { phase++; ticks = 0; }

    private static void capture(MinecraftClient client, String name) {
        ScreenshotRecorder.saveScreenshot(client.runDirectory, "compact-" + name + ".png", client.getFramebuffer(), message -> {});
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
