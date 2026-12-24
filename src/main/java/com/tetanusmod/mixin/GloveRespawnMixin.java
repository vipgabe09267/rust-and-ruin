package com.tetanusmod.mixin;

import com.tetanusmod.expansion.GloveInventory;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerEntity.class)
public abstract class GloveRespawnMixin {
    // A mode change replaces the client screen, but the server stack hasn't changed, so
    // normal slot change detection won't repair a stale client copy.
    @Inject(method="changeGameMode", at=@At("RETURN"))
    private void rustruin$resyncGloves(GameMode mode, CallbackInfoReturnable<Boolean> result) {
        var player = (ServerPlayerEntity)(Object)this;
        if (!result.getReturnValueZ() || player.networkHandler == null) return;
        var handler = player.playerScreenHandler;
        int slot = GloveInventory.slotId(player);
        if (slot >= 0) player.networkHandler.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(
                handler.syncId, handler.nextRevision(), slot, handler.getSlot(slot).getStack()));
    }

    @Inject(method="copyFrom",at=@At("TAIL"))
    private void copy(ServerPlayerEntity old,boolean alive,CallbackInfo ci){
        var self=(ServerPlayerEntity)(Object)this;
        if(alive||self.getWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY)||old.isSpectator())
            ((GloveInventory)self).rustruin$gloves().setStack(0,((GloveInventory)old).rustruin$gloves().getStack(0).copy());
    }
}