package com.ordana.immersive_weathering.data.fluid_generators.builtin;

import com.mojang.serialization.MapCodec;
import com.ordana.immersive_weathering.blocks.mossy.Mossable;
import com.ordana.immersive_weathering.data.fluid_generators.IFluidGenerator;
import com.ordana.immersive_weathering.util.Weatherable;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class BurnMossGenerator implements IFluidGenerator {
   public static final BurnMossGenerator INSTANCE = new BurnMossGenerator();
   public static final MapCodec<BurnMossGenerator> CODEC = MapCodec.unit(() -> INSTANCE);
   public static final IFluidGenerator.Type<BurnMossGenerator> TYPE = new IFluidGenerator.Type<>(CODEC, "burn_moss");

   @Override
   public Optional<BlockPos> tryGenerating(List<Direction> possibleFlowDir, BlockPos pos, Level level, Map<Direction, BlockState> neighborCache) {
      for (Direction d : possibleFlowDir) {
         BlockPos p = pos.relative(d);
         BlockState state = neighborCache.computeIfAbsent(d, c -> level.getBlockState(p));
         BlockState s = Mossable.getUnaffectedMossBlock(state);
         if (s != state) {
            level.setBlockAndUpdate(p, (BlockState)s.setValue(Mossable.WEATHERABLE, Weatherable.WeatheringState.STABLE));
            return Optional.of(p);
         }
      }

      return Optional.empty();
   }

   @Override
   public Fluid getFluid() {
      return Fluids.LAVA;
   }

   @Override
   public IFluidGenerator.FluidType getFluidType() {
      return IFluidGenerator.FluidType.BOTH;
   }

   @Override
   public IFluidGenerator.Type<?> getType() {
      return TYPE;
   }

   @Override
   public int getPriority() {
      return 0;
   }
}
