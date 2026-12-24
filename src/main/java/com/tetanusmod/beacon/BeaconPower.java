package com.tetanusmod.beacon;

import com.tetanusmod.TetanusMod;
import com.tetanusmod.registry.ModAdvancements;
import net.minecraft.entity.effect.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.*;
import net.minecraft.world.World;

public final class BeaconPower {
    private static final int EFFECT_RANGE_MULTIPLIER = 4;

    public static boolean primaryAllowed(int level,StatusEffect effect) {
        return level>=1 && (effect==StatusEffects.SPEED || effect==StatusEffects.HASTE
                || level>=2 && (effect==StatusEffects.RESISTANCE || effect==StatusEffects.JUMP_BOOST)
                || level>=3 && effect==StatusEffects.STRENGTH);
    }
    public static boolean selectionAllowed(int level,StatusEffect primary,StatusEffect secondary) {
        return primaryAllowed(level,primary) && (secondary==null
                || level>=4 && (secondary==primary || secondary==StatusEffects.REGENERATION));
    }
    public static int level(World world,BlockPos pos) {
        int result=0;
        for(int layer=1;layer<=4;layer++) {
            if(pos.getY()-layer<world.getBottomY())break;
            for(int x=-layer;x<=layer;x++)for(int z=-layer;z<=layer;z++) {
                var state=world.getBlockState(pos.add(x,-layer,z));
                if(!state.isIn(ModBeacons.BASES))return result;
            }
            result=layer;
        }
        return result;
    }
    public static void apply(World world, BlockPos pos, int level, StatusEffect primary, StatusEffect secondary) {
        if (!(world instanceof ServerWorld serverWorld) || level <= 0) return;
        boolean validPrimary = primaryAllowed(level, primary);
        if (!selectionAllowed(level, primary, secondary)) secondary = null;

        int baseRange = 10 * (level + 1);
        Box column = new Box(pos).stretch(0, world.getHeight(), 0);
        Box effectArea = column.expand(baseRange * EFFECT_RANGE_MULTIPLIER);
        // Keep the full-pyramid advancement local to the original activation area.
        Box activationArea = level >= 4 && validPrimary ? column.expand(baseRange) : null;
        int duration = (9 + level * 2) * 20;
        boolean levelIV = world.getBlockEntity(pos) instanceof TetanizedBeaconEntity beacon && beacon.isLevelIV();
        int amplifier = level >= 4 && primary == secondary ? (levelIV ? 3 : 2) : 1;

        // Check players directly instead of searching every entity section across the wider area.
        for (var player : serverWorld.getPlayers()) {
            if (player.isRemoved() || player.isSpectator() || !effectArea.intersects(player.getBoundingBox())) continue;
            player.addStatusEffect(new StatusEffectInstance(TetanusMod.VACCINATED, duration, 0, true, true));
            if (!validPrimary) continue;
            player.addStatusEffect(new StatusEffectInstance(primary, duration, amplifier, true, true));
            if (activationArea != null && activationArea.intersects(player.getBoundingBox())) {
                ModAdvancements.award(player, "beacon_full", "activate_full");
            }
            if (secondary != null && secondary != primary) {
                player.addStatusEffect(new StatusEffectInstance(secondary, duration, 1, true, true));
            }
        }
    }
}
