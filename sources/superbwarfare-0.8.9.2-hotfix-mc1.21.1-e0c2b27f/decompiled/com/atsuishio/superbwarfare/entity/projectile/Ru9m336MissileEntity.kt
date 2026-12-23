package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.RangeTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.animal.Pig
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public open class Ru9m336MissileEntity(type: EntityType<out Ru9m336MissileEntity>, level: Level) : MissileProjectile(type, level), BasicGeoProjectileEntity {
   init {
      this.noCulling = true
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.MEDIUM_ANTI_AIR_MISSILE.get()
      return var10000 as Item
   }

   public override fun tick() {
      super.tick()
      this.mediumTrail()
      val var10000: Level = this.level()
      val entity: Entity = EntityFindUtil.findEntity(var10000, this.getTargetUUID())
      if (entity != null && !(this.getTargetUUID() == "none")) {
         val var5: java.util.List = entity.getPassengers()
         if ((!var5.isEmpty() || entity is VehicleEntity) && entity.tickCount % (int)Math.max(0.04 * (double)this.distanceTo(entity), 2.0) == 0) {
            entity.level()
               .playSound(
                  null,
                  entity.getOnPos(),
                  if (entity is Pig) SoundEvents.PIG_HURT else ModSounds.MISSILE_WARNING.get() as SoundEvent,
                  SoundSource.PLAYERS,
                  2.0F,
                  1.0F
               )
            }

         val targetPos: Vec3 = Vec3(entity.getX(), entity.getY() + 0.5F * entity.getBbHeight() + (if (entity is EnderDragon) -3 else 0), entity.getZ())
         val var6: Vec3 = this.position()
         val var10002: Vec3 = entity.getDeltaMovement()
         val toVec: Vec3 = RangeTool.calculateFiringSolution(var6, targetPos, var10002, this.getDeltaMovement().length(), 0.0)
         if (this.tickCount > 1) {
            val var7: Vec3 = this.getDeltaMovement()
            this.setLostTarget(VectorTool.calculateAngle(var7, toVec) > 120.0 && !this.isLostTarget())
            if (!this.isLostTarget()) {
               this.turn(toVec, RangesKt.coerceIn((float)(this.tickCount - 1) * 0.5F, 0.0F, 15.0F))
               this.setDeltaMovement(this.getDeltaMovement().scale(0.05).add(this.getLookAngle().scale(8.0)))
            }

            if (this.isLostTarget()) {
               this.setTargetUUID("none")
               this.setLostTargetTick(this.getLostTargetTick() + 1)
            }
         }
      } else if (this.tickCount >= 200) {
         val var10001: Vec3 = this.position()
         this.causeExplode(var10001)
         this.discard()
      }
   }

   public override fun getSound(): SoundEvent {
      val var10000: Any = ModSounds.ROCKET_FLY.get()
      return var10000 as SoundEvent
   }

   public override fun getVolume(): Float {
      return 0.4F
   }

   /** @deprecated */
   @Deprecated(message = "Model location is auto loaded now")
   override fun getModel(): ResourceLocation {
      BasicGeoProjectileEntity.DefaultImpls.getModel(this)
   }

   /** @deprecated */
   @Deprecated(message = "Animation location is auto loaded now")
   override fun getAnimation(): ResourceLocation {
      BasicGeoProjectileEntity.DefaultImpls.getAnimation(this)
   }

   override fun getAnimationInstance(): BasicProjectileAnimationInstance<*>? {
      BasicGeoProjectileEntity.DefaultImpls.getAnimationInstance(this)
   }

   override fun getEmissiveTexture(): ResourceLocation? {
      BasicGeoProjectileEntity.DefaultImpls.getEmissiveTexture(this)
   }

   override fun getHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getHiddenTicks(this)
   }

   override fun getFlareHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this)
   }

   override fun getModelInstance(): BakedModelInstance? {
      BasicGeoProjectileEntity.DefaultImpls.getModelInstance(this)
   }
}
