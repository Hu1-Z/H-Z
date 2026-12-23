package com.atsuishio.superbwarfare.item.gun.vehicle

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.PrismTankEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.world.phys.EntityResult
import net.minecraft.ChatFormatting
import net.minecraft.core.Direction
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage

public open class VehicleGunItem : GunItem(Properties()) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      if (modifier.get(GunProp.AUTO_RELOAD) == null) {
         modifier.set(GunProp.AUTO_RELOAD, true)
      }

      if (modifier.get(GunProp.SHOOT_SHAKE) == null) {
         modifier.set(GunProp.SHOOT_SHAKE, Vec3(5.0, 6.0, 9.0))
      }
   }

   public override fun init(data: GunData) {
   }

   public override fun isInitialized(data: GunData): Boolean {
      return true
   }

   public override fun enableShootTimer(): Boolean {
      return true
   }

   public override fun canShoot(data: GunData, shooter: Entity?): Boolean {
      return shooter is VehicleEntity
         && data.get(GunProp.PROJECTILE_AMOUNT).intValue() > 0
         && !data.overHeat.get()
         && data.get(GunProp.HEAT_PER_SHOOT).doubleValue() <= 100 + data.get(GunProp.HEAT_PER_SHOOT).doubleValue() - data.heat.get()
         && !data.reloading()
         && !data.charging()
         && !data.bolt.needed.get()
         && (shooter as VehicleEntity).getAmmo(data) >= data.get(GunProp.AMMO_COST_PER_SHOOT).intValue()
      }

   public override fun getEnergyProvider(data: GunData, ammoSupplier: Entity?): IEnergyStorage? {
      return if (ammoSupplier != null)
         ammoSupplier.getCapability(EnergyStorage.ENTITY, Direction.UP) as IEnergyStorage
         else
         super.getEnergyProvider(data, null)
      }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.vehicle_gun").withStyle(ChatFormatting.RED)
      tooltipComponents.add(var10001)
   }

   public override fun onRayHitEntity(shooter: Entity?, level: ServerLevel, data: GunData, result: EntityResult, shootPosition: Vec3?, shootDirection: Vec3?) {
      super.onRayHitEntity(shooter, level, data, result, shootPosition, shootDirection)
      val var9: Entity = if (shooter != null) shooter.getVehicle() else null
      val var10000: PrismTankEntity = var9 as? PrismTankEntity
      if ((var9 as? PrismTankEntity) != null) {
         var10000.setLaserLength((float)var10000.getShootPos(shooter, 1.0F).distanceTo(result.hitVec))
         var10000.setLaserScale((float)data.get(GunProp.SHOOT_ANIMATION_TIME).intValue())
         var10000.hitEntity(result.hitVec, data, shooter)
      }
   }

   public override fun onRayHitBlock(
      shooter: Entity?,
      level: ServerLevel,
      target: Entity?,
      data: GunData,
      shootDirection: Vec3?,
      result: BlockHitResult,
      pos: Vec3
   ) {
      super.onRayHitBlock(shooter, level, target, data, shootDirection, result, pos)
      val var10: Entity = if (shooter != null) shooter.getVehicle() else null
      val var10000: PrismTankEntity = var10 as? PrismTankEntity
      if ((var10 as? PrismTankEntity) != null) {
         var10000.setLaserLength((float)var10000.getShootPos(shooter, 1.0F).distanceTo(result.getLocation()))
         var10000.setLaserScale((float)data.get(GunProp.SHOOT_ANIMATION_TIME).intValue())
         val var10001: Vec3 = result.getLocation()
         var10000.hitBlock(var10001, data, shooter)
      }
   }

   public override fun playFireSounds(data: GunData, shooter: Entity?, zoom: Boolean) {
   }
}
