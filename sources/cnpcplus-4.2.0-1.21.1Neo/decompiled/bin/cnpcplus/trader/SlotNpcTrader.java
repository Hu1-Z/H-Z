package bin.cnpcplus.trader;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SlotNpcTrader extends Slot {
   public SlotNpcTrader(Container container, int slot, int x, int y) {
      super(container, slot, x, y);
   }

   public boolean mayPlace(ItemStack stack) {
      return false;
   }

   public boolean mayPickup(Player player) {
      return false;
   }
}
