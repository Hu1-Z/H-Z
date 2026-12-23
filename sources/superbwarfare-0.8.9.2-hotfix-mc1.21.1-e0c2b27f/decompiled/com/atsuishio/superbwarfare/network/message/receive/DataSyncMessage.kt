package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.DataLoader
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import com.atsuishio.superbwarfare.tools.JavaUtilKt
import java.lang.reflect.Type
import java.util.function.Consumer
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializersKt
import kotlinx.serialization.json.Json
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class DataSyncMessage(path: String, jsonData: String) : ClientPacketPayload {
   public final val path: String
   public final val jsonData: String

   init {
      this.path = path
      this.jsonData = jsonData
   }

   public override fun IPayloadContext.handler() {
      val var10000: DataLoader.GeneralData = DataLoader.INSTANCE.LOADED_DATA.get(this.path)
      if (var10000 == null) {
         Mod.LOGGER.error("unknown data path ${this.path}!")
      } else {
         var var8: Any
         if (var10000.isKtData) {
            var8 = DataLoader.INSTANCE.JSON
            val var10001: Type = var10000.mapType.getType()
            var8 = (Json)var8.decodeFromString(SerializersKt.serializer(var10001) as DeserializationStrategy, this.jsonData)
         } else {
            var8 = (Json)DataLoader.GSON.fromJson(this.jsonData, var10000.mapType)
         }

         val map: java.util.Map = var8 as java.util.Map
         var10000.dataMap.clear()
         var10000.dataMap.putAll(map)
         val var9: Consumer = var10000.onReload
         if (var9 != null) {
            JavaUtilKt.invoke(var9, map)
         }
      }
   }

   public operator fun component1(): String {
      return this.path
   }

   public operator fun component2(): String {
      return this.jsonData
   }

   public fun copy(path: String = this.path, jsonData: String = this.jsonData): DataSyncMessage {
      return DataSyncMessage(path, jsonData)
   }

   public override fun toString(): String {
      return "DataSyncMessage(path=${this.path}, jsonData=${this.jsonData})"
   }

   public override fun hashCode(): Int {
      return this.path.hashCode() * 31 + this.jsonData.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is DataSyncMessage && this.path == (other as DataSyncMessage).path && this.jsonData == (other as DataSyncMessage).jsonData
      }
   }

   public companion object {
      public fun serializer(): KSerializer<DataSyncMessage> {
         return DataSyncMessage.$serializer.INSTANCE as KSerializer<DataSyncMessage>
      }
   }
}
