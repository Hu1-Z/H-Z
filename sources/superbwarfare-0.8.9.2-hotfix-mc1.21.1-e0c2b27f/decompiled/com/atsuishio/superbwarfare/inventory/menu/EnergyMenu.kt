package com.atsuishio.superbwarfare.inventory.menu

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.network.dataslot.ContainerEnergyData
import com.atsuishio.superbwarfare.network.dataslot.ContainerEnergyDataSlot
import com.atsuishio.superbwarfare.network.message.receive.ContainerDataMessage
import com.atsuishio.superbwarfare.network.message.receive.RadarMenuCloseMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.google.common.collect.Lists
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.DataSlot
import net.minecraft.world.inventory.MenuType
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Close
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Open

@SourceDebugExtension(["SMAP\nEnergyMenu.kt\nKotlin\n*S Kotlin\n*F\n+ 1 EnergyMenu.kt\ncom/atsuishio/superbwarfare/inventory/menu/EnergyMenu\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,106:1\n1869#2,2:107\n*S KotlinDebug\n*F\n+ 1 EnergyMenu.kt\ncom/atsuishio/superbwarfare/inventory/menu/EnergyMenu\n*L\n41#1:107,2\n*E\n"])
public abstract class EnergyMenu : AbstractContainerMenu {
   private final val containerEnergyDataSlots: MutableList<ContainerEnergyDataSlot>
   private final val usingPlayers: MutableList<ServerPlayer>

   open fun EnergyMenu(pMenuType: MenuType<*>?, id: Int, containerData: ContainerEnergyData) {
      super(pMenuType, id)
      val var10001: ArrayList = Lists.newArrayList()
      this.containerEnergyDataSlots = var10001
      this.usingPlayers = ArrayList<>()
      var i: Int = 0

      for (var5 in containerData.getCount()..i) {
         this.addDataSlot(DataSlot.standalone())
         this.containerEnergyDataSlots.add(ContainerEnergyDataSlot.Companion.forContainer(containerData, i))
      }
   }

   public open fun broadcastChanges() {
      val pairs: java.util.List = ArrayList()
      var `$this$forEach$iv`: Int = 0

      for (`$i$f$forEach` in this.containerEnergyDataSlots.size()..`$this$forEach$iv`) {
         val dataSlot: ContainerEnergyDataSlot = this.containerEnergyDataSlots.get(`$this$forEach$iv`)
         if (dataSlot.checkAndClearUpdateFlag()) {
            pairs.add(ContainerDataMessage.Pair(`$this$forEach$iv`, dataSlot.get()))
         }
      }

      if (!pairs.isEmpty()) {
         for (`element$iv` in this.usingPlayers) {
            MinecraftUtil.sendPacket((`element$iv` as ServerPlayer) as Player, ContainerDataMessage(this.containerId, pairs))
         }
      }

      super.broadcastChanges()
   }

   public open fun setData(id: Int, data: Int) {
      super.setData(id, data)
      if (id >= 0 && id < this.containerEnergyDataSlots.size()) {
         this.containerEnergyDataSlots.get(id).set((long)data)
      } else {
         Mod.LOGGER.error("EnergyMenu.setData id out of bounds: {}", id)
      }
   }

   @EventBusSubscriber
   public companion object {
      @SubscribeEvent
      public fun onContainerOpened(event: Open) {
         val menu: AbstractContainerMenu = event.getContainer()
         val player: Player = event.getEntity()
         if (menu is EnergyMenu && player is ServerPlayer) {
            (menu as EnergyMenu).usingPlayers.add(player)
            val toSync: java.util.List = ArrayList()
            var i: Int = 0

            for (var6 in (menu as EnergyMenu).containerEnergyDataSlots.size()..i) {
               toSync.add(ContainerDataMessage.Pair(i, (menu as EnergyMenu).containerEnergyDataSlots.get(i).get()))
            }

            MinecraftUtil.sendPacket(player, ContainerDataMessage((menu as EnergyMenu).containerId, toSync))
         }
      }

      @SubscribeEvent
      public fun onContainerClosed(event: Close) {
         val menu: AbstractContainerMenu = event.getContainer()
         val player: Player = event.getEntity()
         if (menu is EnergyMenu && player is ServerPlayer) {
            (menu as EnergyMenu).usingPlayers.remove(player)
         }
      }

      @SubscribeEvent
      public fun onFuMO25Opened(event: Open) {
         val menu: AbstractContainerMenu = event.getContainer()
         val player: Player = event.getEntity()
         if (menu is FuMO25Menu && player is ServerPlayer) {
            (menu as FuMO25Menu).selfPos.ifPresent({ p0: Any ->
               `$tmp0`(p0)
            })
         }
      }

      @SubscribeEvent
      public fun onFuMO25Closed(event: Close) {
         val menu: AbstractContainerMenu = event.getContainer()
         val player: Player = event.getEntity()
         if (menu is FuMO25Menu && player is ServerPlayer) {
            MinecraftUtil.sendPacket(player, RadarMenuCloseMessage.INSTANCE)
         }
      }
   }
}
