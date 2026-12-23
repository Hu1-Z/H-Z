package com.raiiiden.packengine.runtime;

import com.raiiiden.packengine.network.PackEngineNetwork;
import com.raiiiden.packengine.network.PlayItemSoundPacket;
import com.raiiiden.packengine.network.StopItemSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class PackEngineSounds {
   private static final float DEFAULT_VOLUME = 1.0F;
   private static final float DEFAULT_PITCH = 1.0F;

   private PackEngineSounds() {
   }

   public static void play(Player player, ResourceLocation location, SoundGroup group) {
      play(player, player, location, 1.0F, 1.0F, group);
   }

   public static void play(Player owner, Entity boundTo, ResourceLocation location, float volume, float pitch, SoundGroup group) {
      if (owner != null && location != null) {
         if (!owner.level().isClientSide) {
            Entity source = (Entity)(boundTo == null ? owner : boundTo);
            PackEngineNetwork.sendToTrackingAndSelf(
               owner, new PlayItemSoundPacket(owner.getId(), source.getId(), source.getX(), source.getY(), source.getZ(), location, volume, pitch, group)
            );
         }
      }
   }

   public static void stop(Player player, SoundGroup... groups) {
      stop(player, SoundGroup.mask(groups));
   }

   public static void stopHeld(Player player) {
      stop(player, SoundGroup.HELD_MASK);
   }

   public static void stopAll(Player player) {
      stop(player, SoundGroup.ALL_MASK);
   }

   private static void stop(Player player, int groupMask) {
      if (player != null && groupMask != 0) {
         if (!player.level().isClientSide) {
            PackEngineNetwork.sendToTrackingAndSelf(player, new StopItemSoundPacket(player.getId(), groupMask));
         }
      }
   }
}
