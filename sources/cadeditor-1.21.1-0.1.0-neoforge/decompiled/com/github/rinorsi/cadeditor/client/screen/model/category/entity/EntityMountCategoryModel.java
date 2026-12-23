package com.github.rinorsi.cadeditor.client.screen.model.category.entity;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.ActionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.DoubleEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntityEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.StringEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.entity.EntitySingleItemEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class EntityMountCategoryModel extends EntityCategoryModel {
   private BooleanEntryModel saddledEntry;
   private EntitySingleItemEntryModel saddleItemEntry;
   private BooleanEntryModel chestedEntry;
   private StringEntryModel leashHolderEntry;
   private BooleanEntryModel leashAnchorEntry;
   private DoubleEntryModel leashXEntry;
   private DoubleEntryModel leashYEntry;
   private DoubleEntryModel leashZEntry;
   private IntegerEntryModel temperEntry;
   private IntegerEntryModel strengthEntry;
   private int passengerListStart = -1;

   public EntityMountCategoryModel(EntityEditorModel editor) {
      super(ModTexts.ENTITY_MOUNT, editor);
   }

   @Override
   protected void setupEntries() {
      CompoundTag data = this.getData();
      if (data != null) {
         this.temperEntry = null;
         this.strengthEntry = null;
         boolean saddled = data.getBoolean("Saddled") || data.getBoolean("Saddle");
         ItemStack saddleStack = this.readSaddleItem(data);
         boolean chestedHorse = data.getBoolean("ChestedHorse");
         String leashHolder = this.readLeashHolder(data);
         CompoundTag leashTag = data.contains("Leash", 10) ? data.getCompound("Leash").copy() : null;
         boolean hasLeashAnchor = leashTag != null && (leashTag.contains("X") || leashTag.contains("Y") || leashTag.contains("Z"));
         double leashX = leashTag != null && leashTag.contains("X") ? leashTag.getDouble("X") : 0.0;
         double leashY = leashTag != null && leashTag.contains("Y") ? leashTag.getDouble("Y") : 0.0;
         double leashZ = leashTag != null && leashTag.contains("Z") ? leashTag.getDouble("Z") : 0.0;
         this.saddledEntry = new BooleanEntryModel(this, ModTexts.SADDLED, saddled, value -> {});
         this.saddleItemEntry = new EntitySingleItemEntryModel(this, ModTexts.SADDLE_ITEM, saddleStack);
         this.chestedEntry = new BooleanEntryModel(this, ModTexts.CHESTED_HORSE, chestedHorse, value -> {});
         this.leashHolderEntry = new StringEntryModel(this, ModTexts.LEASH_HOLDER, leashHolder, value -> {});
         this.leashAnchorEntry = new BooleanEntryModel(this, ModTexts.LEASH_ANCHOR, hasLeashAnchor, value -> {});
         this.leashXEntry = new DoubleEntryModel(this, ModTexts.LEASH_POS_X, leashX, value -> {});
         this.leashYEntry = new DoubleEntryModel(this, ModTexts.LEASH_POS_Y, leashY, value -> {});
         this.leashZEntry = new DoubleEntryModel(this, ModTexts.LEASH_POS_Z, leashZ, value -> {});
         this.getEntries().add(this.saddledEntry);
         this.getEntries().add(this.chestedEntry);
         this.getEntries().add(this.saddleItemEntry);
         if (this.hasTemper()) {
            int temper = data.contains("Temper", 3) ? data.getInt("Temper") : 0;
            this.temperEntry = new IntegerEntryModel(this, ModTexts.MOUNT_TEMPER, temper, value -> {});
            this.getEntries().add(this.temperEntry);
         }

         if (this.hasStrength()) {
            int strength = data.contains("Strength", 3) ? data.getInt("Strength") : 1;
            this.strengthEntry = new IntegerEntryModel(this, ModTexts.MOUNT_STRENGTH, strength, value -> {});
            this.getEntries().add(this.strengthEntry);
         }

         this.getEntries().add(this.leashHolderEntry);
         this.getEntries().add(new ActionEntryModel(this, ModTexts.USE_SELF_UUID, this::setLeashHolderSelf));
         this.getEntries().add(this.leashAnchorEntry);
         this.getEntries().add(this.leashXEntry);
         this.getEntries().add(this.leashYEntry);
         this.getEntries().add(this.leashZEntry);
         this.passengerListStart = this.getEntries().size();

         for (Tag tag : data.getList("Passengers", 10)) {
            if (tag instanceof CompoundTag passengerTag) {
               this.getEntries().add(this.createPassengerEntry(passengerTag));
            }
         }
      }
   }

   private void setLeashHolderSelf() {
      if (Minecraft.getInstance().player != null) {
         this.leashHolderEntry.setValue(Minecraft.getInstance().player.getUUID().toString());
      }
   }

   private EntityEntryModel createPassengerEntry(CompoundTag passengerTag) {
      EntityType<?> type = null;
      String id = passengerTag.getString("id");
      if (!id.isEmpty()) {
         type = (EntityType<?>)EntityType.byString(id).orElse(null);
      }

      return new EntityEntryModel(this, type, passengerTag, value -> {});
   }

   private ItemStack readSaddleItem(CompoundTag data) {
      if (data.contains("SaddleItem", 10)) {
         CompoundTag saddleTag = data.getCompound("SaddleItem");
         return ItemStack.parseOptional(ClientUtil.registryAccess(), saddleTag);
      } else {
         return ItemStack.EMPTY;
      }
   }

   private String readLeashHolder(CompoundTag data) {
      if (data.hasUUID("LeashHolder")) {
         return data.getUUID("LeashHolder").toString();
      }

      if (data.contains("LeashHolder", 8)) {
         String value = data.getString("LeashHolder");
         if (!value.isBlank()) {
            return value;
         }
      }

      return "";
   }

   @Override
   public int getEntryListStart() {
      return this.passengerListStart;
   }

   @Override
   public boolean canAddEntryInList() {
      return true;
   }

   public EntityEntryModel createNewListEntry() {
      return this.createPassengerEntry(new CompoundTag());
   }

   @Override
   protected MutableComponent getAddListEntryButtonTooltip() {
      return ModTexts.PASSENGERS;
   }

   @Override
   public void apply() {
      super.apply();
      CompoundTag data = this.getData();
      if (data != null) {
         this.applySaddleData(data);
         this.applyChestData(data);
         this.applyMountStats(data);
         this.applyLeashData(data);
         this.applyPassengers(data);
      }
   }

   private void applySaddleData(CompoundTag data) {
      boolean saddled = Boolean.TRUE.equals(this.saddledEntry.getValue());
      ItemStack saddleStack = this.saddleItemEntry.getItemStack();
      if (saddled && saddleStack.isEmpty()) {
         saddleStack = new ItemStack(Items.SADDLE);
         this.saddleItemEntry.setItemStack(saddleStack.copy());
      }

      if (saddled) {
         data.putBoolean("Saddle", true);
         data.putBoolean("Saddled", true);
         CompoundTag saddleTag = (CompoundTag)saddleStack.save(ClientUtil.registryAccess(), new CompoundTag());
         data.put("SaddleItem", saddleTag);
      } else {
         data.remove("Saddle");
         data.remove("Saddled");
         data.remove("SaddleItem");
         if (!saddleStack.isEmpty()) {
            this.saddleItemEntry.setItemStack(ItemStack.EMPTY);
         }
      }
   }

   private void applyMountStats(CompoundTag data) {
      if (this.temperEntry != null) {
         Integer value = this.temperEntry.getValue();
         if (value == null) {
            data.remove("Temper");
         } else {
            data.putInt("Temper", this.clamp(value, 0, 100));
         }
      }

      if (this.strengthEntry != null) {
         Integer value = this.strengthEntry.getValue();
         if (value == null) {
            data.remove("Strength");
         } else {
            data.putInt("Strength", this.clamp(value, 1, 5));
         }
      }
   }

   private void applyChestData(CompoundTag data) {
      if (Boolean.TRUE.equals(this.chestedEntry.getValue())) {
         data.putBoolean("ChestedHorse", true);
      } else {
         data.remove("ChestedHorse");
      }
   }

   private void applyLeashData(CompoundTag data) {
      String leashHolder = normalize(this.leashHolderEntry.getValue());
      if (leashHolder.isEmpty()) {
         data.remove("LeashHolder");
      } else if (isUuidString(leashHolder)) {
         data.putUUID("LeashHolder", UUID.fromString(leashHolder));
      } else {
         data.putString("LeashHolder", leashHolder);
      }

      boolean anchorEnabled = Boolean.TRUE.equals(this.leashAnchorEntry.getValue());
      if (!anchorEnabled) {
         data.remove("Leash");
      } else {
         CompoundTag leash = data.contains("Leash", 10) ? data.getCompound("Leash") : new CompoundTag();
         leash.putDouble("X", this.leashXEntry.getValue());
         leash.putDouble("Y", this.leashYEntry.getValue());
         leash.putDouble("Z", this.leashZEntry.getValue());
         data.put("Leash", leash);
      }
   }

   private void applyPassengers(CompoundTag data) {
      ListTag passengers = new ListTag();
      int listStart = this.getEntryListStart();
      if (listStart >= 0) {
         for (int i = listStart; i < this.getEntries().size(); i++) {
            EntryModel entry = this.getEntries().get(i);
            if (entry instanceof EntityEntryModel passenger) {
               CompoundTag tag = passenger.copyValue();
               if (!tag.isEmpty()) {
                  passengers.add(tag);
               }
            }
         }
      }

      if (passengers.isEmpty()) {
         data.remove("Passengers");
      } else {
         data.put("Passengers", passengers);
      }
   }

   private static String normalize(String value) {
      return value == null ? "" : value.trim();
   }

   private static boolean isUuidString(String value) {
      if (value != null && !value.isBlank()) {
         try {
            UUID.fromString(value);
            return true;
         } catch (IllegalArgumentException ignored) {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean hasTemper() {
      if (this.getEntity() instanceof AbstractHorse) {
         return true;
      }

      CompoundTag data = this.getData();
      return data != null && data.contains("Temper", 3);
   }

   private boolean hasStrength() {
      if (this.getEntity() instanceof Llama) {
         return true;
      }

      CompoundTag data = this.getData();
      return data != null && data.contains("Strength", 3);
   }

   private int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }
}
