package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.RangeTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.animal.Pig
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public open class IglaMissileEntity : MissileProjectile, BasicGeoProjectileEntity {
   public constructor(type: EntityType<out IglaMissileEntity>, level: Level) : super(type, level)
   public constructor(entity: Entity?, level: Level, damage: Float, explosionDamage: Float, explosionRadius: Float)  {
      val var10001: Any = ModEntities.IGLA_MISSILE.get()
      super(var10001 as EntityType<out ThrowableItemProjectile>, entity, level)
      this.setDamageValue(damage)
      this.setExplosionDamageValue(explosionDamage)
      this.setExplosionRadiusValue(explosionRadius)
      this.setDurability(0)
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
         val var8: java.util.List = entity.getPassengers()
         if ((!var8.isEmpty() || entity is VehicleEntity) && entity.tickCount % (int)Math.max(0.04 * (double)this.distanceTo(entity), 2.0) == 0) {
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
         val var9: Vec3 = this.position()
         val var10002: Vec3 = entity.getDeltaMovement()
         val toVec: Vec3 = RangeTool.calculateFiringSolution(var9, targetPos, var10002, this.getDeltaMovement().length(), 0.0)
         if (this.tickCount > 1) {
            val var10001: Vec3 = this.getDeltaMovement()
            this.setLostTarget(VectorToolKt.angleTo(var10001, toVec) > 120.0 && !this.isLostTarget())
            val owner: Entity = this.getOwner()
            if (owner is Player && (owner as Player).getMainHandItem().is(ModItems.IGLA_9K38.get() as Item) && !this.isLost()) {
               val handItem: ItemStack = (owner as Player).getMainHandItem()
               val var10: GunData.Companion = GunData.Companion
               this.setLost(!GunData.Companion.from$default(var10, handItem, null, 2, null).zooming.get())
            }

            if (!this.isLostTarget() && !this.isLost()) {
               this.turn(toVec, RangesKt.coerceIn((float)(this.tickCount - 1) * 0.5F, 0.0F, 15.0F))
               this.setDeltaMovement(this.getDeltaMovement().scale(0.05).add(this.getLookAngle().scale(8.0)))
            }

            if (this.isLostTarget()) {
               this.setTargetUUID("none")
            }
         }
      }

      if (this.isLost()) {
         this.setDeltaMovement(this.getDeltaMovement().add(0.0, 0.03, 0.0))
         this.setTargetUUID("none")
      }

      if (this.isLostTarget() || this.isLost()) {
         this.setLostTargetTick(this.getLostTargetTick() + 1)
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
