package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.collect.ImmutableMap.Builder;
import com.mrcrayfish.furniture.refurbished.blockentity.KitchenDrawerBlockEntity;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public abstract class KitchenDrawerBlock extends FurnitureHorizontalEntityBlock implements IKitchenCabinetry {
   public KitchenDrawerBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH)).setValue(OPEN, false)
      );
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape topShape = Block.box(0.0, 13.0, 0.0, 16.0, 16.0, 16.0);
      VoxelShape baseShape = Block.box(2.0, 0.0, 0.0, 16.0, 13.0, 16.0);
      VoxelShape drawShape = Block.box(-3.0, 7.0, 0.0, 2.0, 13.0, 16.0);
      Builder<BlockState, VoxelShape> builder = new Builder();
      UnmodifiableIterator var6 = states.iterator();

      while (var6.hasNext()) {
         BlockState state = (BlockState)var6.next();
         Direction direction = (Direction)state.getValue(DIRECTION);
         boolean open = (Boolean)state.getValue(OPEN);
         List<VoxelShape> shapes = new ArrayList<>();
         shapes.add(topShape);
         shapes.add(VoxelShapeHelper.rotateHorizontally(baseShape, direction));
         if (open) {
            shapes.add(VoxelShapeHelper.rotateHorizontally(drawShape, direction));
         }

         builder.put(state, VoxelShapeHelper.combine(shapes));
      }

      return builder.build();
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      if (((Direction)state.getValue(DIRECTION)).getOpposite() == result.getDirection()) {
         if (!level.isClientSide() && level.getBlockEntity(pos) instanceof KitchenDrawerBlockEntity drawer) {
            player.openMenu(drawer);
            return InteractionResult.CONSUME;
         } else {
            return InteractionResult.SUCCESS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{OPEN});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new KitchenDrawerBlockEntity(pos, state);
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (level.getBlockEntity(pos) instanceof KitchenDrawerBlockEntity blockEntity) {
         blockEntity.updateOpenerCount();
      }
   }

   @Override
   public Direction getDirection(BlockState state) {
      return (Direction)state.getValue(DIRECTION);
   }
}
