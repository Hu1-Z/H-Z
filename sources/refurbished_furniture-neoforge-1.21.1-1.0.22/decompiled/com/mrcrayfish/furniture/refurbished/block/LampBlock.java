package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.blockentity.LightingBlockEntity;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class LampBlock extends FurnitureEntityBlock implements BlockTagSupplier {
   private static final MapCodec<LampBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(DyeColor.CODEC.fieldOf("color").forGetter(block -> block.color), propertiesCodec()).apply(builder, LampBlock::new)
   );
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   private final DyeColor color;

   public LampBlock(DyeColor color, Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.getStateDefinition().any()).setValue(POWERED, false));
      this.color = color;
   }

   public DyeColor getDyeColor() {
      return this.color;
   }

   protected MapCodec<LampBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape baseShape = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);
      VoxelShape shadeShape = Block.box(3.0, 5.0, 3.0, 13.0, 14.0, 13.0);
      VoxelShape lampShape = VoxelShapeHelper.combine(List.of(baseShape, shadeShape));
      return ImmutableMap.copyOf(states.stream().collect(Collectors.toMap(state -> (BlockState)state, state -> lampShape)));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{POWERED});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new LightingBlockEntity(pos, state);
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_AXE);
   }

   public static int light(BlockState state) {
      return state.getValue(POWERED) ? 15 : 0;
   }
}
