package me.xjqsh.lrtactical.entity.sp;

import me.xjqsh.lrtactical.entity.SmokeGrenadeEntity;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class SpEffectCloudEntity extends AreaEffectCloud {
   public static EntityType<SpEffectCloudEntity> TYPE = Builder.of(SpEffectCloudEntity::new, MobCategory.MISC)
      .fireImmune()
      .sized(6.0F, 0.5F)
      .noSave()
      .noSummon()
      .clientTrackingRange(10)
      .updateInterval(Integer.MAX_VALUE)
      .build("sp_effect_cloud");
   private boolean ignite = false;
   private int igniteTime = 2;
   private boolean extinguishBySmoke = false;

   public SpEffectCloudEntity(EntityType<? extends AreaEffectCloud> type, Level level) {
      super(type, level);
   }

   public SpEffectCloudEntity(Level level, double x, double y, double z) {
      this(TYPE, level);
      this.setPos(x, y, z);
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide() && this.tickCount % 10 == 0) {
         for (Entity entity : this.level().getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate(0.0, 2.0, 0.0))) {
            if (this.isExtinguishBySmoke() && entity instanceof SmokeGrenadeEntity smokeGrenade) {
               if (this.shouldBeExtinguished(smokeGrenade)) {
                  this.discard();
               }
            } else if (this.isIgnite() && !entity.fireImmune() && entity instanceof LivingEntity && this.getBoundingBox().intersects(entity.getBoundingBox())) {
               entity.igniteForSeconds(this.getIgniteTime());
            }
         }
      }
   }

   public boolean shouldBeExtinguished(SmokeGrenadeEntity smokeGrenade) {
      return smokeGrenade.tickCount >= 40 && smokeGrenade.position().distanceToSqr(this.position()) < 25.0;
   }

   @NotNull
   public EntityDimensions getDimensions(@NotNull Pose pPose) {
      return EntityDimensions.scalable(this.getRadius() * 2.0F, 0.5F);
   }

   public boolean isIgnite() {
      return this.ignite;
   }

   public void setIgnite(boolean ignite) {
      this.ignite = ignite;
   }

   public boolean isExtinguishBySmoke() {
      return this.extinguishBySmoke;
   }

   public void setExtinguishBySmoke(boolean extinguishBySmoke) {
      this.extinguishBySmoke = extinguishBySmoke;
   }

   public int getIgniteTime() {
      return this.igniteTime;
   }

   public void setIgniteTime(int igniteTime) {
      this.igniteTime = igniteTime;
   }
}
