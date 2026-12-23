package com.atsuishio.superbwarfare.compat.jade.providers

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.projectile.C4Entity
import java.util.Arrays
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import snownee.jade.api.EntityAccessor
import snownee.jade.api.IEntityComponentProvider
import snownee.jade.api.ITooltip
import snownee.jade.api.config.IPluginConfig

public object C4InfoProvider : IEntityComponentProvider {
   private final val ID: ResourceLocation = Mod.Companion.loc("c4_info")

   public open fun appendTooltip(tooltip: ITooltip, accessor: EntityAccessor, config: IPluginConfig?) {
      val var10000: Entity = accessor.getEntity()
      val c4: C4Entity = var10000 as C4Entity
      if ((var10000 as C4Entity).getEntityData().get(C4Entity.IS_CONTROLLABLE) as java.lang.Boolean) {
         tooltip.add(Component.translatable("des.jade_plugin_superbwarfare.c4.remote_control").withStyle(ChatFormatting.YELLOW) as Component)
      } else {
         val timeLeft: Int = (ExplosionConfig.C4_EXPLOSION_COUNTDOWN.get() as java.lang.Number).intValue() - c4.bombTick
         val var6: Array<Any> = arrayOfNulls(1)
         val var9: Array<Any> = arrayOf((double)timeLeft / 20.0)
         val var10004: java.lang.String = java.lang.String.format("%.2f", Arrays.copyOf(var9, var9.length))
         var6[0] = var10004
         tooltip.add(Component.translatable("des.jade_plugin_superbwarfare.c4.time_left", var6).withStyle(ChatFormatting.YELLOW) as Component)
      }
   }

   public open fun getUid(): ResourceLocation {
      return ID
   }

   public open fun getDefaultPriority(): Int {
      return -4501
   }
}
