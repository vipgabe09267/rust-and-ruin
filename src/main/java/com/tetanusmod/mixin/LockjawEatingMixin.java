package com.tetanusmod.mixin;

import com.tetanusmod.TetanusMod;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LockjawEatingMixin {
    @Inject(method = "tickActiveItemStack", at = @At("HEAD"), cancellable = true)
    private void rustruin$interruptEating(CallbackInfo ci) {
        if ((Object) this instanceof PlayerEntity player && player.isUsingItem()
                && player.getActiveItem().isFood() && TetanusMod.tryBlockEating(player, player.getActiveHand())) {
            player.clearActiveItem();
            ci.cancel();
        }
    }
}
