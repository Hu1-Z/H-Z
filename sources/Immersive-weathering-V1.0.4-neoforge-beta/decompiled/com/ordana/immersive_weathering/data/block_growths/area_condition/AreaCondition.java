package com.ordana.immersive_weathering.data.block_growths.area_condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.ordana.immersive_weathering.data.block_growths.growths.ConfigurableBlockGrowth;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface AreaCondition {
   AreaCondition EMPTY = new AreaCondition() {
      @Override
      public boolean test(BlockPos pos, Level level, ConfigurableBlockGrowth config) {
         return true;
      }

      @Override
      public int getMaxRange() {
         return 0;
      }

      @Override
      public AreaCondition.AreaConditionType<?> getType() {
         return null;
      }
   };
   Codec<AreaCondition> CODEC = AreaCondition.AreaConditionType.CODEC.dispatch("type", AreaCondition::getType, AreaCondition.AreaConditionType::codec);
   Map<String, AreaCondition.AreaConditionType<? extends AreaCondition>> TYPES = new HashMap<String, AreaCondition.AreaConditionType<? extends AreaCondition>>() {
      {
         this.put(AreaCheck.TYPE.name, AreaCheck.TYPE);
         this.put(NeighborCheck.TYPE.name, NeighborCheck.TYPE);
      }
   };

   static Optional<AreaCondition.AreaConditionType<? extends AreaCondition>> get(String name) {
      AreaCondition.AreaConditionType<?> r = TYPES.get(name);
      return r == null ? Optional.empty() : Optional.of((AreaCondition.AreaConditionType<? extends AreaCondition>)r);
   }

   boolean test(BlockPos var1, Level var2, ConfigurableBlockGrowth var3);

   int getMaxRange();

   AreaCondition.AreaConditionType<?> getType();

   record AreaConditionType<T extends AreaCondition>(MapCodec<T> codec, String name) {
      public static Codec<AreaCondition.AreaConditionType<?>> CODEC = Codec.STRING
         .flatXmap(
            name -> AreaCondition.get(name).<DataResult>map(DataResult::success).orElseGet(() -> DataResult.error(() -> "Unknown Area Condition: " + name)),
            t -> DataResult.success(t.name())
         );
   }
}
