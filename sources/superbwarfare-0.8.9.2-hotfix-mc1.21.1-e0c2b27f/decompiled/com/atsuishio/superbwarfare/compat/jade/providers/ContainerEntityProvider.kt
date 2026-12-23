package com.atsuishio.superbwarfare.compat.jade.providers

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.block.ContainerBlock
import com.atsuishio.superbwarfare.block.entity.ContainerBlockEntity
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import snownee.jade.api.BlockAccessor
import snownee.jade.api.IBlockComponentProvider
import snownee.jade.api.ITooltip
import snownee.jade.api.config.IPluginConfig

public object ContainerEntityProvider : IBlockComponentProvider {
   private final val ID: ResourceLocation = Mod.Companion.loc("container_entity")

   public open fun appendTooltip(iTooltip: ITooltip, blockAccessor: BlockAccessor, iPluginConfig: IPluginConfig?) {
      val var10000: BlockEntity = blockAccessor.getBlockEntity()
      val container: ContainerBlockEntity = var10000 as ContainerBlockEntity
      val var11: java.lang.String = EntityType.getKey((var10000 as ContainerBlockEntity).entityType).toString()
      val translationKey: java.lang.String = ContainerBlock.Companion.getEntityTranslationKey(var11)
      var var10001: java.lang.String = translationKey
      if (translationKey == null) {
         var10001 = "des.superbwarfare.container.empty"
      }

      iTooltip.add(Component.translatable(var10001).withStyle(ChatFormatting.GRAY) as Component)
      val entityType: EntityType = EntityType.byString(var11).orElse(null) as EntityType
      if (entityType != null) {
         var w: Float = (float)Math.ceil((double)(entityType.getDimensions().width() / (float)2)) * 2
         if ((int)w % 2 == 0) {
            w += 1.0F
         }

         val var10: Int = (int)(entityType.getDimensions().height() + 1)
         if (var10 != 0) {
            iTooltip.add(Component.literal("${(int)w} x ${(int)w} x $var10").withStyle(ChatFormatting.YELLOW) as Component)
         }
      }

      val var12: ContainerBlock.Companion = ContainerBlock.Companion
      val var13: Level = blockAccessor.getLevel()
      val var10002: BlockPos = container.getBlockPos()
      if (!var12.canOpen(var13, var10002, container.entityType, container.entityTag)) {
         iTooltip.add(Component.translatable("des.superbwarfare.container.fail.open").withStyle(ChatFormatting.RED) as Component)
      }
   }

   public open fun getUid(): ResourceLocation {
      return ID
   }
}
