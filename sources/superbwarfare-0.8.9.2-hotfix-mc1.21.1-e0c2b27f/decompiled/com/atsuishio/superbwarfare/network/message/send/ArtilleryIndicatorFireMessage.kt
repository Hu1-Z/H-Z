package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpRocketEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.neoforged.neoforge.network.handling.IPayloadContext

public object ArtilleryIndicatorFireMessage : ServerPacketPayload {
   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      var stack: ItemStack = player.getMainHandItem()
      if (player.getMainHandItem().is(ModItems.MONITOR.get() as Item) && player.getOffhandItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
         stack = player.getOffhandItem()
      }

      if (stack.is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
         val mainTag: CompoundTag = NBTTool.getTag(stack)
         val var11: ListTag = mainTag.getList("Cannons", 10)
         if (var11.isEmpty()) {
            mainTag.remove("Type")
         } else {
            var i: Int = 0

            for (var7 in (var11 as java.util.Collection).size()..i) {
               val tag: CompoundTag = var11.getCompound(i)
               val var10000: Level = player.level()
               val entity: Entity = EntityFindUtil.findEntity(var10000, tag.getString("UUID"))
               if (entity !is VehicleEntity || !(entity as VehicleEntity).isWreck) {
                  if (entity is ArtilleryEntity) {
                     val gunData: GunData = (entity as ArtilleryEntity).getGunData("Main")
                     if (gunData != null && (entity is MortarEntity || gunData.ammo.get() > 0)) {
                        Mod.Companion.queueServerWork(i % 5 + 1, { 
                           (`$entity` as ArtilleryEntity).vehicleShoot(`$player` as LivingEntity, "Main", (`$entity` as ArtilleryEntity).targetPos.getCenter())
                           (`$entity` as ArtilleryEntity).resetTarget("Main")
                        })
                     }
                  }

                  if (entity is SodayoPickUpRocketEntity) {
                     (entity as SodayoPickUpRocketEntity)
                        .vehicleShoot(player as LivingEntity, "Main", (entity as SodayoPickUpRocketEntity).getTargetPos().getCenter())
                     }
               }
            }
         }
      }
   }
}
