package com.github.razorplay01.sway.api.behavior;

import java.util.Objects;
import net.minecraft.resources.ResourceLocation;

public final class BehaviorKey {
   private final ResourceLocation id;

   private BehaviorKey(ResourceLocation id) {
      this.id = Objects.requireNonNull(id, "id");
   }

   public static BehaviorKey create(String namespace, String path) {
      return new BehaviorKey(ResourceLocation.parse(namespace + ":" + path));
   }

   public static BehaviorKey fromVanilla(String path) {
      return create("sway", path);
   }

   public ResourceLocation getId() {
      return this.id;
   }

   public String getNamespace() {
      return this.id.getNamespace();
   }

   public String getPath() {
      return this.id.getPath();
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return o instanceof BehaviorKey that ? this.id.equals(that.id) : false;
      }
   }

   @Override
   public int hashCode() {
      return this.id.hashCode();
   }

   @Override
   public String toString() {
      return this.id.toString();
   }
}
