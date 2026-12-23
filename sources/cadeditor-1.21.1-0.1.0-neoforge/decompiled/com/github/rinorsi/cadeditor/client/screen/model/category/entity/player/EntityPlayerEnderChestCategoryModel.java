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

public class EntityPlayerEnderChestCategoryModel extends EntityCategoryModel {
   private static final String ENDER_ITEMS_TAG = "EnderItems";
   private static final int ENDER_SLOT_COUNT = 27;
   private final List<PlayerInventorySlotEntryModel> slotEntries = new ArrayList<>();

   public EntityPlayerEnderChestCategoryModel(EntityEditorModel editor) {
      super(Component.translatable("cadeditor.gui.ender_chest"), editor);
   }

   @Override
   protected void setupEntries() {
      this.slotEntries.clear();
      List<ItemStack> slots = this.readEnderSlots();

      for (int slot = 0; slot < slots.size(); slot++) {
         MutableComponent label = Component.translatable("cadeditor.gui.ender_chest.slot", new Object[]{slot + 1});
         PlayerInventorySlotEntryModel entry = new PlayerInventorySlotEntryModel(this, label, slot, slots.get(slot));
         this.slotEntries.add(entry);
         this.getEntries().add(entry);
      }
   }

   @Override
   public void apply() {
      super.apply();
      this.writeEnderItems();
      this.syncPlayerInstance();
   }

   private List<ItemStack> readEnderSlots() {
      List<ItemStack> slots = new ArrayList<>(Collections.nCopies(27, ItemStack.EMPTY));
      CompoundTag data = this.getData();
      if (data == null) {
         return slots;
      }

      for (Tag element : data.getList("EnderItems", 10)) {
         if (element instanceof CompoundTag compound) {
            int slot = Byte.toUnsignedInt(compound.getByte("Slot"));
            if (slot >= 0 && slot < 27) {
               slots.set(slot, ItemStack.parseOptional(ClientUtil.registryAccess(), compound.copy()));
            }
         }
      }

      return slots;
   }

   private void writeEnderItems() {
      CompoundTag data = this.ensurePlayerTag();
      ListTag list = new ListTag();

      for (PlayerInventorySlotEntryModel entry : this.slotEntries) {
         ItemStack stack = entry.getItemStack();
         if (!stack.isEmpty()) {
            CompoundTag tag = (CompoundTag)stack.save(ClientUtil.registryAccess(), new CompoundTag());
            tag.putByte("Slot", (byte)entry.getSlotId());
            list.add(tag);
         }
      }

      if (!list.isEmpty()) {
         data.put("EnderItems", list);
      } else {
         data.remove("EnderItems");
      }
   }

   private void syncPlayerInstance() {
      Player player = this.resolvePlayerEntity();
      if (player != null) {
         for (PlayerInventorySlotEntryModel entry : this.slotEntries) {
            player.getEnderChestInventory().setItem(entry.getSlotId(), entry.getItemStack().copy());
         }
      }
   }

   private Player resolvePlayerEntity() {
      return this.getEntity() instanceof Player player ? player : null;
   }

   private CompoundTag ensurePlayerTag() {
      CompoundTag data = this.getData();
      if (data == null) {
         data = new CompoundTag();
         this.getContext().setTag(data);
      }

      return data;
   }
}
