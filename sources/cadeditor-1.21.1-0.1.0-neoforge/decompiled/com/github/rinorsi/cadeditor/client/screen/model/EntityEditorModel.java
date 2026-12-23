package com.github.rinorsi.cadeditor.client.screen.model;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.context.EntityEditorContext;
import com.github.rinorsi.cadeditor.client.screen.model.category.EditorCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntityAttributesCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntityEquipmentCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntityGeneralCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntityMountCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntitySpawnSettingsCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntityTamingCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntityVillagerDataCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntityVillagerTradeCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.player.EntityPlayerAbilitiesCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.player.EntityPlayerEnderChestCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.player.EntityPlayerInventoryCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.player.EntityPlayerPositionCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.player.EntityPlayerStatsCategoryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;

public class EntityEditorModel extends StandardEditorModel {
   public EntityEditorModel(EntityEditorContext context) {
      super(context);
   }

   public EntityEditorContext getContext() {
      return (EntityEditorContext)super.getContext();
   }

   @Override
   public void save() {
      boolean hadPermission = this.getContext().hasPermission();
      super.save();
      if (hadPermission && this.getContext().hasPermission()) {
         ClientUtil.showMessage(ModTexts.Messages.successUpdate(ModTexts.ENTITY));
      }
   }

   @Override
   protected void setupCategories() {
      this.getCategories().add(new EntityGeneralCategoryModel(this));
      Entity entity = this.getContext().getEntity();
      if (entity instanceof LivingEntity) {
         this.getCategories().add(new EntityAttributesCategoryModel(this));
         this.getCategories().add(new EntityEquipmentCategoryModel(this));
         if (this.isTamable(entity)) {
            this.getCategories().add(new EntityTamingCategoryModel(this));
         }

         if (this.hasMountData(entity)) {
            this.getCategories().add(new EntityMountCategoryModel(this));
         }
      }

      if (entity instanceof Mob) {
         this.getCategories().add(new EntitySpawnSettingsCategoryModel(this));
      }

      if (entity instanceof AbstractVillager) {
         this.getCategories().add(new EntityVillagerDataCategoryModel(this));
         this.getCategories().add(new EntityVillagerTradeCategoryModel(this));
      }

      if (this.isPlayerEntity()) {
         this.getCategories().add(new EntityPlayerInventoryCategoryModel(this));
         this.getCategories().add(new EntityPlayerEnderChestCategoryModel(this));
         this.getCategories().add(new EntityPlayerStatsCategoryModel(this));
         this.getCategories().add(new EntityPlayerAbilitiesCategoryModel(this));
         this.getCategories().add(new EntityPlayerPositionCategoryModel(this));
      }
   }

   private boolean isPlayerEntity() {
      Entity entity = this.getContext().getEntity();
      if (entity instanceof Player) {
         return true;
      }

      CompoundTag tag = this.getContext().getTag();
      if (tag == null) {
         return false;
      }

      String id = tag.getString("id");
      if ("minecraft:player".equals(id) || "player".equals(id)) {
         return true;
      }

      if (!tag.contains("EnderItems", 9) && !tag.contains("abilities", 10) && !tag.contains("playerGameType", 3) && !tag.contains("recipeBook", 10)) {
         if (tag.contains("components", 10)) {
            CompoundTag components = tag.getCompound("components");
            if (components.contains("minecraft:profile", 10)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private boolean hasMountData(Entity entity) {
      if (entity instanceof LivingEntity) {
         return true;
      }

      CompoundTag tag = this.getContext().getTag();
      return tag == null
         ? false
         : tag.contains("Passengers", 9)
            || tag.contains("Saddle")
            || tag.contains("Saddled")
            || tag.contains("SaddleItem", 10)
            || tag.contains("Leash")
            || tag.contains("LeashHolder")
            || tag.contains("ChestedHorse");
   }

   private boolean isTamable(Entity entity) {
      if (!(entity instanceof TamableAnimal) && !(entity instanceof OwnableEntity)) {
         CompoundTag tag = this.getContext().getTag();
         return tag == null
            ? false
            : tag.contains("Tame", 1)
               || tag.contains("Owner", 8)
               || tag.contains("OwnerUUID")
               || tag.contains("OwnerUUIDMost", 4)
               || tag.contains("OwnerUUIDLeast", 4);
      } else {
         return true;
      }
   }

   public void handleEntityReplaced(CompoundTag newTag) {
      if (newTag == null) {
         ClientUtil.showMessage(ModTexts.Messages.errorNoTargetFound(ModTexts.ENTITY));
      } else {
         CompoundTag copy = newTag.copy();
         CompoundTag current = this.getContext().getTag();
         if (current != null) {
            copyListTag(current, copy, "Pos", 6);
            copyListTag(current, copy, "Rotation", 5);
            copyListTag(current, copy, "Motion", 6);
            copyIntArrayTag(current, copy, "UUID");
            copyLongTag(current, copy, "UUIDMost");
            copyLongTag(current, copy, "UUIDLeast");
         }

         if (!this.getContext().replaceEntity(copy)) {
            ClientUtil.showMessage(ModTexts.Messages.errorNoTargetFound(ModTexts.ENTITY));
         } else {
            Class<?> previousCategory = this.getSelectedCategory() != null ? this.getSelectedCategory().getClass() : null;
            this.getCategories().clear();
            this.setupCategories();
            this.getCategories().forEach(categoryx -> categoryx.initalize());
            if (!this.getCategories().isEmpty()) {
               EditorCategoryModel toSelect = this.getCategories().get(0);
               if (previousCategory != null) {
                  for (EditorCategoryModel category : this.getCategories()) {
                     if (category.getClass() == previousCategory) {
                        toSelect = category;
                        break;
                     }
                  }
               }

               this.setSelectedCategory(toSelect);
            }
         }
      }
   }

   private static void copyListTag(CompoundTag source, CompoundTag target, String key, int elementType) {
      if (source.contains(key, 9)) {
         ListTag list = source.getList(key, elementType);
         target.put(key, list.copy());
      } else {
         target.remove(key);
      }
   }

   private static void copyIntArrayTag(CompoundTag source, CompoundTag target, String key) {
      if (source.contains(key, 11)) {
         target.putIntArray(key, source.getIntArray(key));
      } else {
         target.remove(key);
      }
   }

   private static void copyLongTag(CompoundTag source, CompoundTag target, String key) {
      if (source.contains(key, 4)) {
         target.putLong(key, source.getLong(key));
      } else {
         target.remove(key);
      }
   }
}
