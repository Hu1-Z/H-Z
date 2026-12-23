package com.atsuishio.superbwarfare.init

import net.minecraft.world.inventory.MenuType
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object ModScreens {
   @SubscribeEvent
   public fun clientLoad(event: RegisterMenuScreensEvent) {
      event.register(ModMenuTypes.MINI_VEHICLE_CONTAINER_MENU.get() as MenuType, com/atsuishio/superbwarfare/init/ModScreens##Lambda_0_56())
      event.register(ModMenuTypes.SMALL_VEHICLE_CONTAINER_MENU.get() as MenuType, com/atsuishio/superbwarfare/init/ModScreens##Lambda_1_56())
      event.register(ModMenuTypes.MEDIUM_VEHICLE_CONTAINER_MENU.get() as MenuType, com/atsuishio/superbwarfare/init/ModScreens##Lambda_2_56())
      event.register(ModMenuTypes.LARGE_VEHICLE_CONTAINER_MENU.get() as MenuType, com/atsuishio/superbwarfare/init/ModScreens##Lambda_3_56())
      event.register(ModMenuTypes.HUGE_VEHICLE_CONTAINER_MENU.get() as MenuType, com/atsuishio/superbwarfare/init/ModScreens##Lambda_4_56())
      event.register(ModMenuTypes.REFORGING_TABLE_MENU.get() as MenuType, com/atsuishio/superbwarfare/init/ModScreens##Lambda_5_56())
      event.register(ModMenuTypes.CHARGING_STATION_MENU.get() as MenuType, com/atsuishio/superbwarfare/init/ModScreens##Lambda_6_56())
      event.register(ModMenuTypes.SUPERB_ITEM_INTERFACE_MENU.get() as MenuType, com/atsuishio/superbwarfare/init/ModScreens##Lambda_7_56())
      event.register(ModMenuTypes.FUMO_25_MENU.get() as MenuType, com/atsuishio/superbwarfare/init/ModScreens##Lambda_8_56())
      event.register(ModMenuTypes.VEHICLE_ASSEMBLING_MENU.get() as MenuType, com/atsuishio/superbwarfare/init/ModScreens##Lambda_9_56())
      event.register(ModMenuTypes.BLUEPRINT_RESEARCH_TABLE.get() as MenuType, com/atsuishio/superbwarfare/init/ModScreens##Lambda_10_56())
   }
}
