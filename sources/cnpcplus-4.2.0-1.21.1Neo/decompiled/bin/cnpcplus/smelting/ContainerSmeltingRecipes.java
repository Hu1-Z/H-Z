package bin.cnpcplus.smelting;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ContainerSmeltingRecipes extends AbstractContainerMenu {
   public final SimpleContainer recipe = new SimpleContainer(3);
   public int selectedId;

   public ContainerSmeltingRecipes(int id, Inventory inventory, RegistryFriendlyByteBuf data) {
      this(id, inventory, data.readVarInt());
   }

   public ContainerSmeltingRecipes(int id, Inventory inventory, int selectedId) {
      super(SmeltingMenus.TYPE, id);
      this.selectedId = selectedId;
      this.addSlot(new Slot(this.recipe, 1, SmeltingLayout.slotInputX(), SmeltingLayout.slotInputY()));
      this.addSlot(new Slot(this.recipe, 0, SmeltingLayout.slotFuelX(), SmeltingLayout.slotFuelY()));
      this.addSlot(new Slot(this.recipe, 2, SmeltingLayout.slotOutputX(), SmeltingLayout.slotOutputY()));

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 113 + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(inventory, col, 8 + col * 18, 171));
      }
   }

   public ItemStack quickMoveStack(Player player, int index) {
      return ItemStack.EMPTY;
   }

   public boolean stillValid(Player player) {
      return true;
   }

   public void removed(Player player) {
      super.removed(player);
      this.clearContainer(player, this.recipe);
   }

   public ItemStack input() {
      return this.recipe.getItem(1);
   }

   public ItemStack fuel() {
      return this.recipe.getItem(0);
   }

   public ItemStack output() {
      return this.recipe.getItem(2);
   }

   public void clearRecipe() {
      this.selectedId = -1;
      this.recipe.setItem(0, ItemStack.EMPTY);
      this.recipe.setItem(1, ItemStack.EMPTY);
      this.recipe.setItem(2, ItemStack.EMPTY);
      this.broadcastChanges();
   }

   public void setRecipe(SmeltingRecipeData data) {
      if (data != null) {
         this.selectedId = data.id;
         this.recipe.setItem(1, data.input.copy());
         this.recipe.setItem(0, data.fuel.copy());
         this.recipe.setItem(2, data.output.copy());
         this.broadcastChanges();
      }
   }
}
