package com.atsuishio.superbwarfare.api.event

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElementKt
import net.neoforged.bus.api.Event
import net.neoforged.bus.api.ICancellableEvent
import org.jetbrains.annotations.ApiStatus.AvailableSince

@AvailableSince("0.8.9")
public open class LoadingJsonEvent(id: String, jsonStr: String) : Event, ICancellableEvent {
   public final val id: String

   public final var jsonStr: String
      internal set

   init {
      this.id = id
      this.jsonStr = jsonStr
   }

   public final val asGsonObject: JsonObject
      public final get() {
         val var10000: JsonObject = JsonParser.parseString(this.jsonStr).getAsJsonObject()
         return var10000
      }


   public final val asJsonObject: kotlinx.serialization.json.JsonObject
      public final get() {
         return JsonElementKt.getJsonObject(Json.Default.parseToJsonElement(this.jsonStr))
      }

}
