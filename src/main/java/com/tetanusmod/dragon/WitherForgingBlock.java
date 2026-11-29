package com.tetanusmod.dragon;
import net.minecraft.block.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.*;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
public final class WitherForgingBlock extends Block {
    private static final VoxelShape SHAPE = VoxelShapes.union(
            createCuboidShape(1, 0, 1, 15, 3, 15),
            createCuboidShape(0, 12, 0, 16, 16, 16),
            createCuboidShape(2, 3, 2, 5, 12, 5),
            createCuboidShape(2, 3, 11, 5, 12, 14),
            createCuboidShape(11, 3, 2, 14, 12, 5),
            createCuboidShape(11, 3, 11, 14, 12, 14),
            createCuboidShape(1, 11, 0, 15, 12, 1),
            createCuboidShape(1, 11, 15, 15, 12, 16));

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    public WitherForgingBlock(Settings settings){super(settings);}
    @Override public ActionResult onUse(BlockState state,World world,BlockPos pos,PlayerEntity player,Hand hand,BlockHitResult hit){
        if(player.isSpectator())return ActionResult.FAIL;
        if(!world.isClient)player.openHandledScreen(new SimpleNamedScreenHandlerFactory((syncId,inventory,p)->new WitherForgingScreenHandler(syncId,inventory,ScreenHandlerContext.create(world,pos)),Text.translatable("block.tetanusmod.tetanus_wither_forging_table")));
        return ActionResult.success(world.isClient);
    }
}
