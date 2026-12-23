package com.railwayteam.railways.multiloader;

import com.railwayteam.railways.multiloader.neoforge.EntityTypeConfiguratorImpl;

public abstract class EntityTypeConfigurator {
   public static EntityTypeConfigurator of(Object builder) {
      return EntityTypeConfiguratorImpl.of(builder);
   }

   public abstract EntityTypeConfigurator size(float var1, float var2);

   public abstract EntityTypeConfigurator fireImmune();
}
