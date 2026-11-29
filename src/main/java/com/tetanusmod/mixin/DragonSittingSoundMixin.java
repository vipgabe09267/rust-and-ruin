package com.tetanusmod.mixin;

import com.tetanusmod.dragon.DragonEncounter;
import com.tetanusmod.entity.MobVariants;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.phase.AbstractSittingPhase;
import net.minecraft.entity.boss.dragon.phase.SittingAttackingPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SittingAttackingPhase.class)
public abstract class DragonSittingSoundMixin extends AbstractSittingPhase {
    protected DragonSittingSoundMixin(EnderDragonEntity dragon) {
        super(dragon);
    }

    @ModifyArg(method = "clientTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;playSound(DDDLnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FFZ)V"), index = 5)
    private float rustruin$quietGrowl(float volume) {
        return MobVariants.permanent(dragon) ? volume * DragonEncounter.SOUND_SCALE : volume;
    }
}
