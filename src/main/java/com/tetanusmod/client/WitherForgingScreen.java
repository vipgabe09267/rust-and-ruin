package com.tetanusmod.client;

import com.tetanusmod.dragon.CrystalForgingRecipe;
import com.tetanusmod.dragon.DragonContent;
import com.tetanusmod.dragon.WitherForgingScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.List;

public final class WitherForgingScreen extends HandledScreen<WitherForgingScreenHandler> {
    private final List<ItemStack> recipe = List.of(
            new ItemStack(CrystalForgingRecipe.requiredInput(0)),
            new ItemStack(CrystalForgingRecipe.requiredInput(1)),
            new ItemStack(CrystalForgingRecipe.requiredInput(2)),
            new ItemStack(DragonContent.CRYSTAL));

    public WitherForgingScreen(WitherForgingScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        backgroundWidth = 176;
        backgroundHeight = 166;
        titleY = 6;
        playerInventoryTitleY = 72;
    }

    @Override
    protected void drawBackground(DrawContext draw, float delta, int mouseX, int mouseY) {
        draw.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFF202329);
        draw.drawBorder(x, y, backgroundWidth, backgroundHeight, 0xFF8B959B);
        draw.fill(x + 5, y + 19, x + 171, y + 67, 0xFF34313B);
        for (var slot : handler.slots) {
            int left = x + slot.x;
            int top = y + slot.y;
            draw.fill(left - 1, top - 1, left + 17, top + 17, 0xFF12151A);
            draw.fill(left, top, left + 16, top + 16, 0xFF555B61);
            draw.fill(left, top, left + 16, top + 1, 0xFF8C949A);
        }
        for (int index = 0; index < recipe.size(); index++) {
            var slot = handler.getSlot(index);
            if (!slot.hasStack()) {
                int left = x + slot.x;
                int top = y + slot.y;
                draw.drawItem(recipe.get(index), left, top);
                draw.getMatrices().push();
                draw.getMatrices().translate(0, 0, 200);
                draw.fill(left, top, left + 16, top + 16, 0x90555B61);
                draw.getMatrices().pop();
            }
        }
        draw.drawText(textRenderer, "+", x + 44, y + 41, 0xFFDDB47B, false);
        draw.drawText(textRenderer, "+", x + 82, y + 41, 0xFFDDB47B, false);
        draw.drawText(textRenderer, "→", x + 120, y + 41, 0xFFDDB47B, false);
    }

    @Override
    protected void drawForeground(DrawContext draw, int mouseX, int mouseY) {
        draw.drawText(textRenderer, title, titleX, titleY, 0xFFE1DFD7, false);
        draw.drawText(textRenderer, Text.translatable("gui.tetanusmod.forge.ingredients"), 10, 23, 0xFFE7C89D, false);
        draw.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, 0xFFE1DFD7, false);
    }

    @Override
    public void render(DrawContext draw, int mouseX, int mouseY, float delta) {
        renderBackground(draw);
        super.render(draw, mouseX, mouseY, delta);
        if (focusedSlot != null && !focusedSlot.hasStack() && handler.getCursorStack().isEmpty()
                && focusedSlot.id < recipe.size()) {
            draw.drawTooltip(textRenderer, recipe.get(focusedSlot.id).getName(), mouseX, mouseY);
        } else {
            drawMouseoverTooltip(draw, mouseX, mouseY);
        }
    }
}
