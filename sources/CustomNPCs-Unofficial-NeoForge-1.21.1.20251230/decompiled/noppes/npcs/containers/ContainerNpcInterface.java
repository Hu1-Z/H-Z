package noppes.npcs.containers;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.api.IContainer;
import noppes.npcs.api.wrapper.ContainerWrapper;

public class ContainerNpcInterface extends AbstractContainerMenu {
   private int posX;
   private int posZ;
   public Player player;
   public IContainer scriptContainer;

   public ContainerNpcInterface(MenuType type, int containerId, Inventory playerInventory) {
      super(type, containerId);
      this.player = playerInventory.player;
      this.posX = Mth.floor(this.player.getX());
      this.posZ = Mth.floor(this.player.getZ());
      this.player.setDeltaMovement(Vec3.ZERO);
   }

   public ItemStack quickMoveStack(Player p_38941_, int p_38942_) {
      return ItemStack.EMPTY;
   }

   public boolean stillValid(Player player) {
      return !player.isRemoved() && this.posX == Mth.floor(player.getX()) && this.posZ == Mth.floor(player.getZ());
   }

   public static IContainer getOrCreateIContainer(ContainerNpcInterface container) {
      return container.scriptContainer != null ? container.scriptContainer : (container.scriptContainer = new ContainerWrapper(container));
   }
}
