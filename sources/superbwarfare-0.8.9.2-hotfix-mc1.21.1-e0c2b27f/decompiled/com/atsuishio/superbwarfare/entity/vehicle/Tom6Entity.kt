package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.data.vehicle.VehicleData
import com.atsuishio.superbwarfare.data.vehicle.subdata.DestroyInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModKeyMappings
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.joml.Math
import org.joml.Vector4d

public open class Tom6Entity(type: EntityType<Tom6Entity>, world: Level) : VehicleEntity(type, world) {
   public final val hasMelon: Boolean
      public final get() {
         val var10000: GunData = this.weaponData
         return var10000 != null && var10000.hasEnoughAmmoToShoot(this)
      }


   public override fun computeProperties(data: VehicleData, rawData: DefaultVehicleData): DefaultVehicleData {
      if (this.hasMelon) {
         rawData.destroyInfo = DestroyInfo(
            rawData.destroyInfo.crashPassengers,
            rawData.destroyInfo.explodePassengers,
            rawData.destroyInfo.explodeBlocks,
            this.melonExplosionDamage,
            this.melonExplosionRadius
         )
      }

      val var10000: DefaultVehicleData = super.computeProperties(data, rawData)
      return var10000
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      val var10000: GunData = this.weaponData
      if (var10000 == null) {
         return super.interact(player, hand)
      } else if (this.hasMelon) {
         return super.interact(player, hand)
      } else {
         val stack: ItemStack = player.getMainHandItem()
         val var6: AmmoConsumer = GunData.selectedAmmoConsumer$default(var10000, null, 1, null)
         if (!var6.isAmmoItem(stack)) {
            return super.interact(player, hand)
         } else {
            val level: Level = this.level()
            if (level is ServerLevel) {
               this.modifyGunData("MelonBomb", { data: GunData ->
                  GunData.reloadAmmo$default(data, `$player` as Entity, false, 2, null)
               })
               (level as ServerLevel).playSound(player, this.getOnPos(), SoundEvents.WOOD_PLACE, SoundSource.PLAYERS, 1.0F, 1.0F)
            }

            return InteractionResult.SUCCESS
         }
      }
   }

   public override fun baseTick() {
      super.baseTick()
      val passenger: Entity = this.getFirstPassenger()
      if (this.upInputDown() && !this.onGround() && this.hasMelon && passenger is Player) {
         val worldPosition: Vector4d = this.transformPosition(this.getVehicleTransform(1.0F), 0.0, 0.3, 0.0)
         val var5: Level = this.level()
         val var10000: ServerLevel = var5 as? ServerLevel
         if ((var5 as? ServerLevel) == null) {
            return
         }

         this.modifyGunData("MelonBomb", { data: GunData ->
            val var10003: Entity = `this$0`
            val var10006: Vec3 = Vec3(`$worldPosition`.x, `$worldPosition`.y, `$worldPosition`.z)
            val var10007: Vec3 = `this$0`.getDeltaMovement()
            data.shoot(ShootParameters(var10003, `$passenger`, `$level`, var10006, var10007, data, 0.0, false, null, null))
         })
         this.level().playSound(null, this.getOnPos(), SoundEvents.IRON_DOOR_OPEN, SoundSource.PLAYERS, 1.0F, 1.0F)
         this.setUpInputDown(false)
      }
   }

   public final val weaponData: GunData?
      public final get() {
         return this.getGunData("MelonBomb")
      }


   public final val melonExplosionDamage: Float
      public final get() {
         val var10000: GunData = this.weaponData
         return if (var10000 != null) (float)var10000.get(GunProp.EXPLOSION_DAMAGE).doubleValue() else 0.0F
      }


   public final val melonExplosionRadius: Float
      public final get() {
         val var10000: GunData = this.weaponData
         return if (var10000 != null) (float)var10000.get(GunProp.EXPLOSION_RADIUS).doubleValue() else 0.0F
      }


   public override fun engineRunning(): Boolean {
      return this.getFirstPassenger() != null && Math.abs(this.getDeltaMovement().length()) > 0.0
   }

   public override fun getEngineSoundVolume(): Float {
      return (float)this.getDeltaMovement().length()
   }

   public override fun getSensitivity(original: Double, zoom: Boolean, seatIndex: Int, isOnGround: Boolean): Double {
      return if (ModKeyMappings.FREE_CAMERA.isDown()) 0.0 else 0.6
   }

   public override fun useAircraftCamera(seatIndex: Int): Boolean {
      return ModKeyMappings.FREE_CAMERA.isDown() && !ClientEventHandler.zoom
   }

   public open val mouseSensitivity: Double
      public open get() {
         return if (ModKeyMappings.FREE_CAMERA.isDown()) 0.3 else 0.0
      }

}
