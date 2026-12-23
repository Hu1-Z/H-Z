package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.core.ModTags;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DeskBlock extends FurnitureHorizontalBlock implements BlockTagSupplier {
   private static final MapCodec<DeskBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(WoodType.CODEC.fieldOf("wood_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, DeskBlock::new)
   );
   protected final WoodType type;

   public DeskBlock(WoodType type, Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH)).setValue(LEFT, false))
            .setValue(RIGHT, false)
      );
      this.type = type;
   }

   public WoodType getWoodType() {
      return this.type;
   }

   protected MapCodec<? extends DeskBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape topShape = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);
      VoxelShape backLeftLegShape = Block.box(14.0, 0.0, 0.0, 16.0, 14.0, 2.0);
      VoxelShape backRightLegShape = Block.box(14.0, 0.0, 14.0, 16.0, 14.0, 16.0);
      VoxelShape frontLeftLegShape = Block.box(1.0, 0.0, 0.0, 3.0, 14.0, 2.0);
      VoxelShape frontRightLegShape = Block.box(1.0, 0.0, 14.0, 3.0, 14.0, 16.0);
      Builder<BlockState, VoxelShape> builder = new Builder();
      UnmodifiableIterator var8 = states.iterator();

      while (var8.hasNext()) {
         BlockState state = (BlockState)var8.next();
         Direction direction = (Direction)state.getValue(DIRECTION);
         boolean left = (Boolean)state.getValue(LEFT);
         boolean right = (Boolean)state.getValue(RIGHT);
         List<VoxelShape> shapes = new ArrayList<>();
         shapes.add(topShape);
         if (!left) {
            shapes.add(VoxelShapeHelper.rotateHorizontally(backRightLegShape, direction));
            shapes.add(VoxelShapeHelper.rotateHorizontally(frontRightLegShape, direction));
         }

         if (!right) {
            shapes.add(VoxelShapeHelper.rotateHorizontally(backLeftLegShape, direction));
            shapes.add(VoxelShapeHelper.rotateHorizontally(frontLeftLegShape, direction));
         }

         builder.put(state, VoxelShapeHelper.combine(shapes));
      }

      return builder.build();
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState newState, LevelAccessor level, BlockPos pos, BlockPos newPos) {
      Direction facing = (Direction)state.getValue(DIRECTION);
      boolean left = this.isConnectable(level, pos, facing.getClockWise(), facing);
      boolean right = this.isConnectable(level, pos, facing.getCounterClockWise(), facing);
      return (BlockState)((BlockState)state.setValue(LEFT, left)).setValue(RIGHT, right);
   }

   public boolean isConnectable(LevelAccessor level, BlockPos pos, Direction checkDirection, Direction tableDirection) {
      BlockState state = level.getBlockState(pos.relative(checkDirection));
      return state.getBlock() instanceof DeskBlock && state.getValue(DIRECTION) == tableDirection;
   }

   @Override
   protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{LEFT});
      builder.add(new Property[]{RIGHT});
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_AXE, ModTags.Blocks.TUCKABLE);
   }
}
