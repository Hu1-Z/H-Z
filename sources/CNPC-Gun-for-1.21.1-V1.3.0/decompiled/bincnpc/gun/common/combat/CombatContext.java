package bincnpc.gun.common.combat;

import bincnpc.gun.common.adapter.AdapterRegistry;
import bincnpc.gun.common.config.NpcConfig;
import bincnpc.gun.common.npc.NpcData;
import bincnpc.gun.common.npc.RuntimeState;
import bincnpc.gun.gun.adapter.GunAdapter;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.api.wrapper.ItemStackWrapper;
import noppes.npcs.entity.EntityNPCInterface;

public final class CombatContext {
   public final EntityNPCInterface npc;
   public final NpcData data;
   public final RuntimeState runtime;
   public final NpcConfig config;
   public final ItemStack weapon;
   public final LivingEntity target;
   public final long now;
   public final double distance;
   private Vec3 aimPoint;

   public CombatContext(EntityNPCInterface npc) {
      this(npc, npc == null ? null : npc.getTarget());
   }

   public CombatContext(EntityNPCInterface npc, LivingEntity target) {
      this(npc, target, mainHand(npc));
   }

   private static ItemStack mainHand(EntityNPCInterface npc) {
      if (npc == null) {
         throw new IllegalArgumentException("NPC is required");
      } else {
         return npc.inventory == null ? ItemStack.EMPTY : ItemStackWrapper.MCItem(npc.inventory.getRightHand());
      }
   }

   private CombatContext(EntityNPCInterface npc, LivingEntity target, ItemStack weapon) {
      this.npc = npc;
      this.data = CombatService.data(npc);
      this.runtime = this.data.runtime;
      this.config = this.data.config;
      this.weapon = weapon == null ? ItemStack.EMPTY : weapon;
      this.target = target;
      this.now = npc.level().getGameTime();
      this.distance = target == null ? Double.POSITIVE_INFINITY : npc.distanceTo(target);
   }

   public CombatContext withWeapon(ItemStack stack) {
      return new CombatContext(this.npc, this.target, stack);
   }

   public boolean validTarget() {
      return CombatService.validTarget(this.npc, this.target);
   }

   public int gunRange() {
      return this.npc.stats.ranged.getRange();
   }

   public List<LivingEntity> targets() {
      if (this.now >= this.runtime.nextTargetScan) {
         this.runtime.nearbyTargets.clear();
         double range = Math.max(this.npc.stats.aggroRange, this.gunRange());

         for (Entity entity : ((ServerLevel)this.npc.level()).getAllEntities()) {
            if (this.runtime.nearbyTargets.size() >= 16) {
               break;
            }

            if (entity instanceof LivingEntity living && this.npc.distanceToSqr(living) <= range * range && CombatService.hostile(this.npc, living)) {
               this.runtime.nearbyTargets.add(living);
            }
         }

         this.runtime.nextTargetScan = this.now + this.config.integer("combat.decisionInterval");
      }

      double range = Math.max(this.npc.stats.aggroRange, this.gunRange());
      return this.runtime.nearbyTargets.stream().filter(e -> this.npc.distanceToSqr(e) <= range * range && CombatService.hostile(this.npc, e)).toList();
   }

   public float yaw() {
      if (this.target == null) {
         return this.npc.getYRot();
      }

      Vec3 point = this.aimPoint();
      return (float)(Math.toDegrees(Math.atan2(point.z - this.npc.getZ(), point.x - this.npc.getX())) - 90.0) + this.runtime.shotYawOffset;
   }

   public float pitch() {
      if (this.target == null) {
         return this.npc.getXRot();
      }

      Vec3 point = this.aimPoint();
      double dx = point.x - this.npc.getX();
      double dz = point.z - this.npc.getZ();
      return Mth.clamp(
         (float)(-Math.toDegrees(Math.atan2(point.y - this.npc.getEyeY(), Math.sqrt(dx * dx + dz * dz))) + this.runtime.recoil.pitch())
            + this.runtime.shotPitchOffset,
         -90.0F,
         90.0F
      );
   }

   private Vec3 aimPoint() {
      if (this.aimPoint != null) {
         return this.aimPoint;
      }

      this.aimPoint = this.target.getEyePosition();
      if (this.config.bool("gun.predictiveAim")
         && CombatService.serverThread(this.npc)
         && this.validTarget()
         && AdapterRegistry.find(this.weapon) instanceof GunAdapter gun) {
         double speed = AdapterRegistry.query(gun, () -> gun.projectileSpeed(this), 0.0);
         double time = this.runtime
            .prediction
            .time(
               this.target.getUUID(),
               this.now,
               this.aimPoint.x - this.npc.getX(),
               this.aimPoint.y - this.npc.getEyeY(),
               this.aimPoint.z - this.npc.getZ(),
               speed
            );
         this.aimPoint = this.aimPoint.add(this.runtime.prediction.vx() * time, this.runtime.prediction.vy() * time, this.runtime.prediction.vz() * time);
      }

      return this.aimPoint;
   }

   public boolean isPrefiring() {
      String mode = this.config.text("gun.prefire");
      return (mode.equals("TRACK") || mode.equals("SWEEP")) && this.validTarget() && this.target == this.npc.getTarget() && !(this.distance > this.gunRange())
         ? Prefire.active(mode, true, this.npc.getSensing().hasLineOfSight(this.target))
         : false;
   }

   public boolean canFireWithoutSight() {
      return this.config.bool("gun.blindFire") || this.isPrefiring();
   }

   public Vec3 shotDirection() {
      return Vec3.directionFromRotation(this.pitch(), this.yaw());
   }

   public double spreadMultiplier() {
      double spread = this.config.number("gun.spreadMultiplier") * (100.0 - this.config.number("gun.accuracy")) / 50.0;
      if (this.npc.getDeltaMovement().horizontalDistanceSqr() > 0.005) {
         spread *= this.config.number("gun.moveSpread");
      }

      if (!this.npc.onGround()) {
         spread *= this.config.number("gun.jumpSpread");
      }

      if (this.runtime.aiming) {
         spread *= this.config.number("gun.aimSpread");
      }

      if (this.isPrefiring() && this.config.text("gun.prefire").equals("SWEEP")) {
         spread *= 2.0;
      }

      return spread * Math.pow(this.config.number("gun.continuousSpread"), Math.min(this.runtime.shotStreak, 10));
   }
}
