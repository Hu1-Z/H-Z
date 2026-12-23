package com.atsuishio.superbwarfare.compat.jade.providers

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.compat.jade.elements.WrenchHealthElement
import com.atsuishio.superbwarfare.data.vehicle_skin.SkinInfo
import com.atsuishio.superbwarfare.data.vehicle_skin.VehicleSkin
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.UUID
import net.minecraft.ChatFormatting
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.OwnableEntity
import snownee.jade.api.EntityAccessor
import snownee.jade.api.IEntityComponentProvider
import snownee.jade.api.IServerDataProvider
import snownee.jade.api.ITooltip
import snownee.jade.api.config.IPluginConfig
import snownee.jade.api.ui.IElement
import snownee.jade.util.CommonProxy

public object VehicleInfoProvider : IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
   private final val ID: ResourceLocation = Mod.Companion.loc("vehicle_info")

   public open fun appendServerData(data: CompoundTag, accessor: EntityAccessor) {
      val uuid: Entity = accessor.getEntity()
      val var10000: VehicleEntity = uuid as? VehicleEntity
      if ((uuid as? VehicleEntity) != null) {
         val uuidString: java.lang.String = var10000.lastDriverUUID

         var name: UUID
         try {
            name = UUID.fromString(uuidString)
         } catch (var8: Exception) {
            name = null
         }

         if (name != null) {
            val var11: java.lang.String = CommonProxy.getLastKnownUsername(name)
            if (var11 == null) {
               return
            }

            data.putString("VehicleOwnerName", var11)
         }
      }
   }

   public open fun appendTooltip(tooltip: ITooltip, accessor: EntityAccessor, config: IPluginConfig?) {
      val var10000: Entity = accessor.getEntity()
      val vehicle: VehicleEntity = var10000 as VehicleEntity
      tooltip.add(WrenchHealthElement((var10000 as VehicleEntity).getMaxHealth(), (var10000 as VehicleEntity).health) as IElement)
      val ownerName: java.lang.String = accessor.getServerData().getString("VehicleOwnerName")
      if (ownerName != null && ownerName.length() != 0 && vehicle !is OwnableEntity) {
         tooltip.add(Component.translatable("jade.owner", arrayOf(ownerName)) as Component)
      }

      val var11: SkinInfo = VehicleSkin.Companion.getSkin(vehicle)
      if (var11 != null && !(var11.id == "vanilla")) {
         tooltip.add(Component.translatable("config.jade.plugin_superbwarfare.vehicle_skin", arrayOf(var11.id)).withStyle(ChatFormatting.GRAY) as Component)
      }
   }

   public open fun getUid(): ResourceLocation {
      return ID
   }

   public open fun getDefaultPriority(): Int {
      return -4501
   }
}
