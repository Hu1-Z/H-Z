package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.collect.ImmutableMap.Builder;
import com.mrcrayfish.furniture.refurbished.blockentity.KitchenSinkBlockEntity;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public abstract class KitchenSinkBlock extends FurnitureHorizontalEntityBlock implements IKitchenCabinetry {
   public KitchenSinkBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH));
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape topShape = Block.box(0.0, 8.0, 0.0, 16.0, 16.0, 16.0);
      VoxelShape baseShape = Block.box(2.0, 0.0, 0.0, 16.0, 8.0, 16.0);
      VoxelShape sinkShape = Block.box(2.0, 8.0, 2.0, 12.0, 16.0, 14.0);
      Builder<BlockState, VoxelShape> builder = new Builder();
      UnmodifiableIterator var6 = states.iterator();

      while (var6.hasNext()) {
         BlockState state = (BlockState)var6.next();
         Direction direction = (Direction)state.getValue(DIRECTION);
         List<VoxelShape> shapes = new ArrayList<>();
         shapes.add(Shapes.joinUnoptimized(topShape, VoxelShapeHelper.rotateHorizontally(sinkShape, direction), BooleanOp.ONLY_FIRST));
         shapes.add(VoxelShapeHelper.rotateHorizontally(baseShape, direction));
         builder.put(state, VoxelShapeHelper.combine(shapes));
      }

      return builder.build();
   }

   public ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result
   ) {
      return level.getBlockEntity(pos) instanceof KitchenSinkBlockEntity sink
         ? sink.interact(player, hand, result)
         : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new KitchenSinkBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide() ? createTicker(type, (BlockEntityType)ModBlockEntities.KITCHEN_SINK.get(), KitchenSinkBlockEntity::clientTick) : null;
   }

   @Override
   public Direction getDirection(BlockState state) {
      return (Direction)state.getValue(DIRECTION);
   }
}
