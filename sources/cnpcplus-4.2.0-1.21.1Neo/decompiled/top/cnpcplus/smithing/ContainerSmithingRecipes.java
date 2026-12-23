package top.cnpcplus.smithing;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerSmithingRecipes extends AbstractContainerMenu {
   public final SimpleContainer recipe = new SimpleContainer(4);
   public int selectedId = -1;
   private static final int TEMPLATE = 0;
   private static final int BASE = 1;
   private static final int ADDITION = 2;
   private static final int OUTPUT = 3;
   public final boolean[] slotPreview = new boolean[4];
   public static final int SLOT_INDEX_TEMPLATE = 0;
   public static final int SLOT_INDEX_BASE = 1;
   public static final int SLOT_INDEX_ADDITION = 2;
   public static final int SLOT_INDEX_OUTPUT = 3;

   public ContainerSmithingRecipes(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
      this(containerId, playerInventory, extraData == null ? -1 : extraData.readInt());
   }

   public ContainerSmithingRecipes(int containerId, Inventory playerInventory, int selectedId) {
      super(SmithingMenus.TYPE, containerId);
      this.selectedId = selectedId;
      this.addSlot(new Slot(this.recipe, 0, SmithingLayout.slotTemplateX(), SmithingLayout.slotTemplateY()));
      this.addSlot(new Slot(this.recipe, 1, SmithingLayout.slotBaseX(), SmithingLayout.slotBaseY()));
      this.addSlot(new Slot(this.recipe, 2, SmithingLayout.slotAdditionX(), SmithingLayout.slotAdditionY()));
      this.addSlot(new Slot(this.recipe, 3, SmithingLayout.slotResultX(), SmithingLayout.slotResultY()));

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
      if (slotId >= 0 && slotId < 4) {
         this.slotPreview[slotId] = false;
      }
   }

   public boolean stillValid(Player player) {
      return true;
   }

   public void removed(Player player) {
      super.removed(player);
      if (!player.level().isClientSide()) {
         for (int i = 0; i < 4; i++) {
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

   public ItemStack getTemplate() {
      return this.recipe.getItem(0);
   }

   public ItemStack getBase() {
      return this.recipe.getItem(1);
   }

   public ItemStack getAddition() {
      return this.recipe.getItem(2);
   }

   public ItemStack getOutput() {
      return this.recipe.getItem(3);
   }

   public int slotRenderX(int slotIndex) {
      return slotIndex >= 0 && slotIndex < this.slots.size() ? ((Slot)this.slots.get(slotIndex)).x : 0;
   }

   public int slotRenderY(int slotIndex) {
      return slotIndex >= 0 && slotIndex < this.slots.size() ? ((Slot)this.slots.get(slotIndex)).y : 0;
   }
}
