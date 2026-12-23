package com.github.rinorsi.cadeditor.client.screen.model.category.entity.player;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntityCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.PlayerInventorySlotEntryModel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class EntityPlayerInventoryCategoryModel extends EntityCategoryModel {
   private static final String INVENTORY_TAG = "Inventory";
   private static final int INVENTORY_SIZE = 36;
   private final List<PlayerInventorySlotEntryModel> slotEntries = new ArrayList<>();
   private final List<CompoundTag> inventoryExtras = new ArrayList<>();

   public EntityPlayerInventoryCategoryModel(EntityEditorModel editor) {
      super(Component.translatable("cadeditor.gui.player_inventory"), editor);
   }

   @Override
   protected void setupEntries() {
      this.slotEntries.clear();
      this.inventoryExtras.clear();
      List<ItemStack> slots = this.readInventorySlots();

      for (int slot = 0; slot < slots.size(); slot++) {
         Component label = slotLabel(slot);
         PlayerInventorySlotEntryModel entry = new PlayerInventorySlotEntryModel(this, label, slot, slots.get(slot));
         this.slotEntries.add(entry);
         this.getEntries().add(entry);
      }
   }

   @Override
   public void apply() {
      super.apply();
      this.writeInventory();
      this.syncPlayerInstance();
   }

   private List<ItemStack> readInventorySlots() {
      List<ItemStack> slots = new ArrayList<>(Collections.nCopies(36, ItemStack.EMPTY));
      CompoundTag data = this.getData();
      if (data == null) {
         return slots;
      }

      for (Tag element : data.getList("Inventory", 10)) {
         if (element instanceof CompoundTag compound) {
            int slot = Byte.toUnsignedInt(compound.getByte("Slot"));
            if (slot >= 0 && slot < 36) {
               ItemStack stack = ItemStack.parseOptional(ClientUtil.registryAccess(), compound.copy());
               slots.set(slot, stack);
            } else {
               this.inventoryExtras.add(compound.copy());
            }
         }
      }

      return slots;
   }

   private void writeInventory() {
      CompoundTag data = this.ensurePlayerTag();
      ListTag list = new ListTag();

      for (CompoundTag extra : this.inventoryExtras) {
         list.add(extra.copy());
      }

      for (PlayerInventorySlotEntryModel entry : this.slotEntries) {
         ItemStack stack = entry.getItemStack();
         if (!stack.isEmpty()) {
            CompoundTag tag = (CompoundTag)stack.save(ClientUtil.registryAccess(), new CompoundTag());
            tag.putByte("Slot", (byte)entry.getSlotId());
            list.add(tag);
         }
      }

      data.put("Inventory", list);
   }

   private CompoundTag ensurePlayerTag() {
      CompoundTag data = this.getData();
      if (data == null) {
         data = new CompoundTag();
         this.getContext().setTag(data);
      }

      return data;
   }

   private void syncPlayerInstance() {
      Player player = this.resolvePlayerEntity();
      if (player != null) {
         for (PlayerInventorySlotEntryModel entry : this.slotEntries) {
            player.getInventory().setItem(entry.getSlotId(), entry.getItemStack().copy());
         }
      }
   }

   private Player resolvePlayerEntity() {
      return this.getEntity() instanceof Player player ? player : null;
   }

   private static MutableComponent slotLabel(int slot) {
      if (slot < 9) {
         return Component.translatable("cadeditor.gui.player_inventory.hotbar", new Object[]{slot + 1});
      }

      int index = slot - 9;
      return Component.translatable("cadeditor.gui.player_inventory.main", new Object[]{index + 1});
   }
}
