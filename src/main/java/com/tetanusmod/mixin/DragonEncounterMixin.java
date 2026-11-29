package com.tetanusmod.mixin;
import com.tetanusmod.dragon.*;
import com.tetanusmod.entity.MobVariants;
import net.minecraft.entity.*;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.phase.Phase;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import java.util.ArrayDeque;

@Mixin(EnderDragonEntity.class)
public abstract class DragonEncounterMixin extends MobEntity implements DragonEncounterState {
    @Unique private final DragonEncounter.Data rustruin$encounter=new DragonEncounter.Data();
    @Unique private final ArrayDeque<Float> rustruin$damageStack=new ArrayDeque<>();
    protected DragonEncounterMixin(EntityType<? extends MobEntity> type,World world){super(type,world);}
    public DragonEncounter.Data rustruin$dragonEncounter(){return rustruin$encounter;}
    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void rustruin$moveWithPassenger(CallbackInfo ci) {
        DragonEncounter.advanceCarry((EnderDragonEntity) (Object) this);
    }

    @Redirect(method = "tickMovement", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/boss/dragon/phase/Phase;getPathTarget()Lnet/minecraft/util/math/Vec3d;"))
    private Vec3d rustruin$suspendHoverNavigation(Phase phase) {
        return DragonEncounter.isCarrying((EnderDragonEntity) (Object) this) ? null : phase.getPathTarget();
    }

    @Redirect(method = "launchLivingEntities", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;addVelocity(DDD)V"))
    private void rustruin$keepRiderInMouth(Entity target, double x, double y, double z) {
        if (!DragonEncounter.protectsPassenger(target, (EnderDragonEntity) (Object) this)) target.addVelocity(x, y, z);
    }

    @Redirect(method = "updatePostDeath", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/ExperienceOrbEntity;spawn(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/util/math/Vec3d;I)V"))
    private void rustruin$dropExperienceOnSafeGround(ServerWorld world, Vec3d position, int experience) {
        var dragon = (EnderDragonEntity) (Object) this;
        if (MobVariants.permanent(dragon)) {
            position = DragonEncounter.rewardLocation(world, dragon);
            experience *= 2;
        }
        ExperienceOrbEntity.spawn(world, position, experience);
    }

    @ModifyArg(method = {"addFlapEffects", "tickMovement"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;playSound(DDDLnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FFZ)V"), index = 5)
    private float rustruin$quietFlight(float volume) {
        return MobVariants.permanent((EnderDragonEntity) (Object) this) ? volume * DragonEncounter.SOUND_SCALE : volume;
    }

    @Inject(method = "getSoundVolume", at = @At("RETURN"), cancellable = true)
    private void rustruin$quietHurt(CallbackInfoReturnable<Float> result) {
        result.setReturnValue(rustruin$quietFlight(result.getReturnValueF()));
    }

    @Redirect(method = "updatePostDeath", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;syncGlobalEvent(ILnet/minecraft/util/math/BlockPos;I)V"))
    private void rustruin$quietDeath(World world, int event, BlockPos position, int data) {
        var dragon = (EnderDragonEntity) (Object) this;
        if (MobVariants.permanent(dragon)) {
            world.playSound(null, position, SoundEvents.ENTITY_ENDER_DRAGON_DEATH, dragon.getSoundCategory(),
                    5.0F * DragonEncounter.SOUND_SCALE, 1.0F);
        } else {
            world.syncGlobalEvent(event, position, data);
        }
    }

    @Inject(method="tickMovement",at=@At("TAIL"))private void rustruin$encounterTick(CallbackInfo ci){DragonEncounter.tick((EnderDragonEntity)(Object)this);}
    @Inject(method="parentDamage",at=@At("HEAD"))private void rustruin$beforeDamage(DamageSource source,float amount,CallbackInfoReturnable<Boolean> result){rustruin$damageStack.push(getHealth());}
    @Inject(method="parentDamage",at=@At("RETURN"))private void rustruin$afterDamage(DamageSource source,float amount,CallbackInfoReturnable<Boolean> result){if(!rustruin$damageStack.isEmpty())DragonEncounter.recordDamage((EnderDragonEntity)(Object)this,source,rustruin$damageStack.pop());}
    @Inject(method="kill",at=@At("HEAD"))private void rustruin$instantDeath(CallbackInfo ci){DragonEncounter.killedInstantly((EnderDragonEntity)(Object)this);}
    @Inject(method="updatePostDeath",at=@At("HEAD"))private void rustruin$death(CallbackInfo ci){DragonEncounter.deathTick((EnderDragonEntity)(Object)this);}
    @Inject(method="writeCustomDataToNbt",at=@At("TAIL"))private void rustruin$save(NbtCompound nbt,CallbackInfo ci){rustruin$encounter.write(nbt);}
    @Inject(method="readCustomDataFromNbt",at=@At("TAIL"))private void rustruin$load(NbtCompound nbt,CallbackInfo ci){rustruin$encounter.read(nbt,getWorld().getTime());}
    @Override protected void updatePassengerPosition(Entity passenger,PositionUpdater updater){var point=DragonEncounter.passengerPosition((EnderDragonEntity)(Object)this,passenger);if(point!=null)updater.accept(passenger,point.x,point.y,point.z);else super.updatePassengerPosition(passenger,updater);}
}
