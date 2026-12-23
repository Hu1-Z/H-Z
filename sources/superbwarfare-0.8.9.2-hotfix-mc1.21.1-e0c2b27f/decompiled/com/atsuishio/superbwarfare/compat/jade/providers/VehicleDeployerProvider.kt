package com.atsuishio.superbwarfare.compat.jade.providers

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.block.ContainerBlock
import com.atsuishio.superbwarfare.block.entity.VehicleDeployerBlockEntity
import java.util.Optional
import net.minecraft.ChatFormatting
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.block.entity.BlockEntity
import snownee.jade.api.BlockAccessor
import snownee.jade.api.IBlockComponentProvider
import snownee.jade.api.IServerDataProvider
import snownee.jade.api.ITooltip
import snownee.jade.api.config.IPluginConfig

public object VehicleDeployerProvider : IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
   private final val ID: ResourceLocation = Mod.Companion.loc("vehicle_deployer")

   public open fun appendTooltip(iTooltip: ITooltip, blockAccessor: BlockAccessor, iPluginConfig: IPluginConfig?) {
      val entityType: Optional = EntityType.byString(blockAccessor.getServerData().getString("EntityType"))
      if (!entityType.isEmpty()) {
         val var10000: java.lang.String = EntityType.getKey(entityType.get() as EntityType).toString()
         val translationKey: java.lang.String = ContainerBlock.Companion.getEntityTranslationKey(var10000)
         var var10001: java.lang.String = translationKey
         if (translationKey == null) {
            var10001 = "des.superbwarfare.container.empty"
         }

         iTooltip.add(Component.translatable(var10001).withStyle(ChatFormatting.GRAY) as Component)
         var w: Int = (int)((entityType.get() as EntityType).getDimensions().width() + 1)
         if (w % 2 == 0) {
            w++
         }

         val h: Int = (int)((entityType.get() as EntityType).getDimensions().height() + 1)
         if (h != 0) {
            iTooltip.add(Component.literal("$w x $w x $h").withStyle(ChatFormatting.YELLOW) as Component)
         }
      }
   }

   public open fun getUid(): ResourceLocation {
      return ID
   }

   public open fun appendServerData(compoundTag: CompoundTag, blockAccessor: BlockAccessor) {
      val var10000: BlockEntity = blockAccessor.getBlockEntity()
      compoundTag.putString("EntityType", (var10000 as VehicleDeployerBlockEntity).entityData.getString("EntityType"))
   }
}
