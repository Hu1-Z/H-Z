package com.railwayteam.railways.compat.tracks;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class SoftIngredient {
   public final ResourceLocation item;

   private SoftIngredient(ResourceLocation item) {
      this.item = item;
   }

   public static SoftIngredient of(ResourceLocation item) {
      return new SoftIngredient(item);
   }

   @NotNull
   public JsonElement toJson() {
      JsonObject jsonobject = new JsonObject();
      jsonobject.addProperty("item", this.item.toString());
      return jsonobject;
   }

   public boolean isEmpty() {
      return false;
   }
}
