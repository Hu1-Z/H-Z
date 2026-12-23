package com.github.rinorsi.cadeditor.client.context;

import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.Vault;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class EntityEditorContext extends EditorContext<EntityEditorContext> {
   private Entity entity;

   public EntityEditorContext(CompoundTag tag, Component errorTooltip, boolean canSaveToVault, Consumer<EntityEditorContext> action) {
      super(tag, errorTooltip, canSaveToVault, action);
      this.entity = this.createEntity(tag);
      if (this.entity == null) {
         this.canSaveToVault = false;
      }
   }

   public Entity getEntity() {
      return this.entity;
   }

   @Override
   public void saveToVault() {
      Vault.getInstance().saveEntity(this.getTag());
      ClientUtil.showMessage(ModTexts.Messages.successSavedVault(ModTexts.ENTITY));
   }

   @Override
   public MutableComponent getTargetName() {
      return ModTexts.ENTITY;
   }

   @Override
   public String getCommandName() {
      return "/summon";
   }

   @Override
   protected String getCommand() {
      return String.format("/summon %s ~ ~ ~ %s", this.getTag().getString("id"), this.getSimpleTag());
   }

   @Override
   public List<String> getStringSuggestions(List<String> path) {
      List<String> suggestions = super.getStringSuggestions(path);
      if (!suggestions.isEmpty()) {
         return suggestions;
      }

      if (path != null && !path.isEmpty()) {
         String key = lastKey(path);
         if (key == null) {
            return List.of();
         }

         String parent = previousNamedKey(path, 1);
         String grandParent = previousNamedKey(path, 2);
         if ("id".equals(key)) {
            if (path.size() == 1) {
               return ClientCache.getEntitySuggestions();
            }

            if (isItemSlot(parent, grandParent)) {
               return ClientCache.getItemSuggestions();
            }

            if (isEffectContainer(parent, grandParent)) {
               return ClientCache.getEffectSuggestions();
            }
         }

         if (equalsAnyIgnoreCase(key, "item", "Item")) {
            return ClientCache.getItemSuggestions();
         } else if (equalsAnyIgnoreCase(key, "potion")) {
            return ClientCache.getPotionSuggestions();
         } else {
            return equalsAnyIgnoreCase(key, "effect") ? ClientCache.getEffectSuggestions() : List.of();
         }
      } else {
         return List.of();
      }
   }

   private static boolean isItemSlot(String parent, String grandParent) {
      return equalsAnyIgnoreCase(parent, "HandItems", "ArmorItems", "Items", "Inventory", "item", "Item", "SaddleItem")
         || equalsAnyIgnoreCase(parent, "stack") && equalsAnyIgnoreCase(grandParent, "minecraft:equipment");
   }

   private static boolean isEffectContainer(String parent, String grandParent) {
      return equalsAnyIgnoreCase(parent, "ActiveEffects", "effects") || equalsAnyIgnoreCase(grandParent, "ActiveEffects");
   }

   private CompoundTag getSimpleTag() {
      CompoundTag tag = this.getTag().copy();
      tag.remove("UUID");
      tag.remove("Pos");
      tag.remove("Rotation");
      return tag;
   }

   private Entity createEntity(CompoundTag tag) {
      if (tag == null) {
         return null;
      }

      ClientLevel level = Minecraft.getInstance().level;
      if (level == null) {
         return null;
      }

      CompoundTag copy = tag.copy();
      clearIdentityData(copy);
      ensureDefaultPositionData(copy);
      ensureDefaultRotationData(copy);
      ensureDefaultMotionData(copy);
      Entity entity = (Entity)EntityType.create(copy, level).orElse(null);
      if (entity == null) {
         EntityType<?> fallbackType = (EntityType<?>)EntityType.byString(copy.getString("id")).orElse(null);
         if (fallbackType != null) {
            entity = fallbackType.create(level);
         }
      }

      if (entity != null) {
         entity.load(copy);
      }

      return entity;
   }

   public boolean replaceEntity(CompoundTag tag) {
      Entity newEntity = this.createEntity(tag);
      if (newEntity == null) {
         return false;
      }

      this.setTag(tag);
      this.entity = newEntity;
      return true;
   }

   private static void clearIdentityData(CompoundTag tag) {
      tag.remove("UUID");
      tag.remove("UUIDMost");
      tag.remove("UUIDLeast");
      tag.remove("OwnerUUID");
      tag.remove("OwnerUUIDMost");
      tag.remove("OwnerUUIDLeast");
   }

   private static void ensureDefaultPositionData(CompoundTag tag) {
      if (!tag.contains("Pos", 9) || tag.getList("Pos", 6).size() != 3) {
         ListTag pos = new ListTag();
         pos.add(DoubleTag.valueOf(0.0));
         pos.add(DoubleTag.valueOf(0.0));
         pos.add(DoubleTag.valueOf(0.0));
         tag.put("Pos", pos);
      }
   }

   private static void ensureDefaultRotationData(CompoundTag tag) {
      if (!tag.contains("Rotation", 9) || tag.getList("Rotation", 5).size() != 2) {
         ListTag rot = new ListTag();
         rot.add(FloatTag.valueOf(0.0F));
         rot.add(FloatTag.valueOf(0.0F));
         tag.put("Rotation", rot);
      }
   }

   private static void ensureDefaultMotionData(CompoundTag tag) {
      if (!tag.contains("Motion", 9) || tag.getList("Motion", 6).size() != 3) {
         ListTag motion = new ListTag();
         motion.add(DoubleTag.valueOf(0.0));
         motion.add(DoubleTag.valueOf(0.0));
         motion.add(DoubleTag.valueOf(0.0));
         tag.put("Motion", motion);
      }
   }
}
