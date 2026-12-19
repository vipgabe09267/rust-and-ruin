package com.tetanusmod.medical;

import com.tetanusmod.TetanusMod;
import com.tetanusmod.expansion.MedicCases;
import com.tetanusmod.network.ModPacketDecoder.BoardProgress;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public final class ClinicNoticeBoardScreenHandler extends ScreenHandler {
    public static final List<MedicCases.CaseFile> CASES = List.of(MedicCases.CaseFile.values());
    public static final Identifier PROGRESS = TetanusMod.id("clinic_case_progress");
    public static final int AVAILABLE = -1;
    public static final int COMPLETED_TODAY = -2;
    private final PlayerEntity owner;
    private final ScreenHandlerContext location;
    private final Property selection;
    private int clientSelection = AVAILABLE;
    @Nullable private BoardProgress progress;

    public ClinicNoticeBoardScreenHandler(int syncId, PlayerInventory inventory) {
        this(syncId, inventory, ScreenHandlerContext.EMPTY);
    }

    ClinicNoticeBoardScreenHandler(int syncId, PlayerInventory inventory, ScreenHandlerContext location) {
        super(MedicalWorkstations.BOARD_SCREEN, syncId);
        owner = inventory.player;
        this.location = location;
        selection = addProperty(new Property() {
            @Override
            public int get() {
                if (!(owner instanceof ServerPlayerEntity player)) return clientSelection;
                var active = MedicCases.progress(player).activeCase();
                if (active != null) return CASES.indexOf(active);
                return MedicCases.completedToday(player) ? COMPLETED_TODAY : AVAILABLE;
            }

            @Override
            public void set(int value) {
                if (clientSelection != value) progress = null;
                clientSelection = value >= COMPLETED_TODAY && value < CASES.size() ? value : COMPLETED_TODAY;
            }
        });
    }

    public int selection() { return selection.get(); }
    @Nullable public BoardProgress progress() { return progress; }

    public void receiveProgress(BoardProgress update) {
        if (owner.getWorld().isClient && syncId == update.syncId() && selection() == update.selection())
            progress = update;
    }

    @Override
    public void sendContentUpdates() {
        super.sendContentUpdates();
        if (!(owner instanceof ServerPlayerEntity player) || player.currentScreenHandler != this) return;
        int choice = selection();
        if (choice < 0) {
            progress = null;
            return;
        }
        var state = MedicCases.progress(player);
        if (progress != null && progress.selection() == choice && progress.step() == state.stepIndex()
                && progress.remaining() == state.remaining()) return;
        progress = new BoardProgress(syncId, choice, state.stepIndex(), state.remaining());
        // Keep the original one-property menu usable by clients without the details channel.
        if (!ServerPlayNetworking.canSend(player, PROGRESS)) return;
        var packet = PacketByteBufs.create();
        packet.writeByte(syncId).writeByte(choice).writeByte(progress.step()).writeByte(progress.remaining());
        ServerPlayNetworking.send(player, PROGRESS, packet);
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return player == owner && player.isAlive() && !player.isSpectator()
                && location.get((world, pos) -> player.getWorld() == world
                        && world.getBlockState(pos).isOf(MedicalWorkstations.BOARD)
                        && player.squaredDistanceTo(Vec3d.ofCenter(pos)) <= 64, player.getWorld().isClient);
    }

    @Override
    public boolean onButtonClick(PlayerEntity player, int id) {
        return player instanceof ServerPlayerEntity server && player.currentScreenHandler == this
                && id >= 0 && id < CASES.size() && canUse(player) && MedicCases.accept(server, CASES.get(id));
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) { return ItemStack.EMPTY; }
}
