package com.ordana.immersive_weathering.data.fluid_generators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.NotNull;

public interface IFluidGenerator extends Comparable<IFluidGenerator> {
   Codec<IFluidGenerator> CODEC = IFluidGenerator.Type.CODEC.dispatch("type", IFluidGenerator::getType, IFluidGenerator.Type::codec);

   Optional<BlockPos> tryGenerating(List<Direction> var1, BlockPos var2, Level var3, Map<Direction, BlockState> var4);

   Fluid getFluid();

   IFluidGenerator.FluidType getFluidType();

   IFluidGenerator.Type<?> getType();

   int getPriority();

   default SoundEvent getSound() {
      return null;
   }

   default int compareTo(@NotNull IFluidGenerator o) {
      return Integer.compare(this.getPriority(), o.getPriority());
   }

   enum FluidType implements StringRepresentable {
      BOTH("both"),
      FLOWING("flowing"),
      STILL("still");

      public static final Codec<IFluidGenerator.FluidType> CODEC = StringRepresentable.fromEnum(IFluidGenerator.FluidType::values);
      private final String name;

      FluidType(String name) {
         this.name = name;
      }

      public String getName() {
         return this.name;
      }

      public String getSerializedName() {
         return this.name;
      }

      public boolean isStill() {
         return this != FLOWING;
      }

      public boolean isFlowing() {
         return this != STILL;
      }
   }

   record Type<T extends IFluidGenerator>(MapCodec<T> codec, String name) {
      private static final Codec<IFluidGenerator.Type<?>> CODEC = Codec.STRING
         .flatXmap(
            name -> ModFluidGenerators.get(name)
               .<DataResult>map(DataResult::success)
               .orElseGet(() -> DataResult.error(() -> "Unknown Fluid Generator type: " + name)),
            t -> DataResult.success(t.name())
         );
   }
}
