package com.ordana.immersive_weathering.data.position_tests;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ordana.immersive_weathering.util.StrOpt;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class EntityTest implements IPositionRuleTest {
   public static final String NAME = "entity_test";
   public static final MapCodec<EntityTest> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).fieldOf("targets").forGetter(EntityTest::getTargets),
            IntProvider.codec(0, 100).fieldOf("count").forGetter(EntityTest::getIntProvider),
            Codec.intRange(0, 64).fieldOf("radius").forGetter(EntityTest::getSize),
            StrOpt.of(Codec.BOOL, "less_than").forGetter(EntityTest::isLessThan),
            StrOpt.of(Direction.CODEC, "look_direction").forGetter(EntityTest::getDirection),
            StrOpt.of(Codec.INT, "offset").forGetter(EntityTest::getOffset)
         )
         .apply(i, EntityTest::new)
   );
   static final IPositionRuleTest.Type<EntityTest> TYPE = new IPositionRuleTest.Type<>(CODEC, "entity_test");
   private final HolderSet<EntityType<?>> targets;
   private final IntProvider intProvider;
   private final boolean lessThan;
   private final int size;
   private final int offset;
   @Nullable
   private final Direction direction;

   private EntityTest(
      HolderSet<EntityType<?>> targets, IntProvider intProvider, int size, Optional<Boolean> lessThan, Optional<Direction> direction, Optional<Integer> offset
   ) {
      this.targets = targets;
      this.intProvider = intProvider;
      this.size = size;
      this.lessThan = lessThan.orElse(false);
      this.direction = direction.orElse(null);
      this.offset = offset.orElse(0);
   }

   public IntProvider getIntProvider() {
      return this.intProvider;
   }

   public HolderSet<EntityType<?>> getTargets() {
      return this.targets;
   }

   public int getSize() {
      return this.size;
   }

   public Optional<Boolean> isLessThan() {
      return Optional.of(this.lessThan);
   }

   public Optional<Integer> getOffset() {
      return Optional.of(this.offset);
   }

   public Optional<Direction> getDirection() {
      return Optional.ofNullable(this.direction);
   }

   @Override
   public boolean test(Supplier<Holder<Biome>> biome, BlockPos pos, Level level) {
      AABB aabb = new AABB(pos).inflate(this.size);
      if (this.direction != null && this.offset != 0) {
         aabb = aabb.move(this.direction.getStepX() * this.offset, this.direction.getStepY() * this.offset, this.direction.getStepZ() * this.offset);
      }

      List<Entity> list = level.getEntities((Entity)null, aabb, this::isEntityValid);
      int sampled = this.intProvider.sample(level.random);
      return this.lessThan ? list.size() <= sampled : list.size() >= sampled;
   }

   public boolean isEntityValid(Entity e) {
      return this.targets.contains(e.getType().builtInRegistryHolder());
   }

   @Override
   public IPositionRuleTest.Type<?> getType() {
      return TYPE;
   }
}
