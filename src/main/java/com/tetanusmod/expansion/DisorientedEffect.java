package com.tetanusmod.expansion;

import com.tetanusmod.effect.Infection;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.*;
import net.minecraft.entity.mob.MobEntity;

public final class DisorientedEffect extends StatusEffect {
    public static final int CYCLE_TICKS = 20 * 20;
    public static final float MISS_CHANCE = 0.25F;

    public DisorientedEffect() { super(StatusEffectCategory.HARMFUL, 0xAF7746); }

    @Override public boolean canApplyUpdateEffect(int duration, int amplifier) { return true; }

    @Override
    public void applyUpdateEffect(LivingEntity entity, int amplifier) {
        if (entity.getWorld().isClient) return;
        var state = (ExpansionState) entity;
        int tick = state.rustruin$getDisorientedTicks() + 1;
        state.rustruin$setDisorientedTicks(tick % CYCLE_TICKS);
        if (entity instanceof MobEntity mob && tick % 80 == 0) {
            mob.setTarget(null);
            mob.getNavigation().stop();
            if (mob.getRandom().nextBoolean()) {
                mob.getNavigation().startMovingTo(mob.getX() + mob.getRandom().nextBetween(-2, 2),
                        mob.getY(), mob.getZ() + mob.getRandom().nextBetween(-2, 2), 0.6);
            }
            mob.setYaw(mob.getYaw() + mob.getRandom().nextBetween(-45, 45));
        }
        if (tick >= CYCLE_TICKS) {
            float damage = Math.min(1, Math.max(0, entity.getHealth() - 1));
            if (damage > 0) entity.damage(ModDamage.source(entity, ModDamage.DISORIENTATION), damage);
        }
    }

    // Add nausea after the active effects have finished ticking, halfway between damage pulses.
    public static void dizzySpell(LivingEntity entity) {
        Infection.twitch(entity, 0);
        entity.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 4 * 20));
    }
}
