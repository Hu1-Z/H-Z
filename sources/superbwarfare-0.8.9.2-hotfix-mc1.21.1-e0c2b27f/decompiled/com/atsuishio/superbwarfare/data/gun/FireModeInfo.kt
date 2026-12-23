package com.atsuishio.superbwarfare.data.gun

import com.atsuishio.superbwarfare.data.DeserializeFromString
import com.atsuishio.superbwarfare.data.JsonPropertyModifier
import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.PropertyModifier
import com.atsuishio.superbwarfare.data.STOFactory
import com.atsuishio.superbwarfare.data.StringInstanceBuilder
import com.google.gson.JsonObject
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@STOFactory(factory = FireModeInfo.FireModeInfoInstanceBuilder::class)
@Serializable
public class FireModeInfo : DeserializeFromString, PropertyModifier<GunData, DefaultGunData> {
   @SerialName("Mode")
   public final var mode: FireMode? = FireMode.SEMI
      private set

   @SerialName("Name")
   public final var name: String = "Semi"
      private set

   @SerialName("Override")
   public final var override: JsonObject?

   @Transient
   private final val jsonPropModifier: JsonPropertyModifier<GunData, DefaultGunData> = JsonPropertyModifier(GunProp.Companion.entries)

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/FireModeInfo##Lambda_0_213()),
      null,
      null
   );

   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      this.jsonPropModifier.update(this.override)
      this.jsonPropModifier.modifyProperty(modifier)
   }

   public fun init() {
   }

   public override fun deserializeFromString(str: String) {
      this.init()
      this.mode = FireMode.Companion.tryParse(str)
      this.name = str
   }

   public companion object {
      public fun serializer(): KSerializer<FireModeInfo> {
         return FireModeInfo.$serializer.INSTANCE as KSerializer<FireModeInfo>
      }
   }

   public object FireModeInfoInstanceBuilder : StringInstanceBuilder<FireModeInfo> {
      public open fun fromString(value: String): FireModeInfo {
         val var2: FireModeInfo = FireModeInfo()
         var2.init()
         var2.mode = FireMode.Companion.tryParse(value)
         var2.name = value
         return var2
      }
   }
}
