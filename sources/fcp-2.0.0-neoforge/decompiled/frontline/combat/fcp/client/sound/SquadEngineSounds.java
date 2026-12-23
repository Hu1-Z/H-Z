package frontline.combat.fcp.client.sound;

import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Track;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Wheel;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.entity.vehicle.engine.EngineControl;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class SquadEngineSounds {
   private static final double RANGE = 128.0;
   private static final double HELICOPTER_RANGE = 512.0;
   private static final int IDLE_HANDOVER = 6;
   private static final SoundSource SOURCE = SoundSource.NEUTRAL;
   private static final Map<Integer, SquadEngineSounds.EngineAudio> ACTIVE = new HashMap<>();
   private static ClientLevel lastLevel;

   private SquadEngineSounds() {
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!mc.isPaused()) {
         if (mc.level != lastLevel) {
            stopAll();
            lastLevel = mc.level;
         }

         if (mc.level != null && mc.player != null) {
            for (Entity entity : mc.level.entitiesForRendering()) {
               if (entity instanceof VehicleEntity vehicle && !ACTIVE.containsKey(vehicle.getId())) {
                  SquadEngineProfile profile = SquadEngineProfiles.get(EngineControl.id(vehicle));
                  if (profile != null) {
                     double range = range(profile);
                     if (!(vehicle.distanceToSqr(mc.player) > range * range)) {
                        ACTIVE.put(vehicle.getId(), new SquadEngineSounds.EngineAudio(vehicle, profile));
                     }
                  }
               }
            }

            Iterator<SquadEngineSounds.EngineAudio> it = ACTIVE.values().iterator();

            while (it.hasNext()) {
               SquadEngineSounds.EngineAudio audio = it.next();
               if (!audio.tick(mc)) {
                  audio.stop();
                  it.remove();
               }
            }
         }
      }
   }

   private static double range(SquadEngineProfile profile) {
      return profile.helicopter ? 512.0 : 128.0;
   }

   public static void stopAll() {
      ACTIVE.values().forEach(SquadEngineSounds.EngineAudio::stop);
      ACTIVE.clear();
   }

   private static SoundEvent event(ResourceLocation id) {
      return SoundEvent.createVariableRangeEvent(id);
   }

   private static float approach(float value, float target, float step) {
      return value < target ? Math.min(target, value + step) : Math.max(target, value - step);
   }

   private static final class EngineAudio {
      final VehicleEntity vehicle;
      final SquadEngineProfile profile;
      final List<SquadEngineSounds.LayerSound> loops = new ArrayList<>();
      byte lastState;
      int stateTicks;
      float level;
      float rpm;
      float throttle;
      boolean inside;
      boolean loopsInside;
      SoundInstance startSound;
      int startClock = -1;
      int startEnd;

      EngineAudio(VehicleEntity vehicle, SquadEngineProfile profile) {
         this.vehicle = vehicle;
         this.profile = profile;
         this.lastState = this.currentState();
         this.level = this.lastState == 0 ? 0.0F : 1.0F;
         this.stateTicks = EngineControl.startTicks(vehicle);
      }

      boolean tick(Minecraft mc) {
         double range = SquadEngineSounds.range(this.profile);
         if (!this.vehicle.isRemoved() && !(this.vehicle.distanceToSqr(mc.player) > range * range * 1.1)) {
            this.inside = mc.player.getVehicle() == this.vehicle && mc.options.getCameraType().isFirstPerson();
            byte state = this.currentState();
            if (state != this.lastState) {
               if (state == 1 || state == 2 && this.lastState == 0 && !EngineControl.appliesTo(this.vehicle)) {
                  SquadEngineProfile.OneShot shot = this.inside ? this.profile.startInt : this.profile.startExt;
                  this.startSound = this.playOneShot(mc, shot);
                  this.startClock = 0;
                  this.startEnd = shot != null && shot.duration() > 0.0F ? Math.round(shot.duration() * 20.0F) : EngineControl.startTicks(this.vehicle);
               } else if (state == 0 && this.lastState == 1) {
                  if (this.startSound != null) {
                     mc.getSoundManager().stop(this.startSound);
                  }
               } else if (state == 0) {
                  this.playOneShot(mc, this.inside ? this.profile.stopInt : this.profile.stopExt);
               }

               if (state != 1) {
                  this.startSound = null;
               }

               this.lastState = state;
               this.stateTicks = 0;
            }

            this.stateTicks++;
            float targetLevel;
            if (state == 0) {
               targetLevel = 0.0F;
               this.startClock = -1;
            } else if (this.startClock >= 0) {
               this.startClock++;
               targetLevel = Mth.clamp((this.startClock - (this.startEnd - 6)) / 6.0F, 0.0F, 1.0F);
               if (this.startClock >= this.startEnd) {
                  this.startClock = -1;
               }
            } else {
               targetLevel = 1.0F;
            }

            this.level = state == 0 ? SquadEngineSounds.approach(this.level, 0.0F, 0.125F) : targetLevel;
            boolean running = state == 2;
            boolean tracked = this.vehicle.computed().getEngineType() == EngineType.TRACK;
            boolean driving = this.vehicle.forwardInputDown()
               || this.vehicle.backInputDown()
               || tracked && (this.vehicle.leftInputDown() || this.vehicle.rightInputDown());
            float targetThrottle = running && driving ? 1.0F : 0.0F;
            this.throttle = SquadEngineSounds.approach(this.throttle, targetThrottle, targetThrottle > this.throttle ? 0.2F : 0.1F);
            float targetRpm = state == 0 ? 0.0F : Math.max(this.speedFraction() * this.profile.rpmMax, this.throttle * this.profile.rpmLoad);
            this.rpm = SquadEngineSounds.approach(this.rpm, targetRpm, targetRpm > this.rpm ? this.profile.rpmRise : this.profile.rpmFall);
            if (!this.loops.isEmpty() && this.loopsInside != this.inside) {
               this.loops.forEach(SquadEngineSounds.LayerSound::retire);
               this.loops.clear();
            }

            if (this.level > 0.0F && this.loops.isEmpty()) {
               this.loopsInside = this.inside;

               for (SquadEngineProfile.Layer layer : this.profile.layers) {
                  if (layer.interior == this.inside) {
                     SquadEngineSounds.LayerSound sound = new SquadEngineSounds.LayerSound(this, layer);
                     this.loops.add(sound);
                     mc.getSoundManager().play(sound);
                  }
               }
            }

            if (this.level <= 0.0F && state == 0 && !this.loops.isEmpty()) {
               this.loops.forEach(SquadEngineSounds.LayerSound::finish);
               this.loops.clear();
            }

            return true;
         } else {
            return false;
         }
      }

      byte currentState() {
         if (this.profile.helicopter && !EngineControl.appliesTo(this.vehicle)) {
            return (byte)(Math.abs(this.vehicle.getPower()) > 0.005F ? 2 : 0);
         } else {
            return EngineControl.state(this.vehicle);
         }
      }

      float rotorLevel() {
         return Mth.clamp(Math.abs(this.vehicle.getPower()) / 0.6F, 0.0F, 1.0F);
      }

      float speedFraction() {
         float power = this.vehicle.getPower();
         EngineInfo info = this.vehicle.getEngineInfo();
         float max = 1.0F;
         if (info instanceof Wheel w) {
            max = power >= 0.0F ? w.getMaxForwardSpeedRate() : w.getMaxBackwardSpeedRate();
         } else if (info instanceof Track t) {
            max = power >= 0.0F ? t.getMaxForwardSpeedRate() : t.getMaxBackwardSpeedRate();
         }

         return max <= 0.0F ? 0.0F : Mth.clamp(Math.abs(power) / max, 0.0F, 1.0F);
      }

      float targetVolume(SquadEngineProfile.Layer layer) {
         if (layer.interior == this.inside && !(this.level <= 0.0F)) {
            float master = layer.interior ? this.profile.interiorVolume : this.profile.exteriorVolume;
            float v = this.level * master * layer.volume(this.rpm, this.throttle);
            if (!layer.interior && layer.distanceFade != null && Minecraft.getInstance().player != null) {
               v *= layer.distanceVolume(Minecraft.getInstance().player.distanceTo(this.vehicle));
            }

            return Mth.clamp(v, 0.0F, 1.0F);
         } else {
            return 0.0F;
         }
      }

      float targetPitch(SquadEngineProfile.Layer layer) {
         float p = layer.pitch(this.rpm, this.throttle);
         if (this.profile.helicopter) {
            p *= Mth.lerp(this.rotorLevel(), this.profile.rotorPitchMin, this.profile.rotorPitchMax);
         }

         return Mth.clamp(p, 0.5F, 2.0F);
      }

      SoundInstance playOneShot(Minecraft mc, SquadEngineProfile.OneShot shot) {
         if (shot == null) {
            return null;
         }

         float master = this.inside ? this.profile.interiorVolume : this.profile.exteriorVolume;
         float volume = Mth.clamp(shot.volume() * master, 0.0F, 1.0F);
         SoundInstance instance = this.inside
            ? new SimpleSoundInstance(
               shot.sound(), SquadEngineSounds.SOURCE, volume, 1.0F, RandomSource.create(), false, 0, Attenuation.NONE, 0.0, 0.0, 0.0, true
            )
            : new SimpleSoundInstance(
               shot.sound(),
               SquadEngineSounds.SOURCE,
               volume,
               1.0F,
               RandomSource.create(),
               false,
               0,
               Attenuation.LINEAR,
               this.vehicle.getX(),
               this.vehicle.getY(),
               this.vehicle.getZ(),
               false
            );
         mc.getSoundManager().play(instance);
         return instance;
      }

      void stop() {
         this.loops.forEach(SquadEngineSounds.LayerSound::finish);
         this.loops.clear();
      }
   }

   private static final class LayerSound extends AbstractTickableSoundInstance {
      private final SquadEngineSounds.EngineAudio audio;
      private final SquadEngineProfile.Layer layer;
      private boolean retiring;

      LayerSound(SquadEngineSounds.EngineAudio audio, SquadEngineProfile.Layer layer) {
         super(SquadEngineSounds.event(layer.sound), SquadEngineSounds.SOURCE, SoundInstance.createUnseededRandom());
         this.audio = audio;
         this.layer = layer;
         this.looping = true;
         this.delay = 0;
         this.volume = 0.0F;
         this.pitch = audio.targetPitch(layer);
         if (layer.interior) {
            this.relative = true;
            this.attenuation = Attenuation.NONE;
         } else {
            this.attenuation = Attenuation.LINEAR;
            this.follow();
         }
      }

      public boolean canStartSilent() {
         return true;
      }

      public void tick() {
         if (this.audio.vehicle.isRemoved()) {
            this.stop();
         } else {
            if (!this.layer.interior) {
               this.follow();
            }

            this.volume = SquadEngineSounds.approach(this.volume, this.retiring ? 0.0F : this.audio.targetVolume(this.layer), 0.25F);
            this.pitch = SquadEngineSounds.approach(this.pitch, this.audio.targetPitch(this.layer), 0.1F);
            if (this.retiring && this.volume <= 0.0F) {
               this.stop();
            }
         }
      }

      void retire() {
         this.retiring = true;
      }

      private void follow() {
         this.x = this.audio.vehicle.getX();
         this.y = this.audio.vehicle.getY();
         this.z = this.audio.vehicle.getZ();
      }

      void finish() {
         this.stop();
      }
   }
}
