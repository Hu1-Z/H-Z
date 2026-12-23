package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.core.ModTags;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TableBlock extends FurnitureBlock implements BlockTagSupplier {
   private static final MapCodec<TableBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(WoodType.CODEC.fieldOf("wood_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, TableBlock::new)
   );
   private final WoodType type;

   public TableBlock(WoodType type, Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(NORTH, false)).setValue(EAST, false))
               .setValue(SOUTH, false))
            .setValue(WEST, false)
      );
      this.type = type;
   }

   public WoodType getWoodType() {
      return this.type;
   }

   protected MapCodec<TableBlock> codec() {
      return CODEC;
   }

   protected ImmutableMap<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape topShape = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);
      VoxelShape topNorthEdgeShape = Block.box(0.0, 14.0, -1.0, 16.0, 16.0, 0.0);
      VoxelShape topEastEdgeShape = Block.box(16.0, 14.0, 0.0, 17.0, 16.0, 16.0);
      VoxelShape topSouthEdgeShape = Block.box(0.0, 14.0, 16.0, 16.0, 16.0, 17.0);
      VoxelShape topWestEdgeShape = Block.box(-1.0, 14.0, 0.0, 0.0, 16.0, 16.0);
      VoxelShape northWestTopCornerShape = Block.box(-1.0, 14.0, -1.0, 0.0, 16.0, 0.0);
      VoxelShape northEastTopCornerShape = Block.box(16.0, 14.0, -1.0, 17.0, 16.0, 0.0);
      VoxelShape southWestTopCornerShape = Block.box(-1.0, 14.0, 16.0, 0.0, 16.0, 17.0);
      VoxelShape southEastTopCornerShape = Block.box(16.0, 14.0, 16.0, 17.0, 16.0, 17.0);
      VoxelShape northWestLegShape = Block.box(0.0, 0.0, 0.0, 2.0, 14.0, 2.0);
      VoxelShape northEastLegShape = Block.box(14.0, 0.0, 0.0, 16.0, 14.0, 2.0);
      VoxelShape southWestLegShape = Block.box(0.0, 0.0, 14.0, 2.0, 14.0, 16.0);
      VoxelShape southEastLegShape = Block.box(14.0, 0.0, 14.0, 16.0, 14.0, 16.0);
      Builder<BlockState, VoxelShape> builder = new Builder();
      UnmodifiableIterator var16 = states.iterator();

      while (var16.hasNext()) {
         BlockState state = (BlockState)var16.next();
         boolean north = (Boolean)state.getValue(NORTH);
         boolean east = (Boolean)state.getValue(EAST);
         boolean south = (Boolean)state.getValue(SOUTH);
         boolean west = (Boolean)state.getValue(WEST);
         List<VoxelShape> shapes = new ArrayList<>();
         shapes.add(topShape);
         if (!north) {
            shapes.add(topNorthEdgeShape);
            if (!east) {
               shapes.add(northEastTopCornerShape);
               shapes.add(northEastLegShape);
            }

            if (!west) {
               shapes.add(northWestTopCornerShape);
               shapes.add(northWestLegShape);
            }
         }

         if (!east) {
            shapes.add(topEastEdgeShape);
         }

         if (!south) {
            shapes.add(topSouthEdgeShape);
            if (!east) {
               shapes.add(southEastTopCornerShape);
               shapes.add(southEastLegShape);
            }

            if (!west) {
               shapes.add(southWestTopCornerShape);
               shapes.add(southWestLegShape);
            }
         }

         if (!west) {
            shapes.add(topWestEdgeShape);
         }

         builder.put(state, VoxelShapeHelper.combine(shapes));
      }

      return builder.build();
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
      return this.shapes.get(state);
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState newState, LevelAccessor level, BlockPos pos, BlockPos newPos) {
      boolean north = level.getBlockState(pos.north()).getBlock() instanceof TableBlock;
      boolean east = level.getBlockState(pos.east()).getBlock() instanceof TableBlock;
      boolean south = level.getBlockState(pos.south()).getBlock() instanceof TableBlock;
      boolean west = level.getBlockState(pos.west()).getBlock() instanceof TableBlock;
      return (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, north)).setValue(EAST, east)).setValue(SOUTH, south))
         .setValue(WEST, west);
   }

   protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{NORTH});
      builder.add(new Property[]{EAST});
      builder.add(new Property[]{SOUTH});
      builder.add(new Property[]{WEST});
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_AXE, ModTags.Blocks.TUCKABLE);
   }
}
