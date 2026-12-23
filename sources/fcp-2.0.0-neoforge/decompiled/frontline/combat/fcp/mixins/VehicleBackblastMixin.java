package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import frontline.combat.fcp.client.particle.FCPMuzzleParticleOption;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VehicleEntity.class, remap = false)
public abstract class VehicleBackblastMixin {
   private static final Map<String, VehicleBackblastMixin.Blast> FCP_BACKBLAST_VEHICLES = Map.of(
      "fcp:ural_grad",
      new VehicleBackblastMixin.Blast(3.15, 1.0, false, null),
      "fcp:himars",
      new VehicleBackblastMixin.Blast(4.33, 1.0, false, null),
      "fcp:toyota_hilux_rocket_pod",
      new VehicleBackblastMixin.Blast(1.5879, 0.4, true, null),
      "fcp:stryker_tow",
      new VehicleBackblastMixin.Blast(1.275, 0.4, true, null),
      "fcp:puma_atgm",
      new VehicleBackblastMixin.Blast(1.22, 0.4, true, "ATGM"),
      "fcp:marder1a3",
      new VehicleBackblastMixin.Blast(1.3, 0.4, true, "ATGM"),
      "fcp:m2a2",
      new VehicleBackblastMixin.Blast(1.41, 0.4, true, "TOW"),
      "fcp:m2a2_busk",
      new VehicleBackblastMixin.Blast(1.41, 0.4, true, "TOW"),
      "fcp:m2a3",
      new VehicleBackblastMixin.Blast(1.41, 0.4, true, "TOW"),
      "fcp:m2a3_busk",
      new VehicleBackblastMixin.Blast(1.41, 0.4, true, "TOW")
   );

   @Inject(method = "afterShoot", at = @At("TAIL"), remap = false)
   private void fcp$backblast(GunData gunData, Vec3 shootVec, CallbackInfo ci) {
      VehicleEntity self = (VehicleEntity)this;
      String vehicleId = EntityType.getKey(self.getType()).toString();
      VehicleBackblastMixin.Blast cfg = FCP_BACKBLAST_VEHICLES.get(vehicleId);
      if (cfg != null && gunData != null) {
         if (self.level() instanceof ServerLevel) {
            int turretIndex = self.computed().getTurretControllerIndex();
            if (cfg.weapon() == null || cfg.weapon().equals(self.getGunName(turretIndex))) {
               int delay = ((Number)gunData.get(GunProp.SHOOT_DELAY_TIME)).intValue();
               if (delay > 0) {
                  Mod.queueServerWork(delay, () -> {
                     if (!self.isRemoved()) {
                        fcp$blast(self, cfg, turretIndex);
                     }
                  });
               } else {
                  fcp$blast(self, cfg, turretIndex);
               }
            }
         }
      }
   }

   private static void fcp$blast(VehicleEntity self, VehicleBackblastMixin.Blast cfg, int turretIndex) {
      if (self.level() instanceof ServerLevel level) {
         Vec3 barrelVector = self.getBarrelVector(1.0F);
         Vec3 back = barrelVector.scale(-1.0);
         Entity gunner = self.getNthEntity(turretIndex);
         AABB box = new AABB(self.getBoundingBox().getCenter(), self.getBoundingBox().getCenter())
            .inflate(0.75)
            .move(barrelVector.scale(-2.0))
            .expandTowards(barrelVector.scale(-5.0));

         for (Entity entity : level.getEntities(EntityTypeTest.forClass(Entity.class), box, e -> e != self && e.getVehicle() != self)) {
            float dist = entity.distanceTo(self);
            entity.hurt(ModDamageTypes.causeBurnDamage(level.registryAccess(), gunner), 30.0F - 2.0F * dist);
            double force = 4.0 - 0.7 * dist;
            entity.push(-force * barrelVector.x, -force * barrelVector.y, -force * barrelVector.z);
         }

         Vec3 muzzle = self.getShootPos(turretIndex, 1.0F);
         Vec3 breech = muzzle.add(back.scale(cfg.tubeLength()));
         RandomSource rand = self.getRandom();
         double fs = cfg.flashScale();
         Vec3 b0 = breech;
         level.sendParticles(
            new FCPMuzzleParticleOption(1.0F, 1.0F, 0.95F, 8, 0.86F, 1, (float)(16.0 * fs), (float)(1.5 * fs), 1, 3), b0.x, b0.y, b0.z, 0, 0.0, 0.0, 0.0, 1.0
         );
         Vec3 b1 = breech.add(back.scale(1.0 * fs));
         level.sendParticles(
            new FCPMuzzleParticleOption(1.0F, 0.9F, 0.55F, 9, 0.87F, 1, (float)(13.0 * fs), (float)(1.2 * fs), 1, 3), b1.x, b1.y, b1.z, 0, 0.0, 0.0, 0.0, 1.0
         );
         Vec3 b2 = breech.add(back.scale(2.2 * fs));
         level.sendParticles(
            new FCPMuzzleParticleOption(1.0F, 0.62F, 0.28F, 10, 0.88F, 1, (float)(9.0 * fs), (float)(1.0 * fs), 1, 3), b2.x, b2.y, b2.z, 0, 0.0, 0.0, 0.0, 1.0
         );
         level.sendParticles(
            new FCPMuzzleParticleOption(1.0F, 1.0F, 1.0F, 12, 0.88F, 2, (float)(6.0 * fs), (float)(8.0 * fs), 9, 1),
            breech.x,
            breech.y,
            breech.z,
            0,
            0.0,
            0.0,
            0.0,
            1.0
         );

         for (int i = 0; i < 12; i++) {
            Vec3 jet = back.scale((0.35 + rand.nextDouble() * 0.45) * fs)
               .add((rand.nextDouble() - 0.5) * 0.18, (rand.nextDouble() - 0.5) * 0.18, (rand.nextDouble() - 0.5) * 0.18);
            level.sendParticles(
               new FCPMuzzleParticleOption(1.0F, 0.95F, 0.75F, 8, 0.86F, 1, (float)(2.6 * fs), 0.02F, 9, 2),
               breech.x,
               breech.y,
               breech.z,
               0,
               jet.x,
               jet.y,
               jet.z,
               1.0
            );
         }

         if (cfg.rpgSmoke()) {
            Vec3 puff = breech.add(back.scale(0.4));
            ParticleTool.sendParticle(level, ParticleTypes.CLOUD, puff.x, puff.y, puff.z, 30, 0.4, 0.4, 0.4, 0.005, true);
         } else {
            Vec3 core = breech.add(back.scale(0.5));
            ParticleTool.sendParticle(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, core.x, core.y, core.z, 10, 0.22, 0.22, 0.22, 0.01, true);
            Vec3 mid = breech.add(back.scale(1.5));
            ParticleTool.sendParticle(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, mid.x, mid.y, mid.z, 6, 0.35, 0.35, 0.35, 0.015, true);
            Vec3 tail = breech.add(back.scale(2.6));
            ParticleTool.sendParticle(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, tail.x, tail.y, tail.z, 4, 0.5, 0.5, 0.5, 0.02, true);
         }
      }
   }

   private record Blast(double tubeLength, double flashScale, boolean rpgSmoke, String weapon) {
   }
}
