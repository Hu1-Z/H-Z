package dev.lootchest.admin.client;

import dev.lootchest.admin.SoundPadCatalog;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

final class SoundPadAudio {
   private static final Map<UUID, SimpleSoundInstance> PLAYING = new HashMap<>();
   private static final Map<SoundPadAudio.LoopKey, SoundPadAudio.ActiveLoop> LOOPS = new HashMap<>();
   private static SimpleSoundInstance preview;
   private static int clientTicks;

   private SoundPadAudio() {
   }

   static boolean preview(ResourceLocation var0, int var1) {
      Minecraft var2 = Minecraft.getInstance();
      stopPreview();
      preview = createSound(var0, var1 / 100.0F, null, false);
      if (preview == null) {
         return false;
      }

      var2.getSoundManager().play(preview);
      return true;
   }

   static void stopPreview() {
      if (preview != null) {
         Minecraft.getInstance().getSoundManager().stop(preview);
         preview = null;
      }
   }

   static void play(CompoundTag var0) {
      ResourceLocation var1 = ResourceLocation.tryParse(var0.getString("sound"));
      Minecraft var2 = Minecraft.getInstance();
      if (var0.hasUUID("owner") && var1 != null) {
         UUID var3 = var0.getUUID("owner");
         stop(var3);
         BlockPos var4 = BlockPos.of(var0.getLong("pos"));
         float var5 = volume(var0);
         SimpleSoundInstance var6 = createSound(var1, var5, Vec3.atCenterOf(var4), false);
         if (var6 == null) {
            if (var3.equals(var2.player.getUUID())) {
               var2.player.displayClientMessage(LootClient.tr("sound.local_file_missing"), false);
            }
         } else {
            PLAYING.put(var3, var6);
            var2.getSoundManager().play(var6);
         }
      }
   }

   static void loop(CompoundTag var0) {
      ResourceLocation var1 = ResourceLocation.tryParse(var0.getString("dimension"));
      if (var1 != null && var0.contains("pos", 4)) {
         SoundPadAudio.LoopKey var2 = new SoundPadAudio.LoopKey(var1, BlockPos.of(var0.getLong("pos")));
         SoundPadAudio.ActiveLoop var3 = LOOPS.remove(var2);
         if (var3 != null) {
            stopInstance(var3.instance());
         }

         if (var0.contains("sound", 8)) {
            ResourceLocation var4 = ResourceLocation.tryParse(var0.getString("sound"));
            if (var4 != null && var1.equals(Minecraft.getInstance().level.dimension().location())) {
               LOOPS.put(var2, startLoop(var2, var4, volume(var0)));
            }
         }
      }
   }

   static void tick() {
      if (!LOOPS.isEmpty()) {
         Minecraft var0 = Minecraft.getInstance();
         if (var0.level == null) {
            reset();
         } else {
            ResourceLocation var1 = var0.level.dimension().location();
            LOOPS.entrySet().removeIf(var1x -> {
               if (var1x.getKey().dimension().equals(var1)) {
                  return false;
               }

               stopInstance(var1x.getValue().instance());
               return true;
            });
            if (++clientTicks % 40 == 0
               && var0.options.getSoundSourceVolume(SoundSource.MASTER) > 0.0F
               && var0.options.getSoundSourceVolume(SoundSource.BLOCKS) > 0.0F) {
               LOOPS.replaceAll(
                  (var1x, var2) -> (SoundPadAudio.ActiveLoop)(var2.instance() != null && var0.getSoundManager().isActive(var2.instance())
                     ? var2
                     : startLoop(var1x, var2.clip(), var2.volume()))
               );
            }
         }
      }
   }

   private static SoundPadAudio.ActiveLoop startLoop(SoundPadAudio.LoopKey var0, ResourceLocation var1, float var2) {
      SimpleSoundInstance var3 = createSound(var1, var2, Vec3.atCenterOf(var0.pos()), true);
      if (var3 != null) {
         Minecraft.getInstance().getSoundManager().play(var3);
      }

      return new SoundPadAudio.ActiveLoop(var1, var2, var3);
   }

   private static float volume(CompoundTag var0) {
      return Math.clamp(var0.getInt("volume"), 0, 300) / 100.0F;
   }

   private static SimpleSoundInstance createSound(ResourceLocation var0, float var1, Vec3 var2, boolean var3) {
      if (var0.getNamespace().equals("lootchest_soundpad")) {
         return SoundPadCatalog.localFiles()
            .stream()
            .filter(var1x -> var1x.id().equals(var0))
            .findFirst()
            .map(var3x -> new FileSoundInstance(var3x, var1, var2, var3))
            .orElse(null);
      } else {
         return Minecraft.getInstance().getSoundManager().getSoundEvent(var0) == null ? null : new PadSoundInstance(var0, var1, var2, var3);
      }
   }

   static void stop(UUID var0) {
      stopInstance(PLAYING.remove(var0));
   }

   private static void stopInstance(SimpleSoundInstance var0) {
      if (var0 != null) {
         Minecraft.getInstance().getSoundManager().stop(var0);
      }
   }

   static void reset() {
      stopPreview();
      PLAYING.values().forEach(SoundPadAudio::stopInstance);
      PLAYING.clear();
      LOOPS.values().forEach(var0 -> stopInstance(var0.instance()));
      LOOPS.clear();
   }

   private record ActiveLoop(ResourceLocation clip, float volume, SimpleSoundInstance instance) {
   }

   private record LoopKey(ResourceLocation dimension, BlockPos pos) {
   }
}
