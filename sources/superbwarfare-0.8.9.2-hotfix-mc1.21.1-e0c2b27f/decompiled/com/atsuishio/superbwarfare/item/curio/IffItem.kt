package com.atsuishio.superbwarfare.item.curio

import com.atsuishio.superbwarfare.config.server.SyncConfig
import com.atsuishio.superbwarfare.network.message.receive.EntityRelationSyncMessage
import com.atsuishio.superbwarfare.network.message.receive.PlayerInfoSyncMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.ServerSyncedEntityHandler
import java.util.UUID
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post
import top.theillusivec4.curios.api.CuriosApi
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.type.capability.ICurioItem

public open class IffItem : Item(Properties().stacksTo(1)), ICurioItem {
   public open fun canEquip(slotContext: SlotContext, stack: ItemStack?): Boolean {
      val var3: Any = CuriosApi.getCuriosInventory(slotContext.entity()).map({ p0: Any ->
         `$tmp0`(p0) as java.lang.Boolean
      }).orElseGet({ 
         false
      })
      return var3 as java.lang.Boolean
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.iff_1").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }

   @EventBusSubscriber
   public companion object {
      @SubscribeEvent
      public fun onServerTick(event: Post) {
         val server: MinecraftServer = event.getServer()
         val var10000: Int = server.getTickCount()
         val var10001: Any = SyncConfig.SYNC_ENTITY_INTERVAL.get()
         if (var10000 % (var10001 as java.lang.Number).intValue() == 0) {
            for (player in server.getPlayerList().getPlayers()) {
               if (player.isAlive()) {
                  var dim: ResourceLocation
                  var idMsg: EntityRelationSyncMessage
                  var var11: Boolean
                  var var10003: PlayerInfoSyncMessage.SyncedPlayerInfo
                  var var10005: UUID
                  var var10006: Vec3
                  var var10007: java.lang.String
                  var var10008: Boolean
                  run label65@{
                     ServerSyncedEntityHandler.register$default(player as Entity, null, 2, null)
                     dim = player.level().dimension().location()
                     idMsg = EntityRelationSyncMessage(dim, CollectionsKt.listOf(player.getId()), null, null, 12, null)
                     var10 = PlayerInfoSyncMessage
                     var10003 = PlayerInfoSyncMessage.SyncedPlayerInfo
                     var10005 = player.getUUID()
                     var10006 = player.position()
                     var10007 = player.getName().getString()
                     var10008 = player.getVehicle() != null
                     if (player.getVehicle() != null) {
                        val var10009: Entity = player.getVehicle()
                        if ((if (var10009 != null) var10009.getControllingPassenger() else null) == player) {
                           var11 = true
                           return@label65
                        }
                     }

                     var11 = false
                  }

                  var10003./* $VF: Unable to resugar constructor */<init>(var10005, var10006, var10007, var10008, var11, "friendly", player.getId())
                  var10./* $VF: Unable to resugar constructor */<init>(dim, CollectionsKt.listOf(var10003))
                  val infoMsg: PlayerInfoSyncMessage = var10

                  for (teammate in server.getPlayerList().getPlayers()) {
                     if (!(teammate == player)
                        && teammate.isAlive()
                        && teammate.level().dimension() == player.level().dimension()
                        && SeekTool.IS_FRIENDLY.test(teammate, player)) {
                        MinecraftUtil.sendPacketTo(teammate as Player, idMsg)
                        MinecraftUtil.sendPacketTo(teammate as Player, infoMsg)
                     }
                  }
               }
            }
         }
      }
   }
}
