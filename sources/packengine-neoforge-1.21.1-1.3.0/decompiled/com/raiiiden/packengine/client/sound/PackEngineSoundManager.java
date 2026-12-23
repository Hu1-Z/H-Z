package com.raiiiden.packengine.client.sound;

import com.mojang.blaze3d.audio.Channel;
import com.raiiiden.packengine.network.PlayItemSoundPacket;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;

public final class PackEngineSoundManager {
   private static final List<PackEngineItemSoundInstance> ACTIVE = new ArrayList<>();
   private static boolean paused;

   private PackEngineSoundManager() {
   }

   public static void play(PlayItemSoundPacket msg) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         SoundEvent sound = SoundEvent.createVariableRangeEvent(msg.sound());
         PackEngineItemSoundInstance instance = new PackEngineItemSoundInstance(
            sound, msg.volume(), msg.pitch(), msg.ownerId(), msg.boundId(), msg.x(), msg.y(), msg.z(), msg.group()
         );
         ACTIVE.add(instance);
         mc.getSoundManager().play(instance);
      }
   }

   public static void stop(int ownerId, int groupMask) {
      Minecraft mc = Minecraft.getInstance();

      for (int i = ACTIVE.size() - 1; i >= 0; i--) {
         PackEngineItemSoundInstance instance = ACTIVE.get(i);
         if (instance.ownerId() == ownerId && instance.group().inMask(groupMask)) {
            instance.requestStop();
            mc.getSoundManager().stop(instance);
            instance.releaseChannel();
            ACTIVE.remove(i);
         }
      }
   }

   public static void clear() {
      Minecraft mc = Minecraft.getInstance();

      for (PackEngineItemSoundInstance instance : ACTIVE) {
         instance.requestStop();
         mc.getSoundManager().stop(instance);
         instance.releaseChannel();
      }

      ACTIVE.clear();
   }

   public static void captureChannel(SoundInstance sound, Channel channel) {
      if (sound instanceof PackEngineItemSoundInstance instance) {
         if (!instance.isStopped()) {
            instance.attachChannel(channel);
            if (paused) {
               instance.setPaused(true);
            }
         }
      }
   }

   public static void syncPauseState() {
      boolean isPaused = Minecraft.getInstance().isPaused();
      if (isPaused != paused) {
         paused = isPaused;
         prune();

         for (PackEngineItemSoundInstance instance : ACTIVE) {
            instance.setPaused(isPaused);
         }
      }
   }

   public static void prune() {
      if (!ACTIVE.isEmpty()) {
         ACTIVE.removeIf(instance -> {
            if (!instance.isStopped() && Minecraft.getInstance().getSoundManager().isActive(instance)) {
               return false;
            }

            instance.releaseChannel();
            return true;
         });
      }
   }
}
