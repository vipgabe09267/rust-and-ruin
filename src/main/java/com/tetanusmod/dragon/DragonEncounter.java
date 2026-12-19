package com.tetanusmod.dragon;

import com.tetanusmod.entity.MobVariants;
import com.tetanusmod.entity.BossAbilities;
import com.tetanusmod.effect.Infection;
import com.tetanusmod.registry.ModAdvancements;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.*;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.phase.PhaseType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import java.util.*;

/** Adds a distinct repeatable encounter to the native End fight and death/XP sequence. */
public final class DragonEncounter {
    public static final int HEALTH=1100,GRAB_COOLDOWN=2400,MAX_HOLD_TICKS=120;
    public static final float GRAB_CHANCE=.15F;
    public static final float SOUND_SCALE = 0.5F;
    private static final double LIFT = 10;
    private DragonEncounter(){}
    public static final class Data {
        public final BossAbilities.State abilities=new BossAbilities.State();
        public final Map<UUID,Float> damage=new HashMap<>();
        public final Set<UUID> closePass=new HashSet<>();
        public long nextGrab;
        public boolean rewarded;
        public boolean interruptedGrab;
        public UUID carried;
        private UUID released;
        private long releaseProtectionUntil;
        public int heldTicks;
        public double startY;
        public int ticksAtHeight;
        public Vec3d forward = Vec3d.ZERO;
        public Vec3d lastSafe;
        private Vec3d rewardSpot;
        public PhaseType<?> previousPhase=PhaseType.HOLDING_PATTERN;
        public void write(NbtCompound nbt){
            abilities.write(nbt);
            nbt.putLong("RustRuinDragonNextGrab",nextGrab);nbt.putBoolean("RustRuinDragonRewarded",rewarded);nbt.putBoolean("RustRuinDragonInterruptedGrab",carried!=null||interruptedGrab);
            var list=new NbtList();for(var entry:damage.entrySet()){var row=new NbtCompound();row.putUuid("Player",entry.getKey());row.putFloat("Damage",entry.getValue());list.add(row);}nbt.put("RustRuinDragonDamage",list);
        }
        public void read(NbtCompound nbt,long now){
            abilities.read(nbt);
            nextGrab=Math.max(0,Math.min(now+GRAB_COOLDOWN,nbt.getLong("RustRuinDragonNextGrab")));rewarded=nbt.getBoolean("RustRuinDragonRewarded");interruptedGrab=nbt.getBoolean("RustRuinDragonInterruptedGrab");damage.clear();
            var list=nbt.getList("RustRuinDragonDamage",10);for(int i=0;i<Math.min(1024,list.size());i++){var row=list.getCompound(i);float amount=row.getFloat("Damage");if(row.containsUuid("Player")&&Float.isFinite(amount)&&amount>0)damage.put(row.getUuid("Player"),Math.min(20,amount));}
            carried=null;released=null;releaseProtectionUntil=0;lastSafe=null;heldTicks=0;ticksAtHeight=0;forward=Vec3d.ZERO;rewardSpot=null;closePass.clear();
        }
    }
    public static Data data(EnderDragonEntity dragon){return ((DragonEncounterState)dragon).rustruin$dragonEncounter();}
    public static boolean specialCrystals(List<EndCrystalEntity> crystals) {
        // Vanilla creates the dragon before consuming the offerings. Its recovery path can
        // still hold the same list after a finished or interrupted ritual.
        return crystals != null && crystals.size() == 4
                && crystals.stream().allMatch(c -> c instanceof TetanizedEndCrystalEntity && c.isAlive())
                && crystals.stream().map(Entity::getUuid).distinct().count() == 4;
    }
    public static void summoned(EnderDragonEntity dragon,List<EndCrystalEntity> crystals){
        if(!(dragon.getWorld() instanceof ServerWorld world)||!specialCrystals(crystals))return;
        Infection.silently(()->MobVariants.makePermanent(dragon));dragon.setCustomName(Text.translatable("entity.tetanusmod.tetanized_ender_dragon"));
        var center=dragon.getFightOrigin();
        if(world.getRegistryKey().equals(World.END))for(var player:world.getPlayers())if(!player.isSpectator()&&horizontalDistance(player.getPos(),Vec3d.ofCenter(center))<=256*256)ModAdvancements.award(player,"dragon_summoned","summon_dragon");
    }
    private static double horizontalDistance(Vec3d a,Vec3d b){double x=a.x-b.x,z=a.z-b.z;return x*x+z*z;}
    public static void recordDamage(EnderDragonEntity dragon,DamageSource source,float healthBefore){
        var player=source.getAttacker() instanceof ServerPlayerEntity actor?actor:DragonExplosionAttribution.player(source,dragon.getWorld());
        if(!MobVariants.permanent(dragon)||player==null||!Float.isFinite(healthBefore))return;
        float actual=Math.max(0,healthBefore-dragon.getHealth());if(!Float.isFinite(actual)||actual<=0)return;
        var ledger=data(dragon).damage;if(ledger.containsKey(player.getUuid())||ledger.size()<1024)ledger.merge(player.getUuid(),Math.min(20,actual),(old,added)->Math.min(20,old+added));
    }
    public static void deathTick(EnderDragonEntity dragon){
        if(dragon.ticksSinceDeath<199)return;
        finishRewards(dragon);
    }
    /** Native /kill bypasses updatePostDeath entirely; special trophies must still be recoverable. */
    public static void killedInstantly(EnderDragonEntity dragon){finishRewards(dragon);}
    private static void finishRewards(EnderDragonEntity dragon){
        if(!(dragon.getWorld() instanceof ServerWorld world)||!MobVariants.permanent(dragon))return;
        release(dragon);var state=data(dragon);
        if(state.rewarded)return;state.rewarded=true;
        for(var entry:state.damage.entrySet())if(entry.getValue()>=20){var player=world.getServer().getPlayerManager().getPlayer(entry.getKey());if(player!=null)ModAdvancements.award(player,"dragon_defeated","defeat_dragon");else DragonRewardState.get(world.getServer()).add(entry.getKey());}
        Vec3d origin = rewardLocation(world, dragon);
        if (!dragon.isSilent()) world.playSound(null, origin.x, origin.y, origin.z,
                com.tetanusmod.registry.ModSounds.DRAGON_DEFEATED, net.minecraft.sound.SoundCategory.HOSTILE, SOUND_SCALE, 1);
        if(!world.getGameRules().getBoolean(GameRules.DO_MOB_LOOT))return;
        for(var stack:List.of(DragonContent.SWORD.getDefaultStack(),new ItemStack(DragonContent.EGG_ITEM))){
            var item=new ItemEntity(world,origin.x,origin.y,origin.z,stack);
            item.setToDefaultPickupDelay();item.setNeverDespawn();item.setGlowing(true);
            item.setVelocity(0,.12,0);world.spawnEntity(item);
        }
    }
    public static Vec3d rewardLocation(ServerWorld world, EnderDragonEntity dragon) {
        Data state = data(dragon);
        if (state.rewardSpot == null || !hasRewardSupport(world, BlockPos.ofFloored(state.rewardSpot))) {
            var fight = dragon.getFight();
            var center = fight != null && dragon.getUuid().equals(fight.getDragonUuid())
                    ? dragon.getFightOrigin() : dragon.getBlockPos();
            // Ground the rewards outside the fountain before the exit portal reopens.
            state.rewardSpot = rewardPosition(world, center);
        }
        return state.rewardSpot;
    }

    /** Find solid ground outside the exit fountain. */
    public static Vec3d rewardPosition(ServerWorld world, BlockPos center) {
        for (int radius = 7; radius <= 15; radius++) {
            for (Direction direction : Direction.Type.HORIZONTAL) {
                Vec3d landing = rewardLanding(world, center.offset(direction, radius));
                if (landing != null) return landing;
            }
        }
        // An excavated island or a narrow bridge may have no land on the four axes.
        for (int radius = 7; radius <= 15; radius++) {
            for (Direction direction : Direction.Type.HORIZONTAL) {
                BlockPos edge = center.offset(direction, radius);
                for (int offset = 1 - radius; offset <= radius; offset++) {
                    if (offset == 0) continue;
                    Vec3d landing = rewardLanding(world, edge.offset(direction.rotateYClockwise(), offset));
                    if (landing != null) return landing;
                }
            }
        }
        // Entirely empty columns can occur in custom void worlds.
        return new Vec3d(center.getX()+7.5,Math.max(world.getBottomY()+4,Math.min(world.getTopY()-4,world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,center.getX()+7,center.getZ())+2)),center.getZ()+.5);
    }

    private static Vec3d rewardLanding(ServerWorld world, BlockPos column) {
        if (!world.getWorldBorder().contains(column)) return null;
        BlockPos spot = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, column);
        return hasRewardSupport(world, spot) ? Vec3d.ofBottomCenter(spot).add(0, 0.25, 0) : null;
    }
    private static boolean hasRewardSupport(ServerWorld world, BlockPos spot) {
        if (spot.getY() <= world.getBottomY() + 1 || spot.getY() >= world.getTopY() - 3
                || !world.getWorldBorder().contains(spot)) return false;
        BlockPos floor = spot.down();
        return world.getBlockState(floor).isSolidBlock(world, floor) && world.getFluidState(floor).isEmpty()
                && world.isAir(spot) && world.isAir(spot.up());
    }

    private static boolean eligible(PlayerEntity player){return player.isAlive()&&!player.isCreative()&&!player.isSpectator()&&!player.hasVehicle()&&!player.isSleeping();}
    public static boolean tryGrab(EnderDragonEntity dragon,ServerPlayerEntity player,float roll){
        if(!(dragon.getWorld() instanceof ServerWorld world)||!MobVariants.permanent(dragon)||!dragon.isAlive()||dragon.getHealth()<=0||dragon.isAiDisabled()||!eligible(player)||player.getWorld()!=world)return false;
        var state=data(dragon);if(state.carried!=null||world.getTime()<state.nextGrab||roll>=GRAB_CHANCE||roll<0||!Float.isFinite(roll)||player.squaredDistanceTo(dragon.head)>49)return false;
        Vec3d mouth=mouth(dragon);if(!clearPath(world,player,player.getPos(),mouth)||!player.startRiding(dragon,true))return false;
        state.carried = player.getUuid();
        state.heldTicks = 0;
        state.ticksAtHeight = 0;
        state.startY = mouth.y;
        state.lastSafe = mouth;
        Vec3d heading = dragon.head.getPos().subtract(dragon.getPos()).multiply(1, 0, 1);
        state.forward = heading.horizontalLengthSquared() > 0.01 ? heading.normalize() : Vec3d.fromPolar(0, dragon.getYaw() + 180);
        state.nextGrab = world.getTime() + GRAB_COOLDOWN;
        state.previousPhase = dragon.getPhaseManager().getCurrent().getType();
        dragon.getPhaseManager().setPhase(PhaseType.HOVER);
        player.setPosition(mouth);
        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;
        player.fallDistance = 0;
        dragon.setVelocity(Vec3d.ZERO);
        return true;
    }
    public static void advanceCarry(EnderDragonEntity dragon) {
        if (!(dragon.getWorld() instanceof ServerWorld world)) return;
        var state = data(dragon);
        if (state.carried == null) return;
        var player = carriedPlayer(world, dragon, state);
        if (!dragon.isAlive() || dragon.getHealth() <= 0 || dragon.isAiDisabled() || player == null
                || player.getWorld() != world || !player.isAlive() || player.getVehicle() != dragon
                || player.isCreative() || player.isSpectator()) {
            release(dragon);
            return;
        }
        Vec3d mouth = mouth(dragon);
        double rise = state.ticksAtHeight > 0 ? 0 : MathHelper.clamp(state.startY + LIFT - mouth.y, 0, 0.42);
        double forward = state.heldTicks < 5 || rise < 0.05 ? 0 : Math.min(0.24, (state.heldTicks - 4) * 0.035);
        Vec3d motion = state.forward.multiply(forward).add(0, rise, 0);
        if (!clearPath(world, player, mouth, mouth.add(motion))) motion = new Vec3d(0, rise, 0);
        if (!clearPath(world, player, mouth, mouth.add(motion))) {
            release(dragon);
            return;
        }
        // Move before vanilla updates the multipart head and its passenger this tick.
        dragon.setPosition(dragon.getPos().add(motion));
        dragon.setVelocity(motion);
    }

    private static ServerPlayerEntity carriedPlayer(ServerWorld world, EnderDragonEntity dragon, Data state) {
        for (Entity passenger : dragon.getPassengerList()) {
            if (passenger instanceof ServerPlayerEntity player && player.getUuid().equals(state.carried)) return player;
        }
        return world.getServer().getPlayerManager().getPlayer(state.carried);
    }

    public static boolean isCarrying(EnderDragonEntity dragon) {
        return data(dragon).carried != null;
    }

    public static void tick(EnderDragonEntity dragon){
        if(!(dragon.getWorld() instanceof ServerWorld world)||!MobVariants.permanent(dragon))return;var state=data(dragon);
        // Native DragonPhase persists HOVER; an interrupted grab must not strand a reloaded boss there.
        if(state.interruptedGrab){
            state.interruptedGrab=false;
            for(var passenger:List.copyOf(dragon.getPassengerList()))if(passenger instanceof PlayerEntity)passenger.stopRiding();
            if(dragon.isAlive()&&dragon.getHealth()>0&&dragon.getPhaseManager().getCurrent().getType()==PhaseType.HOVER)dragon.getPhaseManager().setPhase(PhaseType.HOLDING_PATTERN);
        }
        if(!dragon.isAlive()||dragon.getHealth()<=0||dragon.getPhaseManager().getCurrent().getType()==PhaseType.DYING){state.abilities.cancelWindup();release(dragon);return;}
        if(state.carried!=null){
            state.abilities.cancelWindup();
            var player = carriedPlayer(world, dragon, state);
            Vec3d point = mouth(dragon);
            double releaseHeight = state.startY + LIFT;
            boolean atHeight = state.ticksAtHeight > 0 || point.y >= releaseHeight - 0.05;
            Vec3d destination = atHeight ? new Vec3d(point.x, releaseHeight, point.z) : point;
            if (player == null || player.getVehicle() != dragon || !clearPath(world, player, state.lastSafe, destination)) {
                release(dragon);
                return;
            }
            if (atHeight) alignMouthHeight(dragon, point, releaseHeight);
            state.lastSafe = destination;
            state.heldTicks++;
            if (atHeight) state.ticksAtHeight++;
            if (state.heldTicks >= MAX_HOLD_TICKS || state.ticksAtHeight >= 8) release(dragon);
            return;
        }
        // A saved player vehicle must never leave a player stuck after loading an interrupted grab.
        BossAbilities.tick(dragon,state.abilities);
        for(var passenger:List.copyOf(dragon.getPassengerList()))if(passenger instanceof PlayerEntity)passenger.stopRiding();
        var nearby=new HashSet<UUID>();for(var player:world.getPlayers())if(eligible(player)&&player.squaredDistanceTo(dragon.head)<=49){nearby.add(player.getUuid());if(!state.closePass.contains(player.getUuid()))tryGrab(dragon,player,dragon.getRandom().nextFloat());}
        state.closePass.clear();state.closePass.addAll(nearby);
    }
    private static void alignMouthHeight(EnderDragonEntity dragon, Vec3d mouth, double height) {
        double correction = height - mouth.y;
        if (correction == 0) return;
        // The native neck keeps animating during the pause at the top of the climb.
        dragon.setPosition(dragon.getPos().add(0, correction, 0));
        for (var part : dragon.getBodyParts()) part.setPosition(part.getPos().add(0, correction, 0));
        dragon.setVelocity(dragon.getVelocity().multiply(1, 0, 1));
    }

    public static Vec3d mouth(EnderDragonEntity dragon){return dragon.head.getPos().add(0,Math.max(.4,dragon.head.getHeight()*.3),0);}
    public static Vec3d passengerPosition(EnderDragonEntity dragon,Entity passenger){return MobVariants.permanent(dragon)&&passenger instanceof PlayerEntity&&passenger.getVehicle()==dragon?mouth(dragon):null;}
    public static boolean isCarriedBy(Entity passenger,Entity attacker){return attacker instanceof EnderDragonEntity dragon&&MobVariants.permanent(dragon)&&passenger.getVehicle()==dragon;}
    public static boolean protectsPassenger(Entity passenger, Entity attacker) {
        if (isCarriedBy(passenger, attacker)) return true;
        if (!(attacker instanceof EnderDragonEntity dragon) || !MobVariants.permanent(dragon)) return false;
        Data state = data(dragon);
        return passenger.getUuid().equals(state.released) && dragon.getWorld().getTime() < state.releaseProtectionUntil;
    }

    private static boolean clearPath(ServerWorld world, PlayerEntity player, Vec3d from, Vec3d to) {
        if (!clear(world, player, to)) return false;
        Vec3d movement = to.subtract(from);
        if (movement.lengthSquared() < 1.0E-10) return true;
        double middle = player.getHeight() * 0.5;
        var path = new RaycastContext(from.add(0, middle, 0), to.add(0, middle, 0),
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player);
        if (world.raycast(path).getType() != net.minecraft.util.hit.HitResult.Type.MISS) return false;
        var origin = player.getBoundingBox().offset(from.subtract(player.getPos()));
        return Entity.adjustMovementForCollisions(player, movement, origin, world, List.of())
                .squaredDistanceTo(movement) < 1.0E-10;
    }

    private static boolean clear(ServerWorld world, PlayerEntity player, Vec3d point) {
        if (point.y < world.getBottomY() + 2 || point.y > world.getTopY() - 3) return false;
        var box = player.getBoundingBox().offset(point.subtract(player.getPos()));
        var border = world.getWorldBorder();
        if (box.minX < border.getBoundWest() || box.maxX > border.getBoundEast()
                || box.minZ < border.getBoundNorth() || box.maxZ > border.getBoundSouth()
                || world.getBlockCollisions(player, box).iterator().hasNext()) return false;
        BlockPos feet = BlockPos.ofFloored(point);
        return world.getFluidState(feet).isEmpty() && world.getFluidState(feet.up()).isEmpty();
    }
    public static void release(EnderDragonEntity dragon){
        var state=data(dragon);if(state.carried==null)return;
        if (dragon.getWorld() instanceof ServerWorld world) {
            var player = carriedPlayer(world, dragon, state);
            if (player != null && player.getWorld() == world && player.getVehicle() == dragon) {
                Vec3d releasePoint = state.lastSafe;
                player.stopRiding();
                if (releasePoint != null && clear(world, player, releasePoint)) {
                    player.teleport(world, releasePoint.x, releasePoint.y, releasePoint.z, player.getYaw(), player.getPitch());
                }
                player.setVelocity(0, -0.08, 0);
                player.velocityModified = true;
                state.released = player.getUuid();
                state.releaseProtectionUntil = world.getTime() + 20;
                player.fallDistance = 0;
            }
        }
        dragon.setVelocity(Vec3d.ZERO);
        state.carried=null;state.lastSafe=null;state.heldTicks=0;if(dragon.isAlive()&&dragon.getHealth()>0&&dragon.getPhaseManager().getCurrent().getType()==PhaseType.HOVER)dragon.getPhaseManager().setPhase(state.previousPhase==PhaseType.DYING?PhaseType.HOLDING_PATTERN:state.previousPhase);
    }
    public static void initialize(){
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->{if(DragonRewardState.get(server).remove(handler.player.getUuid()))ModAdvancements.award(handler.player,"dragon_defeated","defeat_dragon");});
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->{if(handler.player.getVehicle() instanceof EnderDragonEntity dragon)release(dragon);});
        ServerLifecycleEvents.SERVER_STOPPING.register(server->{for(var player:List.copyOf(server.getPlayerManager().getPlayerList()))if(player.getVehicle() instanceof EnderDragonEntity dragon)release(dragon);});
    }
}
