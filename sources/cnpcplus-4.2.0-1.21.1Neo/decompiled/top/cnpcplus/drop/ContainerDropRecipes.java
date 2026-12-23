package top.cnpcplus.drop;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerDropRecipes extends AbstractContainerMenu {
   public final SimpleContainer recipe = new SimpleContainer(5);
   public int selectedId = -1;
   public static final int SLOT_INDEX_INPUT_0 = 0;
   public static final int SLOT_INDEX_INPUT_1 = 1;
   public static final int SLOT_INDEX_INPUT_2 = 2;
   public static final int SLOT_INDEX_INPUT_3 = 3;
   public static final int SLOT_INDEX_OUTPUT = 4;
   public final boolean[] slotPreview = new boolean[5];

   public ContainerDropRecipes(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
      this(containerId, playerInventory, extraData == null ? -1 : extraData.readInt());
   }

   public ContainerDropRecipes(int containerId, Inventory playerInventory, int selectedId) {
      super(DropMenus.TYPE, containerId);
      this.selectedId = selectedId;
      this.addSlot(new Slot(this.recipe, 0, DropLayout.slot0X(), DropLayout.slot0Y()));
      this.addSlot(new Slot(this.recipe, 1, DropLayout.slot1X(), DropLayout.slot1Y()));
      this.addSlot(new Slot(this.recipe, 2, DropLayout.slot2X(), DropLayout.slot2Y()));
      this.addSlot(new Slot(this.recipe, 3, DropLayout.slot3X(), DropLayout.slot3Y()));
      this.addSlot(new Slot(this.recipe, 4, DropLayout.slotResultX(), DropLayout.slotResultY()));

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 113 + i * 18));
         }
      }

      for (int j = 0; j < 9; j++) {
         this.addSlot(new Slot(playerInventory, j, 8 + j * 18, 171));
      }
   }

   public ItemStack quickMoveStack(Player player, int index) {
      return ItemStack.EMPTY;
   }

   public void clicked(int slotId, int button, ClickType clickType, Player player) {
      super.clicked(slotId, button, clickType, player);
      if (slotId >= 0 && slotId < 5) {
         this.slotPreview[slotId] = false;
      }
   }

   public boolean stillValid(Player player) {
      return true;
   }

   public void removed(Player player) {
      super.removed(player);
      if (!player.level().isClientSide()) {
         for (int i = 0; i < 5; i++) {
            ItemStack old = this.recipe.getItem(i);
            if (!old.isEmpty()) {
               this.recipe.setItem(i, ItemStack.EMPTY);
               if (!this.slotPreview[i] && !player.getInventory().add(old)) {
                  player.drop(old, false);
               }
            }
         }
      }
   }

   public ItemStack getInput(int i) {
      return this.recipe.getItem(i);
   }

   public ItemStack getOutput() {
      return this.recipe.getItem(4);
   }

   public int slotRenderX(int slotIndex) {
      return slotIndex >= 0 && slotIndex < this.slots.size() ? ((Slot)this.slots.get(slotIndex)).x : 0;
   }

   public int slotRenderY(int slotIndex) {
      return slotIndex >= 0 && slotIndex < this.slots.size() ? ((Slot)this.slots.get(slotIndex)).y : 0;
   }
}
