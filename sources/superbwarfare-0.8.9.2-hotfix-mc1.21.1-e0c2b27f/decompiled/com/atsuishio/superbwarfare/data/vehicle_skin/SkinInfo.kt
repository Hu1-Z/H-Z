package com.atsuishio.superbwarfare.data.vehicle_skin

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class SkinInfo(id: String = "vanilla", name: String = "Vanilla", description: String = "", texture: String = "", priority: Int = 0) {
   @SerialName("Id")
   public final val id: String

   @SerialName("Name")
   public final val name: String

   @SerialName("Description")
   public final val description: String

   @SerialName("Texture")
   public final val texture: String

   @SerialName("Priority")
   public final val priority: Int

   init {
      this.id = id
      this.name = name
      this.description = description
      this.texture = texture
      this.priority = priority
   }

   public operator fun component1(): String {
      return this.id
   }

   public operator fun component2(): String {
      return this.name
   }

   public operator fun component3(): String {
      return this.description
   }

   public operator fun component4(): String {
      return this.texture
   }

   public operator fun component5(): Int {
      return this.priority
   }

   public fun copy(
      id: String = this.id,
      name: String = this.name,
      description: String = this.description,
      texture: String = this.texture,
      priority: Int = this.priority
   ): SkinInfo {
      return SkinInfo(id, name, description, texture, priority)
   }

   public override fun toString(): String {
      return "SkinInfo(id=${this.id}, name=${this.name}, description=${this.description}, texture=${this.texture}, priority=${this.priority})"
   }

   public override fun hashCode(): Int {
      return (((this.id.hashCode() * 31 + this.name.hashCode()) * 31 + this.description.hashCode()) * 31 + this.texture.hashCode()) * 31
         + Integer.hashCode(this.priority)
      }

   public override operator fun equals(other: Any?): Boolean {
      label46@
      if (this === other) {
         return true
      } else {
         return other is SkinInfo
            && this.id == (other as SkinInfo).id
            && this.name == (other as SkinInfo).name
            && this.description == (other as SkinInfo).description
            && this.texture == (other as SkinInfo).texture
            && this.priority == (other as SkinInfo).priority
         }
   }

   fun SkinInfo() {
      this(null, null, null, null, 0, 31, null)
   }

   public companion object {
      public fun serializer(): KSerializer<SkinInfo> {
         return SkinInfo.$serializer.INSTANCE as KSerializer<SkinInfo>
      }
   }
}
