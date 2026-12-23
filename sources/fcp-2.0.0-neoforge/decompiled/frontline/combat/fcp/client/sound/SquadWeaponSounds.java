package frontline.combat.fcp.client.sound;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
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
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import org.slf4j.Logger;

public final class SquadWeaponSounds {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final SoundSource SOURCE = SoundSource.PLAYERS;
   private static final float SOUND_SPEED = 17.15F;
   private static final double TURRET_RANGE = 64.0;
   private static volatile Map<String, SquadWeaponProfile> byVehicle = Map.of();
   private static final Map<String, SquadWeaponSounds.Burst> BURSTS = new HashMap<>();
   private static final Map<Integer, SquadWeaponSounds.TurretAudio> TURRETS = new HashMap<>();
   private static final Map<Integer, SquadWeaponSounds.TurretAudio> STATIONS = new HashMap<>();
   private static ClientLevel lastLevel;

   private SquadWeaponSounds() {
   }

   private static void stopAll() {
      TURRETS.values().forEach(t -> t.loop.end());
      TURRETS.clear();
      STATIONS.values().forEach(t -> t.loop.end());
      STATIONS.clear();
      BURSTS.values().forEach(b -> b.loops.forEach(SquadWeaponSounds.LoopSound::end));
      BURSTS.clear();
   }

   private static int soundDelay(Minecraft mc, VehicleEntity vehicle) {
      return Math.round((float)mc.player.getEyePosition().distanceTo(vehicle.position()) / 17.15F);
   }

   private static float layerVolume(SquadWeaponProfile.Weapon weapon, SquadWeaponProfile.Layer layer, float d, boolean firstPerson) {
      float volume = weapon.volume * layer.gain;
      if (!firstPerson) {
         volume *= layer.crossFade(d);
         if (!layer.spatial && layer.falloff > 0.0F) {
            volume *= Math.max(0.0F, 1.0F - d / layer.falloff);
         }
      }

      return Math.min(volume, 1.0F);
   }

   public static void onShot(int vehicleId, String weaponName, int shooterId) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && mc.player != null) {
         if (mc.level.getEntity(vehicleId) instanceof VehicleEntity vehicle) {
            SquadWeaponProfile profile = byVehicle.get(EngineControl.id(vehicle));
            SquadWeaponProfile.Weapon weapon = profile == null ? null : profile.weapons.get(weaponName);
            if (weapon == null && profile != null && weaponName.contains("#")) {
               weaponName = weaponName.substring(0, weaponName.indexOf(35));
               weapon = profile.weapons.get(weaponName);
            }

            if (weapon != null) {
               boolean firstPerson = shooterId == mc.player.getId() && mc.options.getCameraType().isFirstPerson();
               String key = vehicleId + "/" + weaponName;
               SquadWeaponSounds.Burst burst = BURSTS.get(key);
               if (burst == null || burst.firstPerson != firstPerson) {
                  if (burst != null) {
                     burst.end(mc);
                  }

                  burst = new SquadWeaponSounds.Burst(vehicleId, weapon, firstPerson);
                  BURSTS.put(key, burst);
                  burst.start(mc, vehicle);
               }

               burst.lastShot = mc.level.getGameTime();
            }
         }
      }
   }

   private static void playLayers(
      Minecraft mc, VehicleEntity vehicle, SquadWeaponProfile.Weapon weapon, List<SquadWeaponProfile.Layer> layers, boolean firstPerson
   ) {
      if (!layers.isEmpty()) {
         float d = (float)mc.player.getEyePosition().distanceTo(vehicle.position());

         for (SquadWeaponProfile.Layer layer : layers) {
            float volume = layerVolume(weapon, layer, d, firstPerson);
            if (!(volume <= 0.001F)) {
               int delay = Math.round(layer.delay * 20.0F) + (firstPerson ? 0 : Math.round(d / 17.15F));
               SoundInstance sound = layer.spatial && !firstPerson
                  ? new SimpleSoundInstance(
                     layer.sound,
                     SOURCE,
                     volume,
                     1.0F,
                     RandomSource.create(),
                     false,
                     0,
                     Attenuation.LINEAR,
                     vehicle.getX(),
                     vehicle.getY(),
                     vehicle.getZ(),
                     false
                  )
                  : new SimpleSoundInstance(layer.sound, SOURCE, volume, 1.0F, RandomSource.create(), false, 0, Attenuation.NONE, 0.0, 0.0, 0.0, true);
               if (delay > 0) {
                  mc.getSoundManager().playDelayed(sound, delay);
               } else {
                  mc.getSoundManager().play(sound);
               }
            }
         }
      }
   }

   private static void tickBursts(Minecraft mc) {
      long now = mc.level.getGameTime();
      Iterator<SquadWeaponSounds.Burst> it = BURSTS.values().iterator();

      while (it.hasNext()) {
         SquadWeaponSounds.Burst burst = it.next();
         if (now - burst.lastShot > burst.weapon.burstGap) {
            burst.end(mc);
            it.remove();
         }
      }
   }

   private static void tickTurrets(Minecraft mc) {
      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof VehicleEntity vehicle && !(vehicle.distanceToSqr(mc.player) > 4096.0)) {
            SquadWeaponProfile profile = byVehicle.get(EngineControl.id(vehicle));
            if (profile != null) {
               if (profile.turret != null && !TURRETS.containsKey(vehicle.getId())) {
                  TURRETS.put(vehicle.getId(), new SquadWeaponSounds.TurretAudio(vehicle, profile.turret, false));
               }

               if (profile.station != null && !STATIONS.containsKey(vehicle.getId())) {
                  STATIONS.put(vehicle.getId(), new SquadWeaponSounds.TurretAudio(vehicle, profile.station, true));
               }
            }
         }
      }

      tickAll(mc, TURRETS);
      tickAll(mc, STATIONS);
   }

   private static void tickAll(Minecraft mc, Map<Integer, SquadWeaponSounds.TurretAudio> map) {
      Iterator<SquadWeaponSounds.TurretAudio> it = map.values().iterator();

      while (it.hasNext()) {
         SquadWeaponSounds.TurretAudio t = it.next();
         if (!t.vehicle.isRemoved() && !(t.vehicle.distanceToSqr(mc.player) > 4915.2)) {
            t.tick(mc);
         } else {
            t.loop.end();
            it.remove();
         }
      }
   }

   private static final class Burst {
      final int vehicleId;
      final SquadWeaponProfile.Weapon weapon;
      final boolean firstPerson;
      final List<SquadWeaponSounds.LoopSound> loops = new ArrayList<>();
      long lastShot;

      Burst(int vehicleId, SquadWeaponProfile.Weapon weapon, boolean firstPerson) {
         this.vehicleId = vehicleId;
         this.weapon = weapon;
         this.firstPerson = firstPerson;
      }

      void start(Minecraft mc, VehicleEntity vehicle) {
         SquadWeaponSounds.playLayers(mc, vehicle, this.weapon, this.firstPerson ? this.weapon.start1p : this.weapon.start3p, this.firstPerson);
         int delay = this.firstPerson ? 0 : SquadWeaponSounds.soundDelay(mc, vehicle);

         for (SquadWeaponProfile.Layer layer : this.firstPerson ? this.weapon.loop1p : this.weapon.loop3p) {
            SquadWeaponSounds.LoopSound loop = new SquadWeaponSounds.LoopSound(vehicle, this.weapon, layer, this.firstPerson);
            this.loops.add(loop);
            if (delay > 0) {
               mc.getSoundManager().playDelayed(loop, delay);
            } else {
               mc.getSoundManager().play(loop);
            }
         }
      }

      void end(Minecraft mc) {
         Entity entity = mc.level.getEntity(this.vehicleId);
         int delay = !this.firstPerson && entity instanceof VehicleEntity v ? SquadWeaponSounds.soundDelay(mc, v) : 0;
         long endAt = mc.level.getGameTime() + delay;
         this.loops.forEach(l -> l.endAt = endAt);
         if (entity instanceof VehicleEntity vehicle) {
            SquadWeaponSounds.playLayers(mc, vehicle, this.weapon, this.firstPerson ? this.weapon.tail1p : this.weapon.tail3p, this.firstPerson);
         }
      }
   }

   @EventBusSubscriber(modid = "fcp", value = Dist.CLIENT, bus = Bus.MOD)
   public static final class Loader extends SimpleJsonResourceReloadListener {
      private Loader() {
         super(new Gson(), "squad_weapons");
      }

      @SubscribeEvent
      public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
         event.registerReloadListener(new SquadWeaponSounds.Loader());
      }

      protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
         Map<String, SquadWeaponProfile> map = new HashMap<>();
         files.forEach((id, json) -> {
            try {
               SquadWeaponProfile profile = new SquadWeaponProfile(json.getAsJsonObject());

               for (String vehicle : profile.vehicles) {
                  map.put(vehicle, profile);
               }
            } catch (RuntimeException e) {
               SquadWeaponSounds.LOGGER.error("Bad squad weapon profile {}", id, e);
            }
         });
         SquadWeaponSounds.byVehicle = Map.copyOf(map);
         SquadWeaponSounds.stopAll();
      }
   }

   private static final class LoopSound extends AbstractTickableSoundInstance {
      private final VehicleEntity vehicle;
      private final SquadWeaponProfile.Weapon weapon;
      private final SquadWeaponProfile.Layer layer;
      private final boolean firstPerson;
      long endAt = -1L;

      LoopSound(VehicleEntity vehicle, SquadWeaponProfile.Weapon weapon, SquadWeaponProfile.Layer layer, boolean firstPerson) {
         super(SoundEvent.createVariableRangeEvent(layer.sound), SquadWeaponSounds.SOURCE, SoundInstance.createUnseededRandom());
         this.vehicle = vehicle;
         this.weapon = weapon;
         this.layer = layer;
         this.firstPerson = firstPerson;
         this.looping = true;
         this.delay = 0;
         if (layer.spatial && !firstPerson) {
            this.attenuation = Attenuation.LINEAR;
         } else {
            this.attenuation = Attenuation.NONE;
            this.relative = true;
         }

         this.update();
      }

      public boolean canStartSilent() {
         return true;
      }

      public void tick() {
         Minecraft mc = Minecraft.getInstance();
         if (!this.vehicle.isRemoved() && mc.level != null && (this.endAt < 0L || mc.level.getGameTime() < this.endAt)) {
            this.update();
         } else {
            this.stop();
         }
      }

      void end() {
         this.stop();
      }

      private void update() {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null) {
            float d = (float)mc.player.getEyePosition().distanceTo(this.vehicle.position());
            this.volume = Math.max(0.0F, SquadWeaponSounds.layerVolume(this.weapon, this.layer, d, this.firstPerson));
            if (!this.relative) {
               this.x = this.vehicle.getX();
               this.y = this.vehicle.getY();
               this.z = this.vehicle.getZ();
            }
         }
      }
   }

   @EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
   public static final class Ticker {
      @SubscribeEvent
      public static void onClientTick(Post event) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != SquadWeaponSounds.lastLevel) {
            SquadWeaponSounds.stopAll();
            SquadWeaponSounds.lastLevel = mc.level;
         }

         if (mc.level != null && mc.player != null && !mc.isPaused()) {
            SquadWeaponSounds.tickBursts(mc);
            SquadWeaponSounds.tickTurrets(mc);
         }
      }
   }

   private static final class TurretAudio {
      final VehicleEntity vehicle;
      final SquadWeaponProfile.Turret profile;
      final boolean station;
      SquadWeaponSounds.TurretLoop loop;
      float lastYaw;
      float lastPitch;
      float speed;
      boolean inside;
      boolean moving;

      TurretAudio(VehicleEntity vehicle, SquadWeaponProfile.Turret profile, boolean station) {
         this.vehicle = vehicle;
         this.profile = profile;
         this.station = station;
         this.lastYaw = this.yawAngle();
         this.lastPitch = this.pitchAngle();
         this.loop = new SquadWeaponSounds.TurretLoop(this);
         Minecraft.getInstance().getSoundManager().play(this.loop);
      }

      private float yawAngle() {
         return this.station ? this.vehicle.getGunYRot() - this.vehicle.getTurretYRot() : this.vehicle.getTurretYRot();
      }

      private float pitchAngle() {
         return this.station ? this.vehicle.getGunXRot() : this.vehicle.getTurretXRot();
      }

      void tick(Minecraft mc) {
         float yaw = this.yawAngle();
         float pitch = this.pitchAngle();
         float dy = Mth.wrapDegrees(yaw - this.lastYaw);
         float dx = pitch - this.lastPitch;
         this.lastYaw = yaw;
         this.lastPitch = pitch;
         float target = (float)Math.sqrt(dy * dy + dx * dx) * 20.0F * this.profile.speedScale;
         this.speed = this.speed + (target - this.speed) * 0.5F;
         Player player = mc.player;
         this.inside = player.getVehicle() == this.vehicle && mc.options.getCameraType().isFirstPerson();
         int controller = this.station ? this.vehicle.getPassengerWeaponStationControllerIndex() : this.vehicle.getTurretControllerIndex();
         boolean gunner = player.getVehicle() == this.vehicle && this.vehicle.getSeatIndex(player) == controller;
         boolean nowMoving = this.speed >= this.profile.volumeIn[0];
         SquadWeaponProfile.Turret.Click clickDef = nowMoving ? this.profile.start : this.profile.stop;
         if (nowMoving != this.moving && gunner && clickDef != null) {
            RandomSource random = RandomSource.create();
            mc.getSoundManager()
               .play(
                  new SimpleSoundInstance(
                     clickDef.sound(),
                     SquadWeaponSounds.SOURCE,
                     clickDef.volume(),
                     Mth.lerp(random.nextFloat(), clickDef.pitchMin(), clickDef.pitchMax()),
                     random,
                     false,
                     0,
                     Attenuation.NONE,
                     0.0,
                     0.0,
                     0.0,
                     true
                  )
               );
         }

         this.moving = nowMoving;
         if (this.loop.isStopped() || this.loop.inside != this.inside) {
            this.loop.end();
            this.loop = new SquadWeaponSounds.TurretLoop(this);
            mc.getSoundManager().play(this.loop);
         }
      }

      float volume() {
         float v = SquadWeaponProfile.Turret.modulate(this.speed, this.profile.volumeIn, this.profile.volumeOut);
         return Mth.clamp(v * (this.inside ? this.profile.insideVolume : this.profile.outsideVolume), 0.0F, 1.0F);
      }

      float pitch() {
         return Mth.clamp(SquadWeaponProfile.Turret.modulate(this.speed, this.profile.pitchIn, this.profile.pitchOut), 0.5F, 2.0F);
      }
   }

   private static final class TurretLoop extends AbstractTickableSoundInstance {
      private final SquadWeaponSounds.TurretAudio audio;
      final boolean inside;
      private boolean ended;

      TurretLoop(SquadWeaponSounds.TurretAudio audio) {
         super(SoundEvent.createVariableRangeEvent(audio.profile.loop), SquadWeaponSounds.SOURCE, SoundInstance.createUnseededRandom());
         this.audio = audio;
         this.inside = audio.inside;
         this.looping = true;
         this.delay = 0;
         this.volume = audio.volume();
         this.pitch = audio.pitch();
         if (this.inside) {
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
         if (!this.ended && !this.audio.vehicle.isRemoved()) {
            if (!this.inside) {
               this.follow();
            }

            this.volume = this.volume + (this.audio.volume() - this.volume) * 0.5F;
            this.pitch = this.audio.pitch();
         } else {
            this.stop();
         }
      }

      private void follow() {
         this.x = this.audio.vehicle.getX();
         this.y = this.audio.vehicle.getY() + 2.0;
         this.z = this.audio.vehicle.getZ();
      }

      void end() {
         this.ended = true;
         this.stop();
      }
   }
}
