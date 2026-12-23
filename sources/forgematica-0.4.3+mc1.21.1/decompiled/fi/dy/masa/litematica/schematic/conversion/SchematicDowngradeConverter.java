package fi.dy.masa.litematica.schematic.conversion;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.malilib.util.InventoryUtils;
import fi.dy.masa.malilib.util.nbt.NbtUtils;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SchematicDowngradeConverter {
   public static Optional<CompoundTag> asCompound(Tag ele) {
      return ele.getId() == 10 ? Optional.of((CompoundTag)ele) : Optional.empty();
   }

   public static Optional<ListTag> asNbtList(Tag ele) {
      return ele.getId() == 9 ? Optional.of((ListTag)ele) : Optional.empty();
   }

   public static CompoundTag downgradeEntity_to_1_20_4(CompoundTag oldEntity, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      CompoundTag newEntity = new CompoundTag();
      if (!oldEntity.contains("id")) {
         return oldEntity;
      }

      for (String key : oldEntity.getAllKeys()) {
         switch (key) {
            case "x":
               newEntity.putInt("x", oldEntity.getInt("x"));
               break;
            case "y":
               newEntity.putInt("y", oldEntity.getInt("y"));
               break;
            case "z":
               newEntity.putInt("z", oldEntity.getInt("z"));
               break;
            case "id":
               newEntity.putString("id", oldEntity.getString("id"));
               break;
            case "attributes":
               newEntity.put("Attributes", processAttributes(oldEntity.get(key), minecraftDataVersion, registryManager));
               break;
            case "flower_pos":
               newEntity.put("FlowerPos", processFlowerPos(oldEntity, key));
               break;
            case "hive_pos":
               newEntity.put("HivePos", processFlowerPos(oldEntity, key));
               break;
            case "ArmorItems":
               newEntity.put("ArmorItems", processEntityItems(oldEntity.getList(key, 10), minecraftDataVersion, registryManager, 4));
               break;
            case "HandItems":
               newEntity.put("HandItems", processEntityItems(oldEntity.getList(key, 10), minecraftDataVersion, registryManager, 2));
               break;
            case "Item":
               newEntity.put("Item", processEntityItem(oldEntity.get(key), minecraftDataVersion, registryManager));
               break;
            case "Inventory":
               newEntity.put("Inventory", processEntityItems(oldEntity.getList(key, 10), minecraftDataVersion, registryManager, 1));
               break;
            case "equipment":
               newEntity.merge(processEntityEquipment(oldEntity.get(key), minecraftDataVersion, registryManager));
               break;
            case "drop_chances":
               newEntity.merge(processEntityDropChances(oldEntity.get(key)));
               break;
            case "fall_distance":
               newEntity.putFloat("FallDistance", oldEntity.getFloat(key));
               break;
            case "anchor_pos":
               processBlockPosTag(NbtUtils.readBlockPosFromIntArray(oldEntity, key), "A", newEntity);
               break;
            case "block_pos":
               processBlockPosTag(NbtUtils.readBlockPosFromIntArray(oldEntity, key), "Tile", newEntity);
               break;
            case "bound_pos":
               processBlockPosTag(NbtUtils.readBlockPosFromIntArray(oldEntity, key), "Bound", newEntity);
               break;
            case "home_pos":
               processBlockPosTag(NbtUtils.readBlockPosFromIntArray(oldEntity, key), "HomePos", newEntity);
               break;
            case "sleeping_pos":
               processBlockPosTag(NbtUtils.readBlockPosFromIntArray(oldEntity, key), "Sleeping", newEntity);
               break;
            case "has_egg":
               newEntity.putBoolean("HasEgg", oldEntity.getBoolean(key));
               break;
            case "life_ticks":
               newEntity.putInt("LifeTicks", oldEntity.getInt(key));
               break;
            case "size":
               newEntity.putInt("Size", oldEntity.getInt(key));
               break;
            default:
               newEntity.put(key, oldEntity.get(key));
         }
      }

      return newEntity;
   }

   private static void processBlockPosTag(@Nullable BlockPos oldPos, String prefix, CompoundTag newTags) {
      if (oldPos != null) {
         newTags.putInt(prefix + "X", oldPos.getX());
         newTags.putInt(prefix + "Y", oldPos.getY());
         newTags.putInt(prefix + "Z", oldPos.getZ());
      }
   }

   private static CompoundTag processEntityDropChances(Tag nbtElement) {
      CompoundTag oldTags = asCompound(nbtElement).orElse(new CompoundTag());
      CompoundTag newTags = new CompoundTag();
      ListTag handDrops = new ListTag();
      ListTag armorDrops = new ListTag();

      for (int i = 0; i < 2; i++) {
         handDrops.add(FloatTag.valueOf(0.085F));
      }

      for (int i = 0; i < 4; i++) {
         armorDrops.add(FloatTag.valueOf(0.085F));
      }

      for (String key : oldTags.getAllKeys()) {
         switch (key) {
            case "mainhand":
               handDrops.set(0, oldTags.get(key));
               break;
            case "offhand":
               handDrops.set(1, oldTags.get(key));
               break;
            case "feet":
               armorDrops.set(0, oldTags.get(key));
               break;
            case "legs":
               armorDrops.set(1, oldTags.get(key));
               break;
            case "chest":
               armorDrops.set(2, oldTags.get(key));
               break;
            case "head":
               armorDrops.set(3, oldTags.get(key));
         }
      }

      newTags.put("HandDropChances", handDrops);
      newTags.put("ArmorDropChances", armorDrops);
      return newTags;
   }

   private static CompoundTag processEntityEquipment(Tag equipmentEntries, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      CompoundTag oldTags = asCompound(equipmentEntries).orElse(new CompoundTag());
      CompoundTag newTags = new CompoundTag();
      ListTag newHandItems = new ListTag();
      ListTag newArmorItems = new ListTag();

      for (int i = 0; i < 2; i++) {
         newHandItems.add(new CompoundTag());
      }

      for (int i = 0; i < 4; i++) {
         newArmorItems.add(new CompoundTag());
      }

      for (String key : oldTags.getAllKeys()) {
         switch (key) {
            case "mainhand":
               newHandItems.set(0, processEntityItem(oldTags.get(key), minecraftDataVersion, registryManager));
               break;
            case "offhand":
               newHandItems.set(1, processEntityItem(oldTags.get(key), minecraftDataVersion, registryManager));
               break;
            case "feet":
               newArmorItems.set(0, processEntityItem(oldTags.get(key), minecraftDataVersion, registryManager));
               break;
            case "legs":
               newArmorItems.set(1, processEntityItem(oldTags.get(key), minecraftDataVersion, registryManager));
               break;
            case "chest":
               newArmorItems.set(2, processEntityItem(oldTags.get(key), minecraftDataVersion, registryManager));
               break;
            case "head":
               newArmorItems.set(3, processEntityItem(oldTags.get(key), minecraftDataVersion, registryManager));
               break;
            case "body":
               Tag ele = processEntityItem(oldTags.get(key), minecraftDataVersion, registryManager);
               newArmorItems.set(2, ele);
               newTags.put("ArmorItem", ele);
               break;
            case "saddle":
               newTags.put("SaddleItem", processEntityItem(oldTags.get(key), minecraftDataVersion, registryManager));
         }
      }

      newTags.put("HandItems", newHandItems);
      newTags.put("ArmorItems", newArmorItems);
      return newTags;
   }

   private static Tag processEntityItem(Tag itemEntry, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      CompoundTag oldItem = asCompound(itemEntry).orElse(new CompoundTag());
      CompoundTag newItem = new CompoundTag();
      if (!oldItem.contains("id")) {
         return itemEntry;
      }

      String idName = oldItem.getString("id");
      newItem.putString("id", idName);
      if (oldItem.contains("count")) {
         newItem.putByte("Count", (byte)oldItem.getInt("count"));
      }

      if (oldItem.contains("components")) {
         newItem.put("tag", processComponentsTag(oldItem.getCompound("components"), idName, minecraftDataVersion, registryManager));
      } else if (needsDamageTag(idName)) {
         CompoundTag newTag = new CompoundTag();
         newTag.putInt("Damage", 0);
         newItem.put("tag", newTag);
      }

      return newItem;
   }

   private static ListTag processEntityItems(ListTag oldItems, int minecraftDataVersion, RegistryAccess registryManager, int expectedSize) {
      ListTag newItems = new ListTag();

      for (int i = 0; i < oldItems.size(); i++) {
         CompoundTag itemEntry = oldItems.getCompound(i);
         CompoundTag newEntry = new CompoundTag();
         if (itemEntry.contains("id")) {
            String idName = itemEntry.getString("id");
            newEntry.putString("id", idName);
            if (itemEntry.contains("count")) {
               newEntry.putByte("Count", (byte)itemEntry.getInt("count"));
            } else {
               newEntry.putByte("Count", (byte)1);
            }

            if (itemEntry.contains("components")) {
               newEntry.put("tag", processComponentsTag(itemEntry.getCompound("components"), idName, minecraftDataVersion, registryManager));
            } else if (needsDamageTag(idName)) {
               CompoundTag newTag = new CompoundTag();
               newTag.putInt("Damage", 0);
               newEntry.put("tag", newTag);
            }
         }

         newItems.add(newEntry);
      }

      if (newItems.size() < expectedSize) {
         int addTotal = expectedSize - newItems.size();

         for (int i = 0; i < addTotal; i++) {
            newItems.add(i, new CompoundTag());
         }
      }

      return newItems;
   }

   private static Tag processAttributes(Tag attrib, int minecraftDataVersion, RegistryAccess registryManager) {
      ListTag oldAttr = asNbtList(attrib).orElse(new ListTag());
      if (oldAttr.isEmpty()) {
         CompoundTag oldTag = asCompound(attrib).orElse(new CompoundTag());
         if (oldTag.isEmpty()) {
            return attrib;
         }

         for (String key : oldTag.getAllKeys()) {
            if (key.equals("modifiers")) {
               return processAttributeModifiers(oldTag.getList(key, 10), minecraftDataVersion, registryManager);
            }
         }
      }

      return processAttributeBase(oldAttr, minecraftDataVersion, registryManager);
   }

   private static Tag processAttributeBase(ListTag oldAttr, int minecraftDataVersion, RegistryAccess registryManager) {
      ListTag newAttr = new ListTag();

      for (int i = 0; i < oldAttr.size(); i++) {
         CompoundTag attrEntry = oldAttr.getCompound(i);
         CompoundTag newEntry = new CompoundTag();
         if (attrEntry.contains("type")) {
            newEntry.putString("Name", attributeRename(attrEntry.getString("type")));
            newEntry.putDouble("Base", attrEntry.getDouble("amount"));
         } else {
            newEntry.putString("Name", attributeRename(attrEntry.getString("id")));
            newEntry.putDouble("Base", attrEntry.getDouble("base"));
         }

         ListTag listEntry = attrEntry.getList("modifiers", 10);
         ListTag newMods = processAttributeModifiers(listEntry, minecraftDataVersion, registryManager);
         if (!newMods.isEmpty()) {
            newEntry.put("Modifiers", newMods);
         }

         newAttr.add(newEntry);
      }

      return newAttr;
   }

   private static ListTag processAttributeModifiers(ListTag modifiers, int minecraftDataVersion, RegistryAccess registryManager) {
      ListTag newMods = new ListTag();
      if (modifiers.isEmpty()) {
         return modifiers;
      }

      for (int y = 0; y < modifiers.size(); y++) {
         CompoundTag modEntry = modifiers.getCompound(y);
         CompoundTag newMod = new CompoundTag();
         if (modEntry.contains("type")) {
            newMod.putString("Name", attributeRename(modEntry.getString("type")));
            newMod.putDouble("Base", modEntry.getDouble("amount"));
         } else {
            newMod.putDouble("Amount", modEntry.getDouble("amount"));
            newMod.putString("Name", modifierIdToName(modEntry.getString("id")));
         }

         newMod.putInt("Operation", modifierOperationToInt(modEntry.getString("operation")));
         newMod.putUUID("UUID", modEntry.contains("UUID") ? modEntry.getUUID("UUID") : UUID.randomUUID());
         newMods.add(newMod);
      }

      return newMods;
   }

   private static String attributeRename(String idIn) {
      switch (idIn) {
         case "minecraft:armor":
            return "minecraft:generic.armor";
         case "minecraft:armor_toughness":
            return "minecraft:generic.armor_toughness";
         case "minecraft:attack_damage":
            return "minecraft:generic.attack_damage";
         case "minecraft:attack_knockback":
            return "minecraft:generic.attack_knockback";
         case "minecraft:attack_speed":
            return "minecraft:generic.attack_speed";
         case "minecraft:flying_speed":
            return "minecraft:generic.flying_speed";
         case "minecraft:follow_range":
            return "minecraft:generic.follow_range";
         case "minecraft:jump_strength":
            return "minecraft:horse.jump_strength";
         case "minecraft:knockback_resistance":
            return "minecraft:generic.knockback_resistance";
         case "minecraft:luck":
            return "minecraft:generic.luck";
         case "minecraft:max_absorption":
            return "minecraft:generic.max_absorption";
         case "minecraft:max_health":
            return "minecraft:generic.max_health";
         case "minecraft:movement_speed":
            return "minecraft:generic.movement_speed";
         case "minecraft:spawn_reinforcements":
            return "minecraft:zombie.spawn_reinforcements";
         case "minecraft:block_break_speed":
            return "minecraft:player.block_break_speed";
         case "minecraft:block_interaction_range":
            return "minecraft:player.block_interaction_range";
         case "minecraft:burning_time":
            return "minecraft:generic.burning_time";
         case "minecraft:explosion_knockback_resistance":
            return "minecraft:generic.explosion_knockback_resistance";
         case "minecraft:entity_interaction_range":
            return "minecraft:player.entity_interaction_range";
         case "minecraft:fall_damage_multiplier":
            return "minecraft:generic.fall_damage_multiplier";
         case "minecraft:gravity":
            return "minecraft:generic.gravity";
         case "minecraft:mining_efficiency":
            return "minecraft:player.mining_efficiency";
         case "minecraft:movement_efficiency":
            return "minecraft:generic.movement_efficiency";
         case "minecraft:oxygen_bonus":
            return "minecraft:generic.oxygen_bonus";
         case "minecraft:safe_fall_distance":
            return "minecraft:generic.safe_fall_distance";
         case "minecraft:scale":
            return "minecraft:generic.scale";
         case "minecraft:sneaking_speed":
            return "minecraft:player.sneaking_speed";
         case "minecraft:step_height":
            return "minecraft:generic.step_height";
         case "minecraft:submerged_mining_speed":
            return "minecraft:player.submerged_mining_speed";
         case "minecraft:sweeping_damage_ratio":
            return "minecraft:player.sweeping_damage_ratio";
         case "minecraft:water_movement_efficiency":
            return "minecraft:generic.water_movement_efficiency";
         default:
            return idIn;
      }
   }

   private static String modifierIdToName(String idIn) {
      return idIn.equals("minecraft:random_spawn_bonus") ? "Random spawn bonus" : "";
   }

   private static int modifierOperationToInt(String op) {
      switch (op) {
         case "add_value":
            return 0;
         case "add_multiplied_base":
            return 1;
         case "add_multiplied_total":
            return 2;
         default:
            return 0;
      }
   }

   public static CompoundTag downgradeBlockEntity_to_1_20_4(CompoundTag oldTE, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      CompoundTag newTE = new CompoundTag();
      if (!oldTE.contains("id")) {
         oldTE.merge(SchematicConversionMaps.checkForIdTag(oldTE));
      }

      for (String key : oldTE.getAllKeys()) {
         switch (key) {
            case "x":
               newTE.putInt("x", oldTE.getInt("x"));
               break;
            case "y":
               newTE.putInt("y", oldTE.getInt("y"));
               break;
            case "z":
               newTE.putInt("z", oldTE.getInt("z"));
               break;
            case "id":
               newTE.putString("id", oldTE.getString("id"));
               break;
            case "Items":
               newTE.put("Items", processItemsTag(oldTE.getList("Items", 10), minecraftDataVersion, registryManager));
               break;
            case "patterns":
               newTE.put("Patterns", processBannerPatterns(oldTE.get(key)));
               break;
            case "profile":
               newTE.put("SkullOwner", processSkullProfile(oldTE.get(key), newTE, minecraftDataVersion, registryManager));
               break;
            case "flower_pos":
               newTE.put("FlowerPos", processFlowerPos(oldTE, key));
               break;
            case "bees":
               newTE.put("Bees", processBeesTag(oldTE.get(key), minecraftDataVersion, registryManager));
               break;
            case "item":
               newTE.put("item", processDecoratedPot(oldTE.get(key), minecraftDataVersion, registryManager));
               break;
            case "last_interacted_slot":
               newTE.put("last_interacted_slot", oldTE.get(key));
               break;
            case "ticks_since_song_started":
               newTE.putLong("RecordStartTick", 0L);
               newTE.putLong("TickCount", oldTE.getLong(key));
               newTE.putByte("IsPlaying", (byte)0);
               break;
            case "RecordItem":
               newTE.put("RecordItem", processRecordItem(oldTE.get(key), minecraftDataVersion, registryManager));
               break;
            case "Book":
               newTE.put("Book", processBookTag(oldTE.get(key), minecraftDataVersion, registryManager));
               break;
            case "CustomName":
               newTE.putString("CustomName", processCustomNameTag(oldTE, key, registryManager));
               break;
            case "custom_name":
               newTE.putString("CustomName", processCustomNameTag(oldTE, key, registryManager));
               break;
            default:
               newTE.put(key, oldTE.get(key));
         }
      }

      return newTE;
   }

   private static CompoundTag processRecipesUsedTag(Tag nbtIn) {
      CompoundTag oldNbt = asCompound(nbtIn).orElse(new CompoundTag());
      new CompoundTag();
      return oldNbt;
   }

   private static ListTag processItemsTag(ListTag oldItems, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      ListTag newItems = new ListTag();

      for (int i = 0; i < oldItems.size(); i++) {
         CompoundTag itemEntry = oldItems.getCompound(i);
         CompoundTag newEntry = new CompoundTag();
         if (itemEntry.contains("id")) {
            String idName = itemEntry.getString("id");
            newEntry.putString("id", idName);
            if (itemEntry.contains("count")) {
               newEntry.putByte("Count", (byte)itemEntry.getInt("count"));
            }

            if (itemEntry.contains("Slot")) {
               newEntry.putByte("Slot", itemEntry.getByte("Slot"));
            }

            if (itemEntry.contains("components")) {
               newEntry.put("tag", processComponentsTag(itemEntry.getCompound("components"), idName, minecraftDataVersion, registryManager));
            } else if (needsDamageTag(idName)) {
               CompoundTag newTag = new CompoundTag();
               newTag.putInt("Damage", 0);
               newEntry.put("tag", newTag);
            }

            newItems.add(newEntry);
         }
      }

      return newItems;
   }

   private static ListTag processItemsTag_Nested(ListTag oldItems, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      ListTag newItems = new ListTag();

      for (int i = 0; i < oldItems.size(); i++) {
         CompoundTag itemEntry = oldItems.getCompound(i);
         CompoundTag newEntry = new CompoundTag();
         int slotNum = itemEntry.getInt("slot");
         CompoundTag itemSlot = itemEntry.getCompound("item");
         if (itemSlot.contains("id")) {
            String idName = itemSlot.getString("id");
            newEntry.putString("id", idName);
            if (itemSlot.contains("count")) {
               newEntry.putByte("Count", (byte)itemSlot.getInt("count"));
            }

            newEntry.putByte("Slot", (byte)slotNum);
            if (itemSlot.contains("components")) {
               newEntry.put("tag", processComponentsTag(itemSlot.getCompound("components"), idName, minecraftDataVersion, registryManager));
            } else if (needsDamageTag(idName)) {
               CompoundTag newTag = new CompoundTag();
               newTag.putInt("Damage", 0);
               newEntry.put("tag", newTag);
            }

            newItems.add(newEntry);
         }
      }

      return newItems;
   }

   private static CompoundTag processDecoratedPot_Nested(ListTag oldItems, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      CompoundTag itemEntry = oldItems.getCompound(0);
      CompoundTag newEntry = new CompoundTag();
      int slotNum = itemEntry.getInt("slot");
      CompoundTag itemSlot = itemEntry.getCompound("item");
      if (!itemSlot.contains("id")) {
         return itemEntry;
      }

      String idName = itemSlot.getString("id");
      newEntry.putString("id", idName);
      newEntry.putByte("Count", (byte)(itemSlot.contains("count") ? itemSlot.getInt("count") : 1));
      if (itemSlot.contains("components")) {
         newEntry.put("tag", processComponentsTag(itemSlot.getCompound("components"), idName, minecraftDataVersion, registryManager));
      } else if (needsDamageTag(idName)) {
         CompoundTag newTag = new CompoundTag();
         newTag.putInt("Damage", 0);
         newEntry.put("tag", newTag);
      }

      return newEntry;
   }

   private static boolean needsDamageTag(String id) {
      ItemStack stack = InventoryUtils.getItemStackFromString(id);
      return stack != null && !stack.isEmpty() && stack.isDamageableItem();
   }

   private static CompoundTag processComponentsTag(CompoundTag nbt, String itemId, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      CompoundTag outNbt = new CompoundTag();
      CompoundTag beNbt = new CompoundTag();
      CompoundTag dispNbt = new CompoundTag();
      boolean needsDamage = needsDamageTag(itemId);

      for (String key : nbt.getAllKeys()) {
         switch (key) {
            case "minecraft:attribute_modifiers":
               outNbt.put("AttributeModifiers", processAttributes(nbt.get(key), minecraftDataVersion, registryManager));
               break;
            case "minecraft:banner_patterns":
               beNbt.put("Patterns", processBannerPatterns(nbt.get(key)));
               beNbt.putString("id", "minecraft:banner");
               break;
            case "minecraft:bees":
               beNbt.put("Bees", processBeesTag(nbt.get(key), minecraftDataVersion, registryManager));
               beNbt.putString("id", itemId);
               break;
            case "minecraft:block_state":
               outNbt.put("BlockStateTag", processBlockState(nbt.get(key)));
               break;
            case "minecraft:block_entity_data":
               processBlockEntityData(nbt.get(key), beNbt, minecraftDataVersion, registryManager);
               break;
            case "minecraft:bucket_entity_data":
               processBucketEntityData(nbt.get(key), beNbt, minecraftDataVersion, registryManager);
               break;
            case "minecraft:bundle_contents":
               outNbt.put("Items", processItemsTag(nbt.getList(key, 10), minecraftDataVersion, registryManager));
               break;
            case "minecraft:can_break":
               outNbt.put("CanDestroy", nbt.get(key));
               break;
            case "minecraft:can_place_on":
               outNbt.put("CanPlaceOn", nbt.get(key));
               break;
            case "minecraft:container":
               if (itemId.contains("decorated_pot")) {
                  beNbt.put("item", processDecoratedPot_Nested(nbt.getList(key, 10), minecraftDataVersion, registryManager));
               } else {
                  beNbt.put("Items", processItemsTag_Nested(nbt.getList(key, 10), minecraftDataVersion, registryManager));
               }

               if (itemId.contains("shulker")) {
                  beNbt.putString("id", "minecraft:shulker_box");
               } else {
                  beNbt.putString("id", itemId);
               }
               break;
            case "minecraft:charged_projectiles":
               outNbt.put("ChargedProjectiles", processChargedProjectile(nbt.get(key), minecraftDataVersion, registryManager));
               outNbt.putBoolean("Charged", true);
               break;
            case "minecraft:container_loot":
               beNbt.put("LootTable", processLootTable(nbt.get(key)));
               beNbt.putString("id", itemId);
               break;
            case "minecraft:custom_data":
               processCustomData(nbt.get(key), outNbt);
               break;
            case "minecraft:custom_model_data":
               outNbt.putInt("CustomModelData", nbt.getInt(key));
               break;
            case "minecraft:custom_name":
               dispNbt.putString("Name", processCustomNameTag(nbt, key, registryManager));
               break;
            case "minecraft:damage":
               outNbt.putInt("Damage", nbt.getInt(key));
               break;
            case "minecraft:debug_stick_state":
               outNbt.put("DebugProperty", nbt.get(key));
               break;
            case "minecraft:dyed_color":
               dispNbt.putInt("color", processDyedColor(nbt.get(key)));
               break;
            case "minecraft:enchantments":
               outNbt.put("Enchantments", processEnchantments(nbt.get(key), true, true));
               break;
            case "minecraft:entity_data":
               outNbt.put("EntityTag", downgradeEntity_to_1_20_4((CompoundTag)nbt.get(key), minecraftDataVersion, registryManager));
               break;
            case "minecraft:stored_enchantments":
               outNbt.put("StoredEnchantments", processEnchantments(nbt.get(key), true, true));
               break;
            case "minecraft:fireworks":
               outNbt.put("Fireworks", processFireworks(nbt.get(key)));
               break;
            case "minecraft:firework_explosion":
               outNbt.put("Explosion", processFireworkExplosion(nbt.get(key)));
               break;
            case "minecraft:instrument":
               outNbt.put("instrument", processInstrument(nbt.get(key)));
               break;
            case "minecraft:item_name":
               dispNbt.putString("Name", processItemName(nbt.get(key), registryManager));
               break;
            case "minecraft:lock":
               beNbt.put("Lock", nbt.get(key));
               beNbt.putString("id", itemId);
               break;
            case "minecraft:lodestone_tracker":
               processLodestoneTracker(nbt.get(key), outNbt);
               break;
            case "minecraft:lore":
               dispNbt.put("Lore", nbt.get(key));
               break;
            case "minecraft:map_id":
               outNbt.put("map", processMapId(nbt.get(key)));
               break;
            case "minecraft:map_color":
               dispNbt.put("MapColor", nbt.get(key));
               break;
            case "minecraft:map_decorations":
               outNbt.put("Decorations", processMapDecorations(nbt.get(key)));
               break;
            case "minecraft:note_block_sound":
               beNbt.put("note_block_sound", nbt.get(key));
               break;
            case "minecraft:pot_decorations":
               beNbt.put("sherds", processSherds(nbt.get(key)));
               beNbt.putString("id", itemId);
               break;
            case "minecraft:potion_contents":
               processPotions(nbt.get(key), outNbt);
               break;
            case "minecraft:profile":
               outNbt.put("SkullOwner", processSkullProfile(nbt.get(key), dispNbt, minecraftDataVersion, registryManager));
               break;
            case "minecraft:repair_cost":
               outNbt.putInt("RepairCost", nbt.getInt(key));
               break;
            case "minecraft:recipes":
               outNbt.put("Recipes", processRecipes(nbt.get(key)));
               break;
            case "minecraft:suspicious_stew_effects":
               outNbt.put("effects", processSuspiciousStewEffects(nbt.get(key)));
               break;
            case "minecraft:trim":
               outNbt.put("Trim", processTrim(nbt.get(key)));
               break;
            case "minecraft:writable_book_content":
               CompoundTag bookNbt = nbt.getCompound(key);
               bookNbt = processWritableBookContent(bookNbt, minecraftDataVersion, registryManager);

               for (String bookKey : bookNbt.getAllKeys()) {
                  outNbt.put(bookKey, bookNbt.get(bookKey));
               }
               break;
            case "minecraft:written_book_content":
               CompoundTag bookNbt = nbt.getCompound(key);
               bookNbt = processWrittenBookContent(bookNbt, minecraftDataVersion, registryManager);

               for (String bookKey : bookNbt.getAllKeys()) {
                  outNbt.put(bookKey, bookNbt.get(bookKey));
               }
               break;
            case "minecraft:unbreakable":
               outNbt.putBoolean("Unbreakable", processUnbreakable(nbt.get(key)));
         }
      }

      if (!beNbt.isEmpty()) {
         outNbt.put("BlockEntityTag", beNbt);
      }

      if (!dispNbt.isEmpty()) {
         outNbt.put("display", dispNbt);
      }

      if (!outNbt.contains("RepairCost") && (itemId.equals("minecraft:dragon_head") || needsDamage)) {
         outNbt.putInt("RepairCost", 0);
      }

      if (!outNbt.contains("Damage") && needsDamage) {
         outNbt.putInt("Damage", 0);
      }

      return outNbt;
   }

   private static void processCustomData(Tag oldNbt, CompoundTag outNbt) {
      CompoundTag origData = asCompound(oldNbt).orElse(new CompoundTag());

      for (String keyData : origData.getAllKeys()) {
         outNbt.put(keyData, origData.get(keyData));
      }
   }

   private static void processLodestoneTracker(Tag oldEle, CompoundTag outNbt) {
      CompoundTag oldNbt = asCompound(oldEle).orElse(new CompoundTag());
      if (oldNbt.contains("tracked")) {
         outNbt.putBoolean("LodestoneTracked", oldNbt.getBoolean("tracked"));
      }

      if (oldNbt.contains("target")) {
         CompoundTag target = oldNbt.getCompound("target");
         outNbt.put("LodestoneDimension", target.get("dimension"));
         outNbt.put("LodestonePos", target.get("pos"));
      }
   }

   private static void processBucketEntityData(Tag oldTags, CompoundTag beNbt, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      CompoundTag oldNbt = asCompound(oldTags).orElse(new CompoundTag());

      for (String key : oldNbt.getAllKeys()) {
         beNbt.put(key, oldNbt.get(key));
      }
   }

   private static void processPotions(Tag oldPots, CompoundTag outNbt) {
      CompoundTag oldNbt = asCompound(oldPots).orElse(new CompoundTag());
      if (oldNbt.contains("potion")) {
         outNbt.putString("Potion", oldNbt.getString("potion"));
      }

      if (oldNbt.contains("custom_color")) {
         outNbt.put("CustomPotionColor", oldNbt.get("custom_color"));
      }

      if (oldNbt.contains("custom_effects")) {
         outNbt.put("custom_potion_effects", oldNbt.get("custom_effects"));
      }
   }

   private static Tag processMapDecorations(Tag oldDeco) {
      CompoundTag oldTag = asCompound(oldDeco).orElse(new CompoundTag());
      ListTag newTags = new ListTag();

      for (String key : oldTag.getAllKeys()) {
         CompoundTag entryOld = oldTag.getCompound(key);
         CompoundTag entryNew = new CompoundTag();
         entryNew.putString("id", key);
         entryNew.putDouble("x", entryOld.contains("x") ? entryOld.getDouble("x") : 0.0);
         entryNew.putDouble("z", entryOld.contains("z") ? entryOld.getDouble("z") : 0.0);
         entryNew.putDouble("rot", entryOld.contains("rotation") ? entryOld.getFloat("rotation") : 0.0);
         entryNew.putByte("type", (byte)(entryOld.contains("type") ? convertMapDecoration(entryOld.getString("type")) : 0));
         newTags.add(entryNew);
      }

      return newTags;
   }

   private static int convertMapDecoration(String type) {
      return switch (type) {
         case "minecraft:player" -> 0;
         case "minecraft:frame" -> 1;
         case "minecraft:red_marker" -> 2;
         case "minecraft:blue_marker" -> 3;
         case "minecraft:target_x" -> 4;
         case "minecraft:target_point" -> 5;
         case "minecraft:player_off_map" -> 6;
         case "minecraft:player_off_limits" -> 7;
         case "minecraft:mansion" -> 8;
         case "minecraft:monument" -> 9;
         case "minecraft:banner_white" -> 10;
         case "minecraft:banner_orange" -> 11;
         case "minecraft:banner_magenta" -> 12;
         case "minecraft:banner_light_blue" -> 13;
         case "minecraft:banner_yellow" -> 14;
         case "minecraft:banner_lime" -> 15;
         case "minecraft:banner_pink" -> 16;
         case "minecraft:banner_gray" -> 17;
         case "minecraft:banner_light_gray" -> 18;
         case "minecraft:banner_cyan" -> 19;
         case "minecraft:banner_purple" -> 20;
         case "minecraft:banner_blue" -> 21;
         case "minecraft:banner_brown" -> 22;
         case "minecraft:banner_green" -> 23;
         case "minecraft:banner_red" -> 24;
         case "minecraft:banner_black" -> 25;
         case "minecraft:red_x" -> 26;
         case "minecraft:village_desert" -> 27;
         case "minecraft:village_plains" -> 28;
         case "minecraft:village_savanna" -> 29;
         case "minecraft:village_snowy" -> 30;
         case "minecraft:village_taiga" -> 31;
         case "minecraft:jungle_temple" -> 32;
         case "minecraft:swamp_hut" -> 33;
         default -> 0;
      };
   }

   private static Tag processSherds(Tag oldSherds) {
      return oldSherds;
   }

   private static Tag processLootTable(Tag oldLoot) {
      CompoundTag oldTable = asCompound(oldLoot).orElse(new CompoundTag());
      CompoundTag newTable = new CompoundTag();
      if (oldTable.contains("loot_table")) {
         CompoundTag loot = oldTable.getCompound("loot_table");
         newTable.merge(loot);
      }

      if (oldTable.contains("seed")) {
         newTable.putLong("LootTableSeed", oldTable.getLong("seed"));
      }

      return newTable;
   }

   private static String processItemName(Tag oldName, RegistryAccess registryManager) {
      return oldName != null ? oldName.toString() : "minecraft:air";
   }

   private static int processDyedColor(Tag oldDye) {
      CompoundTag oldColor = asCompound(oldDye).orElse(new CompoundTag());
      return oldColor.contains("rgb") ? oldColor.getInt("rgb") : 10511680;
   }

   private static Tag processRecipes(Tag oldRecipes) {
      return oldRecipes;
   }

   private static Tag processInstrument(Tag oldGoat) {
      return oldGoat;
   }

   private static Tag processSuspiciousStewEffects(Tag oldEffects) {
      return oldEffects;
   }

   private static Tag processMapId(Tag oldMapId) {
      return oldMapId;
   }

   private static Tag processTrim(Tag oldTrim) {
      return oldTrim;
   }

   private static ListTag processChargedProjectile(Tag oldProjectiles, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      ListTag oldNbt = asNbtList(oldProjectiles).orElse(new ListTag());
      ListTag newNbt = new ListTag();

      for (int i = 0; i < oldNbt.size(); i++) {
         CompoundTag itemEntry = oldNbt.getCompound(i);
         CompoundTag newEntry = new CompoundTag();
         if (itemEntry.contains("id")) {
            String idName = itemEntry.getString("id");
            newEntry.putString("id", idName);
            newEntry.putByte("Count", (byte)(itemEntry.contains("count") ? itemEntry.getInt("count") : 1));
            if (itemEntry.contains("components")) {
               newEntry.put("tag", processComponentsTag(itemEntry.getCompound("components"), idName, minecraftDataVersion, registryManager));
            }

            newNbt.add(newEntry);
         }
      }

      return newNbt;
   }

   private static boolean processUnbreakable(Tag oldNbt) {
      CompoundTag oldUnbr = asCompound(oldNbt).orElse(new CompoundTag());
      return oldUnbr.contains("show_in_tooltip") ? oldUnbr.getBoolean("show_in_tooltip") : false;
   }

   private static void processBlockEntityData(Tag oldBeData, CompoundTag beNbt, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      CompoundTag newData = downgradeBlockEntity_to_1_20_4((CompoundTag)oldBeData, minecraftDataVersion, registryManager);

      for (String key : newData.getAllKeys()) {
         beNbt.put(key, newData.get(key));
      }
   }

   private static Tag processDecoratedPot(Tag oldPot, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      CompoundTag oldNbt = asCompound(oldPot).orElse(new CompoundTag());
      CompoundTag newNbt = new CompoundTag();

      for (String key : oldNbt.getAllKeys()) {
         switch (key) {
            case "id":
               newNbt.putString("id", oldNbt.getString("id"));
               break;
            case "count":
               newNbt.putByte("Count", (byte)oldNbt.getInt("count"));
               break;
            case "components":
               newNbt.put("tag", processComponentsTag(oldNbt.getCompound("components"), oldNbt.getString("id"), minecraftDataVersion, registryManager));
         }
      }

      if (!newNbt.contains("tag") && oldNbt.contains("id") && needsDamageTag(oldNbt.getString("id"))) {
         CompoundTag newTag = new CompoundTag();
         newTag.putInt("Damage", 0);
         newNbt.put("tag", newTag);
      }

      return newNbt;
   }

   private static Tag processEnchantments(Tag oldNbt, boolean fullId, boolean shortInt) {
      CompoundTag oldEnchants = asCompound(oldNbt).orElse(new CompoundTag());
      CompoundTag oldLevels = oldEnchants.getCompound("levels");
      ListTag newEnchants = new ListTag();
      boolean showTooltip = false;
      if (oldEnchants.contains("show_in_tooltip")) {
         showTooltip = oldEnchants.getBoolean("show_in_tooltip");
      }

      for (String key : oldLevels.getAllKeys()) {
         CompoundTag newEntry = new CompoundTag();
         ResourceLocation id = ResourceLocation.parse(key);
         if (shortInt) {
            newEntry.putShort("lvl", (short)oldLevels.getInt(key));
         } else {
            newEntry.putInt("lvl", oldLevels.getInt(key));
         }

         newEntry.putString("id", fullId ? id.toString() : id.getPath());
         newEnchants.add(newEntry);
      }

      return newEnchants;
   }

   private static String processCustomNameTag(CompoundTag nameTag, String key, @Nonnull RegistryAccess registry) {
      MutableComponent oldName = BlockEntity.parseCustomNameSafe(nameTag.getString(key), registry).copy();
      return legacyTextDeserializer(oldName, registry);
   }

   private static String legacyTextDeserializer(MutableComponent oldText, @Nonnull RegistryAccess registry) {
      try {
         JsonElement element = (JsonElement)ComponentSerialization.CODEC
            .encodeStart(registry.createSerializationContext(JsonOps.INSTANCE), oldText)
            .getOrThrow();
         return new GsonBuilder().disableHtmlEscaping().create().toJson(element);
      } catch (Exception err) {
         Litematica.LOGGER
            .error("legacyTextDeserializer: Failed to convert MutableText to JSON; (falling back to just 'getString'); {}", err.getLocalizedMessage());
         return oldText.getString();
      }
   }

   @Nullable
   private static MutableComponent legacyTextSerializer(String json, @Nonnull RegistryAccess registry) {
      try {
         return ((Component)ComponentSerialization.CODEC
               .parse(registry.createSerializationContext(JsonOps.INSTANCE), JsonParser.parseString(json))
               .getOrThrow())
            .copy();
      } catch (Exception err) {
         Litematica.LOGGER.error("legacyTextSerializer: Failed to convert JSON to MutableText; {}", err.getLocalizedMessage());
         return null;
      }
   }

   private static Tag processBlockState(Tag bsTag) {
      CompoundTag oldBS = asCompound(bsTag).orElse(new CompoundTag());
      CompoundTag newBS = new CompoundTag();

      for (String key : oldBS.getAllKeys()) {
         newBS.put(key, oldBS.get(key));
      }

      return bsTag;
   }

   private static Tag processFireworks(Tag rocket) {
      CompoundTag oldRocket = asCompound(rocket).orElse(new CompoundTag());
      CompoundTag newRocket = new CompoundTag();
      if (oldRocket.contains("flight_duration")) {
         newRocket.putByte("Flight", oldRocket.getByte("flight_duration"));
      }

      if (oldRocket.contains("explosions")) {
         ListTag oldExplosions = oldRocket.getList("explosions", 10);
         ListTag newExplosions = new ListTag();

         for (int i = 0; i < oldExplosions.size(); i++) {
            newExplosions.add(processFireworkExplosion(oldExplosions.getCompound(i)));
         }

         newRocket.put("Explosions", newExplosions);
      }

      return newRocket;
   }

   private static Tag processFireworkExplosion(Tag explosion) {
      CompoundTag oldExplosion = asCompound(explosion).orElse(new CompoundTag());
      CompoundTag newExplosion = new CompoundTag();
      if (oldExplosion.contains("shape")) {
         newExplosion.putByte("Type", (byte)convertFireworkShape(oldExplosion.getString("shape")));
      }

      if (oldExplosion.contains("colors")) {
         newExplosion.putIntArray("Colors", oldExplosion.getIntArray("colors"));
      }

      if (oldExplosion.contains("fade_colors")) {
         newExplosion.putIntArray("FadeColors", oldExplosion.getIntArray("fade_colors"));
      }

      if (oldExplosion.contains("has_trail")) {
         newExplosion.putBoolean("Trail", oldExplosion.getBoolean("has_trail"));
      }

      if (oldExplosion.contains("has_twinkle")) {
         newExplosion.putBoolean("Flicker", oldExplosion.getBoolean("has_twinkle"));
      }

      return newExplosion;
   }

   private static int convertFireworkShape(String shape) {
      return switch (shape) {
         case "small_ball" -> 0;
         case "large_ball" -> 1;
         case "star" -> 2;
         case "creeper" -> 3;
         case "burst" -> 4;
         default -> 0;
      };
   }

   private static Tag processRecordItem(Tag itemIn, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      CompoundTag oldRecord = asCompound(itemIn).orElse(new CompoundTag());
      CompoundTag recordOut = new CompoundTag();
      recordOut.putString("id", oldRecord.getString("id"));
      recordOut.putByte("Count", (byte)oldRecord.getInt("count"));
      if (oldRecord.contains("components")) {
         recordOut.put("tag", processComponentsTag(oldRecord.getCompound("components"), oldRecord.getString("id"), minecraftDataVersion, registryManager));
      }

      return recordOut;
   }

   private static Tag processBookTag(Tag bookNbt, int minecraftDataVersion, RegistryAccess registryManager) {
      CompoundTag oldBook = asCompound(bookNbt).orElse(new CompoundTag());
      CompoundTag newBook = new CompoundTag();
      newBook.putString("id", oldBook.getString("id"));
      newBook.putByte("Count", (byte)oldBook.getInt("count"));
      if (oldBook.contains("Page")) {
         newBook.putInt("Page", oldBook.getInt("Page"));
      }

      if (oldBook.contains("components")) {
         newBook.put("tag", processComponentsTag(oldBook.getCompound("components"), oldBook.getString("id"), minecraftDataVersion, registryManager));
      }

      return newBook;
   }

   private static CompoundTag processWritableBookContent(CompoundTag bookNbt, int minecraftDataVersion, RegistryAccess registry) {
      CompoundTag newBook = new CompoundTag();
      ListTag newPages = new ListTag();
      if (bookNbt.contains("pages")) {
         ListTag pages = bookNbt.getList("pages", 10);

         for (int i = 0; i < pages.size(); i++) {
            CompoundTag page = pages.getCompound(i);
            String oldPage = page.getString("raw");

            try {
               MutableComponent oldText = legacyTextSerializer(oldPage, registry);
               String newPage = legacyTextDeserializer(oldText, registry);
               newPages.add(i, StringTag.valueOf(newPage));
            } catch (Exception e) {
               newPages.add(i, StringTag.valueOf(oldPage));
            }
         }
      }

      if (!newPages.isEmpty()) {
         newBook.put("pages", newPages);
      }

      return newBook;
   }

   private static CompoundTag processWrittenBookContent(CompoundTag bookNbt, int minecraftDataVersion, RegistryAccess registry) {
      CompoundTag newBook = new CompoundTag();
      CompoundTag filtered = new CompoundTag();
      ListTag newPages = new ListTag();
      if (bookNbt.contains("author")) {
         newBook.putString("author", bookNbt.getString("author"));
      }

      if (bookNbt.contains("title")) {
         CompoundTag title = bookNbt.getCompound("title");
         newBook.putString("title", title.getString("raw"));
      }

      if (bookNbt.contains("resolved")) {
         newBook.putBoolean("resolved", bookNbt.getBoolean("resolved"));
      }

      if (bookNbt.contains("generation")) {
         newBook.putInt("generation", bookNbt.getInt("generation"));
      }

      if (bookNbt.contains("pages")) {
         ListTag pages = bookNbt.getList("pages", 10);

         for (int i = 0; i < pages.size(); i++) {
            CompoundTag page = pages.getCompound(i);
            String oldPage = page.getString("raw");
            if (page.contains("filtered")) {
               String filterPage = page.getString("filtered");

               try {
                  MutableComponent filteredText = legacyTextSerializer(filterPage, registry);
                  String newFilterPage = legacyTextDeserializer(filteredText, registry);
                  filtered.putString(filterPage, newFilterPage);
               } catch (Exception e) {
                  filtered.putString(filterPage, filterPage);
               }
            }

            try {
               MutableComponent oldText = legacyTextSerializer(oldPage, registry);
               String newPage = legacyTextDeserializer(oldText, registry);
               newPages.add(i, StringTag.valueOf(newPage));
            } catch (Exception e) {
               newPages.add(i, StringTag.valueOf(oldPage));
            }
         }
      }

      if (!newPages.isEmpty()) {
         newBook.put("pages", newPages);
      }

      if (!filtered.isEmpty()) {
         newBook.put("filtered_pages", filtered);
      }

      return newBook;
   }

   private static Tag processBannerPatterns(Tag oldPatterns) {
      ListTag oldList = asNbtList(oldPatterns).orElse(new ListTag());
      ListTag newList = new ListTag();

      for (int i = 0; i < oldList.size(); i++) {
         CompoundTag oldEntry = oldList.getCompound(i);
         CompoundTag newEntry = new CompoundTag();
         String color = oldEntry.getString("color");
         String pattern = oldEntry.getString("pattern");
         DyeColor dye = DyeColor.byName(color, DyeColor.WHITE);
         newEntry.putString("Pattern", convertBannerPattern(pattern));
         newEntry.putInt("Color", dye.getId());
         newList.add(newEntry);
      }

      return newList;
   }

   private static String convertBannerPattern(String patternId) {
      return switch (patternId) {
         case "minecraft:base" -> "b";
         case "minecraft:square_bottom_left" -> "bl";
         case "minecraft:square_bottom_right" -> "br";
         case "minecraft:square_top_left" -> "tl";
         case "minecraft:square_top_right" -> "tr";
         case "minecraft:stripe_bottom" -> "bs";
         case "minecraft:stripe_top" -> "ts";
         case "minecraft:stripe_left" -> "ls";
         case "minecraft:stripe_right" -> "rs";
         case "minecraft:stripe_center" -> "cs";
         case "minecraft:stripe_middle" -> "ms";
         case "minecraft:stripe_downright" -> "drs";
         case "minecraft:stripe_downleft" -> "dls";
         case "minecraft:small_stripes" -> "ss";
         case "minecraft:cross" -> "cr";
         case "minecraft:straight_cross" -> "sc";
         case "minecraft:triangle_bottom" -> "bt";
         case "minecraft:triangle_top" -> "tt";
         case "minecraft:triangles_bottom" -> "bts";
         case "minecraft:triangles_top" -> "tts";
         case "minecraft:diagonal_left" -> "ld";
         case "minecraft:diagonal_up_right" -> "rd";
         case "minecraft:diagonal_up_left" -> "lud";
         case "minecraft:diagonal_right" -> "rud";
         case "minecraft:circle" -> "mc";
         case "minecraft:rhombus" -> "mr";
         case "minecraft:half_vertical" -> "vh";
         case "minecraft:half_horizontal" -> "hh";
         case "minecraft:half_vertical_right" -> "vhr";
         case "minecraft:half_horizontal_bottom" -> "hhb";
         case "minecraft:border" -> "bo";
         case "minecraft:curly_border" -> "cbo";
         case "minecraft:gradient" -> "gra";
         case "minecraft:gradient_up" -> "gru";
         case "minecraft:bricks" -> "bri";
         case "minecraft:globe" -> "glb";
         case "minecraft:creeper" -> "cre";
         case "minecraft:skull" -> "sku";
         case "minecraft:flower" -> "flo";
         case "minecraft:mojang" -> "moj";
         case "minecraft:piglin" -> "pig";
         default -> "b";
      };
   }

   private static Tag processSkullProfile(Tag oldProfile, CompoundTag dispNbt, int minecraftDataVersion, @Nonnull RegistryAccess registry) {
      CompoundTag profile = asCompound(oldProfile).orElse(new CompoundTag());
      CompoundTag newProfile = new CompoundTag();
      String customName1 = dispNbt.contains("Name") ? dispNbt.getString("Name") : "";
      String customName2 = dispNbt.contains("CustomName") ? dispNbt.getString("CustomName") : "";
      String name = profile.contains("name") ? profile.getString("name") : "";
      UUID uuid = profile.contains("id") ? profile.getUUID("id") : Util.NIL_UUID;
      if (name.isEmpty() && !customName1.isEmpty()) {
         try {
            MutableComponent disp = legacyTextSerializer(customName1, registry);
            if (disp != null) {
               name = disp.tryCollapseToString();
            }

            if (name == null) {
               name = customName1;
            }
         } catch (Exception e) {
            name = customName1;
         }
      } else if (name.isEmpty() && !customName2.isEmpty()) {
         try {
            MutableComponent disp = legacyTextSerializer(customName2, registry);
            if (disp != null) {
               name = disp.tryCollapseToString();
            }

            if (name == null) {
               name = customName2;
            }
         } catch (Exception e) {
            name = customName2;
         }
      }

      newProfile.putString("Name", name);
      newProfile.putUUID("Id", uuid);
      ListTag properties = profile.getList("properties", 10);
      CompoundTag newProperties = new CompoundTag();

      for (int i = 0; i < properties.size(); i++) {
         CompoundTag property = properties.getCompound(i);
         String propName = property.getString("name");
         String propValue = property.getString("value");
         if (propName.equals("textures")) {
            ListTag textures = new ListTag();
            CompoundTag value = new CompoundTag();
            value.putString("Value", propValue);
            textures.add(value);
            newProperties.put("textures", textures);
         }
      }

      newProfile.put("Properties", newProperties);
      return newProfile;
   }

   private static Tag processFlowerPos(CompoundTag oldNbt, String key) {
      CompoundTag flowerOut = new CompoundTag();
      BlockPos flowerPos = (BlockPos)net.minecraft.nbt.NbtUtils.readBlockPos(oldNbt, key).orElse(null);
      if (flowerPos != null) {
         flowerOut.putInt("X", flowerPos.getX());
         flowerOut.putInt("Y", flowerPos.getY());
         flowerOut.putInt("Z", flowerPos.getZ());
      }

      return flowerOut;
   }

   private static Tag processBeesTag(Tag beesTag, int minecraftDataVersion, @Nonnull RegistryAccess registryManager) {
      ListTag oldBees = asNbtList(beesTag).orElse(new ListTag());
      ListTag newBees = new ListTag();

      for (int i = 0; i < oldBees.size(); i++) {
         CompoundTag oldEntry = oldBees.getCompound(i);
         CompoundTag newEntry = new CompoundTag();
         newEntry.putInt("TicksInHive", oldEntry.getInt("ticks_in_hive"));
         newEntry.putInt("MinOccupationTicks", oldEntry.getInt("min_ticks_in_hive"));
         newEntry.put("EntityData", downgradeEntity_to_1_20_4(oldEntry.getCompound("entity_data"), minecraftDataVersion, registryManager));
         newBees.add(newEntry);
      }

      return newBees;
   }
}
