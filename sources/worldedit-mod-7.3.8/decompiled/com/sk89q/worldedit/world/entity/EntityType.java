package com.sk89q.worldedit.world.entity;

import com.sk89q.worldedit.registry.Keyed;
import com.sk89q.worldedit.registry.NamespacedRegistry;

public record EntityType(String id) implements Keyed {
   public static final NamespacedRegistry<EntityType> REGISTRY = new NamespacedRegistry<>("entity type", true);

   public EntityType {
      if (!id.contains(":")) {
         id = "minecraft:" + id;
      }
   }

   public String getName() {
      return this.id();
   }

   @Override
   public String toString() {
      return this.id();
   }
}
