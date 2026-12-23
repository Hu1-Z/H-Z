package eu.ha3.presencefootsteps.sound.player;

import eu.ha3.presencefootsteps.sound.Options;
import eu.ha3.presencefootsteps.sound.SoundEngine;
import eu.ha3.presencefootsteps.util.PlayerUtil;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class ImmediateSoundPlayer implements SoundPlayer {
   private final Random random = new Random();
   private final SoundEngine engine;

   public ImmediateSoundPlayer(SoundEngine engine) {
      this.engine = engine;
   }

   @Override
   public Random getRNG() {
      return this.random;
   }

   @Override
   public void playSound(LivingEntity location, String soundName, float volume, float pitch, Options options) {
      volume *= options.getOrDefault("volume_percentage", 1.0F);
      pitch *= options.getOrDefault("pitch_percentage", 1.0F);
      Minecraft mc = Minecraft.getInstance();
      double distance = mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(location.position());
      volume *= this.engine.getVolumeForSource(location);
      pitch /= (PlayerUtil.getScale(location) - 1.0F) * 0.6F + 1.0F;
      SimpleSoundInstance sound = new ImmediateSoundPlayer.UncappedSoundInstance(soundName, volume, pitch, location);
      if (distance > 100.0) {
         mc.getSoundManager().playDelayed(sound, (int)Math.floor(Math.sqrt(distance) / 2.0));
      } else {
         mc.getSoundManager().play(sound);
      }
   }

   public static class UncappedSoundInstance extends SimpleSoundInstance {
      public UncappedSoundInstance(String soundName, float volume, float pitch, Entity entity) {
         super(
            getSoundId(soundName, entity),
            entity.getSoundSource(),
            volume,
            pitch,
            SoundInstance.createUnseededRandom(),
            false,
            0,
            Attenuation.LINEAR,
            entity.getX(),
            entity.getY(),
            entity.getZ(),
            false
         );
      }

      public float getMaxVolume() {
         return 3.0F;
      }

      private static ResourceLocation getSoundId(String name, Entity location) {
         if (name.indexOf(58) >= 0) {
            return ResourceLocation.parse(name);
         }

         String domain = "presencefootsteps";
         if (!PlayerUtil.isClientPlayer(location)) {
            domain = domain + "mono";
         }

         return ResourceLocation.fromNamespaceAndPath(domain, name);
      }
   }
}
