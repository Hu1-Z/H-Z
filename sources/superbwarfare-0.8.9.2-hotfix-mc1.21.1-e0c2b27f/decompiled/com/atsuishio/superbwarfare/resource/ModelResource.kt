package com.atsuishio.superbwarfare.resource

import com.atsuishio.superbwarfare.data.ObjectToList
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.resources.ResourceLocation

@Serializable
public class ModelResource {
   @SerialName("Animation")
   public final var animation: ResourceLocation?
      private set

   @SerialName("Model")
   public final var model: ResourceLocation?
      private set

   @SerialName("LODModel")
   private final var lodModel: ObjectToList<ResourceLocation>? = ObjectToList()

   @SerialName("Texture")
   public final var texture: ResourceLocation?
      private set

   @SerialName("LODTexture")
   private final var lodTexture: ObjectToList<ResourceLocation>?

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/resource/ModelResource##Lambda_0_193()),
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/resource/ModelResource##Lambda_1_193())
   );

   public fun hasLOD(): Boolean {
      if (this.lodModel != null) {
         val var10000: ObjectToList = this.lodModel
         if (!var10000.list.isEmpty()) {
            return true
         }
      }

      return false
   }

   public fun getLODModel(level: Int): ResourceLocation? {
      if (level >= 1 && this.lodModel != null) {
         var var10000: ObjectToList = this.lodModel
         if (!var10000.list.isEmpty()) {
            val var3: Int = level - 1
            val var10001: ObjectToList = this.lodModel
            val availableLevel: Int = Math.min(var3, var10001.list.size() - 1)
            var10000 = this.lodModel
            return var10000.list.get(availableLevel) as ResourceLocation
         }
      }

      return this.model
   }

   public fun getLODTexture(level: Int): ResourceLocation? {
      if (level >= 1 && this.lodTexture != null) {
         var var10000: ObjectToList = this.lodTexture
         if (!var10000.list.isEmpty()) {
            val var3: Int = level - 1
            val var10001: ObjectToList = this.lodTexture
            val availableLevel: Int = Math.min(var3, var10001.list.size() - 1)
            var10000 = this.lodTexture
            return var10000.list.get(availableLevel) as ResourceLocation
         }
      }

      return this.texture
   }

   public companion object {
      public fun serializer(): KSerializer<ModelResource> {
         return ModelResource.$serializer.INSTANCE as KSerializer<ModelResource>
      }
   }
}
