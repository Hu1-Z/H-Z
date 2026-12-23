package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.RangeTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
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

public open class Ru9m100MissileEntity(type: EntityType<out Ru9m100MissileEntity>, level: Level) : MissileProjectile(type, level), BasicGeoProjectileEntity {
   init {
      this.noCulling = true
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.LARGE_ANTI_AIR_MISSILE.get()
      return var10000 as Item
   }

   public override fun tick() {
      super.tick()
      val var10000: Level = this.level()
      val entity: Entity = EntityFindUtil.findEntity(var10000, this.getTargetUUID())
      val level: Level = this.level()
      if (entity != null && !(this.getTargetUUID() == "none")) {
         val var7: java.util.List = entity.getPassengers()
         if ((!var7.isEmpty() || entity is VehicleEntity) && entity.tickCount % (int)Math.max(0.04 * (double)this.distanceTo(entity), 2.0) == 0) {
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
         val var8: Vec3 = this.position()
         val var10002: Vec3 = entity.getDeltaMovement()
         val toVec: Vec3 = RangeTool.calculateFiringSolution(var8, targetPos, var10002, this.getDeltaMovement().length(), 0.0)
         if (2 <= this.tickCount && this.tickCount < 11) {
            this.turnYaw(toVec, 30.0F)
         }

         if (this.tickCount > 10) {
            if (this.tickCount > 20 && !this.isLostTarget()) {
               val var11: Vec3 = this.getDeltaMovement()
               this.setLostTarget(VectorTool.calculateAngle(var11, toVec) > 120.0)
            }

            if (!this.isLostTarget()) {
               this.turn(toVec, RangesKt.coerceIn((float)(this.tickCount - 1) * 0.5F, 0.0F, 15.0F))
               this.setDeltaMovement(
                  this.getDeltaMovement().scale(0.05).add(this.getLookAngle().scale(RangesKt.coerceIn((double)(this.tickCount - 10) * 0.2, 0.0, 40.0)))
               )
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

      if (this.tickCount == 8) {
         level.playSound(null, BlockPos.containing(this.position() as Position), ModSounds.MISSILE_START.get() as SoundEvent, SoundSource.PLAYERS, 4.0F, 1.0F)
         if (level is ServerLevel) {
            val var9: ServerLevel = level as ServerLevel
            var var12: SimpleParticleType = ParticleTypes.CLOUD
            ParticleTool.sendParticle(var9, var12 as ParticleOptions, this.xo, this.yo, this.zo, 15, 0.8, 0.8, 0.8, 0.01, true)
            val var10: ServerLevel = level as ServerLevel
            var12 = ParticleTypes.CAMPFIRE_COSY_SMOKE
            ParticleTool.sendParticle(var10, var12 as ParticleOptions, this.xo, this.yo, this.zo, 10, 0.8, 0.8, 0.8, 0.01, true)
         }
      }

      if (this.tickCount > 10) {
         this.hugeMissileTrail()
      }
   }

   public override fun getCustomGravity(): Float {
      return if (this.tickCount < 8) 0.1F else super.getCustomGravity()
   }

   public override fun getSound(): SoundEvent {
      val var10000: Any = ModSounds.ROCKET_FLY.get()
      return var10000 as SoundEvent
   }

   public open val maxHealth: Float
      public open get() {
         return 50.0F
      }


   public override fun getFlareHiddenTicks(): Int {
      return 9
   }

   public override fun getNoHitTicks(): Int {
      return 9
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

   override fun getModelInstance(): BakedModelInstance? {
      BasicGeoProjectileEntity.DefaultImpls.getModelInstance(this)
   }
}
