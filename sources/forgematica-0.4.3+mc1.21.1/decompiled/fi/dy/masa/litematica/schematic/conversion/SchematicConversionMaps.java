package fi.dy.masa.litematica.schematic.conversion;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.vehicle.Boat.Type;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

public class SchematicConversionMaps {
   private static final Object2IntOpenHashMap<String> OLD_BLOCK_NAME_TO_SHIFTED_BLOCK_ID = (Object2IntOpenHashMap<String>)DataFixUtils.make(
      new Object2IntOpenHashMap(), map -> map.defaultReturnValue(-1)
   );
   private static final Int2ObjectOpenHashMap<String> ID_META_TO_UPDATED_NAME = new Int2ObjectOpenHashMap();
   private static final Object2IntOpenHashMap<BlockState> BLOCKSTATE_TO_ID_META = (Object2IntOpenHashMap<BlockState>)DataFixUtils.make(
      new Object2IntOpenHashMap(), map -> map.defaultReturnValue(-1)
   );
   private static final Int2ObjectOpenHashMap<BlockState> ID_META_TO_BLOCKSTATE = new Int2ObjectOpenHashMap();
   private static final HashMap<String, String> OLD_NAME_TO_NEW_NAME = new HashMap<>();
   private static final HashMap<String, String> NEW_NAME_TO_OLD_NAME = new HashMap<>();
   private static final HashMap<CompoundTag, CompoundTag> OLD_STATE_TO_NEW_STATE = new HashMap<>();
   private static final HashMap<CompoundTag, CompoundTag> NEW_STATE_TO_OLD_STATE = new HashMap<>();
   private static final ArrayList<SchematicConversionMaps.ConversionData> CACHED_DATA = new ArrayList<>();
   private static boolean initialized;

   public static void addEntry(int idMeta, String newStateString, String... oldStateStrings) {
      CACHED_DATA.add(new SchematicConversionMaps.ConversionData(idMeta, newStateString, oldStateStrings));
   }

   public static void computeMaps() {
      if (!initialized) {
         clearMaps();
         addOverrides();

         for (SchematicConversionMaps.ConversionData data : CACHED_DATA) {
            try {
               if (data.oldStateStrings.length > 0) {
                  CompoundTag oldStateTag = getStateTagFromString(data.oldStateStrings[0]);
                  if (oldStateTag != null) {
                     String name = oldStateTag.getString("Name");
                     OLD_BLOCK_NAME_TO_SHIFTED_BLOCK_ID.putIfAbsent(name, data.idMeta & 65520);
                  }
               }

               CompoundTag newStateTag = getStateTagFromString(data.newStateString);
               if (newStateTag != null) {
                  addIdMetaToBlockState(data.idMeta, newStateTag, data.oldStateStrings);
               }
            } catch (Exception e) {
               Litematica.LOGGER
                  .warn(
                     "addEntry(): Exception while adding blockstate conversion map entry for ID '{}' (fixed state: '{}')", data.idMeta, data.newStateString, e
                  );
            }
         }

         initialized = true;
      }
   }

   @Nullable
   public static BlockState get_1_13_2_StateForIdMeta(int idMeta) {
      return (BlockState)ID_META_TO_BLOCKSTATE.get(idMeta);
   }

   public static CompoundTag get_1_13_2_StateTagFor_1_12_Tag(CompoundTag oldStateTag) {
      CompoundTag tag = OLD_STATE_TO_NEW_STATE.get(oldStateTag);
      return tag != null ? tag : oldStateTag;
   }

   public static CompoundTag get_1_12_StateTagFor_1_13_2_Tag(CompoundTag newStateTag) {
      CompoundTag tag = NEW_STATE_TO_OLD_STATE.get(newStateTag);
      return tag != null ? tag : newStateTag;
   }

   public static int getOldNameToShiftedBlockId(String oldBlockname) {
      return OLD_BLOCK_NAME_TO_SHIFTED_BLOCK_ID.getInt(oldBlockname);
   }

   private static void addOverrides() {
      BlockState air = Blocks.AIR.defaultBlockState();
      BLOCKSTATE_TO_ID_META.put(air, 0);
      ID_META_TO_BLOCKSTATE.put(0, air);
      int idOldLog = 284;
      int idNewLog = 2604;
      ID_META_TO_BLOCKSTATE.put(idOldLog | 0, (BlockState)Blocks.OAK_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Axis.Y));
      ID_META_TO_BLOCKSTATE.put(idOldLog | 1, (BlockState)Blocks.SPRUCE_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Axis.Y));
      ID_META_TO_BLOCKSTATE.put(idOldLog | 2, (BlockState)Blocks.BIRCH_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Axis.Y));
      ID_META_TO_BLOCKSTATE.put(idOldLog | 3, (BlockState)Blocks.JUNGLE_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Axis.Y));
      ID_META_TO_BLOCKSTATE.put(idNewLog | 0, (BlockState)Blocks.ACACIA_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Axis.Y));
      ID_META_TO_BLOCKSTATE.put(idNewLog | 1, (BlockState)Blocks.DARK_OAK_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Axis.Y));
      ID_META_TO_UPDATED_NAME.put(1648, "minecraft:melon");
      ID_META_TO_UPDATED_NAME.put(2304, "minecraft:skeleton_skull");
      ID_META_TO_UPDATED_NAME.put(2305, "minecraft:skeleton_skull");
      ID_META_TO_UPDATED_NAME.put(2306, "minecraft:skeleton_wall_skull");
      ID_META_TO_UPDATED_NAME.put(2307, "minecraft:skeleton_wall_skull");
      ID_META_TO_UPDATED_NAME.put(2308, "minecraft:skeleton_wall_skull");
      ID_META_TO_UPDATED_NAME.put(2309, "minecraft:skeleton_wall_skull");
      ID_META_TO_UPDATED_NAME.put(2312, "minecraft:skeleton_skull");
      ID_META_TO_UPDATED_NAME.put(2313, "minecraft:skeleton_skull");
      ID_META_TO_UPDATED_NAME.put(2314, "minecraft:skeleton_wall_skull");
      ID_META_TO_UPDATED_NAME.put(2315, "minecraft:skeleton_wall_skull");
      ID_META_TO_UPDATED_NAME.put(2316, "minecraft:skeleton_wall_skull");
      ID_META_TO_UPDATED_NAME.put(2317, "minecraft:skeleton_wall_skull");
      ID_META_TO_UPDATED_NAME.put(3664, "minecraft:shulker_box");
      ID_META_TO_UPDATED_NAME.put(3665, "minecraft:shulker_box");
      ID_META_TO_UPDATED_NAME.put(3666, "minecraft:shulker_box");
      ID_META_TO_UPDATED_NAME.put(3667, "minecraft:shulker_box");
      ID_META_TO_UPDATED_NAME.put(3668, "minecraft:shulker_box");
      ID_META_TO_UPDATED_NAME.put(3669, "minecraft:shulker_box");
   }

   private static void clearMaps() {
      OLD_BLOCK_NAME_TO_SHIFTED_BLOCK_ID.clear();
      ID_META_TO_UPDATED_NAME.clear();
      BLOCKSTATE_TO_ID_META.clear();
      ID_META_TO_BLOCKSTATE.clear();
      OLD_NAME_TO_NEW_NAME.clear();
      NEW_NAME_TO_OLD_NAME.clear();
      OLD_STATE_TO_NEW_STATE.clear();
      NEW_STATE_TO_OLD_STATE.clear();
   }

   private static void addIdMetaToBlockState(int idMeta, CompoundTag newStateTag, String... oldStateStrings) {
      try {
         String newName = newStateTag.getString("Name");
         String overriddenName = (String)ID_META_TO_UPDATED_NAME.get(idMeta);
         if (overriddenName != null) {
            newName = overriddenName;
            newStateTag.putString("Name", newName);
         }

         HolderGetter<Block> lookup = BuiltInRegistries.BLOCK.asLookup();
         BlockState state = NbtUtils.readBlockState(lookup, newStateTag);
         ID_META_TO_BLOCKSTATE.putIfAbsent(idMeta, state);
         BLOCKSTATE_TO_ID_META.putIfAbsent(state, idMeta);
         if (oldStateStrings.length > 0) {
            CompoundTag oldStateTag = getStateTagFromString(oldStateStrings[0]);
            String oldName = oldStateTag.getString("Name");
            if (overriddenName == null) {
               newName = updateBlockName(newName, Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue());
               newStateTag.putString("Name", newName);
            }

            if (!oldName.equals(newName)) {
               OLD_NAME_TO_NEW_NAME.putIfAbsent(oldName, newName);
               NEW_NAME_TO_OLD_NAME.putIfAbsent(newName, oldName);
            }

            addOldStateToNewState(newStateTag, oldStateStrings);
         }
      } catch (Exception e) {
         Litematica.LOGGER.warn("addIdMetaToBlockState(): Exception while adding blockstate conversion map entry for ID '{}'", idMeta, e);
      }
   }

   private static void addOldStateToNewState(CompoundTag newStateTagIn, String... oldStateStrings) {
      try {
         if (oldStateStrings.length == 1) {
            CompoundTag oldStateTag = getStateTagFromString(oldStateStrings[0]);
            if (oldStateTag != null) {
               OLD_STATE_TO_NEW_STATE.putIfAbsent(oldStateTag, newStateTagIn);
               NEW_STATE_TO_OLD_STATE.putIfAbsent(newStateTagIn, oldStateTag);
            }
         } else if (oldStateStrings.length > 1) {
            CompoundTag oldStateTag = getStateTagFromString(oldStateStrings[0]);
            if (oldStateTag != null && newStateTagIn.getAllKeys().equals(oldStateTag.getAllKeys())) {
               String oldBlockName = oldStateTag.getString("Name");
               String newBlockName = OLD_NAME_TO_NEW_NAME.get(oldBlockName);
               if (newBlockName != null && !newBlockName.equals(oldBlockName)) {
                  for (String oldStateString : oldStateStrings) {
                     oldStateTag = getStateTagFromString(oldStateString);
                     if (oldStateTag != null) {
                        CompoundTag newTag = oldStateTag.copy();
                        newTag.putString("Name", newBlockName);
                        OLD_STATE_TO_NEW_STATE.putIfAbsent(oldStateTag, newTag);
                        NEW_STATE_TO_OLD_STATE.putIfAbsent(newTag, oldStateTag);
                     }
                  }
               }
            }
         }
      } catch (Exception e) {
         Litematica.LOGGER
            .warn("addOldStateToNewState(): Exception while adding new blockstate to old blockstate conversion map entry for '{}'", newStateTagIn, e);
      }
   }

   public static CompoundTag getStateTagFromString(String str) {
      try {
         return TagParser.parseTag(str.replace('\'', '"'));
      } catch (Exception e) {
         return null;
      }
   }

   public static String updateBlockName(String oldName, int oldVersion) {
      StringTag tagStr = StringTag.valueOf(oldName);

      try {
         return ((Tag)DataFixers.getDataFixer()
               .update(References.BLOCK_NAME, new Dynamic(NbtOps.INSTANCE, tagStr), oldVersion, LitematicaSchematic.MINECRAFT_DATA_VERSION)
               .getValue())
            .getAsString();
      } catch (Exception e) {
         Litematica.LOGGER.warn("updateBlockName: failed to update Block Name [{}], preserving original state (data may become lost)", oldName);
         return oldName;
      }
   }

   public static CompoundTag updateBlockStates(CompoundTag oldBlockState, int oldVersion) {
      String oldName = oldBlockState.getString("Name");
      String blockName = updateBlockName(oldName, oldVersion);
      if (!oldName.equalsIgnoreCase(blockName)) {
         oldBlockState.putString("Name", blockName);
      }

      try {
         return (CompoundTag)DataFixers.getDataFixer()
            .update(References.BLOCK_STATE, new Dynamic(NbtOps.INSTANCE, oldBlockState), oldVersion, LitematicaSchematic.MINECRAFT_DATA_VERSION)
            .getValue();
      } catch (Exception e) {
         Litematica.LOGGER
            .warn(
               "updateBlockStates: failed to update Block State [{}], preserving original state (data may become lost)",
               oldBlockState.contains("Name") ? oldBlockState.getString("Name") : "?"
            );
         return oldBlockState;
      }
   }

   public static CompoundTag updateBlockEntity(CompoundTag oldBlockEntity, int oldVersion) {
      try {
         return (CompoundTag)DataFixers.getDataFixer()
            .update(References.BLOCK_ENTITY, new Dynamic(NbtOps.INSTANCE, oldBlockEntity), oldVersion, LitematicaSchematic.MINECRAFT_DATA_VERSION)
            .getValue();
      } catch (Exception e) {
         BlockPos pos = fi.dy.masa.malilib.util.nbt.NbtUtils.readBlockPos(oldBlockEntity);
         Litematica.LOGGER
            .warn(
               "updateBlockEntity: failed to update Block Entity [{}] at [{}], preserving original state (data may become lost)",
               oldBlockEntity.contains("id") ? oldBlockEntity.getString("id") : "?",
               pos != null ? pos.toShortString() : "?"
            );
         return oldBlockEntity;
      }
   }

   public static CompoundTag updateEntity(CompoundTag oldEntity, int oldVersion) {
      try {
         return (CompoundTag)DataFixers.getDataFixer()
            .update(References.ENTITY, new Dynamic(NbtOps.INSTANCE, oldEntity), oldVersion, LitematicaSchematic.MINECRAFT_DATA_VERSION)
            .getValue();
      } catch (Exception e) {
         Litematica.LOGGER
            .warn(
               "updateEntity: failed to update Entity [{}], preserving original state (data may become lost)",
               oldEntity.contains("id") ? oldEntity.getString("id") : "?"
            );
         return oldEntity;
      }
   }

   public static CompoundTag checkForIdTag(CompoundTag tags) {
      if (tags.contains("id")) {
         return tags;
      }

      if (tags.contains("Id")) {
         tags.putString("id", tags.getString("Id"));
         return tags;
      }

      if (tags.contains("Bees") || tags.contains("bees")) {
         tags.putString("id", "minecraft:beehive");
      } else if (tags.contains("TransferCooldown") && tags.contains("Items")) {
         tags.putString("id", "minecraft:hopper");
      } else if (tags.contains("SkullOwner")) {
         tags.putString("id", "minecraft:skull");
      } else if (tags.contains("Patterns") || tags.contains("patterns")) {
         tags.putString("id", "minecraft:banner");
      } else if (tags.contains("Sherds") || tags.contains("sherds")) {
         tags.putString("id", "minecraft:decorated_pot");
      } else if (tags.contains("last_interacted_slot") && tags.contains("Items")) {
         tags.putString("id", "minecraft:chiseled_bookshelf");
      } else if (tags.contains("CookTime") && tags.contains("Items")) {
         tags.putString("id", "minecraft:furnace");
      } else if (tags.contains("RecordItem")) {
         tags.putString("id", "minecraft:jukebox");
      } else if (tags.contains("Book") || tags.contains("book")) {
         tags.putString("id", "minecraft:lectern");
      } else if (tags.contains("front_text")) {
         tags.putString("id", "minecraft:sign");
      } else if (!tags.contains("BrewTime") && !tags.contains("Fuel")) {
         if ((!tags.contains("LootTable") || !tags.contains("LootTableSeed")) && !tags.contains("hit_direction") && !tags.contains("item")) {
            if (tags.contains("SpawnData") || tags.contains("SpawnPotentials")) {
               tags.putString("id", "minecraft:spawner");
            } else if (tags.contains("normal_config")) {
               tags.putString("id", "minecraft:trial_spawner");
            } else if (tags.contains("shared_data")) {
               tags.putString("id", "minecraft:vault");
            } else if (tags.contains("pool") && tags.contains("final_state") && tags.contains("placement_priority")) {
               tags.putString("id", "minecraft:jigsaw");
            } else if (tags.contains("author") && tags.contains("metadata") && tags.contains("showboundingbox")) {
               tags.putString("id", "minecraft:structure_block");
            } else if (tags.contains("ExactTeleport") && tags.contains("Age")) {
               tags.putString("id", "minecraft:end_gateway");
            } else if (tags.contains("Items")) {
               tags.putString("id", "minecraft:chest");
            } else if (tags.contains("last_vibration_frequency") || tags.contains("listener")) {
               tags.putString("id", "minecraft:sculk_sensor");
            } else if (tags.contains("warning_level") || tags.contains("listener")) {
               tags.putString("id", "minecraft:sculk_shrieker");
            } else if (tags.contains("OutputSignal")) {
               tags.putString("id", "minecraft:comparator");
            } else if (tags.contains("facing") || tags.contains("extending")) {
               tags.putString("id", "minecraft:piston");
            } else if (tags.contains("x") && tags.contains("y") && tags.contains("z")) {
               tags.putString("id", "minecraft:piston");
            }
         } else {
            tags.putString("id", "minecraft:suspicious_sand");
         }
      } else {
         tags.putString("id", "minecraft:brewing_stand");
      }

      if (tags.contains("Items")) {
         ListTag items = fixItemsTag(tags.getList("Items", 10));
         tags.put("Items", items);
      }

      return tags;
   }

   private static ListTag fixItemsTag(ListTag items) {
      ListTag newList = new ListTag();

      for (int i = 0; i < items.size(); i++) {
         CompoundTag itemEntry = fixItemTypesFrom1_21_2(items.getCompound(i));
         if (itemEntry.contains("tag")) {
            CompoundTag tag = null;

            try {
               tag = itemEntry.getCompound("tag");
            } catch (Exception var7) {
            }

            if (tag == null) {
               itemEntry.remove("tag");
            } else {
               if (tag.contains("BlockEntityTag", 10)) {
                  CompoundTag entityEntry = tag.getCompound("BlockEntityTag");
                  if (entityEntry.contains("Items", 9)) {
                     ListTag nestedItems = fixItemsTag(entityEntry.getList("Items", 10));
                     entityEntry.put("Items", nestedItems);
                  }

                  tag.put("BlockEntityTag", entityEntry);
               }

               itemEntry.put("tag", tag);
            }
         }

         newList.add(itemEntry);
      }

      return newList;
   }

   private static CompoundTag fixItemTypesFrom1_21_2(CompoundTag nbt) {
      if (!nbt.contains("id")) {
         return nbt;
      }

      String id = nbt.getString("id");
      ResourceLocation newId = null;
      switch (id) {
         case "minecraft:pale_oak_boat":
            newId = ResourceLocation.withDefaultNamespace("oak_boat");
            break;
         case "minecraft:pale_oak_chest_boat":
            newId = ResourceLocation.withDefaultNamespace("oak_chest_boat");
      }

      if (newId != null) {
         nbt.putString("id", newId.toString());
      }

      return nbt;
   }

   public static CompoundTag fixEntityTypesFrom1_21_2(CompoundTag nbt) {
      if (!nbt.contains("id")) {
         return nbt;
      }

      if (nbt.contains("Items")) {
         ListTag items = fixItemsTag(nbt.getList("Items", 10));
         nbt.put("Items", items);
      }

      String id = nbt.getString("id");
      ResourceLocation newId = null;
      Type type = null;
      boolean boatFix = false;
      switch (id) {
         case "minecraft:oak_boat":
         case "minecraft:pale_oak_boat":
            newId = ResourceLocation.withDefaultNamespace("boat");
            type = Type.OAK;
            boatFix = true;
            break;
         case "minecraft:spruce_boat":
            newId = ResourceLocation.withDefaultNamespace("boat");
            type = Type.SPRUCE;
            boatFix = true;
            break;
         case "minecraft:birch_boat":
            newId = ResourceLocation.withDefaultNamespace("boat");
            type = Type.BIRCH;
            boatFix = true;
            break;
         case "minecraft:jungle_boat":
            newId = ResourceLocation.withDefaultNamespace("boat");
            type = Type.JUNGLE;
            boatFix = true;
            break;
         case "minecraft:acacia_boat":
            newId = ResourceLocation.withDefaultNamespace("boat");
            type = Type.ACACIA;
            boatFix = true;
            break;
         case "minecraft:cherry_boat":
            newId = ResourceLocation.withDefaultNamespace("boat");
            type = Type.CHERRY;
            boatFix = true;
            break;
         case "minecraft:dark_oak_boat":
            newId = ResourceLocation.withDefaultNamespace("boat");
            type = Type.DARK_OAK;
            boatFix = true;
            break;
         case "minecraft:mangrove_boat":
            newId = ResourceLocation.withDefaultNamespace("boat");
            type = Type.MANGROVE;
            boatFix = true;
            break;
         case "minecraft:bamboo_raft":
            newId = ResourceLocation.withDefaultNamespace("boat");
            type = Type.BAMBOO;
            boatFix = true;
            break;
         case "minecraft:oak_chest_boat":
         case "minecraft:pale_oak_chest_boat":
            newId = ResourceLocation.withDefaultNamespace("chest_boat");
            type = Type.OAK;
            boatFix = true;
            break;
         case "minecraft:spruce_chest_boat":
            newId = ResourceLocation.withDefaultNamespace("chest_boat");
            type = Type.SPRUCE;
            boatFix = true;
            break;
         case "minecraft:birch_chest_boat":
            newId = ResourceLocation.withDefaultNamespace("chest_boat");
            type = Type.BIRCH;
            boatFix = true;
            break;
         case "minecraft:jungle_chest_boat":
            newId = ResourceLocation.withDefaultNamespace("chest_boat");
            type = Type.JUNGLE;
            boatFix = true;
            break;
         case "minecraft:acacia_chest_boat":
            newId = ResourceLocation.withDefaultNamespace("chest_boat");
            type = Type.ACACIA;
            boatFix = true;
            break;
         case "minecraft:cherry_chest_boat":
            newId = ResourceLocation.withDefaultNamespace("chest_boat");
            type = Type.CHERRY;
            boatFix = true;
            break;
         case "minecraft:dark_oak_chest_boat":
            newId = ResourceLocation.withDefaultNamespace("chest_boat");
            type = Type.DARK_OAK;
            boatFix = true;
            break;
         case "minecraft:mangrove_chest_boat":
            newId = ResourceLocation.withDefaultNamespace("chest_boat");
            type = Type.MANGROVE;
            boatFix = true;
            break;
         case "minecraft:bamboo_chest_raft":
            newId = ResourceLocation.withDefaultNamespace("chest_boat");
            type = Type.BAMBOO;
            boatFix = true;
            break;
         default:
            if (id.contains("_chest_boat")) {
               newId = ResourceLocation.withDefaultNamespace("chest_boat");
               type = Type.OAK;
               boatFix = true;
            } else if (id.contains("_boat")) {
               newId = ResourceLocation.withDefaultNamespace("boat");
               type = Type.OAK;
               boatFix = true;
            }
      }

      if (newId != null) {
         nbt.putString("id", newId.toString());
      }

      if (boatFix) {
         nbt.putString("Type", type.getSerializedName());
      }

      return nbt;
   }

   private static class ConversionData {
      private final int idMeta;
      private final String newStateString;
      private final String[] oldStateStrings;

      private ConversionData(int idMeta, String newStateString, String[] oldStateStrings) {
         this.idMeta = idMeta;
         this.newStateString = newStateString;
         this.oldStateStrings = oldStateStrings;
      }
   }
}
