package com.tetanusmod.mixin;

import com.tetanusmod.expansion.GloveInventory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetworkThreadUtils;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class GloveClientNetworkMixin {
    @Shadow @Final private MinecraftClient client;

    @Inject(method = "onScreenHandlerSlotUpdate", at = @At("HEAD"), cancellable = true)
    private void rustruin$updateGloveSlot(ScreenHandlerSlotUpdateS2CPacket packet, CallbackInfo ci) {
        if (packet.getSyncId() != 0 || packet.getSlot() <= net.minecraft.screen.PlayerScreenHandler.OFFHAND_ID) return;
        NetworkThreadUtils.forceMainThread(packet, (ClientPlayNetworkHandler) (Object) this, client);
        if (client.player == null || packet.getSlot() != GloveInventory.slotId(client.player)) return;
        // The Creative catalog filters ordinary inventory updates and has its own slot indices.
        client.player.playerScreenHandler.setStackInSlot(packet.getSlot(), packet.getRevision(), packet.getItemStack());
        rustruin$rememberServerStack(packet.getSlot(), packet.getItemStack());
        ci.cancel();
    }

    @Inject(method = "onInventory", at = @At("TAIL"))
    private void rustruin$rememberFullInventory(InventoryS2CPacket packet, CallbackInfo ci) {
        if (packet.getSyncId() != 0 || client.player == null) return;
        int slot = GloveInventory.slotId(client.player);
        if (slot >= 0 && slot < packet.getContents().size()) {
            rustruin$rememberServerStack(slot, packet.getContents().get(slot));
        }
    }

    private void rustruin$rememberServerStack(int slot, ItemStack stack) {
        // Creative sends a slot edit only when it differs from the listener's last known stack.
        ((GloveScreenHandlerAccessor) client.player.playerScreenHandler).rustruin$trackedStacks()
                .set(slot, stack.copy());
    }
}
