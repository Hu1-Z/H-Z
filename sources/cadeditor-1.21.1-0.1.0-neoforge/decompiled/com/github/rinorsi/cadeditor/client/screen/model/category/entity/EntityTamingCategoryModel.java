package com.github.rinorsi.cadeditor.client.screen.model.category.entity;

import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.ActionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.StringEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public class EntityTamingCategoryModel extends EntityCategoryModel {
   private BooleanEntryModel tameEntry;
   private BooleanEntryModel sittingEntry;
   private BooleanEntryModel sittingPoseEntry;
   private StringEntryModel ownerNameEntry;
   private StringEntryModel ownerUuidEntry;

   public EntityTamingCategoryModel(EntityEditorModel model) {
      super(ModTexts.ENTITY_TAMING, model);
   }

   @Override
   protected void setupEntries() {
      CompoundTag data = this.getData();
      if (data != null) {
         boolean tame = data.getBoolean("Tame");
         boolean sitting = data.getBoolean("Sitting");
         boolean inSittingPose = data.getBoolean("InSittingPose");
         String ownerName = this.readOwnerName(data);
         String ownerUuid = this.readOwnerUuid(data);
         this.tameEntry = new BooleanEntryModel(this, ModTexts.TAME, tame, value -> {});
         this.ownerNameEntry = new StringEntryModel(this, ModTexts.OWNER_NAME, ownerName, value -> {});
         this.ownerUuidEntry = new StringEntryModel(this, ModTexts.OWNER_UUID, ownerUuid, value -> {});
         this.sittingEntry = new BooleanEntryModel(this, ModTexts.SITTING, sitting, value -> {});
         this.sittingPoseEntry = new BooleanEntryModel(this, ModTexts.IN_SITTING_POSE, inSittingPose, value -> {});
         this.getEntries().add(this.tameEntry);
         this.getEntries().add(this.ownerNameEntry);
         this.getEntries().add(this.ownerUuidEntry);
         this.getEntries().add(new ActionEntryModel(this, ModTexts.USE_SELF_UUID, this::useClientUuid));
         this.getEntries().add(this.sittingEntry);
         this.getEntries().add(this.sittingPoseEntry);
      }
   }

   private void useClientUuid() {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         UUID uuid = player.getUUID();
         this.ownerUuidEntry.setValue(uuid.toString());
         this.tameEntry.setValue(true);
      }
   }

   private String readOwnerName(CompoundTag data) {
      if (data.contains("Owner", 8)) {
         String value = data.getString("Owner");
         if (!isUuidString(value)) {
            return value;
         }
      }

      return data.contains("OwnerName", 8) ? data.getString("OwnerName") : "";
   }

   private String readOwnerUuid(CompoundTag data) {
      if (data.hasUUID("OwnerUUID")) {
         return data.getUUID("OwnerUUID").toString();
      }

      if (data.hasUUID("Owner")) {
         return data.getUUID("Owner").toString();
      }

      if (data.contains("OwnerUUIDMost", 4) && data.contains("OwnerUUIDLeast", 4)) {
         return new UUID(data.getLong("OwnerUUIDMost"), data.getLong("OwnerUUIDLeast")).toString();
      }

      if (data.contains("OwnerUUID", 8)) {
         return data.getString("OwnerUUID");
      }

      if (data.contains("Owner", 8)) {
         String raw = data.getString("Owner");
         if (isUuidString(raw)) {
            return raw;
         }
      }

      return "";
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

   @Override
   public void apply() {
      super.apply();
      CompoundTag data = this.getData();
      if (data != null) {
         boolean tame = Boolean.TRUE.equals(this.tameEntry.getValue());
         String ownerName = normalize(this.ownerNameEntry.getValue());
         String ownerUuid = normalize(this.ownerUuidEntry.getValue());
         boolean hasOwnerData = !ownerName.isEmpty() || !ownerUuid.isEmpty();
         if (!hasOwnerData) {
            tame = false;
         }

         this.applyTameState(data, tame);
         this.applyOwnerName(data, ownerName);
         this.applyOwnerUuid(data, ownerUuid);
         if (!tame) {
            this.removeBooleanTag(data, "Sitting");
            this.removeBooleanTag(data, "InSittingPose");
         } else {
            this.applyBooleanTag(data, "Sitting", Boolean.TRUE.equals(this.sittingEntry.getValue()));
            this.applyBooleanTag(data, "InSittingPose", Boolean.TRUE.equals(this.sittingPoseEntry.getValue()));
         }
      }
   }

   private void applyTameState(CompoundTag data, boolean tame) {
      if (tame) {
         data.putBoolean("Tame", true);
      } else {
         data.remove("Tame");
      }
   }

   private void applyOwnerName(CompoundTag data, String ownerName) {
      if (ownerName.isEmpty()) {
         data.remove("OwnerName");
         if (data.contains("Owner", 8) && !isUuidString(data.getString("Owner"))) {
            data.remove("Owner");
         }
      } else {
         data.putString("Owner", ownerName);
         data.putString("OwnerName", ownerName);
      }
   }

   private void applyOwnerUuid(CompoundTag data, String ownerUuid) {
      this.removeOwnerUuid(data);
      if (!ownerUuid.isEmpty()) {
         if (isUuidString(ownerUuid)) {
            UUID uuid = UUID.fromString(ownerUuid);
            data.putUUID("OwnerUUID", uuid);
            data.putUUID("Owner", uuid);
         } else {
            data.putString("OwnerUUID", ownerUuid);
         }
      }
   }

   private void removeOwnerUuid(CompoundTag data) {
      if (data.hasUUID("OwnerUUID") || data.contains("OwnerUUID", 8)) {
         data.remove("OwnerUUID");
      }

      if (data.contains("OwnerUUIDMost", 4)) {
         data.remove("OwnerUUIDMost");
      }

      if (data.contains("OwnerUUIDLeast", 4)) {
         data.remove("OwnerUUIDLeast");
      }

      if (data.hasUUID("Owner") || data.contains("Owner", 8) && isUuidString(data.getString("Owner"))) {
         data.remove("Owner");
      }
   }

   private void applyBooleanTag(CompoundTag data, String key, boolean value) {
      if (value) {
         data.putBoolean(key, true);
      } else {
         this.removeBooleanTag(data, key);
      }
   }

   private void removeBooleanTag(CompoundTag data, String key) {
      if (data.contains(key)) {
         data.remove(key);
      }
   }

   private static String normalize(String value) {
      return value == null ? "" : value.trim();
   }
}
