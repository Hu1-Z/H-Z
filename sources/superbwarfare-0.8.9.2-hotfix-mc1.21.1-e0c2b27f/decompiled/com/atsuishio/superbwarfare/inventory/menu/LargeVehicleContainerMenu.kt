package com.atsuishio.superbwarfare.inventory.menu

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.inventory.Slot
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension
import org.jetbrains.annotations.NotNull

public class LargeVehicleContainerMenu(id: Int, inventory: Inventory, entityId: Int) : AbstractVehicleContainerMenu(TYPE, id, inventory, entityId) {
   public override fun getRows(): Int {
      return 6
   }

   public override fun addVehicleInventory() {
      var r: Int = 0

      for (var2 in this.getRows()..r) {
         repeat(12) { c ->
            this.addSlot(AbstractVehicleContainerMenu.VehicleSlot(this.getVehicle(), c + r * 13, 8 + c * 18 - 36, 18 + r * 18) as Slot)
         }
      }
   }

   @JvmStatic
   fun {
      val var10000: MenuType = IMenuTypeExtension.create({ id: Int, inventory: Inventory, buf: RegistryFriendlyByteBuf ->
         LargeVehicleContainerMenu(id, inventory, buf.readInt())
      })
      TYPE = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val TYPE: MenuType<LargeVehicleContainerMenu>
   }
}
