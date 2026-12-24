package com.tetanusmod.mixin;

import com.tetanusmod.client.GloveSlotFrame;
import com.tetanusmod.expansion.GloveInventory;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.AbstractInventoryScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.item.ItemGroup;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeInventoryScreen.class)
public abstract class CreativeGloveScreenMixin extends AbstractInventoryScreen<CreativeInventoryScreen.CreativeScreenHandler> {
    protected CreativeGloveScreenMixin() { super(null, null, Text.empty()); }
    @Shadow public abstract boolean isInventoryTabSelected();
    @Shadow private int getTabX(ItemGroup group) { throw new AssertionError(); }
    @Shadow private int getTabY(ItemGroup group) { throw new AssertionError(); }

    @Inject(method="setSelectedTab", at=@At("TAIL"))
    private void placeGloves(ItemGroup group, CallbackInfo ci) {
        if (group.getType() != ItemGroup.Type.INVENTORY || client.player == null) return;
        // Only the Inventory tab wraps player slots. The same index in the catalog is a hotbar slot.
        int id = GloveInventory.slotId(client.player);
        if (id < 0 || id >= handler.slots.size()) return;
        var wrapper = (SlotPositionAccessor) handler.getSlot(id);
        wrapper.rustruin$x(136);
        wrapper.rustruin$y(20);
    }

    @Inject(method="drawBackground", at=@At("TAIL"))
    private void frame(DrawContext context, float delta, int mouseX, int mouseY, CallbackInfo ci) {
        if (!isInventoryTabSelected() || client.player == null) return;
        GloveSlotFrame.draw(context, x + 135, y + 19, ((GloveInventory)client.player).rustruin$gloves().isEmpty());
    }

    // Show the equipped pair on the existing Inventory button without adding a second editable slot.
    @Inject(method="renderTabIcon", at=@At("TAIL"))
    private void rustruin$gloveBadge(DrawContext context, ItemGroup group, CallbackInfo ci) {
        if (group.getType() != ItemGroup.Type.INVENTORY || isInventoryTabSelected() || client.player == null) return;
        var stack = ((GloveInventory)client.player).rustruin$gloves().getStack(0);
        if (stack.isEmpty()) return;
        var matrices = context.getMatrices();
        matrices.push();
        matrices.translate(x + getTabX(group) + 12, y + getTabY(group) + 11, 200);
        matrices.scale(0.75F, 0.75F, 1);
        context.drawItem(stack, 0, 0);
        context.drawItemInSlot(textRenderer, stack, 0, 0);
        matrices.pop();
    }
}
