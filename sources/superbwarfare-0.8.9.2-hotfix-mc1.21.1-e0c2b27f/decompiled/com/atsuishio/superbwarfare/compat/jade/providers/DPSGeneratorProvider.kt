package com.atsuishio.superbwarfare.compat.jade.providers

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import snownee.jade.api.EntityAccessor
import snownee.jade.api.IEntityComponentProvider
import snownee.jade.api.ITooltip
import snownee.jade.api.config.IPluginConfig

public object DPSGeneratorProvider : IEntityComponentProvider {
   private final val ID: ResourceLocation = Mod.Companion.loc("dps_generator")

   public open fun appendTooltip(tooltip: ITooltip, accessor: EntityAccessor, config: IPluginConfig?) {
      val var10000: Entity = accessor.getEntity()
      val level: Int = (var10000 as DPSGeneratorEntity).generatorLevel
      val health: Double = (var10000 as DPSGeneratorEntity).getMaxHealth() * Math.pow(2.0, (double)level)
      tooltip.add(Component.translatable("des.jade_plugin_superbwarfare.dps_generator.level", arrayOf(level)).withStyle(ChatFormatting.AQUA) as Component)
      tooltip.add(Component.translatable("des.jade_plugin_superbwarfare.dps_generator.health", arrayOf(health)).withStyle(ChatFormatting.GRAY) as Component)
   }

   public open fun getUid(): ResourceLocation {
      return ID
   }

   public open fun getDefaultPriority(): Int {
      return -4501
   }
}
