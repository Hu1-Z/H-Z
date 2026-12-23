package com.tacz.guns.entity.sync.core;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public record SyncedClassKey<E extends Entity>(Class<E> entityClass, ResourceLocation id) {
   public static final SyncedClassKey<LivingEntity> LIVING_ENTITY = new SyncedClassKey((Class<E>)LivingEntity.class, ResourceLocation.parse("living_entity"));

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         SyncedClassKey<?> that = (SyncedClassKey<?>)o;
         return this.entityClass.getName().equals(that.entityClass.getName());
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.entityClass.getName().hashCode();
   }
}
