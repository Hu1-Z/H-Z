package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.inventory.menu.BlueprintResearchTableMenu
import com.atsuishio.superbwarfare.inventory.menu.ChargingStationMenu
import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu
import com.atsuishio.superbwarfare.inventory.menu.HugeVehicleContainerMenu
import com.atsuishio.superbwarfare.inventory.menu.LargeVehicleContainerMenu
import com.atsuishio.superbwarfare.inventory.menu.MediumVehicleContainerMenu
import com.atsuishio.superbwarfare.inventory.menu.MiniVehicleContainerMenu
import com.atsuishio.superbwarfare.inventory.menu.ReforgingTableMenu
import com.atsuishio.superbwarfare.inventory.menu.SmallVehicleContainerMenu
import com.atsuishio.superbwarfare.inventory.menu.SuperbItemInterfaceMenu
import com.atsuishio.superbwarfare.inventory.menu.VehicleAssemblingMenu
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension
import net.neoforged.neoforge.network.IContainerFactory
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull

public object ModMenuTypes {
   @JvmField
   @NotNull
   public final val REGISTRY: DeferredRegister<MenuType<*>>

   @JvmField
   @NotNull
   public final val REFORGING_TABLE_MENU: DeferredHolder<MenuType<*>, MenuType<ReforgingTableMenu>> =
      INSTANCE.register("reforging_table_menu", { windowId: Int, inv: Inventory, var2: RegistryFriendlyByteBuf ->
         ReforgingTableMenu(windowId, inv)
      })

   @JvmField
   @NotNull
   public final val CHARGING_STATION_MENU: DeferredHolder<MenuType<*>, MenuType<ChargingStationMenu>> =
      INSTANCE.register("charging_station_menu", { windowId: Int, inv: Inventory, var2: RegistryFriendlyByteBuf ->
         ChargingStationMenu(windowId, inv, null, null, 12, null)
      })

   @JvmField
   @NotNull
   public final val MINI_VEHICLE_CONTAINER_MENU: DeferredHolder<MenuType<*>, MenuType<MiniVehicleContainerMenu>> =
      INSTANCE.register("mini_vehicle_container", { 
         MiniVehicleContainerMenu.TYPE
      })

   @JvmField
   @NotNull
   public final val SMALL_VEHICLE_CONTAINER_MENU: DeferredHolder<MenuType<*>, MenuType<SmallVehicleContainerMenu>> =
      INSTANCE.register("small_vehicle_container", { 
         SmallVehicleContainerMenu.TYPE
      })

   @JvmField
   @NotNull
   public final val MEDIUM_VEHICLE_CONTAINER_MENU: DeferredHolder<MenuType<*>, MenuType<MediumVehicleContainerMenu>> =
      INSTANCE.register("medium_vehicle_container", { 
         MediumVehicleContainerMenu.TYPE
      })

   @JvmField
   @NotNull
   public final val LARGE_VEHICLE_CONTAINER_MENU: DeferredHolder<MenuType<*>, MenuType<LargeVehicleContainerMenu>> =
      INSTANCE.register("large_vehicle_container", { 
         LargeVehicleContainerMenu.TYPE
      })

   @JvmField
   @NotNull
   public final val HUGE_VEHICLE_CONTAINER_MENU: DeferredHolder<MenuType<*>, MenuType<HugeVehicleContainerMenu>> =
      INSTANCE.register("huge_vehicle_container", { 
         HugeVehicleContainerMenu.TYPE
      })

   @JvmField
   @NotNull
   public final val SUPERB_ITEM_INTERFACE_MENU: DeferredHolder<MenuType<*>, MenuType<SuperbItemInterfaceMenu>> =
      INSTANCE.register("superb_item_interface_menu", { windowId: Int, inv: Inventory, var2: RegistryFriendlyByteBuf ->
         SuperbItemInterfaceMenu(windowId, inv, null, 4, null)
      })

   @JvmField
   @NotNull
   public final val FUMO_25_MENU: DeferredHolder<MenuType<*>, MenuType<FuMO25Menu>> =
      INSTANCE.register("fumo_25_menu", { windowId: Int, inv: Inventory, var2: RegistryFriendlyByteBuf ->
         FuMO25Menu(windowId, inv)
      })

   @JvmField
   @NotNull
   public final val VEHICLE_ASSEMBLING_MENU: DeferredHolder<MenuType<*>, MenuType<VehicleAssemblingMenu>> =
      INSTANCE.register("vehicle_assembling_menu", { windowId: Int, inv: Inventory, var2: RegistryFriendlyByteBuf ->
         VehicleAssemblingMenu(windowId, inv, null, false, 12, null)
      })

   @JvmField
   @NotNull
   public final val BLUEPRINT_RESEARCH_TABLE: DeferredHolder<MenuType<*>, MenuType<BlueprintResearchTableMenu>> =
      INSTANCE.register("blueprint_research_table_menu", { windowId: Int, inv: Inventory, var2: RegistryFriendlyByteBuf ->
         BlueprintResearchTableMenu(windowId, inv)
      })

   private fun <T : AbstractContainerMenu> register(name: String, factory: IContainerFactory<T>): DeferredHolder<MenuType<*>, MenuType<T>> {
      val var10000: DeferredHolder = REGISTRY.register(name, { 
         IMenuTypeExtension.create(`$factory`)
      })
      return var10000
   }

   private fun <T : AbstractContainerMenu> register(name: String, factory: () -> MenuType<T>): DeferredHolder<MenuType<*>, MenuType<T>> {
      val var10000: DeferredHolder = REGISTRY.register(name, { 
         `$tmp0`() as MenuType
      })
      return var10000
   }

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(BuiltInRegistries.MENU, "superbwarfare")
      REGISTRY = var10000
   }
}
