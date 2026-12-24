package com.tetanusmod.effect;

import com.tetanusmod.TetanusMod;
import com.tetanusmod.entity.MobVariants;
import com.tetanusmod.expansion.ExpansionEffects;
import com.tetanusmod.expansion.ModDamage;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;

import java.util.UUID;

public final class TetanusEffect extends StatusEffect {
    private static final UUID SPEED_ID = UUID.fromString("af68b7d6-1c7f-47cf-9405-58eea7042da7");
    private static final UUID WEAKNESS_ID = UUID.fromString("cb80a896-f01d-4a89-8780-2ceeb23a232d");

    public TetanusEffect() {
        super(StatusEffectCategory.HARMFUL, 0x9B5635);
        addAttributeModifier(EntityAttributes.GENERIC_MOVEMENT_SPEED,
                SPEED_ID.toString(), -0.15, EntityAttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void onApplied(LivingEntity entity, AttributeContainer attributes, int amplifier) {
        super.onApplied(entity, attributes, amplifier);
        if (entity instanceof PlayerEntity player && !entity.getWorld().isClient) updatePenalties(player, 0);
    }

    @Override
    public void onRemoved(LivingEntity entity, AttributeContainer attributes, int amplifier) {
        super.onRemoved(entity, attributes, amplifier);
        if (entity instanceof PlayerEntity player) {
            player.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).removeModifier(WEAKNESS_ID);
        }
    }

    private static void updatePenalties(LivingEntity entity, int stage) {
        double slowdown = stage == 2 ? 0.30 : 0.15;
        if (entity instanceof PlayerEntity player) {
            // At 20 armor points, equipment adds 5, 10 or 15 percentage points of slowdown.
            double load = Math.min(20, player.getArmor()) / 20.0;
            slowdown = 0.15 + 0.10 * stage + 0.05 * (stage + 1) * load;
            setPenalty(player.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE),
                    WEAKNESS_ID, "Tetanus weakness", 0.10 * (stage + 1));
        }
        setPenalty(entity.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED),
                SPEED_ID, "Tetanus stiffness", slowdown);
    }

    private static void setPenalty(EntityAttributeInstance attribute, UUID id, String name, double penalty) {
        if (attribute == null) return;
        var current = attribute.getModifier(id);
        if (current != null && current.getValue() == -penalty) return;
        if (current != null) attribute.removeModifier(id);
        attribute.addTemporaryModifier(new EntityAttributeModifier(id, name, -penalty,
                EntityAttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    private static void damagePlayer(PlayerEntity player, int elapsed, int stage) {
        if (stage == 0) return;
        // Offset these pulses from Tetanus II's separate disorientation hits.
        int interval = stage == 1 ? 400 : 200;
        if (elapsed % interval != 100) return;
        float damage = Math.min(20.0F, TetanusMod.CONFIG.periodicDamage * (stage + 1));
        if (!TetanusMod.CONFIG.tetanusCanKill) damage = Math.min(damage, player.getHealth() - 1.0F);
        if (damage > 0) player.damage(ModDamage.source(player, ModDamage.TETANUS), damage);
    }

    private static void particles(ServerWorld world, LivingEntity entity, int elapsed, int stage) {
        if (entity.isInvisible() || entity.isSpectator()) return;
        int interval = MobVariants.permanent(entity) ? 60 : 40 - stage * 15;
        if (elapsed % interval != 0) return;
        double spread = Math.min(0.5, entity.getWidth() * 0.42);
        world.spawnParticles(TetanusMod.TETANUS_PARTICLE, entity.getX(), entity.getBodyY(0.55), entity.getZ(),
                1, spread, Math.min(0.4, entity.getHeight() * 0.16), spread, 0.007);
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) { return true; }

    @Override
    public void applyUpdateEffect(LivingEntity entity, int amplifier) {
        if (!(entity.getWorld() instanceof ServerWorld world)) return;
        InfectionState state = (InfectionState) entity;
        var effect = entity.getStatusEffect(this);
        if (effect == null) return;
        if (state.tetanus$getTotal() <= 0) state.tetanus$setInfection(0, effect.getDuration() < 0 ? 6000 : effect.getDuration());
        int elapsed = state.tetanus$getElapsed();
        int stage = Infection.stage(elapsed, state.tetanus$getTotal());
        state.tetanus$setInfection(elapsed + 1, state.tetanus$getTotal());
        updatePenalties(entity, stage);
        if (entity instanceof PlayerEntity player) {
            damagePlayer(player, elapsed, stage);
        } else if (elapsed > 0 && elapsed % 200 == 0) {
            float floor = MobVariants.permanent(entity) && !MobVariants.isAnimal(entity)
                    ? entity.getMaxHealth() * 0.5F : 1.0F;
            float damage = Math.min(1.0F, Math.max(0, entity.getHealth() - floor));
            if (damage > 0) entity.damage(ModDamage.source(entity, ModDamage.TETANUS), damage);
        }
        if (!entity.isAlive()) return;
        if (effect.shouldShowParticles()) particles(world, entity, elapsed, stage);
        if (state.tetanus$getLockjaw() > 0) {
            state.tetanus$setLockjaw(state.tetanus$getLockjaw() - 1);
            if (entity.isUsingItem() && entity.getActiveItem().isFood()) entity.stopUsingItem();
        }
        if (state.tetanus$getFreeze() > 0) {
            state.tetanus$setFreeze(state.tetanus$getFreeze() - 1);
            entity.setVelocity(0, entity.getVelocity().y, 0);
            entity.velocityModified = true;
        }
        // One continuous, persisted 2-4 minute final phase, independent of random spasms.
        if(state.tetanus$getLockjawWindow()<=0)state.tetanus$setLockjawWindow((120+entity.getRandom().nextInt(121))*20);
        int remaining=Math.max(0,state.tetanus$getTotal()-elapsed);
        if(entity instanceof PlayerEntity && remaining>0 && remaining<=state.tetanus$getLockjawWindow()) {
            state.tetanus$setLockjaw(remaining);
            if(entity.isUsingItem()&&entity.getActiveItem().isFood())entity.stopUsingItem();
        }
        // Randomized bursts, rolled once per second, keep symptoms intermittent.
        if (elapsed % 20 != 0 || entity.getRandom().nextDouble()
                >= Math.min(0.8, (0.10 + stage * 0.10) * TetanusMod.CONFIG.spasmFrequency)) return;
        if (!entity.hasStatusEffect(ExpansionEffects.SPLINTED) || entity.getRandom().nextFloat() < 0.25F)
            spasm(entity, state, stage);
    }

    private void spasm(LivingEntity entity, InfectionState state, int stage) {
        Infection.twitch(entity, stage);
        entity.swingHand(Hand.MAIN_HAND);
        if (stage < 1) return;
        if (!entity.hasVehicle()) {
            double angle = entity.getRandom().nextDouble() * Math.PI * 2;
            entity.addVelocity(Math.cos(angle) * 0.06, 0, Math.sin(angle) * 0.06);
            entity.velocityModified = true;
            state.tetanus$setFreeze(stage == 2 ? 4 : 2);
        }
        entity.getWorld().playSound(null, entity.getBlockPos(), TetanusMod.SPASM_SOUND,
                SoundCategory.PLAYERS, 0.15F, 0.8F + entity.getRandom().nextFloat() * 0.2F);
    }
}
