package cc.cassian.mru.compat;

import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;

public class SophisticatedBackpacksCompat {
   public static void checkBackpackContents(ItemStack stack, Consumer<ItemStack> function) {
      BackpackWrapper.fromExistingData(stack).ifPresent(backpackWrapper -> {
         InventoryHandler inventory = backpackWrapper.getInventoryHandler();

         for (int i = 0; i < inventory.getSlots(); i++) {
            function.accept(getStack(inventory, i));
         }
      });
   }

   private static int getSlots(InventoryHandler inventory) {
      return inventory.getSlots();
   }

   private static ItemStack getStack(InventoryHandler inventory, int i) {
      return inventory.getStackInSlot(i);
   }
}
