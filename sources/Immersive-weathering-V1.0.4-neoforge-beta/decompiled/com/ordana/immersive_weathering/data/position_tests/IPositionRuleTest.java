package com.ordana.immersive_weathering.data.position_tests;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public interface IPositionRuleTest {
   IPositionRuleTest EMPTY = new IPositionRuleTest() {
      @Override
      public boolean test(Supplier<Holder<Biome>> biome, BlockPos pos, Level level) {
         return false;
      }

      @Override
      public IPositionRuleTest.Type<?> getType() {
         return null;
      }
   };
   Codec<IPositionRuleTest> CODEC = IPositionRuleTest.Type.CODEC.dispatch("type", IPositionRuleTest::getType, IPositionRuleTest.Type::codec);

   static void register() {
   }

   boolean test(Supplier<Holder<Biome>> var1, BlockPos var2, Level var3);

   IPositionRuleTest.Type<?> getType();

   record Type<T extends IPositionRuleTest>(MapCodec<T> codec, String name) {
      public static final Codec<IPositionRuleTest.Type<?>> CODEC = Codec.STRING
         .flatXmap(
            name -> ModPositionRuleTests.get(name)
               .<DataResult>map(DataResult::success)
               .orElseGet(() -> DataResult.error(() -> "Unknown Position Predicate: " + name)),
            t -> DataResult.success(t.name())
         );
   }
}
