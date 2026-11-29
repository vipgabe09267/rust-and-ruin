package com.tetanusmod.mixin;

import com.tetanusmod.dragon.DragonEncounter;
import com.tetanusmod.entity.MobVariants;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.phase.AbstractPhase;
import net.minecraft.entity.boss.dragon.phase.StrafePlayerPhase;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(StrafePlayerPhase.class)
public abstract class DragonStrafeSoundMixin extends AbstractPhase {
    protected DragonStrafeSoundMixin(EnderDragonEntity dragon) {
        super(dragon);
    }

    @Redirect(method = "serverTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;syncWorldEvent(Lnet/minecraft/entity/player/PlayerEntity;ILnet/minecraft/util/math/BlockPos;I)V"))
    private void rustruin$quietFireball(World world, PlayerEntity excluded, int event, BlockPos position, int data) {
        if (MobVariants.permanent(dragon)) {
            float pitch = 1.0F + (dragon.getRandom().nextFloat() - dragon.getRandom().nextFloat()) * 0.2F;
            world.playSound(excluded, position, SoundEvents.ENTITY_ENDER_DRAGON_SHOOT, dragon.getSoundCategory(),
                    10.0F * DragonEncounter.SOUND_SCALE, pitch);
        } else {
            world.syncWorldEvent(excluded, event, position, data);
        }
    }
}
