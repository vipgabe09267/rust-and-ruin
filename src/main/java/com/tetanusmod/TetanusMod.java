package com.tetanusmod;

import com.tetanusmod.effect.TetanusEffect;
import com.tetanusmod.entity.NailEntity;
import com.tetanusmod.item.NailItem;
import com.tetanusmod.item.RebarItem;
import net.fabricmc.api.ModInitializer;
import com.tetanusmod.config.ModConfig;
import com.tetanusmod.effect.InfectionState;
import com.tetanusmod.registry.ModItems;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class TetanusMod implements ModInitializer {
    public static final String MOD_ID = "tetanusmod";
    public static ModConfig CONFIG = ModConfig.load();
    public static final Identifier CONFIG_PACKET = id("config");
    public static final net.minecraft.particle.DefaultParticleType TETANUS_PARTICLE = Registry.register(
            Registries.PARTICLE_TYPE, id("tetanus"), net.fabricmc.fabric.api.particle.v1.FabricParticleTypes.simple());
    public static final StatusEffect TETANUS = Registry.register(
            Registries.STATUS_EFFECT, id("tetanus"), new TetanusEffect());
    public static final StatusEffect VACCINATED=Registry.register(Registries.STATUS_EFFECT,id("tetanus_resistance"),new com.tetanusmod.effect.VaccinationEffect());
    public static final StatusEffect LOCKJAW=Registry.register(Registries.STATUS_EFFECT,id("lockjaw"),new com.tetanusmod.effect.LockjawEffect());
    public static final StatusEffect SALMONELLA=Registry.register(Registries.STATUS_EFFECT,id("salmonella"),new com.tetanusmod.effect.SalmonellaEffect());
    public static java.util.function.Consumer<net.minecraft.util.Hand> LOCKJAW_GESTURE=hand->{};
    public static final Item NAIL = ModItems.NAIL;
    public static final Item RUSTED_NAIL = ModItems.RUSTED_NAIL;
    public static final Item REBAR = ModItems.REBAR;
    public static final Item RUSTED_REBAR = ModItems.RUSTED_REBAR;
    public static final net.minecraft.sound.SoundEvent SPASM_SOUND = Registry.register(Registries.SOUND_EVENT,
            id("spasm"), net.minecraft.sound.SoundEvent.of(id("spasm")));
    public static final net.minecraft.sound.SoundEvent INFECTION_SOUND = Registry.register(Registries.SOUND_EVENT,
            id("tetanus_effect"), net.minecraft.sound.SoundEvent.of(id("tetanus_effect")));
    public static final net.minecraft.sound.SoundEvent VOMIT_SOUND=Registry.register(Registries.SOUND_EVENT,id("vomit"),net.minecraft.sound.SoundEvent.of(id("vomit")));
    public static final EntityType<NailEntity> NAIL_ENTITY = Registry.register(
            Registries.ENTITY_TYPE, id("nail"),
            FabricEntityTypeBuilder.<NailEntity>create(SpawnGroup.MISC, NailEntity::new)
                    .dimensions(EntityDimensions.fixed(0.25F, 0.25F))
                    .trackRangeBlocks(64).trackedUpdateRate(10).build());
    public static final EntityType<com.tetanusmod.entity.TetanizedArrowEntity> TETANIZED_ARROW_ENTITY = Registry.register(
            Registries.ENTITY_TYPE, id("tetanized_arrow"), FabricEntityTypeBuilder
                    .<com.tetanusmod.entity.TetanizedArrowEntity>create(SpawnGroup.MISC, com.tetanusmod.entity.TetanizedArrowEntity::new)
                    .dimensions(EntityDimensions.fixed(0.5F,0.5F)).trackRangeBlocks(64).trackedUpdateRate(20).build());

    public static Identifier id(String path) { return new Identifier(MOD_ID, path); }

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, id(name), item);
    }

    public static boolean tryBlockEating(net.minecraft.entity.player.PlayerEntity player, @org.jetbrains.annotations.Nullable net.minecraft.util.Hand hand) {
        if (!player.hasStatusEffect(LOCKJAW) && ((InfectionState) player).tetanus$getLockjaw() <= 0) return false;
        if (player.getWorld().isClient && hand != null) LOCKJAW_GESTURE.accept(hand);
        else player.sendMessage(net.minecraft.text.Text.translatable("message.tetanusmod.lockjaw"), true);
        return true;
    }

    @Override
    public void onInitialize() {
        com.tetanusmod.expansion.ExpansionEffects.initialize();
        ModItems.initialize();
        com.tetanusmod.expansion.TetanusTnt.initialize();
        com.tetanusmod.dragon.DragonContent.initialize();
        com.tetanusmod.entity.WitherMinions.initialize();
        com.tetanusmod.medical.MedicalWorkstations.initialize();
        com.tetanusmod.world.MedicStructures.initialize();
        com.tetanusmod.command.DiseaseCommands.initialize();
        com.tetanusmod.rust.RustCoating.initialize();
        com.tetanusmod.expansion.MedicCases.initialize();
        com.tetanusmod.expansion.RustArrowSmithingRecipe.initialize();
        com.tetanusmod.expansion.MedicVillage.initialize();
        com.tetanusmod.registry.ModBrewing.initialize();
        com.tetanusmod.beacon.ModBeacons.initialize();
        com.tetanusmod.entity.RustGolems.initialize();
        com.tetanusmod.effect.InfectionPresence.initialize();
        com.tetanusmod.expansion.RabiesPresence.initialize();
        com.tetanusmod.command.RustRuinCommands.initialize();
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof net.minecraft.entity.LivingEntity living) {com.tetanusmod.entity.MobVariants.loaded(living);com.tetanusmod.expansion.Rabies.loaded(living);}
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (ServerPlayNetworking.canSend(handler.player, CONFIG_PACKET)) {
                var packet = PacketByteBufs.create();
                packet.writeString(new com.google.gson.Gson().toJson(CONFIG));
                ServerPlayNetworking.send(handler.player, CONFIG_PACKET, packet);
            }
        });
        UseItemCallback.EVENT.register((player, world, hand) -> {
            var stack = player.getStackInHand(hand);
            if (stack.isFood() && tryBlockEating(player, hand)) {
                return net.minecraft.util.TypedActionResult.fail(stack);
            }
            return net.minecraft.util.TypedActionResult.pass(stack);
        });
    }
}
