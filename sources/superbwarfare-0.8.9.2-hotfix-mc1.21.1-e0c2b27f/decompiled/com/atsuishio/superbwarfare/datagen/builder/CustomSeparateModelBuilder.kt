package com.atsuishio.superbwarfare.datagen.builder

import com.google.common.base.Preconditions
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.LinkedHashMap
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemDisplayContext
import net.neoforged.neoforge.client.model.generators.CustomLoaderBuilder
import net.neoforged.neoforge.client.model.generators.ModelBuilder
import net.neoforged.neoforge.common.data.ExistingFileHelper

public open class CustomSeparateModelBuilder<T extends ModelBuilder<T>> protected constructor(parent: Any, existingFileHelper: ExistingFileHelper) : CustomLoaderBuilder(
      ResourceLocation.parse("neoforge:separate_transforms"), parent, existingFileHelper, true
   ) {
   private final var base: String?
   private final val childModels: MutableMap<String, String> = LinkedHashMap() as java.util.Map
   private final val texture: MutableMap<String, ResourceLocation> = LinkedHashMap() as java.util.Map

   public fun base(location: String): CustomSeparateModelBuilder<Any> {
      Preconditions.checkNotNull(location, "location must not be null", arrayOfNulls(0))
      this.base = location
      return this
   }

   public fun perspective(perspective: ItemDisplayContext, location: String): CustomSeparateModelBuilder<Any> {
      Preconditions.checkNotNull(perspective, "perspective must not be null", arrayOfNulls(0))
      Preconditions.checkNotNull(location, "location must not be null", arrayOfNulls(0))
      this.childModels.put(perspective.getSerializedName(), location)
      return this
   }

   public fun texture(name: String, location: ResourceLocation): CustomSeparateModelBuilder<Any> {
      Preconditions.checkNotNull(name, "name must not be null", arrayOfNulls(0))
      Preconditions.checkNotNull(location, "location must not be null", arrayOfNulls(0))
      this.texture.put(name, location)
      return this
   }

   public open fun toJson(json: JsonObject): JsonObject {
      val var10000: JsonObject = super.toJson(json)
      if (this.base != null) {
         val parts: JsonObject = JsonObject()
         parts.addProperty("parent", this.base)
         var10000.add("base", parts as JsonElement)
      }

      val var8: JsonObject = JsonObject()

      for (entry in this.childModels.entrySet()) {
         val entryx: JsonObject = JsonObject()
         entryx.addProperty("parent", entry.getValue() as java.lang.String)
         var8.add(entry.getKey() as java.lang.String, entryx as JsonElement)
      }

      var10000.add("perspectives", var8 as JsonElement)
      val var9: JsonObject = JsonObject()

      for (var11 in this.texture.entrySet()) {
         var9.addProperty(var11.getKey() as java.lang.String, (var11.getValue() as ResourceLocation).toString())
      }

      var10000.add("textures", var9 as JsonElement)
      return var10000
   }

   public companion object {
      public fun <T : ModelBuilder<T>> begin(parent: T, existingFileHelper: ExistingFileHelper): CustomSeparateModelBuilder<T> {
         return CustomSeparateModelBuilder<>((T)parent, existingFileHelper)
      }
   }
}
