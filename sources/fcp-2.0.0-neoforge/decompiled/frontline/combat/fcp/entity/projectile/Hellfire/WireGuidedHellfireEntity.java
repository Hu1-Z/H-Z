package frontline.combat.fcp.entity.projectile.Hellfire;

import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.DamageHandler;
import com.atsuishio.superbwarfare.tools.ProjectileTool;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class WireGuidedHellfireEntity extends MissileProjectile implements GeoEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public UUID launcherVehicle;

   public WireGuidedHellfireEntity(EntityType<? extends WireGuidedHellfireEntity> type, Level level) {
      super(type, level);
      this.noCulling = true;
   }

   @NotNull
   protected Item getDefaultItem() {
      return (Item)ModItems.MEDIUM_ANTI_GROUND_MISSILE.get();
   }

   private void explodeAndDiscard() {
      if (this.level() instanceof ServerLevel) {
         ProjectileTool.causeCustomExplode(
            this,
            ModDamageTypes.causeProjectileExplosionDamage(this.level().registryAccess(), this, this.getOwner()),
            this,
            this.getExplosionDamage(),
            this.getExplosionRadius()
         );
      }

      this.discard();
   }

   public void onHitBlock(@NotNull BlockHitResult blockHitResult) {
      super.onHitBlock(blockHitResult);
      if (this.level() instanceof ServerLevel) {
         BlockPos resultPos = blockHitResult.getBlockPos();
         float hardness = this.level().getBlockState(resultPos).getBlock().defaultDestroyTime();
         if (hardness != -1.0F && (Boolean)ExplosionConfig.EXPLOSION_DESTROY.get() && (Boolean)ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get()) {
            this.level().destroyBlock(resultPos, true);
         }

         this.explodeAndDiscard();
      }
   }

   public void onHitEntity(@NotNull EntityHitResult result) {
      super.onHitEntity(result);
      Entity entity = result.getEntity();
      if ((this.getOwner() == null || this.getOwner().getVehicle() == null || entity != this.getOwner().getVehicle())
         && !(entity instanceof WireGuidedHellfireEntity)) {
         if (this.level() instanceof ServerLevel) {
            DamageHandler.doDamage(entity, ModDamageTypes.causeProjectileHitDamage(this.level().registryAccess(), this, this.getOwner()), this.getDamage());
            if (entity instanceof LivingEntity) {
               entity.invulnerableTime = 0;
            }

            this.causeExplode(result.getLocation());
            this.discard();
         }
      }
   }

   public void tick() {
      super.tick();
      this.mediumTrail();
      if (this.tickCount > 0 && this.getOwner() != null && this.getOwner().getVehicle() instanceof VehicleEntity vehicle) {
         Entity shooter = this.getOwner();
         if (this.launcherVehicle == null && this.tickCount < 5) {
            this.launcherVehicle = vehicle.getUUID();
         }

         if (this.launcherVehicle != null && this.launcherVehicle.equals(vehicle.getUUID())) {
            Vec3 lookVec;
            if ((vehicle.getVehicleType() == VehicleType.AIRPLANE || vehicle.getVehicleType() == VehicleType.HELICOPTER)
               && shooter == vehicle.getFirstPassenger()) {
               lookVec = shooter.getViewVector(1.0F).scale(1.6);
            } else {
               lookVec = vehicle.getBarrelVector(1.0F).scale(1.6);
            }

            Vec3 missileVec = vehicle.getShootPosForHud(shooter, 1.0F).vectorTo(this.position()).normalize();
            Vec3 toVec = missileVec.vectorTo(lookVec);
            this.turn(toVec, Mth.clamp((this.tickCount - 1) * 0.4F, 0.0F, 6.0F));
            this.setDeltaMovement(this.getDeltaMovement().scale(0.05).add(this.getLookAngle().scale(8.0)));
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.85, 0.85, 0.85));
         }
      }
   }

   private PlayState movementPredicate(AnimationState<WireGuidedHellfireEntity> event) {
      return event.setAndContinue(RawAnimation.begin().thenLoop("animation.jvm.idle"));
   }

   public void registerControllers(ControllerRegistrar data) {
      data.add(new AnimationController(this, "movement", 0, this::movementPredicate));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @NotNull
   public SoundEvent getSound() {
      return (SoundEvent)ModSounds.ROCKET_FLY.get();
   }

   public float getVolume() {
      return 0.4F;
   }

   public void setLauncherVehicle(UUID uuid) {
      this.launcherVehicle = uuid;
   }

   public float getMaxHealth() {
      return 20.0F;
   }
}
