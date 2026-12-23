package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import net.minecraft.resources.ResourceLocation

public data class VehicleModelEntry(instance: VehicleModelInstance, texture: ResourceLocation, emissiveTexture: ResourceLocation?, lodDistance: Int) {
   public final val instance: VehicleModelInstance
   public final val texture: ResourceLocation
   public final val emissiveTexture: ResourceLocation?
   public final val lodDistance: Int

   init {
      this.instance = instance
      this.texture = texture
      this.emissiveTexture = emissiveTexture
      this.lodDistance = lodDistance
   }

   public fun isLOD(): Boolean {
      return this.lodDistance > 0
   }

   public operator fun component1(): VehicleModelInstance {
      return this.instance
   }

   public operator fun component2(): ResourceLocation {
      return this.texture
   }

   public operator fun component3(): ResourceLocation? {
      return this.emissiveTexture
   }

   public operator fun component4(): Int {
      return this.lodDistance
   }

   public fun copy(
      instance: VehicleModelInstance = this.instance,
      texture: ResourceLocation = this.texture,
      emissiveTexture: ResourceLocation? = this.emissiveTexture,
      lodDistance: Int = this.lodDistance
   ): VehicleModelEntry {
      return VehicleModelEntry(instance, texture, emissiveTexture, lodDistance)
   }

   public override fun toString(): String {
      return "VehicleModelEntry(instance=${this.instance}, texture=${this.texture}, emissiveTexture=${this.emissiveTexture}, lodDistance=${this.lodDistance})"
   }

   public override fun hashCode(): Int {
      return ((this.instance.hashCode() * 31 + this.texture.hashCode()) * 31 + (if (this.emissiveTexture == null) 0 else this.emissiveTexture.hashCode())) * 31
         + Integer.hashCode(this.lodDistance)
      }

   public override operator fun equals(other: Any?): Boolean {
      label40@
      if (this === other) {
         return true
      } else {
         return other is VehicleModelEntry
            && this.instance == (other as VehicleModelEntry).instance
            && this.texture == (other as VehicleModelEntry).texture
            && this.emissiveTexture == (other as VehicleModelEntry).emissiveTexture
            && this.lodDistance == (other as VehicleModelEntry).lodDistance
         }
   }
}
