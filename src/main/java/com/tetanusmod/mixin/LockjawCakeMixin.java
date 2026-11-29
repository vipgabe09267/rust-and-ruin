package com.tetanusmod.mixin;

import com.tetanusmod.TetanusMod;
import net.minecraft.block.BlockState;
import net.minecraft.block.CakeBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CakeBlock.class)
public abstract class LockjawCakeMixin {
    @Inject(method = "tryEat", at = @At("HEAD"), cancellable = true)
    private static void rustruin$blockCakeBites(WorldAccess world, BlockPos pos, BlockState state, PlayerEntity player,
                                                CallbackInfoReturnable<ActionResult> result) {
        if (player.canConsume(false) && TetanusMod.tryBlockEating(player, null)) result.setReturnValue(ActionResult.FAIL);
    }
}
