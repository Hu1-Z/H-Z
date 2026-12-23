package com.github.rinorsi.cadeditor.client.screen.model.category.entity;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EnumEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.FloatEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.ItemFrameItemEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class EntityItemFrameCategoryModel extends EntityCategoryModel {
   private ItemFrameItemEntryModel itemEntry;
   private float itemDropChance;
   private int itemRotation;

   public EntityItemFrameCategoryModel(EntityEditorModel editor) {
      super(ModTexts.ITEM_FRAME, editor);
   }

   @Override
   protected void setupEntries() {
      CompoundTag data = this.getData();
      byte facingByte = data.contains("Facing", 99) ? data.getByte("Facing") : 0;
      Direction facing = Direction.from3DDataValue(Byte.toUnsignedInt(facingByte));
      EnumEntryModel<Direction> facingEntry = new EnumEntryModel<>(this, ModTexts.ITEM_FRAME_FACING, Direction.values(), facing, this::setFacing);
      facingEntry.withTextFactory(direction -> ModTexts.direction(direction));
      this.getEntries().add(facingEntry);
      boolean fixed = data.contains("Fixed") && data.getBoolean("Fixed");
      this.getEntries().add(new BooleanEntryModel(this, ModTexts.ITEM_FRAME_FIXED, fixed, this::setFixed));
      boolean invisible = data.contains("Invisible") && data.getBoolean("Invisible");
      this.getEntries().add(new BooleanEntryModel(this, ModTexts.ITEM_FRAME_INVISIBLE, invisible, this::setInvisible));
      ItemStack currentItem = this.readDisplayedItem();
      this.itemEntry = new ItemFrameItemEntryModel(this, currentItem, ModTexts.ITEM_FRAME_ITEM);
      this.itemEntry.itemStackProperty().addListener(stack -> this.updateItemData());
      this.getEntries().add(this.itemEntry);
      this.itemDropChance = data.contains("ItemDropChance", 99) ? data.getFloat("ItemDropChance") : 1.0F;
      this.getEntries().add(new FloatEntryModel(this, ModTexts.ITEM_FRAME_DROP_CHANCE, this.itemDropChance, this::setItemDropChance));
      byte rotationByte = data.contains("ItemRotation", 99) ? data.getByte("ItemRotation") : 0;
      this.itemRotation = Byte.toUnsignedInt(rotationByte);
      this.getEntries()
         .add(
            new IntegerEntryModel(
               this, ModTexts.ITEM_FRAME_ROTATION, this.itemRotation, this::setItemRotation, value -> value != null && value >= 0 && value <= 7
            )
         );
      this.updateItemData();
   }

   private void setFacing(Direction direction) {
      this.getData().putByte("Facing", (byte)direction.get3DDataValue());
   }

   private void setFixed(boolean value) {
      if (value) {
         this.getData().putBoolean("Fixed", true);
      } else {
         this.getData().remove("Fixed");
      }
   }

   private void setInvisible(boolean value) {
      if (value) {
         this.getData().putBoolean("Invisible", true);
      } else {
         this.getData().remove("Invisible");
      }
   }

   private void setItemDropChance(Float value) {
      this.itemDropChance = value == null ? 1.0F : Math.max(0.0F, Math.min(1.0F, value));
      this.updateItemData();
   }

   private void setItemRotation(Integer value) {
      this.itemRotation = value == null ? 0 : Math.floorMod(value, 8);
      this.updateItemData();
   }

   private ItemStack readDisplayedItem() {
      CompoundTag itemTag = this.getData().contains("Item", 10) ? this.getData().getCompound("Item") : null;
      return itemTag != null && !itemTag.isEmpty() ? ItemStack.parseOptional(ClientUtil.registryAccess(), itemTag) : ItemStack.EMPTY;
   }

   private void updateItemData() {
      if (this.itemEntry != null) {
         ItemStack stack = this.itemEntry.getItemStack();
         CompoundTag data = this.getData();
         if (stack.isEmpty()) {
            data.remove("Item");
            data.remove("ItemDropChance");
            data.remove("ItemRotation");
         } else {
            CompoundTag saved = (CompoundTag)stack.save(ClientUtil.registryAccess(), new CompoundTag());
            data.put("Item", saved);
            if (Math.abs(this.itemDropChance - 1.0F) > 1.0E-6F) {
               data.putFloat("ItemDropChance", this.itemDropChance);
            } else {
               data.remove("ItemDropChance");
            }

            data.putByte("ItemRotation", (byte)this.itemRotation);
         }
      }
   }

   @Override
   public void apply() {
      super.apply();
      if (this.itemEntry != null) {
         this.itemEntry.apply();
      }

      this.updateItemData();
   }
}
