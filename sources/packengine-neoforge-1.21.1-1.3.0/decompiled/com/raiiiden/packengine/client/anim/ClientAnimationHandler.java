package com.raiiiden.packengine.client.anim;

import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.network.AnimationPacket;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ClientAnimationHandler {
   private ClientAnimationHandler() {
   }

   public static void handle(AnimationPacket msg) {
      if (BuiltInRegistries.ITEM.get(msg.item()) instanceof PackEngineItem item) {
         if (msg.stop()) {
            ItemAnimations.stop(msg.holderId(), item, msg.trigger());
         } else {
            ItemAnimations.trigger(msg.holderId(), item, msg.trigger());
         }
      }
   }
}
