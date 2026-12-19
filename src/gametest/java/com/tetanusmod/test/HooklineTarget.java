package com.tetanusmod.test;

import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestServer;

final class HooklineTarget {
    private HooklineTarget() {}

    static void whenTracked(TestContext ctx, PlayerEntity player, CowEntity target, Runnable test) {
        // The lane can cross a chunk boundary. A spawned cow can enter the raycast
        // lookup later than the terrain, which would also make the wall test pass trivially.
        ctx.runAtEveryTick(() -> {
            if (ctx.getTick() < 2) return;
            if (!ctx.getWorld().getOtherEntities(player, target.getBoundingBox()).contains(target)) {
                ctx.assertTrue(ctx.getTick() < 20, "Hookline target never entered the entity lookup at " + target.getPos());
                return;
            }
            // Reloading an old test world can restore a prior dummy on the exact same spot
            // after structure placement. The native raycast would hit whichever was indexed first.
            var world = ctx.getWorld();
            if (world.getServer() instanceof TestServer) {
                var leftovers = world.getEntitiesByClass(CowEntity.class, target.getBoundingBox(),
                        cow -> cow != target && cow.isAiDisabled() && cow.hasNoGravity());
                for (var old : leftovers) old.discard();
            }
            try {
                ctx.assertTrue(target.isAlive() && target.getHealth() == target.getMaxHealth(),
                        "Hookline target was already injured at " + target.getPos());
                test.run();
            } finally {
                target.discard();
                player.discard();
            }
        });
    }
}
