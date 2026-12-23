package com.railwayteam.railways.multiloader.neoforge;

import com.railwayteam.railways.multiloader.EntityTypeConfigurator;
import net.minecraft.world.entity.EntityType.Builder;

public class EntityTypeConfiguratorImpl extends EntityTypeConfigurator {
   private final Builder<?> builder;

   protected EntityTypeConfiguratorImpl(Builder<?> builder) {
      this.builder = builder;
   }

   public static EntityTypeConfigurator of(Object builder) {
      if (builder instanceof Builder<?> fabricBuilder) {
         return new EntityTypeConfiguratorImpl(fabricBuilder);
      } else {
         throw new IllegalArgumentException("builder must be an EntityType.Builder");
      }
   }

   @Override
   public EntityTypeConfigurator size(float width, float height) {
      this.builder.sized(width, height);
      return this;
   }

   @Override
   public EntityTypeConfigurator fireImmune() {
      this.builder.fireImmune();
      return this;
   }
}
