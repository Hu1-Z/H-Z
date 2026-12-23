package com.railwayteam.railways.content.buffer.single_deco;

import com.mojang.serialization.MapCodec;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class GenericDyeableSingleBufferBlock extends AbstractDyeableSingleBufferBlock {
   public static final MapCodec<GenericDyeableSingleBufferBlock> CODEC = simpleCodec(p -> new GenericDyeableSingleBufferBlock(p, null));
   protected final VoxelShaper shaper;

   public GenericDyeableSingleBufferBlock(Properties properties, VoxelShaper shaper) {
      super(properties);
      this.shaper = shaper;
   }

   protected MapCodec<? extends GenericDyeableSingleBufferBlock> codec() {
      return CODEC;
   }

   public static NonNullFunction<Properties, GenericDyeableSingleBufferBlock> createFactory(VoxelShaper shaper) {
      return properties -> new GenericDyeableSingleBufferBlock(properties, shaper);
   }

   @Override
   protected BlockState cycleStyle(BlockState originalState, Direction targetedFace) {
      return originalState;
   }

   @Override
   protected VoxelShaper getShaper(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.shaper;
   }
}
