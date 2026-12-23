package bin.cnpcplus.mixin.bard;

import bin.cnpcplus.bard.BardRangeGuard;
import bin.cnpcplus.bard.SongListStore;
import bin.cnpcplus.config.CnpcPlusConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.CustomNpcs;
import noppes.npcs.client.controllers.MusicController;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.mixin.MusicManagerMixin;
import noppes.npcs.roles.JobBard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = JobBard.class, remap = false)
public class MixinJobBardClient {
   @Shadow(remap = false)
   public String song;
   @Unique
   private long cnpcplus$lastPlay = 0L;
   @Unique
   private String cnpcplus$lastSong = "";

   @Unique
   private static boolean cnpcplus$plays(List<String[]> songs, String resource) {
      if (songs != null && resource != null && !resource.isEmpty()) {
         for (String[] e : songs) {
            if (e != null && e.length > 0 && resource.equals(e[0])) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Inject(method = "aiStep", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$bardAiStep(CallbackInfo ci) {
      JobBard self = (JobBard)this;
      if (self.npc.isClientSide()) {
         if (!self.npc.isDeadOrDying() && !self.npc.isKilled() && !self.npc.isRemoved()) {
            List<String[]> songs = SongListStore.get(self);
            boolean fallback = false;
            if (songs == null || songs.isEmpty()) {
               if (self.song.isEmpty()) {
                  return;
               }

               fallback = true;
               songs = new ArrayList<>();
               songs.add(new String[]{self.song, "1"});
            }

            ci.cancel();
            Minecraft mc = Minecraft.getInstance();
            MusicController c = MusicController.Instance;
            SoundManager sm = mc.getSoundManager();
            Player player = CustomNpcs.proxy.getPlayer();
            if (player != null) {
               boolean active = c.playing != null && sm.isActive(c.playing);
               boolean mine = c.playing != null && c.playingEntity == self.npc;
               boolean inStartRange = self.npc
                  .level()
                  .getEntitiesOfClass(Player.class, self.npc.getBoundingBox().inflate(self.minRange, self.minRange / 2.0, self.minRange))
                  .contains(player);
               if (mine) {
                  if (active && System.currentTimeMillis() - this.cnpcplus$lastPlay < ((Integer)CnpcPlusConfig.BARD_WATCHDOG_SECONDS.get()).intValue() * 1000L) {
                     return;
                  }

                  c.stopMusic();
                  BardRangeGuard.forget();
                  this.cnpcplus$lastPlay = 0L;
               }

               if (!mine && active && c.playingResource != null) {
                  String current = c.playingResource.toString();
                  if (cnpcplus$plays(songs, current)) {
                     Entity owner = c.playingEntity;
                     boolean ownerIsNpc = owner instanceof EntityNPCInterface;
                     if (!ownerIsNpc || self.npc.closerThan(player, owner.distanceTo(player))) {
                        c.playingEntity = self.npc;
                        BardRangeGuard.remember(self, current);
                        this.cnpcplus$lastSong = current;
                        this.cnpcplus$lastPlay = System.currentTimeMillis();

                        try {
                           ((MusicManagerMixin)mc.getMusicManager()).nextSongDelay(12000);
                        } catch (Exception var16) {
                        }

                        return;
                     }
                  }
               }

               if (inStartRange) {
                  if (c.playing == null
                     || c.playingEntity == null
                     || c.playingEntity == self.npc
                     || self.npc.closerThan(player, c.playingEntity.distanceTo(player))) {
                     String picked = fallback ? self.song : SongListStore.pick(self, this.cnpcplus$lastSong);
                     if (picked != null && !picked.isEmpty()) {
                        if (self.isStreamer) {
                           c.playStreaming(picked, self.npc, false);
                        } else {
                           c.playMusic(picked, self.npc, false);
                        }

                        this.cnpcplus$lastSong = picked;
                        this.cnpcplus$lastPlay = System.currentTimeMillis();
                        BardRangeGuard.remember(self, picked);

                        try {
                           ((MusicManagerMixin)Minecraft.getInstance().getMusicManager()).nextSongDelay(12000);
                        } catch (Exception var17) {
                        }
                     }
                  }
               }
            }
         } else {
            ci.cancel();
         }
      }
   }
}
