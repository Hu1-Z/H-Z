package com.raiiiden.packengine.engine.anim;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public enum LoopType {
   DEFAULT,
   PLAY_ONCE,
   HOLD_ON_LAST_FRAME,
   LOOP;

   public static LoopType fromJson(JsonElement json) {
      if (json instanceof JsonPrimitive primitive) {
         if (primitive.isBoolean()) {
            return primitive.getAsBoolean() ? LOOP : PLAY_ONCE;
         }

         if (primitive.isString()) {
            return switch (primitive.getAsString()) {
               case "loop" -> LOOP;
               case "hold_on_last_frame" -> HOLD_ON_LAST_FRAME;
               case "default" -> DEFAULT;
               default -> PLAY_ONCE;
            };
         } else {
            return PLAY_ONCE;
         }
      } else {
         return PLAY_ONCE;
      }
   }
}
