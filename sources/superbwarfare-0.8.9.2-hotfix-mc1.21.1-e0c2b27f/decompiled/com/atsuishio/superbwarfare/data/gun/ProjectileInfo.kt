package com.atsuishio.superbwarfare.data.gun

import com.atsuishio.superbwarfare.data.DeserializeFromString
import com.atsuishio.superbwarfare.data.IDBasedData
import com.atsuishio.superbwarfare.data.STOFactory
import com.atsuishio.superbwarfare.data.StringInstanceBuilder
import com.google.gson.JsonObject
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@STOFactory(factory = ProjectileInfo.ProjectileInfoInstanceBuilder::class)
@Serializable
public class ProjectileInfo : IDBasedData<ProjectileInfo>, DeserializeFromString {
   @SerialName("Type")
   public final var itemId: String = "superbwarfare:projectile"

   @SerialName("Data")
   public final var data: JsonObject?
      private set

   public override fun getId(): String {
      return this.itemId
   }

   public override fun setId(id: String) {
      this.itemId = id
   }

   public override fun deserializeFromString(str: String) {
      this.itemId = str
   }

   public companion object {
      public fun serializer(): KSerializer<ProjectileInfo> {
         return ProjectileInfo.$serializer.INSTANCE as KSerializer<ProjectileInfo>
      }
   }

   public object ProjectileInfoInstanceBuilder : StringInstanceBuilder<ProjectileInfo> {
      public open fun fromString(value: String): ProjectileInfo {
         val var2: ProjectileInfo = ProjectileInfo()
         var2.itemId = value
         return var2
      }
   }
}
