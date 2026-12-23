package noppes.npcs.shared.common;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class ContainerEmpty extends AbstractContainerMenu {
   public ContainerEmpty() {
      super(null, 0);
   }

   public ItemStack quickMoveStack(Player p_38941_, int p_38942_) {
      return ItemStack.EMPTY;
   }

   public boolean stillValid(Player var1) {
      return false;
   }
}
