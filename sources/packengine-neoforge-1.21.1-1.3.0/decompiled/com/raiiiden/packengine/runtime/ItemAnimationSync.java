package com.raiiiden.packengine.runtime;

import com.raiiiden.packengine.client.anim.ItemAnimations;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.network.AnimationPacket;
import com.raiiiden.packengine.network.PackEngineNetwork;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;

public final class ItemAnimationSync {
   private ItemAnimationSync() {
   }

   public static void trigger(Entity holder, PackEngineItem item, String trigger) {
      if (holder.level().isClientSide) {
         ItemAnimationSync.ClientBridge.trigger(holder.getId(), item, trigger);
      } else {
         PackEngineNetwork.sendToTrackingAndSelf(holder, packet(holder, item, trigger, false));
      }
   }

   public static void triggerForOthers(Entity holder, PackEngineItem item, String trigger) {
      if (!holder.level().isClientSide) {
         PackEngineNetwork.sendToTracking(holder, packet(holder, item, trigger, false));
      }
   }

   public static void stop(Entity holder, PackEngineItem item, String trigger) {
      if (holder.level().isClientSide) {
         ItemAnimationSync.ClientBridge.stop(holder.getId(), item, trigger);
      } else {
         PackEngineNetwork.sendToTrackingAndSelf(holder, packet(holder, item, trigger, true));
      }
   }

   private static AnimationPacket packet(Entity holder, PackEngineItem item, String trigger, boolean stop) {
      return new AnimationPacket(holder.getId(), BuiltInRegistries.ITEM.getKey(item), trigger, stop);
   }

   private static final class ClientBridge {
      static void trigger(int holder, PackEngineItem item, String trigger) {
         ItemAnimations.trigger(holder, item, trigger);
      }

      static void stop(int holder, PackEngineItem item, String trigger) {
         ItemAnimations.stop(holder, item, trigger);
      }
   }
}
