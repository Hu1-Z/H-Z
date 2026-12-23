package frontline.combat.fcp.effects;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import frontline.combat.fcp.client.particle.FCPMuzzleParticleOption;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class FCPMuzzleEffects {
   private static final float MTS_VEL = 0.1F;
   private static final int HIGH_RPM_AUTOCANNON = 400;
   private static final Set<String> FORWARD_CANNON_BLAST_VEHICLES = Set.of(
      "fcp:stryker_mgs",
      "fcp:m1a1",
      "fcp:type10",
      "fcp:leopard2a4",
      "fcp:leopard2a4_ukr",
      "fcp:leopard2a6",
      "fcp:leopard2a7v",
      "fcp:m1a1_aim",
      "fcp:m1a1_ukr",
      "fcp:m1a2",
      "fcp:m1a2_tusk1",
      "fcp:m1a2_tusk2",
      "fcp:t72a",
      "fcp:t72av",
      "fcp:t72b",
      "fcp:t72b_1985",
      "fcp:t72b_1989",
      "fcp:t72b2",
      "fcp:t72b3",
      "fcp:t72b3_2016",
      "fcp:t72b3m",
      "fcp:t72m2_moderna",
      "fcp:t90a",
      "fcp:t90m",
      "fcp:t90m_2022",
      "fcp:t90m_2024",
      "fcp:t90ms",
      "fcp:empl_zis3",
      "fcp:m109",
      "fcp:msta",
      "fcp:2s31"
   );

   private FCPMuzzleEffects() {
   }

   public static boolean isFCPVehicle(VehicleEntity vehicle) {
      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType());
      return id != null && "fcp".equals(id.getNamespace());
   }

   private static boolean isMainCannonWeapon(GunData gunData) {
      if (gunData == null) {
         return false;
      }

      String name = (String)gunData.get(GunProp.NAME);
      return name != null && (name.contains("cannon") || name.matches(".*_\\d{3}mm_.*"));
   }

   private static boolean isForwardCannonBlast(Entity supplier, GunData gunData) {
      if (supplier instanceof VehicleEntity vehicle) {
         if (!isMainCannonWeapon(gunData)) {
            return false;
         }

         ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType());
         return id != null && FORWARD_CANNON_BLAST_VEHICLES.contains(id.toString());
      } else {
         return false;
      }
   }

   public static MuzzleEffectPreset resolvePreset(GunData gunData) {
      if (gunData == null) {
         return MuzzleEffectPreset.AUTOCANNON;
      } else {
         ProjectileInfo projectile = (ProjectileInfo)gunData.get(GunProp.PROJECTILE);
         if (projectile == null) {
            return MuzzleEffectPreset.AUTOCANNON;
         } else {
            String path = projectile.getId();
            if (path.contains("missile") || path.contains("rocket") || path.contains("atgm")) {
               return MuzzleEffectPreset.MISSILE;
            } else if (path.contains("small_cannon") || path.contains("30mm")) {
               return MuzzleEffectPreset.AUTOCANNON;
            } else if (path.contains("cannon_shell") || path.contains("mortar") || path.contains("apfsds")) {
               return MuzzleEffectPreset.TANK;
            } else {
               return !path.contains("projectile") && !path.contains("bullet") ? MuzzleEffectPreset.AUTOCANNON : MuzzleEffectPreset.MACHINE_GUN;
            }
         }
      }
   }

   public static void spawnFromShoot(ShootParameters parameters) {
      ServerLevel level = parameters.level;
      if (level != null) {
         MuzzlePositionResolver.MuzzlePose muzzle = MuzzlePositionResolver.resolve(parameters);
         Vec3 pos = muzzle.position();
         Vec3 direction = muzzle.direction();
         if (pos != null && direction != null && !(direction.lengthSqr() < 1.0E-6)) {
            MuzzleEffectPreset preset = resolvePreset(parameters.data);
            GunAxes axes = GunAxes.fromDirection(direction.normalize());
            MuzzleAnchor anchor = MuzzleAnchor.from(parameters);
            if (preset == MuzzleEffectPreset.TANK && isForwardCannonBlast(parameters.ammoSupplier, parameters.data)) {
               spawnForwardCannonBlast(level, anchor, pos, axes, level.getRandom());
            } else {
               long gameTick = level.getGameTime();
               int shotIndex = anchor.isValid() ? MuzzleBurstTracker.recordShot(anchor.vehicleId(), gameTick) : 0;
               int rpm = (Integer)parameters.data.get(GunProp.RPM);
               boolean sustainedAutocannon = preset == MuzzleEffectPreset.AUTOCANNON
                  && rpm >= 400
                  && anchor.isValid()
                  && MuzzleBurstTracker.isSustained(anchor.vehicleId(), gameTick);
               if (sustainedAutocannon) {
                  spawnSustainedAutocannon(level, anchor, pos, axes, level.getRandom(), shotIndex);
               } else {
                  spawnInstantFlash(level, anchor, pos, axes, level.getRandom(), preset);
                  MuzzleFlashLight.spawn(level, pos, axes.forward(), preset);

                  int smokeTicks = switch (preset) {
                     case MACHINE_GUN -> 2;
                     case AUTOCANNON -> 4;
                     case TANK -> 3;
                     case MISSILE -> 2;
                  };

                  for (int tick = 0; tick < smokeTicks; tick++) {
                     int smokeTick = tick;
                     Mod.queueServerWork(smokeTick, () -> spawnSmokeTick(level, anchor, level.getRandom(), preset, smokeTick));
                  }

                  if (preset == MuzzleEffectPreset.TANK || preset == MuzzleEffectPreset.AUTOCANNON) {
                     Mod.queueServerWork(5, () -> spawnCooldownSmoke(level, anchor, level.getRandom(), preset));
                  }
               }
            }
         }
      }
   }

   private static void spawnSustainedAutocannon(ServerLevel level, MuzzleAnchor anchor, Vec3 pos, GunAxes axes, RandomSource random, int shotIndex) {
      MuzzleFlashLight.spawn(level, pos, axes.forward(), MuzzleEffectPreset.AUTOCANNON);
      spawnBloom(level, pos, 1.0F, 0.98F, 0.9F, 3.4F, 0.11F, 2);
      spawnBangSparks(level, pos, axes, random, 2, 1.4, 1.4, 1.0, 1.5F);
      spawnBlastPuff(level, anchor, pos, axes, random, 2);
      Vec3 muzzle = new Vec3(0.0, -0.1, 0.0);
      Vec3 jitter = new Vec3(0.08, 0.08, 0.12);
      Vec3 forwardVel = new Vec3(0.0, 0.0, 1.840062);
      Vec3 forwardSpread = new Vec3(1.0, 1.0, 4.0);
      spawnSmokeBatch(level, anchor, pos, axes, random, 2, 45, 1.0F, 7.0F, forwardVel, forwardSpread, false, muzzle, jitter, 12894395, 6, false, 0, false);
      spawnSmokeBatch(
         level, anchor, pos, axes, random, 1, 35, 0.9F, 4.5F, forwardVel, new Vec3(0.8, 0.8, 3.0), false, muzzle, jitter, 12698049, 5, false, 0, false
      );
      if (shotIndex % 3 == 0) {
         spawnSmokeBatch(level, anchor, pos, axes, random, 2, 55, 1.06F, 9.0F, forwardVel, forwardSpread, false, muzzle, jitter, 12170413, 7, false, 0, false);
      }

      if (shotIndex % 5 == 0) {
         spawnCooldownSmoke(level, anchor, random, MuzzleEffectPreset.AUTOCANNON);
      }
   }

   private static void spawnForwardCannonBlast(ServerLevel level, MuzzleAnchor anchor, Vec3 pos, GunAxes axes, RandomSource random) {
      Vec3 fwd = axes.forward();
      MuzzleFlashLight.spawn(level, pos, fwd, MuzzleEffectPreset.TANK);
      Vec3 jet = fwd.scale(0.15);
      send(level, new FCPMuzzleParticleOption(1.0F, 1.0F, 0.95F, 8, 0.86F, 1, 16.0F, 1.5F, 1, 3), pos, jet);
      Vec3 f1 = pos.add(fwd.scale(1.0));
      send(level, new FCPMuzzleParticleOption(1.0F, 0.9F, 0.55F, 9, 0.87F, 1, 13.0F, 1.2F, 1, 3), f1, jet);
      Vec3 f2 = pos.add(fwd.scale(2.2));
      send(level, new FCPMuzzleParticleOption(1.0F, 0.62F, 0.28F, 10, 0.88F, 1, 9.0F, 1.0F, 1, 3), f2, jet);
      send(level, new FCPMuzzleParticleOption(1.0F, 1.0F, 1.0F, 5, 0.88F, 2, 6.0F, 8.0F, 9, 1), pos, Vec3.ZERO);

      for (int i = 0; i < 14; i++) {
         Vec3 spark = fwd.scale(0.45 + random.nextDouble() * 0.6)
            .add(axes.toWorld(new Vec3((random.nextDouble() - 0.5) * 0.22, (random.nextDouble() - 0.5) * 0.22, 0.0)));
         send(level, new FCPMuzzleParticleOption(1.0F, 0.95F, 0.75F, 8, 0.86F, 1, 2.8F, 0.02F, 9, 2), pos, spark);
      }

      spawnForwardSmoke(level, anchor, pos, axes, random, true);

      for (int tick = 1; tick <= 3; tick++) {
         Mod.queueServerWork(tick, () -> {
            MuzzlePositionResolver.MuzzlePose pose = anchor.resolve(level);
            if (pose != null) {
               GunAxes tickAxes = GunAxes.fromDirection(pose.direction());
               spawnForwardSmoke(level, anchor, pose.position(), tickAxes, level.getRandom(), false);
            }
         });
      }
   }

   private static void spawnForwardSmoke(ServerLevel level, MuzzleAnchor anchor, Vec3 pos, GunAxes axes, RandomSource random, boolean initial) {
      Vec3 muzzle = new Vec3(0.0, -0.05, 0.0);
      Vec3 jitter = new Vec3(0.1, 0.1, 0.15);
      if (initial) {
         spawnSmokeBatch(
            level,
            anchor,
            pos,
            axes,
            random,
            10,
            90,
            1.2F,
            14.0F,
            new Vec3(0.0, 0.0, 9.0),
            new Vec3(1.2, 1.2, 4.0),
            false,
            muzzle,
            jitter,
            13223102,
            9,
            false,
            12,
            false
         );
         spawnSmokeBatch(
            level,
            anchor,
            pos,
            axes,
            random,
            6,
            60,
            0.9F,
            8.0F,
            new Vec3(0.0, 0.0, 13.0),
            new Vec3(0.8, 0.8, 3.0),
            false,
            muzzle,
            jitter,
            12698049,
            7,
            false,
            10,
            false
         );
         spawnSmokeBatch(
            level,
            anchor,
            pos,
            axes,
            random,
            4,
            70,
            1.0F,
            6.0F,
            new Vec3(0.0, 0.0, 2.0),
            new Vec3(1.0, 0.8, 2.0),
            false,
            new Vec3(0.0, 0.05, 0.0),
            new Vec3(0.12, 0.12, 0.15),
            12170413,
            8,
            true,
            0,
            false
         );
      } else {
         spawnSmokeBatch(
            level,
            anchor,
            pos,
            axes,
            random,
            4,
            70,
            1.0F,
            9.0F,
            new Vec3(0.0, 0.0, 6.0),
            new Vec3(1.0, 1.0, 3.0),
            false,
            muzzle,
            jitter,
            12894395,
            8,
            false,
            9,
            false
         );
      }

      spawnBillow(level, pos, axes, random, initial);
   }

   private static void spawnBillow(ServerLevel level, Vec3 pos, GunAxes axes, RandomSource random, boolean initial) {
      Vec3 fwd = axes.forward();
      int puffs = initial ? 16 : 6;
      double reach = initial ? 3.0 : 1.6;
      double drift = initial ? 0.15 : 0.11;

      for (int i = 0; i < puffs; i++) {
         Vec3 spawn = pos.add(fwd.scale(0.4 + random.nextDouble() * reach))
            .add(axes.toWorld(new Vec3((random.nextDouble() - 0.5) * 0.22, (random.nextDouble() - 0.5) * 0.22, 0.0)));
         double spd = drift * (0.7 + random.nextDouble() * 0.6);
         Vec3 vel = fwd.scale(spd).add(axes.toWorld(new Vec3((random.nextDouble() - 0.5) * 0.03, (random.nextDouble() - 0.5) * 0.03 + 0.015, 0.0)));
         ParticleTool.sendParticle(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, spawn.x, spawn.y, spawn.z, 0, vel.x, vel.y, vel.z, 1.0, true);
      }
   }

   private static void spawnInstantFlash(ServerLevel level, MuzzleAnchor anchor, Vec3 pos, GunAxes axes, RandomSource random, MuzzleEffectPreset preset) {
      switch (preset) {
         case MACHINE_GUN:
            spawnBloom(level, pos, 1.0F, 1.0F, 1.0F, 2.8F, 0.12F, 3);
            spawnBangSparks(level, pos, axes, random, 3, 1.2, 1.2, 0.8, 1.2F);
            break;
         case AUTOCANNON:
            spawnBloom(level, pos, 1.0F, 1.0F, 1.0F, 4.5F, 0.14F, 3);
            spawnBloom(level, pos, 0.98F, 0.72F, 0.45F, 3.8F, 0.12F, 3);
            spawnBangSparks(level, pos, axes, random, 6, 2.0, 2.5, 2.0, 1.8F);
            spawnBlastPuff(level, anchor, pos, axes, random, 3);
            break;
         case TANK:
            spawnBloom(level, pos, 1.0F, 1.0F, 1.0F, 10.5F, 0.22F, 3);
            spawnBloom(level, pos, 0.99F, 0.94F, 0.71F, 8.5F, 0.18F, 3);
            spawnBloom(level, pos, 0.98F, 0.67F, 0.45F, 6.5F, 0.14F, 4);
            spawnBangStatic(level, pos, 3.6F, 4.8F, 10);
            spawnBangSparks(level, pos, axes, random, 10, 4.0, 5.0, 4.0, 2.6F);
            spawnBlastPuff(level, anchor, pos, axes, random, 6);
            break;
         case MISSILE:
            spawnBloom(level, pos, 1.0F, 0.9F, 0.6F, 3.5F, 0.2F, 4);
            spawnBangSparks(level, pos, axes, random, 4, 1.5, 1.5, 1.2, 1.0F);
      }
   }

   private static void spawnSmokeTick(ServerLevel level, MuzzleAnchor anchor, RandomSource random, MuzzleEffectPreset preset, int tick) {
      MuzzlePositionResolver.MuzzlePose pose = anchor.resolve(level);
      if (pose != null) {
         Vec3 pos = pose.position();
         GunAxes axes = GunAxes.fromDirection(pose.direction());
         Vec3 muzzle = new Vec3(0.0, -0.1, 0.0);
         Vec3 jitter = new Vec3(0.08, 0.08, 0.12);
         Vec3 forwardSpread = new Vec3(1.0, 1.0, 5.0);
         Vec3 forwardVel = new Vec3(0.0, 0.0, 1.840062);
         switch (preset) {
            case MACHINE_GUN:
               spawnSmokeBatch(
                  level, anchor, pos, axes, random, 2, 35, 0.55F, 2.5F, forwardVel, forwardSpread, false, muzzle, jitter, 13157053, 4, false, 0, false
               );
               break;
            case AUTOCANNON:
               spawnSmokeBatch(
                  level, anchor, pos, axes, random, 3, 80, 1.06F, 10.02F, forwardVel, forwardSpread, false, muzzle, jitter, 12698049, 9, false, 0, false
               );
               spawnSmokeBatch(
                  level, anchor, pos, axes, random, 3, 40, 1.06F, 2.06F, forwardVel, forwardSpread, false, muzzle, jitter, 12698049, 4, false, 0, false
               );
               spawnSmokeBatch(
                  level,
                  anchor,
                  pos,
                  axes,
                  random,
                  3,
                  40,
                  1.06F,
                  3.02F,
                  new Vec3(0.0, -0.30625, 0.025),
                  forwardSpread,
                  false,
                  muzzle,
                  jitter,
                  12698049,
                  4,
                  false,
                  0,
                  false
               );
               break;
            case TANK:
               if (tick == 0) {
                  spawnSmokeBatch(
                     level,
                     anchor,
                     pos,
                     axes,
                     random,
                     10,
                     120,
                     4.0F,
                     10.0F,
                     new Vec3(0.0, 0.0, 8.0),
                     new Vec3(2.0, 2.0, 7.0),
                     false,
                     new Vec3(0.0, 0.0, 0.35),
                     new Vec3(0.15, 0.15, 0.2),
                     pickTankSmokeColor(random),
                     9,
                     false,
                     14,
                     false
                  );
               }

               spawnSmokeBatch(
                  level,
                  anchor,
                  pos,
                  axes,
                  random,
                  4,
                  150,
                  9.0F,
                  20.0F,
                  new Vec3(0.0, 0.5, 0.0),
                  new Vec3(18.0, 0.5, 18.0),
                  true,
                  new Vec3(0.0, -0.15, 0.0),
                  new Vec3(0.25, 0.05, 0.25),
                  14340554,
                  9,
                  false,
                  5,
                  true
               );
               spawnSmokeBatch(
                  level,
                  anchor,
                  pos,
                  axes,
                  random,
                  3,
                  45,
                  1.06F,
                  3.5F,
                  new Vec3(0.0, -0.4, 0.05),
                  new Vec3(2.0, 2.0, 5.0),
                  false,
                  muzzle,
                  jitter,
                  12894395,
                  4,
                  false,
                  0,
                  false
               );
               break;
            case MISSILE:
               spawnSmokeBatch(
                  level,
                  anchor,
                  pos,
                  axes,
                  random,
                  3,
                  50,
                  1.2F,
                  5.0F,
                  new Vec3(0.0, 0.0, 2.5),
                  new Vec3(1.5, 1.5, 3.0),
                  false,
                  muzzle,
                  jitter,
                  13157053,
                  4,
                  false,
                  0,
                  false
               );
         }
      }
   }

   private static int pickTankSmokeColor(RandomSource random) {
      int[] colors = new int[]{12894395, 12170413, 13816013, 11380639, 10721933, 10065295, 14539736};
      return colors[random.nextInt(colors.length)];
   }

   private static void spawnCooldownSmoke(ServerLevel level, MuzzleAnchor anchor, RandomSource random, MuzzleEffectPreset preset) {
      MuzzlePositionResolver.MuzzlePose pose = anchor.resolve(level);
      if (pose != null) {
         Vec3 pos = pose.position();
         GunAxes axes = GunAxes.fromDirection(pose.direction());
         int count = preset == MuzzleEffectPreset.TANK ? 4 : 3;
         spawnSmokeBatch(
            level,
            anchor,
            pos,
            axes,
            random,
            count,
            45,
            0.22F,
            1.0F,
            new Vec3(0.0, 0.0, 0.6),
            new Vec3(0.5, 0.5, 0.5),
            false,
            new Vec3(0.0, 0.0, 0.1),
            new Vec3(0.05, 0.05, 0.05),
            8156784,
            4,
            true,
            0,
            false
         );
      }
   }

   private static void spawnBloom(ServerLevel level, Vec3 pos, float r, float g, float b, float from, float to, int life) {
      send(level, new FCPMuzzleParticleOption(r, g, b, life, 0.68F, 1, from, to, 1, 3), pos, Vec3.ZERO);
   }

   private static void spawnBangStatic(ServerLevel level, Vec3 pos, float from, float to, int life) {
      send(level, new FCPMuzzleParticleOption(1.0F, 1.0F, 1.0F, life, 0.75F, 1, from, to, 9, 1), pos, Vec3.ZERO);
   }

   private static void spawnBangSparks(
      ServerLevel level, Vec3 pos, GunAxes axes, RandomSource random, int count, double spreadX, double spreadY, double spreadZ, float forwardSpeed
   ) {
      for (int i = 0; i < count; i++) {
         Vec3 local = spreadVelocity(random, spreadX, spreadY, spreadZ, new Vec3(0.0, 0.0, forwardSpeed));
         Vec3 velocity = axes.toWorld(local).scale(0.1F);
         send(level, new FCPMuzzleParticleOption(1.0F, 0.95F, 0.75F, 4, 0.72F, 1, 1.0F, 0.01F, 9, 2), pos, velocity);
      }
   }

   private static void spawnBlastPuff(ServerLevel level, MuzzleAnchor anchor, Vec3 pos, GunAxes axes, RandomSource random, int count) {
      Vec3 spawn = pos.add(axes.toWorld(new Vec3(0.0, 0.0, -0.05)));

      for (int i = 0; i < count; i++) {
         Vec3 local = spreadVelocity(random, 1.0, 1.0, 5.0, new Vec3(0.0, 0.0, 19.840062));
         Vec3 velocity = axes.toWorld(local).scale(0.1F);
         send(level, new FCPMuzzleParticleOption(0.76F, 0.75F, 0.72F, 5, 0.995F, 2, 0.06F, 2.1F, 9, 0), spawn, velocity, anchor);
      }
   }

   private static void spawnSmokeBatch(
      ServerLevel level,
      MuzzleAnchor anchor,
      Vec3 pos,
      GunAxes axes,
      RandomSource random,
      int count,
      int life,
      float mtsFromScale,
      float mtsToScale,
      Vec3 localVelocity,
      Vec3 spread,
      boolean worldVelocity,
      Vec3 muzzleOffset,
      Vec3 spawnJitter,
      int rgb,
      int animSpeed,
      boolean linger,
      int movementDuration,
      boolean worldSpawnJitter
   ) {
      float r = (rgb >> 16 & 0xFF) / 255.0F;
      float g = (rgb >> 8 & 0xFF) / 255.0F;
      float b = (rgb & 0xFF) / 255.0F;
      Vec3 baseSpawn = pos.add(worldSpawnJitter ? muzzleOffset : axes.toWorld(muzzleOffset));

      for (int i = 0; i < count; i++) {
         Vec3 jitter = new Vec3(
            (random.nextDouble() * 2.0 - 1.0) * spawnJitter.x,
            (random.nextDouble() * 2.0 - 1.0) * spawnJitter.y,
            (random.nextDouble() * 2.0 - 1.0) * spawnJitter.z
         );
         Vec3 spawnPos = worldSpawnJitter ? baseSpawn.add(jitter) : baseSpawn.add(axes.toWorld(jitter));
         Vec3 local = spreadVelocity(random, spread.x, spread.y, spread.z, localVelocity);
         Vec3 velocity = (worldVelocity ? local : axes.toWorld(local)).scale(0.1F);
         send(
            level,
            new FCPMuzzleParticleOption(
               r,
               g,
               b,
               life + random.nextInt(Math.max(1, life / 8)),
               linger ? 0.998F : 0.9992F,
               animSpeed,
               mtsFromScale,
               mtsToScale,
               9,
               0,
               linger,
               movementDuration
            ),
            spawnPos,
            velocity,
            anchor
         );
      }
   }

   private static Vec3 spreadVelocity(RandomSource random, double spreadX, double spreadY, double spreadZ, Vec3 base) {
      return new Vec3(
         base.x + (random.nextDouble() * 2.0 - 1.0) * spreadX,
         base.y + (random.nextDouble() * 2.0 - 1.0) * spreadY,
         base.z + (random.nextDouble() * 2.0 - 1.0) * spreadZ
      );
   }

   private static void send(ServerLevel level, FCPMuzzleParticleOption option, Vec3 pos, Vec3 velocity) {
      send(level, option, pos, velocity, MuzzleAnchor.NONE);
   }

   private static void send(ServerLevel level, FCPMuzzleParticleOption option, Vec3 pos, Vec3 velocity, MuzzleAnchor anchor) {
      FCPMuzzleParticleOption payload = anchor.isValid() && option.layer() == 0 && option.lingerSmoke()
         ? option.withBarrelAttach(anchor.vehicleId(), anchor.seatIndex())
         : option;
      level.sendParticles(payload, pos.x, pos.y, pos.z, 0, velocity.x, velocity.y, velocity.z, 1.0);
   }
}
