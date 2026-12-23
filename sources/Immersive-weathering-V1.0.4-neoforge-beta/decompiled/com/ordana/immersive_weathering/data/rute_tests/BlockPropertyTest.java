package com.ordana.immersive_weathering.data.rute_tests;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ordana.immersive_weathering.data.block_growths.Operator;
import com.ordana.immersive_weathering.reg.ModRuleTests;
import com.ordana.immersive_weathering.util.StrOpt;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTestType;
import org.jetbrains.annotations.Nullable;

public class BlockPropertyTest extends RuleTest {
   public static final MapCodec<BlockPropertyTest> CODEC = BlockPropertyTest.PropPredicate.CODEC
      .listOf()
      .fieldOf("properties")
      .xmap(BlockPropertyTest::new, t -> t.propPredicates);
   private final List<BlockPropertyTest.PropPredicate> propPredicates;

   private BlockPropertyTest(List<BlockPropertyTest.PropPredicate> propPredicates) {
      this.propPredicates = propPredicates;
   }

   public boolean test(BlockState state, RandomSource random) {
      for (BlockPropertyTest.PropPredicate p : this.propPredicates) {
         if (!p.test(state)) {
            return false;
         }
      }

      return true;
   }

   protected RuleTestType<BlockPropertyTest> getType() {
      return ModRuleTests.BLOCK_PROPERTY_TEST.get();
   }

   protected static Codec<Comparable<?>> valueCodec(Property<?> property) {
      return Codec.STRING
         .flatXmap(
            string -> property.getValue(string)
               .<DataResult>map(DataResult::success)
               .orElseGet(() -> DataResult.error(() -> "Unknown Property value" + string + " in " + property)),
            value -> DataResult.success(value.toString())
         );
   }

   protected static Codec<Property<? extends Comparable<?>>> propertyCodec(BlockState state) {
      return Codec.STRING.flatXmap(string -> {
         for (Property<?> p : state.getProperties()) {
            if (p.getName().equals(string)) {
               return DataResult.success(p);
            }
         }

         return DataResult.error(() -> "Unknown Property " + string + " in " + state);
      }, property1 -> DataResult.success(property1.getName()));
   }

   private static final class PropPredicate implements Predicate<BlockState> {
      public static Codec<BlockPropertyTest.PropPredicate> CODEC = RecordCodecBuilder.create(
         i -> i.group(
               BuiltInRegistries.BLOCK.byNameCodec().fieldOf("from_block").forGetter(BlockPropertyTest.PropPredicate::getFromBlock),
               Codec.STRING.fieldOf("property").forGetter(p -> p.getProperty().getName()),
               StrOpt.of(Codec.STRING, "value").forGetter(p -> p.getTargetValue().map(Object::toString)),
               StrOpt.of(Operator.CODEC, "operator", Operator.EQUAL).forGetter(BlockPropertyTest.PropPredicate::getOperator)
            )
            .apply(i, (block, propName, valStr, op) -> {
               BlockState state = block.defaultBlockState();
               Property<?> property = null;

               for (Property<?> p : state.getProperties()) {
                  if (p.getName().equals(propName)) {
                     property = p;
                     break;
                  }
               }

               if (property == null) {
                  throw new IllegalStateException("Unknown property " + propName + " on block " + block);
               }

               Property<?> resolvedProperty = property;
               Optional<Comparable<?>> value = valStr.flatMap(s -> resolvedProperty.getValue(s).map(c -> (Comparable<?>)c));
               return new BlockPropertyTest.PropPredicate(block, resolvedProperty, value, op);
            })
      );
      private final Block fromBlock;
      private final Property<?> property;
      private final Operator operator;
      @Nullable
      private final Comparable<?> targetValue;
      private final Integer intValue;

      public PropPredicate(Block fromBlock, Property<?> property, Optional<Comparable<?>> value, Operator operator) {
         this.property = property;
         this.targetValue = value.orElse(null);
         this.fromBlock = fromBlock;
         this.operator = operator;
         if (property instanceof IntegerProperty && operator != null && this.targetValue instanceof Integer i) {
            this.intValue = i;
         } else {
            this.intValue = null;
         }
      }

      public Block getFromBlock() {
         return this.fromBlock;
      }

      public Optional<Comparable<?>> getTargetValue() {
         return Optional.ofNullable(this.targetValue);
      }

      public Property<?> getProperty() {
         return this.property;
      }

      public Operator getOperator() {
         return this.operator;
      }

      public boolean test(BlockState state) {
         Optional<? extends Comparable<?>> val = state.getOptionalValue(this.property);
         if (val.isPresent()) {
            return this.intValue != null ? this.operator.apply((Integer)val.get(), this.intValue) : this.targetValue == null || val.get() == this.targetValue;
         } else {
            return false;
         }
      }
   }
}
