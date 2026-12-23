package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.UUID
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public open class WireGuideMissileEntity(type: EntityType<out WireGuideMissileEntity>, level: Level) : MissileProjectile(type, level), BasicGeoProjectileEntity {
   public final var launcherVehicleUUID: UUID?
      internal set

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.MEDIUM_ANTI_GROUND_MISSILE.get()
      return var10000 as Item
   }

   public override fun tick() {
      super.tick()
      this.mediumTrail()
      val owner: Entity = this.getOwner()
      val vehicle: Entity = if (owner != null) owner.getVehicle() else null
      if (this.tickCount > 0 && owner != null && vehicle is VehicleEntity) {
         var toVec: Vec3 = this.getDeltaMovement()
         this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(this.getLookAngle().scale(2.0)))
         if (this.launcherVehicleUUID == (vehicle as VehicleEntity).getUUID()) {
            toVec = (vehicle as VehicleEntity)
               .getShootPosForHud(owner, 1.0F)
               .vectorTo(this.position())
               .normalize()
               .vectorTo(
                  if (((vehicle as VehicleEntity).vehicleType === VehicleType.AIRPLANE || (vehicle as VehicleEntity).vehicleType === VehicleType.HELICOPTER)
                        && owner == (vehicle as VehicleEntity).getFirstPassenger())
                     (vehicle as VehicleEntity).getViewVector(1.0F).scale(1.6)
                     else
                     (vehicle as VehicleEntity).getBarrelVector(1.0F).scale(1.6)
               )
            }

         this.turn(toVec, RangesKt.coerceIn((float)(this.tickCount - 1) * 0.4F, 0.0F, 6.0F))
      }
   }

   public override fun getSound(): SoundEvent {
      val var10000: Any = ModSounds.ROCKET_FLY.get()
      return var10000 as SoundEvent
   }

   public override fun getVolume(): Float {
      return 0.4F
   }

   public fun setLauncherVehicle(uuid: UUID?) {
      this.launcherVehicleUUID = uuid
   }

   public open val maxHealth: Float
      public open get() {
         return 20.0F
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
