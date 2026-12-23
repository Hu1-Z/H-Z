package me.xjqsh.lrtactical.entity;

import java.util.List;
import me.xjqsh.lrtactical.entity.sp.SpEffectCloudEntity;
import me.xjqsh.lrtactical.item.throwable.area.EffectCloudThrowableData;
import me.xjqsh.lrtactical.network.NetworkHandler;
import me.xjqsh.lrtactical.network.message.SSplashParticle;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class EffectCloudGrenadeEntity extends ThrowableItemEntity {
   public static EntityType<EffectCloudGrenadeEntity> TYPE = Builder.of(EffectCloudGrenadeEntity::new, MobCategory.MISC)
      .setShouldReceiveVelocityUpdates(true)
      .setTrackingRange(64)
      .setUpdateInterval(1)
      .sized(0.3F, 0.3F)
      .noSave()
      .noSummon()
      .fireImmune()
      .build("grenade_entity");
   private EffectCloudThrowableData.CloudData cloudData;

   public EffectCloudGrenadeEntity(LivingEntity entity, Level level, int lifeTime) {
      super(TYPE, entity, level, lifeTime);
   }

   public EffectCloudGrenadeEntity(EntityType<EffectCloudGrenadeEntity> type, Level level) {
      super(type, level);
   }

   @Override
   public void onDeath(@Nullable HitResult hitResult) {
      Vec3 pos = hitResult == null ? this.position() : hitResult.getLocation();
      if (!this.level().isClientSide() && this.cloudData != null) {
         EffectCloudThrowableData.CloudData cloudData = this.getCloudData();
         if (cloudData.isAreaCloud()) {
            this.spawnEffectCloud(pos, cloudData);
         } else {
            List<MobEffectInstance> effects = cloudData.getEffectInstances();
            Entity target = hitResult instanceof EntityHitResult entityHitResult ? entityHitResult.getEntity() : null;
            int color = PotionContents.getColor(effects);
            this.applySplash(effects, cloudData.isIgnite(), cloudData.getIgniteTime(), target, cloudData.getRadius());
            NetworkHandler.sendToNearbyPlayers(new SSplashParticle(this.blockPosition(), color), this.level(), pos, 64.0);
         }
      }

      super.onDeath(hitResult);
   }

   private void spawnEffectCloud(Vec3 pos, EffectCloudThrowableData.CloudData cloudData) {
      SpEffectCloudEntity cloud = new SpEffectCloudEntity(this.level(), pos.x(), pos.y(), pos.z());
      cloud.setRadius(cloudData.getRadius());
      cloud.setRadiusPerTick(cloudData.getRadiusPerTick());
      cloud.setDuration(cloudData.getDuration());
      cloud.setWaitTime(cloudData.getWaitTime());
      cloud.setParticle(cloudData.getParticles());
      cloud.setIgnite(cloudData.isIgnite());
      cloud.setExtinguishBySmoke(cloudData.isExtinguishBySmoke());

      for (EffectCloudThrowableData.EffectData effect : cloudData.getEffects()) {
         cloud.addEffect(effect.toInstance());
      }

      if (this.getOwner() instanceof LivingEntity livingEntity) {
         cloud.setOwner(livingEntity);
      }

      this.level().addFreshEntity(cloud);
   }

   public void applySplash(List<MobEffectInstance> effectInstances, boolean ignite, int igniteTime, @Nullable Entity target, double radius) {
      if (!effectInstances.isEmpty() && !(radius <= 0.0)) {
         AABB area = this.getBoundingBox().inflate(radius, 2.0, radius);
         List<LivingEntity> entities = this.level().getEntitiesOfClass(LivingEntity.class, area);
         if (!entities.isEmpty()) {
            Entity source = this.getEffectSource();

            for (LivingEntity entity : entities) {
               if (entity.isAffectedByPotions()) {
                  double distanceSqr = this.distanceToSqr(entity);
                  if (distanceSqr < 16.0) {
                     double d = entity == target ? 1.0 : 1.0 - Math.sqrt(distanceSqr) / radius;
                     this.applyAllEffects(effectInstances, entity, d, source, ignite, igniteTime);
                  }
               }
            }
         }
      }
   }

   public void applyAllEffects(List<MobEffectInstance> effectInstances, LivingEntity entity, double d, Entity source, boolean ignite, int igniteTime) {
      for (MobEffectInstance effect : effectInstances) {
         Holder<MobEffect> mobEffect = effect.getEffect();
         if (((MobEffect)mobEffect.value()).isInstantenous()) {
            ((MobEffect)mobEffect.value()).applyInstantenousEffect(this, this.getOwner(), entity, effect.getAmplifier(), d);
         } else {
            int adjustedDuration = effect.mapDuration(duration -> (int)(d * duration + 0.5));
            MobEffectInstance adjustedEffect = new MobEffectInstance(mobEffect, adjustedDuration, effect.getAmplifier(), effect.isAmbient(), effect.isVisible());
            if (!adjustedEffect.endsWithin(20)) {
               entity.addEffect(adjustedEffect, source);
            }
         }
      }

      if (ignite && !entity.fireImmune()) {
         entity.igniteForSeconds(igniteTime);
      }
   }

   public EffectCloudThrowableData.CloudData getCloudData() {
      return this.cloudData;
   }

   public void setCloudData(EffectCloudThrowableData.CloudData cloudData) {
      this.cloudData = cloudData;
   }
}
