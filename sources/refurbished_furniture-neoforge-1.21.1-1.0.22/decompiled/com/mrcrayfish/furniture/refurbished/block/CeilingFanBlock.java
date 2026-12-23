package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.blockentity.CeilingFanBlockEntity;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CeilingFanBlock extends FurnitureEntityBlock implements BlockTagSupplier {
   private static final MapCodec<CeilingFanBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(
            WoodType.CODEC.fieldOf("wood_type").forGetter(block -> block.woodType),
            MetalType.CODEC.fieldOf("metal_type").forGetter(block -> block.metalType),
            propertiesCodec()
         )
         .apply(builder, CeilingFanBlock::new)
   );
   private final WoodType woodType;
   private final MetalType metalType;

   public CeilingFanBlock(WoodType woodType, MetalType metalType, Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(FACING, Direction.NORTH)).setValue(POWERED, false))
            .setValue(LIT, false)
      );
      this.woodType = woodType;
      this.metalType = metalType;
   }

   public WoodType getWoodType() {
      return this.woodType;
   }

   public MetalType getMetalType() {
      return this.metalType;
   }

   protected MapCodec<CeilingFanBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape ceilingShape = Block.box(5.0, 7.5, 5.0, 11.0, 16.0, 11.0);
      VoxelShape wallShape = Block.box(7.5, 5.0, 5.0, 16.0, 11.0, 11.0);
      VoxelShape floorShape = Block.box(5.0, 0.0, 5.0, 11.0, 8.5, 11.0);
      return ImmutableMap.copyOf(states.stream().collect(Collectors.toMap(state -> (BlockState)state, state -> {
         return switch ((Direction)state.getValue(FACING)) {
            case UP -> ceilingShape;
            case DOWN -> floorShape;
            default -> VoxelShapeHelper.rotateHorizontally(wallShape, (Direction)state.getValue(FACING));
         };
      })));
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      level.setBlock(pos, (BlockState)state.setValue(LIT, !(Boolean)state.getValue(LIT)), 3);
      return InteractionResult.sidedSuccess(level.isClientSide());
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FACING});
      builder.add(new Property[]{POWERED});
      builder.add(new Property[]{LIT});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new CeilingFanBlockEntity(pos, state);
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_PICKAXE);
   }

   public static int light(BlockState state) {
      return state.getValue(POWERED) && state.getValue(LIT) ? 15 : 0;
   }
}
