package me.xjqsh.lrtactical.entity;

import me.xjqsh.lrtactical.compat.sable.SableIntegration;
import me.xjqsh.lrtactical.init.ModEffects;
import me.xjqsh.lrtactical.item.throwable.flash.StunThrowableData;
import me.xjqsh.lrtactical.util.SightTraceUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class StunGrenadeEntity extends ThrowableItemEntity {
   public static EntityType<StunGrenadeEntity> TYPE = Builder.of(StunGrenadeEntity::new, MobCategory.MISC)
      .setShouldReceiveVelocityUpdates(true)
      .setTrackingRange(64)
      .setUpdateInterval(1)
      .sized(0.3F, 0.3F)
      .noSave()
      .noSummon()
      .fireImmune()
      .build("stun_grenade_entity");
   private StunThrowableData.StunData data = new StunThrowableData.StunData();

   public StunGrenadeEntity(LivingEntity entity, Level level, int lifeTime) {
      super(TYPE, entity, level, lifeTime);
   }

   public StunGrenadeEntity(EntityType<StunGrenadeEntity> type, Level level) {
      super(type, level);
   }

   public StunThrowableData.StunData getData() {
      return this.data;
   }

   public void setStunData(StunThrowableData.StunData data) {
      this.data = data;
   }

   @Override
   public void onDeath(@Nullable HitResult hitResult) {
      if (!this.level().isClientSide()) {
         double radius = this.getData().getRadius();
         AABB aabb = this.getBoundingBox().inflate(radius);

         for (Entity entity : this.level().getEntities(this, aabb, EntitySelector.NO_SPECTATORS)) {
            if (entity instanceof LivingEntity living) {
               calculateAndApplyEffect(this, living, this.getData());
            }
         }
      }

      super.onDeath(hitResult);
   }

   public static void calculateAndApplyEffect(Entity starter, LivingEntity target, StunThrowableData.StunData data) {
      Vec3 p = SableIntegration.worldPosition(starter.level(), starter.position()).add(0.0, 1.0, 0.0);
      Vec3 eyes = SableIntegration.worldPosition(target.level(), target.getEyePosition(1.0F));
      Vec3 d1 = p.subtract(eyes);
      double distanceMax = data.getRadius();
      double distance = d1.length();
      if (!(distance > distanceMax)) {
         double a1 = Math.toDegrees(Math.acos(target.getViewVector(1.0F).dot(d1.normalize())));
         double angleMax = data.getBlind().getMaxAngle();
         if (a1 > 0.0 && a1 < angleMax && !SightTraceUtil.isFlashOccluded(starter, target.level(), eyes, p)) {
            int durationBlinded = data.calcBlindDuration(distance, a1);
            if (durationBlinded > 0) {
               target.addEffect(new MobEffectInstance(ModEffects.BLIND, durationBlinded, 0, false, false));
            }
         }

         int durationDeafened = data.calcDeafenedDuration(distance);
         if (durationDeafened > 0) {
            target.addEffect(new MobEffectInstance(ModEffects.DEAFENED, durationDeafened, 0, false, false));
         }
      }
   }
}
