package com.sk89q.worldedit.fabric;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import com.sk89q.worldedit.fabric.internal.NBTConverter;
import com.sk89q.worldedit.world.DataFixer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.class_1208;
import net.minecraft.class_1767;
import net.minecraft.class_2350;
import net.minecraft.class_2487;
import net.minecraft.class_2494;
import net.minecraft.class_2499;
import net.minecraft.class_2509;
import net.minecraft.class_2519;
import net.minecraft.class_2520;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3518;
import net.minecraft.class_3551;
import net.minecraft.class_5250;
import net.minecraft.class_2561.class_2562;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.enginehub.linbus.tree.LinCompoundTag;

class FabricDataFixer implements DataFixer {
   private static final class_2509 OPS_NBT = class_2509.field_11560;
   private static final int LEGACY_VERSION = 1343;
   private static int DATA_VERSION;
   private static FabricDataFixer INSTANCE;
   private final Map<FabricDataFixer.LegacyType, List<FabricDataFixer.DataConverter>> converters = new EnumMap<>(FabricDataFixer.LegacyType.class);
   private final Map<FabricDataFixer.LegacyType, List<FabricDataFixer.DataInspector>> inspectors = new EnumMap<>(FabricDataFixer.LegacyType.class);
   private final com.mojang.datafixers.DataFixer fixer;
   private static final Map<String, FabricDataFixer.LegacyType> DFU_TO_LEGACY = new HashMap<>();
   private static final Map<String, class_2960> OLD_ID_TO_KEY_MAP = new HashMap<>();

   @Override
   public <T> T fixUp(DataFixer.FixType<T> type, T original, int srcVer) {
      if (type == DataFixer.FixTypes.CHUNK) {
         return (T)this.fixChunk((LinCompoundTag)original, srcVer);
      } else if (type == DataFixer.FixTypes.BLOCK_ENTITY) {
         return (T)this.fixBlockEntity((LinCompoundTag)original, srcVer);
      } else if (type == DataFixer.FixTypes.ENTITY) {
         return (T)this.fixEntity((LinCompoundTag)original, srcVer);
      } else if (type == DataFixer.FixTypes.BLOCK_STATE) {
         return (T)this.fixBlockState((String)original, srcVer);
      } else if (type == DataFixer.FixTypes.ITEM_TYPE) {
         return (T)this.fixItemType((String)original, srcVer);
      } else {
         return (T)(type == DataFixer.FixTypes.BIOME ? this.fixBiome((String)original, srcVer) : original);
      }
   }

   private static LinCompoundTag applyAsNbt(LinCompoundTag original, Function<class_2487, class_2487> function) {
      class_2487 originalNative = NBTConverter.toNative(original);
      class_2487 fixedNative = function.apply(originalNative);
      return NBTConverter.fromNative(fixedNative);
   }

   private LinCompoundTag fixChunk(LinCompoundTag originalChunk, int srcVer) {
      return applyAsNbt(originalChunk, tag -> convert(class_1208.field_5726, tag, srcVer));
   }

   private LinCompoundTag fixBlockEntity(LinCompoundTag origTileEnt, int srcVer) {
      return applyAsNbt(origTileEnt, tag -> convert(class_1208.field_5727, tag, srcVer));
   }

   private LinCompoundTag fixEntity(LinCompoundTag origEnt, int srcVer) {
      return applyAsNbt(origEnt, tag -> convert(class_1208.field_5729, tag, srcVer));
   }

   private String fixBlockState(String blockState, int srcVer) {
      class_2487 stateNBT = stateToNBT(blockState);
      Dynamic<class_2520> dynamic = new Dynamic(OPS_NBT, stateNBT);
      class_2487 fixed = (class_2487)INSTANCE.fixer.update(class_1208.field_5720, dynamic, srcVer, DATA_VERSION).getValue();
      return this.nbtToState(fixed);
   }

   private String nbtToState(class_2487 tagCompound) {
      StringBuilder sb = new StringBuilder();
      sb.append(tagCompound.method_10558("Name"));
      if (tagCompound.method_10573("Properties", 10)) {
         sb.append('[');
         class_2487 props = tagCompound.method_10562("Properties");
         sb.append(props.method_10541().stream().map(k -> k + "=" + props.method_10558(k).replace("\"", "")).collect(Collectors.joining(",")));
         sb.append(']');
      }

      return sb.toString();
   }

   private static class_2487 stateToNBT(String blockState) {
      int propIdx = blockState.indexOf(91);
      class_2487 tag = new class_2487();
      if (propIdx < 0) {
         tag.method_10582("Name", blockState);
      } else {
         tag.method_10582("Name", blockState.substring(0, propIdx));
         class_2487 propTag = new class_2487();
         String props = blockState.substring(propIdx + 1, blockState.length() - 1);
         String[] propArr = props.split(",");

         for (String pair : propArr) {
            String[] split = pair.split("=");
            propTag.method_10582(split[0], split[1]);
         }

         tag.method_10566("Properties", propTag);
      }

      return tag;
   }

   private String fixBiome(String key, int srcVer) {
      return fixName(key, srcVer, class_1208.field_5728);
   }

   private String fixItemType(String key, int srcVer) {
      return fixName(key, srcVer, class_1208.field_5713);
   }

   private static String fixName(String key, int srcVer, TypeReference type) {
      return INSTANCE.fixer.update(type, new Dynamic(OPS_NBT, class_2519.method_23256(key)), srcVer, DATA_VERSION).asString().result().orElse(key);
   }

   FabricDataFixer(int dataVersion) {
      DATA_VERSION = dataVersion;
      INSTANCE = this;
      this.registerConverters();
      this.registerInspectors();
      this.fixer = new FabricDataFixer.WrappedDataFixer(class_3551.method_15450());
   }

   public static class_2487 convert(FabricDataFixer.LegacyType type, class_2487 cmp) {
      return convert(type.getDFUType(), cmp);
   }

   public static class_2487 convert(FabricDataFixer.LegacyType type, class_2487 cmp, int sourceVer) {
      return convert(type.getDFUType(), cmp, sourceVer);
   }

   public static class_2487 convert(FabricDataFixer.LegacyType type, class_2487 cmp, int sourceVer, int targetVer) {
      return convert(type.getDFUType(), cmp, sourceVer, targetVer);
   }

   public static class_2487 convert(TypeReference type, class_2487 cmp) {
      int i = cmp.method_10573("DataVersion", 99) ? cmp.method_10550("DataVersion") : -1;
      return convert(type, cmp, i);
   }

   public static class_2487 convert(TypeReference type, class_2487 cmp, int sourceVer) {
      return convert(type, cmp, sourceVer, DATA_VERSION);
   }

   public static class_2487 convert(TypeReference type, class_2487 cmp, int sourceVer, int targetVer) {
      return sourceVer >= targetVer ? cmp : (class_2487)INSTANCE.fixer.update(type, new Dynamic(OPS_NBT, cmp), sourceVer, targetVer).getValue();
   }

   private void registerInspector(FabricDataFixer.LegacyType type, FabricDataFixer.DataInspector inspector) {
      this.inspectors.computeIfAbsent(type, k -> new ArrayList<>()).add(inspector);
   }

   private void registerConverter(FabricDataFixer.LegacyType type, FabricDataFixer.DataConverter converter) {
      int version = converter.getDataVersion();
      List<FabricDataFixer.DataConverter> list = this.converters.computeIfAbsent(type, k -> new ArrayList<>());
      if (!list.isEmpty() && list.get(list.size() - 1).getDataVersion() > version) {
         for (int j = 0; j < list.size(); j++) {
            if (list.get(j).getDataVersion() > version) {
               list.add(j, converter);
               break;
            }
         }
      } else {
         list.add(converter);
      }
   }

   private void registerInspectors() {
      this.registerEntityItemList("EntityHorseDonkey", "SaddleItem", "Items");
      this.registerEntityItemList("EntityHorseMule", "Items");
      this.registerEntityItemList("EntityMinecartChest", "Items");
      this.registerEntityItemList("EntityMinecartHopper", "Items");
      this.registerEntityItemList("EntityVillager", "Inventory");
      this.registerEntityItemListEquipment("EntityArmorStand");
      this.registerEntityItemListEquipment("EntityBat");
      this.registerEntityItemListEquipment("EntityBlaze");
      this.registerEntityItemListEquipment("EntityCaveSpider");
      this.registerEntityItemListEquipment("EntityChicken");
      this.registerEntityItemListEquipment("EntityCow");
      this.registerEntityItemListEquipment("EntityCreeper");
      this.registerEntityItemListEquipment("EntityEnderDragon");
      this.registerEntityItemListEquipment("EntityEnderman");
      this.registerEntityItemListEquipment("EntityEndermite");
      this.registerEntityItemListEquipment("EntityEvoker");
      this.registerEntityItemListEquipment("EntityGhast");
      this.registerEntityItemListEquipment("EntityGiantZombie");
      this.registerEntityItemListEquipment("EntityGuardian");
      this.registerEntityItemListEquipment("EntityGuardianElder");
      this.registerEntityItemListEquipment("EntityHorse");
      this.registerEntityItemListEquipment("EntityHorseDonkey");
      this.registerEntityItemListEquipment("EntityHorseMule");
      this.registerEntityItemListEquipment("EntityHorseSkeleton");
      this.registerEntityItemListEquipment("EntityHorseZombie");
      this.registerEntityItemListEquipment("EntityIronGolem");
      this.registerEntityItemListEquipment("EntityMagmaCube");
      this.registerEntityItemListEquipment("EntityMushroomCow");
      this.registerEntityItemListEquipment("EntityOcelot");
      this.registerEntityItemListEquipment("EntityPig");
      this.registerEntityItemListEquipment("EntityPigZombie");
      this.registerEntityItemListEquipment("EntityRabbit");
      this.registerEntityItemListEquipment("EntitySheep");
      this.registerEntityItemListEquipment("EntityShulker");
      this.registerEntityItemListEquipment("EntitySilverfish");
      this.registerEntityItemListEquipment("EntitySkeleton");
      this.registerEntityItemListEquipment("EntitySkeletonStray");
      this.registerEntityItemListEquipment("EntitySkeletonWither");
      this.registerEntityItemListEquipment("EntitySlime");
      this.registerEntityItemListEquipment("EntitySnowman");
      this.registerEntityItemListEquipment("EntitySpider");
      this.registerEntityItemListEquipment("EntitySquid");
      this.registerEntityItemListEquipment("EntityVex");
      this.registerEntityItemListEquipment("EntityVillager");
      this.registerEntityItemListEquipment("EntityVindicator");
      this.registerEntityItemListEquipment("EntityWitch");
      this.registerEntityItemListEquipment("EntityWither");
      this.registerEntityItemListEquipment("EntityWolf");
      this.registerEntityItemListEquipment("EntityZombie");
      this.registerEntityItemListEquipment("EntityZombieHusk");
      this.registerEntityItemListEquipment("EntityZombieVillager");
      this.registerEntityItemSingle("EntityFireworks", "FireworksItem");
      this.registerEntityItemSingle("EntityHorse", "ArmorItem");
      this.registerEntityItemSingle("EntityHorse", "SaddleItem");
      this.registerEntityItemSingle("EntityHorseMule", "SaddleItem");
      this.registerEntityItemSingle("EntityHorseSkeleton", "SaddleItem");
      this.registerEntityItemSingle("EntityHorseZombie", "SaddleItem");
      this.registerEntityItemSingle("EntityItem", "Item");
      this.registerEntityItemSingle("EntityItemFrame", "Item");
      this.registerEntityItemSingle("EntityPotion", "Potion");
      this.registerInspector(FabricDataFixer.LegacyType.BLOCK_ENTITY, new FabricDataFixer.DataInspectorItem("TileEntityRecordPlayer", "RecordItem"));
      this.registerInspector(FabricDataFixer.LegacyType.BLOCK_ENTITY, new FabricDataFixer.DataInspectorItemList("TileEntityBrewingStand", "Items"));
      this.registerInspector(FabricDataFixer.LegacyType.BLOCK_ENTITY, new FabricDataFixer.DataInspectorItemList("TileEntityChest", "Items"));
      this.registerInspector(FabricDataFixer.LegacyType.BLOCK_ENTITY, new FabricDataFixer.DataInspectorItemList("TileEntityDispenser", "Items"));
      this.registerInspector(FabricDataFixer.LegacyType.BLOCK_ENTITY, new FabricDataFixer.DataInspectorItemList("TileEntityDropper", "Items"));
      this.registerInspector(FabricDataFixer.LegacyType.BLOCK_ENTITY, new FabricDataFixer.DataInspectorItemList("TileEntityFurnace", "Items"));
      this.registerInspector(FabricDataFixer.LegacyType.BLOCK_ENTITY, new FabricDataFixer.DataInspectorItemList("TileEntityHopper", "Items"));
      this.registerInspector(FabricDataFixer.LegacyType.BLOCK_ENTITY, new FabricDataFixer.DataInspectorItemList("TileEntityShulkerBox", "Items"));
      this.registerInspector(FabricDataFixer.LegacyType.BLOCK_ENTITY, new FabricDataFixer.DataInspectorMobSpawnerMobs());
      this.registerInspector(FabricDataFixer.LegacyType.CHUNK, new FabricDataFixer.DataInspectorChunks());
      this.registerInspector(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataInspectorCommandBlock());
      this.registerInspector(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataInspectorEntityPassengers());
      this.registerInspector(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataInspectorMobSpawnerMinecart());
      this.registerInspector(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataInspectorVillagers());
      this.registerInspector(FabricDataFixer.LegacyType.ITEM_INSTANCE, new FabricDataFixer.DataInspectorBlockEntity());
      this.registerInspector(FabricDataFixer.LegacyType.ITEM_INSTANCE, new FabricDataFixer.DataInspectorEntity());
      this.registerInspector(FabricDataFixer.LegacyType.LEVEL, new FabricDataFixer.DataInspectorLevelPlayer());
      this.registerInspector(FabricDataFixer.LegacyType.PLAYER, new FabricDataFixer.DataInspectorPlayer());
      this.registerInspector(FabricDataFixer.LegacyType.PLAYER, new FabricDataFixer.DataInspectorPlayerVehicle());
      this.registerInspector(FabricDataFixer.LegacyType.STRUCTURE, new FabricDataFixer.DataInspectorStructure());
   }

   private void registerConverters() {
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterEquipment());
      this.registerConverter(FabricDataFixer.LegacyType.BLOCK_ENTITY, new FabricDataFixer.DataConverterSignText());
      this.registerConverter(FabricDataFixer.LegacyType.ITEM_INSTANCE, new FabricDataFixer.DataConverterMaterialId());
      this.registerConverter(FabricDataFixer.LegacyType.ITEM_INSTANCE, new FabricDataFixer.DataConverterPotionId());
      this.registerConverter(FabricDataFixer.LegacyType.ITEM_INSTANCE, new FabricDataFixer.DataConverterSpawnEgg());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterMinecart());
      this.registerConverter(FabricDataFixer.LegacyType.BLOCK_ENTITY, new FabricDataFixer.DataConverterMobSpawner());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterUUID());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterHealth());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterSaddle());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterHanging());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterDropChances());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterRiding());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterArmorStand());
      this.registerConverter(FabricDataFixer.LegacyType.ITEM_INSTANCE, new FabricDataFixer.DataConverterBook());
      this.registerConverter(FabricDataFixer.LegacyType.ITEM_INSTANCE, new FabricDataFixer.DataConverterCookedFish());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterZombie());
      this.registerConverter(FabricDataFixer.LegacyType.OPTIONS, new FabricDataFixer.DataConverterVBO());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterGuardian());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterSkeleton());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterZombieType());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterHorse());
      this.registerConverter(FabricDataFixer.LegacyType.BLOCK_ENTITY, new FabricDataFixer.DataConverterTileEntity());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterEntity());
      this.registerConverter(FabricDataFixer.LegacyType.ITEM_INSTANCE, new FabricDataFixer.DataConverterBanner());
      this.registerConverter(FabricDataFixer.LegacyType.ITEM_INSTANCE, new FabricDataFixer.DataConverterPotionWater());
      this.registerConverter(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataConverterShulker());
      this.registerConverter(FabricDataFixer.LegacyType.ITEM_INSTANCE, new FabricDataFixer.DataConverterShulkerBoxItem());
      this.registerConverter(FabricDataFixer.LegacyType.BLOCK_ENTITY, new FabricDataFixer.DataConverterShulkerBoxBlock());
      this.registerConverter(FabricDataFixer.LegacyType.OPTIONS, new FabricDataFixer.DataConverterLang());
      this.registerConverter(FabricDataFixer.LegacyType.ITEM_INSTANCE, new FabricDataFixer.DataConverterTotem());
      this.registerConverter(FabricDataFixer.LegacyType.CHUNK, new FabricDataFixer.DataConverterBedBlock());
      this.registerConverter(FabricDataFixer.LegacyType.ITEM_INSTANCE, new FabricDataFixer.DataConverterBedItem());
   }

   private void registerEntityItemList(String type, String... keys) {
      this.registerInspector(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataInspectorItemList(type, keys));
   }

   private void registerEntityItemSingle(String type, String key) {
      this.registerInspector(FabricDataFixer.LegacyType.ENTITY, new FabricDataFixer.DataInspectorItem(type, key));
   }

   private void registerEntityItemListEquipment(String type) {
      this.registerEntityItemList(type, "ArmorItems", "HandItems");
   }

   private static class_2960 getKey(String type) {
      class_2960 key = OLD_ID_TO_KEY_MAP.get(type);
      if (key == null) {
         throw new IllegalArgumentException("Unknown mapping for " + type);
      } else {
         return key;
      }
   }

   private static void convertCompound(FabricDataFixer.LegacyType type, class_2487 cmp, String key, int sourceVer, int targetVer) {
      cmp.method_10566(key, convert(type, cmp.method_10562(key), sourceVer, targetVer));
   }

   private static void convertItem(class_2487 nbttagcompound, String key, int sourceVer, int targetVer) {
      if (nbttagcompound.method_10573(key, 10)) {
         convertCompound(FabricDataFixer.LegacyType.ITEM_INSTANCE, nbttagcompound, key, sourceVer, targetVer);
      }
   }

   private static void convertItems(class_2487 nbttagcompound, String key, int sourceVer, int targetVer) {
      if (nbttagcompound.method_10573(key, 9)) {
         class_2499 nbttaglist = nbttagcompound.method_10554(key, 10);

         for (int j = 0; j < nbttaglist.size(); j++) {
            nbttaglist.method_10531(j, convert(FabricDataFixer.LegacyType.ITEM_INSTANCE, nbttaglist.method_10602(j), sourceVer, targetVer));
         }
      }
   }

   static {
      Map<String, class_2960> map = OLD_ID_TO_KEY_MAP;
      map.put("EntityItem", class_2960.method_60654("item"));
      map.put("EntityExperienceOrb", class_2960.method_60654("xp_orb"));
      map.put("EntityAreaEffectCloud", class_2960.method_60654("area_effect_cloud"));
      map.put("EntityGuardianElder", class_2960.method_60654("elder_guardian"));
      map.put("EntitySkeletonWither", class_2960.method_60654("wither_skeleton"));
      map.put("EntitySkeletonStray", class_2960.method_60654("stray"));
      map.put("EntityEgg", class_2960.method_60654("egg"));
      map.put("EntityLeash", class_2960.method_60654("leash_knot"));
      map.put("EntityPainting", class_2960.method_60654("painting"));
      map.put("EntityTippedArrow", class_2960.method_60654("arrow"));
      map.put("EntitySnowball", class_2960.method_60654("snowball"));
      map.put("EntityLargeFireball", class_2960.method_60654("fireball"));
      map.put("EntitySmallFireball", class_2960.method_60654("small_fireball"));
      map.put("EntityEnderPearl", class_2960.method_60654("ender_pearl"));
      map.put("EntityEnderSignal", class_2960.method_60654("eye_of_ender_signal"));
      map.put("EntityPotion", class_2960.method_60654("potion"));
      map.put("EntityThrownExpBottle", class_2960.method_60654("xp_bottle"));
      map.put("EntityItemFrame", class_2960.method_60654("item_frame"));
      map.put("EntityWitherSkull", class_2960.method_60654("wither_skull"));
      map.put("EntityTNTPrimed", class_2960.method_60654("tnt"));
      map.put("EntityFallingBlock", class_2960.method_60654("falling_block"));
      map.put("EntityFireworks", class_2960.method_60654("fireworks_rocket"));
      map.put("EntityZombieHusk", class_2960.method_60654("husk"));
      map.put("EntitySpectralArrow", class_2960.method_60654("spectral_arrow"));
      map.put("EntityShulkerBullet", class_2960.method_60654("shulker_bullet"));
      map.put("EntityDragonFireball", class_2960.method_60654("dragon_fireball"));
      map.put("EntityZombieVillager", class_2960.method_60654("zombie_villager"));
      map.put("EntityHorseSkeleton", class_2960.method_60654("skeleton_horse"));
      map.put("EntityHorseZombie", class_2960.method_60654("zombie_horse"));
      map.put("EntityArmorStand", class_2960.method_60654("armor_stand"));
      map.put("EntityHorseDonkey", class_2960.method_60654("donkey"));
      map.put("EntityHorseMule", class_2960.method_60654("mule"));
      map.put("EntityEvokerFangs", class_2960.method_60654("evocation_fangs"));
      map.put("EntityEvoker", class_2960.method_60654("evocation_illager"));
      map.put("EntityVex", class_2960.method_60654("vex"));
      map.put("EntityVindicator", class_2960.method_60654("vindication_illager"));
      map.put("EntityIllagerIllusioner", class_2960.method_60654("illusion_illager"));
      map.put("EntityMinecartCommandBlock", class_2960.method_60654("commandblock_minecart"));
      map.put("EntityBoat", class_2960.method_60654("boat"));
      map.put("EntityMinecartRideable", class_2960.method_60654("minecart"));
      map.put("EntityMinecartChest", class_2960.method_60654("chest_minecart"));
      map.put("EntityMinecartFurnace", class_2960.method_60654("furnace_minecart"));
      map.put("EntityMinecartTNT", class_2960.method_60654("tnt_minecart"));
      map.put("EntityMinecartHopper", class_2960.method_60654("hopper_minecart"));
      map.put("EntityMinecartMobSpawner", class_2960.method_60654("spawner_minecart"));
      map.put("EntityCreeper", class_2960.method_60654("creeper"));
      map.put("EntitySkeleton", class_2960.method_60654("skeleton"));
      map.put("EntitySpider", class_2960.method_60654("spider"));
      map.put("EntityGiantZombie", class_2960.method_60654("giant"));
      map.put("EntityZombie", class_2960.method_60654("zombie"));
      map.put("EntitySlime", class_2960.method_60654("slime"));
      map.put("EntityGhast", class_2960.method_60654("ghast"));
      map.put("EntityPigZombie", class_2960.method_60654("zombie_pigman"));
      map.put("EntityEnderman", class_2960.method_60654("enderman"));
      map.put("EntityCaveSpider", class_2960.method_60654("cave_spider"));
      map.put("EntitySilverfish", class_2960.method_60654("silverfish"));
      map.put("EntityBlaze", class_2960.method_60654("blaze"));
      map.put("EntityMagmaCube", class_2960.method_60654("magma_cube"));
      map.put("EntityEnderDragon", class_2960.method_60654("ender_dragon"));
      map.put("EntityWither", class_2960.method_60654("wither"));
      map.put("EntityBat", class_2960.method_60654("bat"));
      map.put("EntityWitch", class_2960.method_60654("witch"));
      map.put("EntityEndermite", class_2960.method_60654("endermite"));
      map.put("EntityGuardian", class_2960.method_60654("guardian"));
      map.put("EntityShulker", class_2960.method_60654("shulker"));
      map.put("EntityPig", class_2960.method_60654("pig"));
      map.put("EntitySheep", class_2960.method_60654("sheep"));
      map.put("EntityCow", class_2960.method_60654("cow"));
      map.put("EntityChicken", class_2960.method_60654("chicken"));
      map.put("EntitySquid", class_2960.method_60654("squid"));
      map.put("EntityWolf", class_2960.method_60654("wolf"));
      map.put("EntityMushroomCow", class_2960.method_60654("mooshroom"));
      map.put("EntitySnowman", class_2960.method_60654("snowman"));
      map.put("EntityOcelot", class_2960.method_60654("ocelot"));
      map.put("EntityIronGolem", class_2960.method_60654("villager_golem"));
      map.put("EntityHorse", class_2960.method_60654("horse"));
      map.put("EntityRabbit", class_2960.method_60654("rabbit"));
      map.put("EntityPolarBear", class_2960.method_60654("polar_bear"));
      map.put("EntityLlama", class_2960.method_60654("llama"));
      map.put("EntityLlamaSpit", class_2960.method_60654("llama_spit"));
      map.put("EntityParrot", class_2960.method_60654("parrot"));
      map.put("EntityVillager", class_2960.method_60654("villager"));
      map.put("EntityEnderCrystal", class_2960.method_60654("ender_crystal"));
      map.put("TileEntityFurnace", class_2960.method_60654("furnace"));
      map.put("TileEntityChest", class_2960.method_60654("chest"));
      map.put("TileEntityEnderChest", class_2960.method_60654("ender_chest"));
      map.put("TileEntityRecordPlayer", class_2960.method_60654("jukebox"));
      map.put("TileEntityDispenser", class_2960.method_60654("dispenser"));
      map.put("TileEntityDropper", class_2960.method_60654("dropper"));
      map.put("TileEntitySign", class_2960.method_60654("sign"));
      map.put("TileEntityMobSpawner", class_2960.method_60654("mob_spawner"));
      map.put("TileEntityNote", class_2960.method_60654("noteblock"));
      map.put("TileEntityPiston", class_2960.method_60654("piston"));
      map.put("TileEntityBrewingStand", class_2960.method_60654("brewing_stand"));
      map.put("TileEntityEnchantTable", class_2960.method_60654("enchanting_table"));
      map.put("TileEntityEnderPortal", class_2960.method_60654("end_portal"));
      map.put("TileEntityBeacon", class_2960.method_60654("beacon"));
      map.put("TileEntitySkull", class_2960.method_60654("skull"));
      map.put("TileEntityLightDetector", class_2960.method_60654("daylight_detector"));
      map.put("TileEntityHopper", class_2960.method_60654("hopper"));
      map.put("TileEntityComparator", class_2960.method_60654("comparator"));
      map.put("TileEntityFlowerPot", class_2960.method_60654("flower_pot"));
      map.put("TileEntityBanner", class_2960.method_60654("banner"));
      map.put("TileEntityStructure", class_2960.method_60654("structure_block"));
      map.put("TileEntityEndGateway", class_2960.method_60654("end_gateway"));
      map.put("TileEntityCommand", class_2960.method_60654("command_block"));
      map.put("TileEntityShulkerBox", class_2960.method_60654("shulker_box"));
      map.put("TileEntityBed", class_2960.method_60654("bed"));
   }

   public interface DataConverter {
      int getDataVersion();

      class_2487 convert(class_2487 cmp);
   }

   private static class DataConverterArmorStand implements FabricDataFixer.DataConverter {
      DataConverterArmorStand() {
      }

      @Override
      public int getDataVersion() {
         return 147;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("ArmorStand".equals(cmp.method_10558("id")) && cmp.method_10577("Silent") && !cmp.method_10577("Marker")) {
            cmp.method_10551("Silent");
         }

         return cmp;
      }
   }

   private static class DataConverterBanner implements FabricDataFixer.DataConverter {
      DataConverterBanner() {
      }

      @Override
      public int getDataVersion() {
         return 804;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("minecraft:banner".equals(cmp.method_10558("id")) && cmp.method_10573("tag", 10)) {
            class_2487 nbttagcompound1 = cmp.method_10562("tag");
            if (nbttagcompound1.method_10573("BlockEntityTag", 10)) {
               class_2487 nbttagcompound2 = nbttagcompound1.method_10562("BlockEntityTag");
               if (nbttagcompound2.method_10573("Base", 99)) {
                  cmp.method_10575("Damage", (short)(nbttagcompound2.method_10568("Base") & 15));
                  if (nbttagcompound1.method_10573("display", 10)) {
                     class_2487 nbttagcompound3 = nbttagcompound1.method_10562("display");
                     if (nbttagcompound3.method_10573("Lore", 9)) {
                        class_2499 nbttaglist = nbttagcompound3.method_10554("Lore", 8);
                        if (nbttaglist.size() == 1 && "(+NBT)".equals(nbttaglist.method_10608(0))) {
                           return cmp;
                        }
                     }
                  }

                  nbttagcompound2.method_10551("Base");
                  if (nbttagcompound2.method_33133()) {
                     nbttagcompound1.method_10551("BlockEntityTag");
                  }

                  if (nbttagcompound1.method_33133()) {
                     cmp.method_10551("tag");
                  }
               }
            }
         }

         return cmp;
      }
   }

   private static class DataConverterBedBlock implements FabricDataFixer.DataConverter {
      private static final Logger a = LogManager.getLogger(FabricDataFixer.class);

      DataConverterBedBlock() {
      }

      @Override
      public int getDataVersion() {
         return 1125;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         boolean flag = true;

         try {
            class_2487 nbttagcompound1 = cmp.method_10562("Level");
            int i = nbttagcompound1.method_10550("xPos");
            int j = nbttagcompound1.method_10550("zPos");
            class_2499 nbttaglist = nbttagcompound1.method_10554("TileEntities", 10);
            class_2499 nbttaglist1 = nbttagcompound1.method_10554("Sections", 10);

            for (int k = 0; k < nbttaglist1.size(); k++) {
               class_2487 nbttagcompound2 = nbttaglist1.method_10602(k);
               byte b0 = nbttagcompound2.method_10571("Y");
               byte[] abyte = nbttagcompound2.method_10547("Blocks");

               for (int l = 0; l < abyte.length; l++) {
                  if (416 == (abyte[l] & 255) << 4) {
                     int i1 = l & 15;
                     int j1 = l >> 8 & 15;
                     int k1 = l >> 4 & 15;
                     class_2487 nbttagcompound3 = new class_2487();
                     nbttagcompound3.method_10582("id", "bed");
                     nbttagcompound3.method_10569("x", i1 + (i << 4));
                     nbttagcompound3.method_10569("y", j1 + (b0 << 4));
                     nbttagcompound3.method_10569("z", k1 + (j << 4));
                     nbttaglist.add(nbttagcompound3);
                  }
               }
            }
         } catch (Exception exception) {
            a.warn("Unable to datafix Bed blocks, level format may be missing tags.");
         }

         return cmp;
      }
   }

   private static class DataConverterBedItem implements FabricDataFixer.DataConverter {
      DataConverterBedItem() {
      }

      @Override
      public int getDataVersion() {
         return 1125;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("minecraft:bed".equals(cmp.method_10558("id")) && cmp.method_10568("Damage") == 0) {
            cmp.method_10575("Damage", (short)class_1767.field_7964.method_7789());
         }

         return cmp;
      }
   }

   private static class DataConverterBook implements FabricDataFixer.DataConverter {
      DataConverterBook() {
      }

      @Override
      public int getDataVersion() {
         return 165;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("minecraft:written_book".equals(cmp.method_10558("id"))) {
            class_2487 nbttagcompound1 = cmp.method_10562("tag");
            if (nbttagcompound1.method_10573("pages", 9)) {
               class_2499 nbttaglist = nbttagcompound1.method_10554("pages", 8);

               for (int i = 0; i < nbttaglist.size(); i++) {
                  String s = nbttaglist.method_10608(i);
                  Object object = null;
                  if (!"null".equals(s) && !Strings.isNullOrEmpty(s)) {
                     if (s.charAt(0) == '"' && s.charAt(s.length() - 1) == '"' || s.charAt(0) == '{' && s.charAt(s.length() - 1) == '}') {
                        try {
                           object = class_3518.method_15279(FabricDataFixer.DataConverterSignText.a, s, class_2561.class, true);
                           if (object == null) {
                              object = class_2561.method_43470("");
                           }
                        } catch (JsonParseException var10) {
                        }

                        if (object == null) {
                           try {
                              object = class_2562.method_10877(s, FabricWorldEdit.registryAccess());
                           } catch (JsonParseException var9) {
                           }
                        }

                        if (object == null) {
                           try {
                              object = class_2562.method_10873(s, FabricWorldEdit.registryAccess());
                           } catch (JsonParseException var8) {
                           }
                        }

                        if (object == null) {
                           object = class_2561.method_43470(s);
                        }
                     } else {
                        object = class_2561.method_43470(s);
                     }
                  } else {
                     object = class_2561.method_43470("");
                  }

                  nbttaglist.method_10606(i, class_2519.method_23256(class_2562.method_10867((class_2561)object, FabricWorldEdit.registryAccess())));
               }

               nbttagcompound1.method_10566("pages", nbttaglist);
            }
         }

         return cmp;
      }
   }

   private static class DataConverterCookedFish implements FabricDataFixer.DataConverter {
      private static final class_2960 a = class_2960.method_60654("cooked_fished");

      DataConverterCookedFish() {
      }

      @Override
      public int getDataVersion() {
         return 502;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if (cmp.method_10573("id", 8) && a.equals(class_2960.method_60654(cmp.method_10558("id")))) {
            cmp.method_10582("id", "minecraft:cooked_fish");
         }

         return cmp;
      }
   }

   private static class DataConverterDropChances implements FabricDataFixer.DataConverter {
      DataConverterDropChances() {
      }

      @Override
      public int getDataVersion() {
         return 113;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if (cmp.method_10573("HandDropChances", 9)) {
            class_2499 nbttaglist = cmp.method_10554("HandDropChances", 5);
            if (nbttaglist.size() == 2 && nbttaglist.method_10604(0) == 0.0F && nbttaglist.method_10604(1) == 0.0F) {
               cmp.method_10551("HandDropChances");
            }
         }

         if (cmp.method_10573("ArmorDropChances", 9)) {
            class_2499 nbttaglist = cmp.method_10554("ArmorDropChances", 5);
            if (nbttaglist.size() == 4
               && nbttaglist.method_10604(0) == 0.0F
               && nbttaglist.method_10604(1) == 0.0F
               && nbttaglist.method_10604(2) == 0.0F
               && nbttaglist.method_10604(3) == 0.0F) {
               cmp.method_10551("ArmorDropChances");
            }
         }

         return cmp;
      }
   }

   private static class DataConverterEntity implements FabricDataFixer.DataConverter {
      private static final Map<String, String> a = Maps.newHashMap();

      DataConverterEntity() {
      }

      @Override
      public int getDataVersion() {
         return 704;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         String s = a.get(cmp.method_10558("id"));
         if (s != null) {
            cmp.method_10582("id", s);
         }

         return cmp;
      }

      static {
         a.put("AreaEffectCloud", "minecraft:area_effect_cloud");
         a.put("ArmorStand", "minecraft:armor_stand");
         a.put("Arrow", "minecraft:arrow");
         a.put("Bat", "minecraft:bat");
         a.put("Blaze", "minecraft:blaze");
         a.put("Boat", "minecraft:boat");
         a.put("CaveSpider", "minecraft:cave_spider");
         a.put("Chicken", "minecraft:chicken");
         a.put("Cow", "minecraft:cow");
         a.put("Creeper", "minecraft:creeper");
         a.put("Donkey", "minecraft:donkey");
         a.put("DragonFireball", "minecraft:dragon_fireball");
         a.put("ElderGuardian", "minecraft:elder_guardian");
         a.put("EnderCrystal", "minecraft:ender_crystal");
         a.put("EnderDragon", "minecraft:ender_dragon");
         a.put("Enderman", "minecraft:enderman");
         a.put("Endermite", "minecraft:endermite");
         a.put("EyeOfEnderSignal", "minecraft:eye_of_ender_signal");
         a.put("FallingSand", "minecraft:falling_block");
         a.put("Fireball", "minecraft:fireball");
         a.put("FireworksRocketEntity", "minecraft:fireworks_rocket");
         a.put("Ghast", "minecraft:ghast");
         a.put("Giant", "minecraft:giant");
         a.put("Guardian", "minecraft:guardian");
         a.put("Horse", "minecraft:horse");
         a.put("Husk", "minecraft:husk");
         a.put("Item", "minecraft:item");
         a.put("ItemFrame", "minecraft:item_frame");
         a.put("LavaSlime", "minecraft:magma_cube");
         a.put("LeashKnot", "minecraft:leash_knot");
         a.put("MinecartChest", "minecraft:chest_minecart");
         a.put("MinecartCommandBlock", "minecraft:commandblock_minecart");
         a.put("MinecartFurnace", "minecraft:furnace_minecart");
         a.put("MinecartHopper", "minecraft:hopper_minecart");
         a.put("MinecartRideable", "minecraft:minecart");
         a.put("MinecartSpawner", "minecraft:spawner_minecart");
         a.put("MinecartTNT", "minecraft:tnt_minecart");
         a.put("Mule", "minecraft:mule");
         a.put("MushroomCow", "minecraft:mooshroom");
         a.put("Ozelot", "minecraft:ocelot");
         a.put("Painting", "minecraft:painting");
         a.put("Pig", "minecraft:pig");
         a.put("PigZombie", "minecraft:zombie_pigman");
         a.put("PolarBear", "minecraft:polar_bear");
         a.put("PrimedTnt", "minecraft:tnt");
         a.put("Rabbit", "minecraft:rabbit");
         a.put("Sheep", "minecraft:sheep");
         a.put("Shulker", "minecraft:shulker");
         a.put("ShulkerBullet", "minecraft:shulker_bullet");
         a.put("Silverfish", "minecraft:silverfish");
         a.put("Skeleton", "minecraft:skeleton");
         a.put("SkeletonHorse", "minecraft:skeleton_horse");
         a.put("Slime", "minecraft:slime");
         a.put("SmallFireball", "minecraft:small_fireball");
         a.put("SnowMan", "minecraft:snowman");
         a.put("Snowball", "minecraft:snowball");
         a.put("SpectralArrow", "minecraft:spectral_arrow");
         a.put("Spider", "minecraft:spider");
         a.put("Squid", "minecraft:squid");
         a.put("Stray", "minecraft:stray");
         a.put("ThrownEgg", "minecraft:egg");
         a.put("ThrownEnderpearl", "minecraft:ender_pearl");
         a.put("ThrownExpBottle", "minecraft:xp_bottle");
         a.put("ThrownPotion", "minecraft:potion");
         a.put("Villager", "minecraft:villager");
         a.put("VillagerGolem", "minecraft:villager_golem");
         a.put("Witch", "minecraft:witch");
         a.put("WitherBoss", "minecraft:wither");
         a.put("WitherSkeleton", "minecraft:wither_skeleton");
         a.put("WitherSkull", "minecraft:wither_skull");
         a.put("Wolf", "minecraft:wolf");
         a.put("XPOrb", "minecraft:xp_orb");
         a.put("Zombie", "minecraft:zombie");
         a.put("ZombieHorse", "minecraft:zombie_horse");
         a.put("ZombieVillager", "minecraft:zombie_villager");
      }
   }

   private static class DataConverterEquipment implements FabricDataFixer.DataConverter {
      DataConverterEquipment() {
      }

      @Override
      public int getDataVersion() {
         return 100;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         class_2499 nbttaglist = cmp.method_10554("Equipment", 10);
         if (!nbttaglist.isEmpty() && !cmp.method_10573("HandItems", 10)) {
            class_2499 nbttaglist1 = new class_2499();
            nbttaglist1.add(nbttaglist.method_10534(0));
            nbttaglist1.add(new class_2487());
            cmp.method_10566("HandItems", nbttaglist1);
         }

         if (nbttaglist.size() > 1 && !cmp.method_10573("ArmorItem", 10)) {
            class_2499 nbttaglist1 = new class_2499();
            nbttaglist1.add(nbttaglist.method_10534(1));
            nbttaglist1.add(nbttaglist.method_10534(2));
            nbttaglist1.add(nbttaglist.method_10534(3));
            nbttaglist1.add(nbttaglist.method_10534(4));
            cmp.method_10566("ArmorItems", nbttaglist1);
         }

         cmp.method_10551("Equipment");
         if (cmp.method_10573("DropChances", 9)) {
            class_2499 nbttaglist1 = cmp.method_10554("DropChances", 5);
            if (!cmp.method_10573("HandDropChances", 10)) {
               class_2499 nbttaglist2 = new class_2499();
               nbttaglist2.add(class_2494.method_23244(nbttaglist1.method_10604(0)));
               nbttaglist2.add(class_2494.method_23244(0.0F));
               cmp.method_10566("HandDropChances", nbttaglist2);
            }

            if (!cmp.method_10573("ArmorDropChances", 10)) {
               class_2499 nbttaglist2 = new class_2499();
               nbttaglist2.add(class_2494.method_23244(nbttaglist1.method_10604(1)));
               nbttaglist2.add(class_2494.method_23244(nbttaglist1.method_10604(2)));
               nbttaglist2.add(class_2494.method_23244(nbttaglist1.method_10604(3)));
               nbttaglist2.add(class_2494.method_23244(nbttaglist1.method_10604(4)));
               cmp.method_10566("ArmorDropChances", nbttaglist2);
            }

            cmp.method_10551("DropChances");
         }

         return cmp;
      }
   }

   private static class DataConverterGuardian implements FabricDataFixer.DataConverter {
      DataConverterGuardian() {
      }

      @Override
      public int getDataVersion() {
         return 700;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("Guardian".equals(cmp.method_10558("id"))) {
            if (cmp.method_10577("Elder")) {
               cmp.method_10582("id", "ElderGuardian");
            }

            cmp.method_10551("Elder");
         }

         return cmp;
      }
   }

   private static class DataConverterHanging implements FabricDataFixer.DataConverter {
      DataConverterHanging() {
      }

      @Override
      public int getDataVersion() {
         return 111;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         String s = cmp.method_10558("id");
         boolean flag = "Painting".equals(s);
         boolean flag1 = "ItemFrame".equals(s);
         if ((flag || flag1) && !cmp.method_10573("Facing", 99)) {
            class_2350 enumdirection;
            if (cmp.method_10573("Direction", 99)) {
               enumdirection = class_2350.method_10139(cmp.method_10571("Direction"));
               cmp.method_10569("TileX", cmp.method_10550("TileX") + enumdirection.method_10148());
               cmp.method_10569("TileY", cmp.method_10550("TileY") + enumdirection.method_10164());
               cmp.method_10569("TileZ", cmp.method_10550("TileZ") + enumdirection.method_10165());
               cmp.method_10551("Direction");
               if (flag1 && cmp.method_10573("ItemRotation", 99)) {
                  cmp.method_10567("ItemRotation", (byte)(cmp.method_10571("ItemRotation") * 2));
               }
            } else {
               enumdirection = class_2350.method_10139(cmp.method_10571("Dir"));
               cmp.method_10551("Dir");
            }

            cmp.method_10567("Facing", (byte)enumdirection.method_10161());
         }

         return cmp;
      }
   }

   private static class DataConverterHealth implements FabricDataFixer.DataConverter {
      private static final Set<String> a = Sets.newHashSet(
         new String[]{
            "ArmorStand",
            "Bat",
            "Blaze",
            "CaveSpider",
            "Chicken",
            "Cow",
            "Creeper",
            "EnderDragon",
            "Enderman",
            "Endermite",
            "EntityHorse",
            "Ghast",
            "Giant",
            "Guardian",
            "LavaSlime",
            "MushroomCow",
            "Ozelot",
            "Pig",
            "PigZombie",
            "Rabbit",
            "Sheep",
            "Shulker",
            "Silverfish",
            "Skeleton",
            "Slime",
            "SnowMan",
            "Spider",
            "Squid",
            "Villager",
            "VillagerGolem",
            "Witch",
            "WitherBoss",
            "Wolf",
            "Zombie"
         }
      );

      DataConverterHealth() {
      }

      @Override
      public int getDataVersion() {
         return 109;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if (a.contains(cmp.method_10558("id"))) {
            float f;
            if (cmp.method_10573("HealF", 99)) {
               f = cmp.method_10583("HealF");
               cmp.method_10551("HealF");
            } else {
               if (!cmp.method_10573("Health", 99)) {
                  return cmp;
               }

               f = cmp.method_10583("Health");
            }

            cmp.method_10548("Health", f);
         }

         return cmp;
      }
   }

   private static class DataConverterHorse implements FabricDataFixer.DataConverter {
      DataConverterHorse() {
      }

      @Override
      public int getDataVersion() {
         return 703;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("EntityHorse".equals(cmp.method_10558("id"))) {
            int i = cmp.method_10550("Type");
            switch (i) {
               case 0:
               default:
                  cmp.method_10582("id", "Horse");
                  break;
               case 1:
                  cmp.method_10582("id", "Donkey");
                  break;
               case 2:
                  cmp.method_10582("id", "Mule");
                  break;
               case 3:
                  cmp.method_10582("id", "ZombieHorse");
                  break;
               case 4:
                  cmp.method_10582("id", "SkeletonHorse");
            }

            cmp.method_10551("Type");
         }

         return cmp;
      }
   }

   private static class DataConverterLang implements FabricDataFixer.DataConverter {
      DataConverterLang() {
      }

      @Override
      public int getDataVersion() {
         return 816;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if (cmp.method_10573("lang", 8)) {
            cmp.method_10582("lang", cmp.method_10558("lang").toLowerCase(Locale.ROOT));
         }

         return cmp;
      }
   }

   private static class DataConverterMaterialId implements FabricDataFixer.DataConverter {
      private static final String[] materials = new String[2268];

      DataConverterMaterialId() {
      }

      @Override
      public int getDataVersion() {
         return 102;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if (cmp.method_10573("id", 99)) {
            short short0 = cmp.method_10568("id");
            if (short0 > 0 && short0 < materials.length && materials[short0] != null) {
               cmp.method_10582("id", materials[short0]);
            }
         }

         return cmp;
      }

      static {
         materials[1] = "minecraft:stone";
         materials[2] = "minecraft:grass";
         materials[3] = "minecraft:dirt";
         materials[4] = "minecraft:cobblestone";
         materials[5] = "minecraft:planks";
         materials[6] = "minecraft:sapling";
         materials[7] = "minecraft:bedrock";
         materials[8] = "minecraft:flowing_water";
         materials[9] = "minecraft:water";
         materials[10] = "minecraft:flowing_lava";
         materials[11] = "minecraft:lava";
         materials[12] = "minecraft:sand";
         materials[13] = "minecraft:gravel";
         materials[14] = "minecraft:gold_ore";
         materials[15] = "minecraft:iron_ore";
         materials[16] = "minecraft:coal_ore";
         materials[17] = "minecraft:log";
         materials[18] = "minecraft:leaves";
         materials[19] = "minecraft:sponge";
         materials[20] = "minecraft:glass";
         materials[21] = "minecraft:lapis_ore";
         materials[22] = "minecraft:lapis_block";
         materials[23] = "minecraft:dispenser";
         materials[24] = "minecraft:sandstone";
         materials[25] = "minecraft:noteblock";
         materials[27] = "minecraft:golden_rail";
         materials[28] = "minecraft:detector_rail";
         materials[29] = "minecraft:sticky_piston";
         materials[30] = "minecraft:web";
         materials[31] = "minecraft:tallgrass";
         materials[32] = "minecraft:deadbush";
         materials[33] = "minecraft:piston";
         materials[35] = "minecraft:wool";
         materials[37] = "minecraft:yellow_flower";
         materials[38] = "minecraft:red_flower";
         materials[39] = "minecraft:brown_mushroom";
         materials[40] = "minecraft:red_mushroom";
         materials[41] = "minecraft:gold_block";
         materials[42] = "minecraft:iron_block";
         materials[43] = "minecraft:double_stone_slab";
         materials[44] = "minecraft:stone_slab";
         materials[45] = "minecraft:brick_block";
         materials[46] = "minecraft:tnt";
         materials[47] = "minecraft:bookshelf";
         materials[48] = "minecraft:mossy_cobblestone";
         materials[49] = "minecraft:obsidian";
         materials[50] = "minecraft:torch";
         materials[51] = "minecraft:fire";
         materials[52] = "minecraft:mob_spawner";
         materials[53] = "minecraft:oak_stairs";
         materials[54] = "minecraft:chest";
         materials[56] = "minecraft:diamond_ore";
         materials[57] = "minecraft:diamond_block";
         materials[58] = "minecraft:crafting_table";
         materials[60] = "minecraft:farmland";
         materials[61] = "minecraft:furnace";
         materials[62] = "minecraft:lit_furnace";
         materials[65] = "minecraft:ladder";
         materials[66] = "minecraft:rail";
         materials[67] = "minecraft:stone_stairs";
         materials[69] = "minecraft:lever";
         materials[70] = "minecraft:stone_pressure_plate";
         materials[72] = "minecraft:wooden_pressure_plate";
         materials[73] = "minecraft:redstone_ore";
         materials[76] = "minecraft:redstone_torch";
         materials[77] = "minecraft:stone_button";
         materials[78] = "minecraft:snow_layer";
         materials[79] = "minecraft:ice";
         materials[80] = "minecraft:snow";
         materials[81] = "minecraft:cactus";
         materials[82] = "minecraft:clay";
         materials[84] = "minecraft:jukebox";
         materials[85] = "minecraft:fence";
         materials[86] = "minecraft:pumpkin";
         materials[87] = "minecraft:netherrack";
         materials[88] = "minecraft:soul_sand";
         materials[89] = "minecraft:glowstone";
         materials[90] = "minecraft:portal";
         materials[91] = "minecraft:lit_pumpkin";
         materials[95] = "minecraft:stained_glass";
         materials[96] = "minecraft:trapdoor";
         materials[97] = "minecraft:monster_egg";
         materials[98] = "minecraft:stonebrick";
         materials[99] = "minecraft:brown_mushroom_block";
         materials[100] = "minecraft:red_mushroom_block";
         materials[101] = "minecraft:iron_bars";
         materials[102] = "minecraft:glass_pane";
         materials[103] = "minecraft:melon_block";
         materials[106] = "minecraft:vine";
         materials[107] = "minecraft:fence_gate";
         materials[108] = "minecraft:brick_stairs";
         materials[109] = "minecraft:stone_brick_stairs";
         materials[110] = "minecraft:mycelium";
         materials[111] = "minecraft:waterlily";
         materials[112] = "minecraft:nether_brick";
         materials[113] = "minecraft:nether_brick_fence";
         materials[114] = "minecraft:nether_brick_stairs";
         materials[116] = "minecraft:enchanting_table";
         materials[119] = "minecraft:end_portal";
         materials[120] = "minecraft:end_portal_frame";
         materials[121] = "minecraft:end_stone";
         materials[122] = "minecraft:dragon_egg";
         materials[123] = "minecraft:redstone_lamp";
         materials[125] = "minecraft:double_wooden_slab";
         materials[126] = "minecraft:wooden_slab";
         materials[127] = "minecraft:cocoa";
         materials[128] = "minecraft:sandstone_stairs";
         materials[129] = "minecraft:emerald_ore";
         materials[130] = "minecraft:ender_chest";
         materials[131] = "minecraft:tripwire_hook";
         materials[133] = "minecraft:emerald_block";
         materials[134] = "minecraft:spruce_stairs";
         materials[135] = "minecraft:birch_stairs";
         materials[136] = "minecraft:jungle_stairs";
         materials[137] = "minecraft:command_block";
         materials[138] = "minecraft:beacon";
         materials[139] = "minecraft:cobblestone_wall";
         materials[141] = "minecraft:carrots";
         materials[142] = "minecraft:potatoes";
         materials[143] = "minecraft:wooden_button";
         materials[145] = "minecraft:anvil";
         materials[146] = "minecraft:trapped_chest";
         materials[147] = "minecraft:light_weighted_pressure_plate";
         materials[148] = "minecraft:heavy_weighted_pressure_plate";
         materials[151] = "minecraft:daylight_detector";
         materials[152] = "minecraft:redstone_block";
         materials[153] = "minecraft:quartz_ore";
         materials[154] = "minecraft:hopper";
         materials[155] = "minecraft:quartz_block";
         materials[156] = "minecraft:quartz_stairs";
         materials[157] = "minecraft:activator_rail";
         materials[158] = "minecraft:dropper";
         materials[159] = "minecraft:stained_hardened_clay";
         materials[160] = "minecraft:stained_glass_pane";
         materials[161] = "minecraft:leaves2";
         materials[162] = "minecraft:log2";
         materials[163] = "minecraft:acacia_stairs";
         materials[164] = "minecraft:dark_oak_stairs";
         materials[170] = "minecraft:hay_block";
         materials[171] = "minecraft:carpet";
         materials[172] = "minecraft:hardened_clay";
         materials[173] = "minecraft:coal_block";
         materials[174] = "minecraft:packed_ice";
         materials[175] = "minecraft:double_plant";
         materials[256] = "minecraft:iron_shovel";
         materials[257] = "minecraft:iron_pickaxe";
         materials[258] = "minecraft:iron_axe";
         materials[259] = "minecraft:flint_and_steel";
         materials[260] = "minecraft:apple";
         materials[261] = "minecraft:bow";
         materials[262] = "minecraft:arrow";
         materials[263] = "minecraft:coal";
         materials[264] = "minecraft:diamond";
         materials[265] = "minecraft:iron_ingot";
         materials[266] = "minecraft:gold_ingot";
         materials[267] = "minecraft:iron_sword";
         materials[268] = "minecraft:wooden_sword";
         materials[269] = "minecraft:wooden_shovel";
         materials[270] = "minecraft:wooden_pickaxe";
         materials[271] = "minecraft:wooden_axe";
         materials[272] = "minecraft:stone_sword";
         materials[273] = "minecraft:stone_shovel";
         materials[274] = "minecraft:stone_pickaxe";
         materials[275] = "minecraft:stone_axe";
         materials[276] = "minecraft:diamond_sword";
         materials[277] = "minecraft:diamond_shovel";
         materials[278] = "minecraft:diamond_pickaxe";
         materials[279] = "minecraft:diamond_axe";
         materials[280] = "minecraft:stick";
         materials[281] = "minecraft:bowl";
         materials[282] = "minecraft:mushroom_stew";
         materials[283] = "minecraft:golden_sword";
         materials[284] = "minecraft:golden_shovel";
         materials[285] = "minecraft:golden_pickaxe";
         materials[286] = "minecraft:golden_axe";
         materials[287] = "minecraft:string";
         materials[288] = "minecraft:feather";
         materials[289] = "minecraft:gunpowder";
         materials[290] = "minecraft:wooden_hoe";
         materials[291] = "minecraft:stone_hoe";
         materials[292] = "minecraft:iron_hoe";
         materials[293] = "minecraft:diamond_hoe";
         materials[294] = "minecraft:golden_hoe";
         materials[295] = "minecraft:wheat_seeds";
         materials[296] = "minecraft:wheat";
         materials[297] = "minecraft:bread";
         materials[298] = "minecraft:leather_helmet";
         materials[299] = "minecraft:leather_chestplate";
         materials[300] = "minecraft:leather_leggings";
         materials[301] = "minecraft:leather_boots";
         materials[302] = "minecraft:chainmail_helmet";
         materials[303] = "minecraft:chainmail_chestplate";
         materials[304] = "minecraft:chainmail_leggings";
         materials[305] = "minecraft:chainmail_boots";
         materials[306] = "minecraft:iron_helmet";
         materials[307] = "minecraft:iron_chestplate";
         materials[308] = "minecraft:iron_leggings";
         materials[309] = "minecraft:iron_boots";
         materials[310] = "minecraft:diamond_helmet";
         materials[311] = "minecraft:diamond_chestplate";
         materials[312] = "minecraft:diamond_leggings";
         materials[313] = "minecraft:diamond_boots";
         materials[314] = "minecraft:golden_helmet";
         materials[315] = "minecraft:golden_chestplate";
         materials[316] = "minecraft:golden_leggings";
         materials[317] = "minecraft:golden_boots";
         materials[318] = "minecraft:flint";
         materials[319] = "minecraft:porkchop";
         materials[320] = "minecraft:cooked_porkchop";
         materials[321] = "minecraft:painting";
         materials[322] = "minecraft:golden_apple";
         materials[323] = "minecraft:sign";
         materials[324] = "minecraft:wooden_door";
         materials[325] = "minecraft:bucket";
         materials[326] = "minecraft:water_bucket";
         materials[327] = "minecraft:lava_bucket";
         materials[328] = "minecraft:minecart";
         materials[329] = "minecraft:saddle";
         materials[330] = "minecraft:iron_door";
         materials[331] = "minecraft:redstone";
         materials[332] = "minecraft:snowball";
         materials[333] = "minecraft:boat";
         materials[334] = "minecraft:leather";
         materials[335] = "minecraft:milk_bucket";
         materials[336] = "minecraft:brick";
         materials[337] = "minecraft:clay_ball";
         materials[338] = "minecraft:reeds";
         materials[339] = "minecraft:paper";
         materials[340] = "minecraft:book";
         materials[341] = "minecraft:slime_ball";
         materials[342] = "minecraft:chest_minecart";
         materials[343] = "minecraft:furnace_minecart";
         materials[344] = "minecraft:egg";
         materials[345] = "minecraft:compass";
         materials[346] = "minecraft:fishing_rod";
         materials[347] = "minecraft:clock";
         materials[348] = "minecraft:glowstone_dust";
         materials[349] = "minecraft:fish";
         materials[350] = "minecraft:cooked_fish";
         materials[351] = "minecraft:dye";
         materials[352] = "minecraft:bone";
         materials[353] = "minecraft:sugar";
         materials[354] = "minecraft:cake";
         materials[355] = "minecraft:bed";
         materials[356] = "minecraft:repeater";
         materials[357] = "minecraft:cookie";
         materials[358] = "minecraft:filled_map";
         materials[359] = "minecraft:shears";
         materials[360] = "minecraft:melon";
         materials[361] = "minecraft:pumpkin_seeds";
         materials[362] = "minecraft:melon_seeds";
         materials[363] = "minecraft:beef";
         materials[364] = "minecraft:cooked_beef";
         materials[365] = "minecraft:chicken";
         materials[366] = "minecraft:cooked_chicken";
         materials[367] = "minecraft:rotten_flesh";
         materials[368] = "minecraft:ender_pearl";
         materials[369] = "minecraft:blaze_rod";
         materials[370] = "minecraft:ghast_tear";
         materials[371] = "minecraft:gold_nugget";
         materials[372] = "minecraft:nether_wart";
         materials[373] = "minecraft:potion";
         materials[374] = "minecraft:glass_bottle";
         materials[375] = "minecraft:spider_eye";
         materials[376] = "minecraft:fermented_spider_eye";
         materials[377] = "minecraft:blaze_powder";
         materials[378] = "minecraft:magma_cream";
         materials[379] = "minecraft:brewing_stand";
         materials[380] = "minecraft:cauldron";
         materials[381] = "minecraft:ender_eye";
         materials[382] = "minecraft:speckled_melon";
         materials[383] = "minecraft:spawn_egg";
         materials[384] = "minecraft:experience_bottle";
         materials[385] = "minecraft:fire_charge";
         materials[386] = "minecraft:writable_book";
         materials[387] = "minecraft:written_book";
         materials[388] = "minecraft:emerald";
         materials[389] = "minecraft:item_frame";
         materials[390] = "minecraft:flower_pot";
         materials[391] = "minecraft:carrot";
         materials[392] = "minecraft:potato";
         materials[393] = "minecraft:baked_potato";
         materials[394] = "minecraft:poisonous_potato";
         materials[395] = "minecraft:map";
         materials[396] = "minecraft:golden_carrot";
         materials[397] = "minecraft:skull";
         materials[398] = "minecraft:carrot_on_a_stick";
         materials[399] = "minecraft:nether_star";
         materials[400] = "minecraft:pumpkin_pie";
         materials[401] = "minecraft:fireworks";
         materials[402] = "minecraft:firework_charge";
         materials[403] = "minecraft:enchanted_book";
         materials[404] = "minecraft:comparator";
         materials[405] = "minecraft:netherbrick";
         materials[406] = "minecraft:quartz";
         materials[407] = "minecraft:tnt_minecart";
         materials[408] = "minecraft:hopper_minecart";
         materials[417] = "minecraft:iron_horse_armor";
         materials[418] = "minecraft:golden_horse_armor";
         materials[419] = "minecraft:diamond_horse_armor";
         materials[420] = "minecraft:lead";
         materials[421] = "minecraft:name_tag";
         materials[422] = "minecraft:command_block_minecart";
         materials[2256] = "minecraft:record_13";
         materials[2257] = "minecraft:record_cat";
         materials[2258] = "minecraft:record_blocks";
         materials[2259] = "minecraft:record_chirp";
         materials[2260] = "minecraft:record_far";
         materials[2261] = "minecraft:record_mall";
         materials[2262] = "minecraft:record_mellohi";
         materials[2263] = "minecraft:record_stal";
         materials[2264] = "minecraft:record_strad";
         materials[2265] = "minecraft:record_ward";
         materials[2266] = "minecraft:record_11";
         materials[2267] = "minecraft:record_wait";
      }
   }

   private static class DataConverterMinecart implements FabricDataFixer.DataConverter {
      private static final List<String> a = Lists.newArrayList(
         new String[]{"MinecartRideable", "MinecartChest", "MinecartFurnace", "MinecartTNT", "MinecartSpawner", "MinecartHopper", "MinecartCommandBlock"}
      );

      DataConverterMinecart() {
      }

      @Override
      public int getDataVersion() {
         return 106;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("Minecart".equals(cmp.method_10558("id"))) {
            String s = "MinecartRideable";
            int i = cmp.method_10550("Type");
            if (i > 0 && i < a.size()) {
               s = a.get(i);
            }

            cmp.method_10582("id", s);
            cmp.method_10551("Type");
         }

         return cmp;
      }
   }

   private static class DataConverterMobSpawner implements FabricDataFixer.DataConverter {
      DataConverterMobSpawner() {
      }

      @Override
      public int getDataVersion() {
         return 107;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if (!"MobSpawner".equals(cmp.method_10558("id"))) {
            return cmp;
         }

         if (cmp.method_10573("EntityId", 8)) {
            String s = cmp.method_10558("EntityId");
            class_2487 nbttagcompound1 = cmp.method_10562("SpawnData");
            nbttagcompound1.method_10582("id", s.isEmpty() ? "Pig" : s);
            cmp.method_10566("SpawnData", nbttagcompound1);
            cmp.method_10551("EntityId");
         }

         if (cmp.method_10573("SpawnPotentials", 9)) {
            class_2499 nbttaglist = cmp.method_10554("SpawnPotentials", 10);

            for (int i = 0; i < nbttaglist.size(); i++) {
               class_2487 nbttagcompound2 = nbttaglist.method_10602(i);
               if (nbttagcompound2.method_10573("Type", 8)) {
                  class_2487 nbttagcompound3 = nbttagcompound2.method_10562("Properties");
                  nbttagcompound3.method_10582("id", nbttagcompound2.method_10558("Type"));
                  nbttagcompound2.method_10566("Entity", nbttagcompound3);
                  nbttagcompound2.method_10551("Type");
                  nbttagcompound2.method_10551("Properties");
               }
            }
         }

         return cmp;
      }
   }

   private static class DataConverterPotionId implements FabricDataFixer.DataConverter {
      private static final String[] potions = new String[128];

      DataConverterPotionId() {
      }

      @Override
      public int getDataVersion() {
         return 102;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("minecraft:potion".equals(cmp.method_10558("id"))) {
            class_2487 nbttagcompound1 = cmp.method_10562("tag");
            short short0 = cmp.method_10568("Damage");
            if (!nbttagcompound1.method_10573("Potion", 8)) {
               String s = potions[short0 & 127];
               nbttagcompound1.method_10582("Potion", s == null ? "minecraft:water" : s);
               cmp.method_10566("tag", nbttagcompound1);
               if ((short0 & 16384) == 16384) {
                  cmp.method_10582("id", "minecraft:splash_potion");
               }
            }

            if (short0 != 0) {
               cmp.method_10575("Damage", (short)0);
            }
         }

         return cmp;
      }

      static {
         potions[0] = "minecraft:water";
         potions[1] = "minecraft:regeneration";
         potions[2] = "minecraft:swiftness";
         potions[3] = "minecraft:fire_resistance";
         potions[4] = "minecraft:poison";
         potions[5] = "minecraft:healing";
         potions[6] = "minecraft:night_vision";
         potions[7] = null;
         potions[8] = "minecraft:weakness";
         potions[9] = "minecraft:strength";
         potions[10] = "minecraft:slowness";
         potions[11] = "minecraft:leaping";
         potions[12] = "minecraft:harming";
         potions[13] = "minecraft:water_breathing";
         potions[14] = "minecraft:invisibility";
         potions[15] = null;
         potions[16] = "minecraft:awkward";
         potions[17] = "minecraft:regeneration";
         potions[18] = "minecraft:swiftness";
         potions[19] = "minecraft:fire_resistance";
         potions[20] = "minecraft:poison";
         potions[21] = "minecraft:healing";
         potions[22] = "minecraft:night_vision";
         potions[23] = null;
         potions[24] = "minecraft:weakness";
         potions[25] = "minecraft:strength";
         potions[26] = "minecraft:slowness";
         potions[27] = "minecraft:leaping";
         potions[28] = "minecraft:harming";
         potions[29] = "minecraft:water_breathing";
         potions[30] = "minecraft:invisibility";
         potions[31] = null;
         potions[32] = "minecraft:thick";
         potions[33] = "minecraft:strong_regeneration";
         potions[34] = "minecraft:strong_swiftness";
         potions[35] = "minecraft:fire_resistance";
         potions[36] = "minecraft:strong_poison";
         potions[37] = "minecraft:strong_healing";
         potions[38] = "minecraft:night_vision";
         potions[39] = null;
         potions[40] = "minecraft:weakness";
         potions[41] = "minecraft:strong_strength";
         potions[42] = "minecraft:slowness";
         potions[43] = "minecraft:strong_leaping";
         potions[44] = "minecraft:strong_harming";
         potions[45] = "minecraft:water_breathing";
         potions[46] = "minecraft:invisibility";
         potions[47] = null;
         potions[48] = null;
         potions[49] = "minecraft:strong_regeneration";
         potions[50] = "minecraft:strong_swiftness";
         potions[51] = "minecraft:fire_resistance";
         potions[52] = "minecraft:strong_poison";
         potions[53] = "minecraft:strong_healing";
         potions[54] = "minecraft:night_vision";
         potions[55] = null;
         potions[56] = "minecraft:weakness";
         potions[57] = "minecraft:strong_strength";
         potions[58] = "minecraft:slowness";
         potions[59] = "minecraft:strong_leaping";
         potions[60] = "minecraft:strong_harming";
         potions[61] = "minecraft:water_breathing";
         potions[62] = "minecraft:invisibility";
         potions[63] = null;
         potions[64] = "minecraft:mundane";
         potions[65] = "minecraft:long_regeneration";
         potions[66] = "minecraft:long_swiftness";
         potions[67] = "minecraft:long_fire_resistance";
         potions[68] = "minecraft:long_poison";
         potions[69] = "minecraft:healing";
         potions[70] = "minecraft:long_night_vision";
         potions[71] = null;
         potions[72] = "minecraft:long_weakness";
         potions[73] = "minecraft:long_strength";
         potions[74] = "minecraft:long_slowness";
         potions[75] = "minecraft:long_leaping";
         potions[76] = "minecraft:harming";
         potions[77] = "minecraft:long_water_breathing";
         potions[78] = "minecraft:long_invisibility";
         potions[79] = null;
         potions[80] = "minecraft:awkward";
         potions[81] = "minecraft:long_regeneration";
         potions[82] = "minecraft:long_swiftness";
         potions[83] = "minecraft:long_fire_resistance";
         potions[84] = "minecraft:long_poison";
         potions[85] = "minecraft:healing";
         potions[86] = "minecraft:long_night_vision";
         potions[87] = null;
         potions[88] = "minecraft:long_weakness";
         potions[89] = "minecraft:long_strength";
         potions[90] = "minecraft:long_slowness";
         potions[91] = "minecraft:long_leaping";
         potions[92] = "minecraft:harming";
         potions[93] = "minecraft:long_water_breathing";
         potions[94] = "minecraft:long_invisibility";
         potions[95] = null;
         potions[96] = "minecraft:thick";
         potions[97] = "minecraft:regeneration";
         potions[98] = "minecraft:swiftness";
         potions[99] = "minecraft:long_fire_resistance";
         potions[100] = "minecraft:poison";
         potions[101] = "minecraft:strong_healing";
         potions[102] = "minecraft:long_night_vision";
         potions[103] = null;
         potions[104] = "minecraft:long_weakness";
         potions[105] = "minecraft:strength";
         potions[106] = "minecraft:long_slowness";
         potions[107] = "minecraft:leaping";
         potions[108] = "minecraft:strong_harming";
         potions[109] = "minecraft:long_water_breathing";
         potions[110] = "minecraft:long_invisibility";
         potions[111] = null;
         potions[112] = null;
         potions[113] = "minecraft:regeneration";
         potions[114] = "minecraft:swiftness";
         potions[115] = "minecraft:long_fire_resistance";
         potions[116] = "minecraft:poison";
         potions[117] = "minecraft:strong_healing";
         potions[118] = "minecraft:long_night_vision";
         potions[119] = null;
         potions[120] = "minecraft:long_weakness";
         potions[121] = "minecraft:strength";
         potions[122] = "minecraft:long_slowness";
         potions[123] = "minecraft:leaping";
         potions[124] = "minecraft:strong_harming";
         potions[125] = "minecraft:long_water_breathing";
         potions[126] = "minecraft:long_invisibility";
         potions[127] = null;
      }
   }

   private static class DataConverterPotionWater implements FabricDataFixer.DataConverter {
      DataConverterPotionWater() {
      }

      @Override
      public int getDataVersion() {
         return 806;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         String s = cmp.method_10558("id");
         if ("minecraft:potion".equals(s)
            || "minecraft:splash_potion".equals(s)
            || "minecraft:lingering_potion".equals(s)
            || "minecraft:tipped_arrow".equals(s)) {
            class_2487 nbttagcompound1 = cmp.method_10562("tag");
            if (!nbttagcompound1.method_10573("Potion", 8)) {
               nbttagcompound1.method_10582("Potion", "minecraft:water");
            }

            if (!cmp.method_10573("tag", 10)) {
               cmp.method_10566("tag", nbttagcompound1);
            }
         }

         return cmp;
      }
   }

   private static class DataConverterRiding implements FabricDataFixer.DataConverter {
      DataConverterRiding() {
      }

      @Override
      public int getDataVersion() {
         return 135;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         while (cmp.method_10573("Riding", 10)) {
            class_2487 nbttagcompound1 = this.b(cmp);
            this.convert(cmp, nbttagcompound1);
            cmp = nbttagcompound1;
         }

         return cmp;
      }

      protected void convert(class_2487 nbttagcompound, class_2487 nbttagcompound1) {
         class_2499 nbttaglist = new class_2499();
         nbttaglist.add(nbttagcompound);
         nbttagcompound1.method_10566("Passengers", nbttaglist);
      }

      protected class_2487 b(class_2487 nbttagcompound) {
         class_2487 nbttagcompound1 = nbttagcompound.method_10562("Riding");
         nbttagcompound.method_10551("Riding");
         return nbttagcompound1;
      }
   }

   private static class DataConverterSaddle implements FabricDataFixer.DataConverter {
      DataConverterSaddle() {
      }

      @Override
      public int getDataVersion() {
         return 110;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("EntityHorse".equals(cmp.method_10558("id")) && !cmp.method_10573("SaddleItem", 10) && cmp.method_10577("Saddle")) {
            class_2487 nbttagcompound1 = new class_2487();
            nbttagcompound1.method_10582("id", "minecraft:saddle");
            nbttagcompound1.method_10567("Count", (byte)1);
            nbttagcompound1.method_10575("Damage", (short)0);
            cmp.method_10566("SaddleItem", nbttagcompound1);
            cmp.method_10551("Saddle");
         }

         return cmp;
      }
   }

   private static class DataConverterShulker implements FabricDataFixer.DataConverter {
      DataConverterShulker() {
      }

      @Override
      public int getDataVersion() {
         return 808;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("minecraft:shulker".equals(cmp.method_10558("id")) && !cmp.method_10573("Color", 99)) {
            cmp.method_10567("Color", (byte)10);
         }

         return cmp;
      }
   }

   private static class DataConverterShulkerBoxBlock implements FabricDataFixer.DataConverter {
      DataConverterShulkerBoxBlock() {
      }

      @Override
      public int getDataVersion() {
         return 813;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("minecraft:shulker".equals(cmp.method_10558("id"))) {
            cmp.method_10551("Color");
         }

         return cmp;
      }
   }

   private static class DataConverterShulkerBoxItem implements FabricDataFixer.DataConverter {
      public static final String[] a = new String[]{
         "minecraft:white_shulker_box",
         "minecraft:orange_shulker_box",
         "minecraft:magenta_shulker_box",
         "minecraft:light_blue_shulker_box",
         "minecraft:yellow_shulker_box",
         "minecraft:lime_shulker_box",
         "minecraft:pink_shulker_box",
         "minecraft:gray_shulker_box",
         "minecraft:silver_shulker_box",
         "minecraft:cyan_shulker_box",
         "minecraft:purple_shulker_box",
         "minecraft:blue_shulker_box",
         "minecraft:brown_shulker_box",
         "minecraft:green_shulker_box",
         "minecraft:red_shulker_box",
         "minecraft:black_shulker_box"
      };

      DataConverterShulkerBoxItem() {
      }

      @Override
      public int getDataVersion() {
         return 813;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("minecraft:shulker_box".equals(cmp.method_10558("id")) && cmp.method_10573("tag", 10)) {
            class_2487 nbttagcompound1 = cmp.method_10562("tag");
            if (nbttagcompound1.method_10573("BlockEntityTag", 10)) {
               class_2487 nbttagcompound2 = nbttagcompound1.method_10562("BlockEntityTag");
               if (nbttagcompound2.method_10554("Items", 10).isEmpty()) {
                  nbttagcompound2.method_10551("Items");
               }

               int i = nbttagcompound2.method_10550("Color");
               nbttagcompound2.method_10551("Color");
               if (nbttagcompound2.method_33133()) {
                  nbttagcompound1.method_10551("BlockEntityTag");
               }

               if (nbttagcompound1.method_33133()) {
                  cmp.method_10551("tag");
               }

               cmp.method_10582("id", a[i % 16]);
            }
         }

         return cmp;
      }
   }

   private static class DataConverterSignText implements FabricDataFixer.DataConverter {
      public static final Gson a = new GsonBuilder().registerTypeAdapter(class_2561.class, new JsonDeserializer() {
         class_5250 a(JsonElement jsonelement, Type type, JsonDeserializationContext jsondeserializationcontext) throws JsonParseException {
            if (jsonelement.isJsonPrimitive()) {
               return class_2561.method_43470(jsonelement.getAsString());
            }

            if (jsonelement.isJsonArray()) {
               JsonArray jsonarray = jsonelement.getAsJsonArray();
               class_5250 iTextComponent = null;

               for (JsonElement jsonelement1 : jsonarray) {
                  class_5250 iTextComponent1 = this.a(jsonelement1, jsonelement1.getClass(), jsondeserializationcontext);
                  if (iTextComponent == null) {
                     iTextComponent = iTextComponent1;
                  } else {
                     iTextComponent.method_10852(iTextComponent1);
                  }
               }

               return iTextComponent;
            } else {
               throw new JsonParseException("Don't know how to turn " + jsonelement + " into a Component");
            }
         }

         public Object deserialize(JsonElement jsonelement, Type type, JsonDeserializationContext jsondeserializationcontext) throws JsonParseException {
            return this.a(jsonelement, type, jsondeserializationcontext);
         }
      }).create();

      DataConverterSignText() {
      }

      @Override
      public int getDataVersion() {
         return 101;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("Sign".equals(cmp.method_10558("id"))) {
            this.convert(cmp, "Text1");
            this.convert(cmp, "Text2");
            this.convert(cmp, "Text3");
            this.convert(cmp, "Text4");
         }

         return cmp;
      }

      private void convert(class_2487 nbttagcompound, String s) {
         String s1 = nbttagcompound.method_10558(s);
         Object object = null;
         if (!"null".equals(s1) && !Strings.isNullOrEmpty(s1)) {
            if (s1.charAt(0) == '"' && s1.charAt(s1.length() - 1) == '"' || s1.charAt(0) == '{' && s1.charAt(s1.length() - 1) == '}') {
               try {
                  object = class_3518.method_15279(a, s1, class_2561.class, true);
                  if (object == null) {
                     object = class_2561.method_43470("");
                  }
               } catch (JsonParseException var8) {
               }

               if (object == null) {
                  try {
                     object = class_2562.method_10877(s1, FabricWorldEdit.registryAccess());
                  } catch (JsonParseException var7) {
                  }
               }

               if (object == null) {
                  try {
                     object = class_2562.method_10873(s1, FabricWorldEdit.registryAccess());
                  } catch (JsonParseException var6) {
                  }
               }

               if (object == null) {
                  object = class_2561.method_43470(s1);
               }
            } else {
               object = class_2561.method_43470(s1);
            }
         } else {
            object = class_2561.method_43470("");
         }

         nbttagcompound.method_10582(s, class_2562.method_10867((class_2561)object, FabricWorldEdit.registryAccess()));
      }
   }

   private static class DataConverterSkeleton implements FabricDataFixer.DataConverter {
      DataConverterSkeleton() {
      }

      @Override
      public int getDataVersion() {
         return 701;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         String s = cmp.method_10558("id");
         if ("Skeleton".equals(s)) {
            int i = cmp.method_10550("SkeletonType");
            if (i == 1) {
               cmp.method_10582("id", "WitherSkeleton");
            } else if (i == 2) {
               cmp.method_10582("id", "Stray");
            }

            cmp.method_10551("SkeletonType");
         }

         return cmp;
      }
   }

   private static class DataConverterSpawnEgg implements FabricDataFixer.DataConverter {
      private static final String[] eggs = new String[256];

      DataConverterSpawnEgg() {
      }

      @Override
      public int getDataVersion() {
         return 105;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("minecraft:spawn_egg".equals(cmp.method_10558("id"))) {
            class_2487 nbttagcompound1 = cmp.method_10562("tag");
            class_2487 nbttagcompound2 = nbttagcompound1.method_10562("EntityTag");
            short short0 = cmp.method_10568("Damage");
            if (!nbttagcompound2.method_10573("id", 8)) {
               String s = eggs[short0 & 0xFF];
               if (s != null) {
                  nbttagcompound2.method_10582("id", s);
                  nbttagcompound1.method_10566("EntityTag", nbttagcompound2);
                  cmp.method_10566("tag", nbttagcompound1);
               }
            }

            if (short0 != 0) {
               cmp.method_10575("Damage", (short)0);
            }
         }

         return cmp;
      }

      static {
         eggs[1] = "Item";
         eggs[2] = "XPOrb";
         eggs[7] = "ThrownEgg";
         eggs[8] = "LeashKnot";
         eggs[9] = "Painting";
         eggs[10] = "Arrow";
         eggs[11] = "Snowball";
         eggs[12] = "Fireball";
         eggs[13] = "SmallFireball";
         eggs[14] = "ThrownEnderpearl";
         eggs[15] = "EyeOfEnderSignal";
         eggs[16] = "ThrownPotion";
         eggs[17] = "ThrownExpBottle";
         eggs[18] = "ItemFrame";
         eggs[19] = "WitherSkull";
         eggs[20] = "PrimedTnt";
         eggs[21] = "FallingSand";
         eggs[22] = "FireworksRocketEntity";
         eggs[23] = "TippedArrow";
         eggs[24] = "SpectralArrow";
         eggs[25] = "ShulkerBullet";
         eggs[26] = "DragonFireball";
         eggs[30] = "ArmorStand";
         eggs[41] = "Boat";
         eggs[42] = "MinecartRideable";
         eggs[43] = "MinecartChest";
         eggs[44] = "MinecartFurnace";
         eggs[45] = "MinecartTNT";
         eggs[46] = "MinecartHopper";
         eggs[47] = "MinecartSpawner";
         eggs[40] = "MinecartCommandBlock";
         eggs[48] = "Mob";
         eggs[49] = "Monster";
         eggs[50] = "Creeper";
         eggs[51] = "Skeleton";
         eggs[52] = "Spider";
         eggs[53] = "Giant";
         eggs[54] = "Zombie";
         eggs[55] = "Slime";
         eggs[56] = "Ghast";
         eggs[57] = "PigZombie";
         eggs[58] = "Enderman";
         eggs[59] = "CaveSpider";
         eggs[60] = "Silverfish";
         eggs[61] = "Blaze";
         eggs[62] = "LavaSlime";
         eggs[63] = "EnderDragon";
         eggs[64] = "WitherBoss";
         eggs[65] = "Bat";
         eggs[66] = "Witch";
         eggs[67] = "Endermite";
         eggs[68] = "Guardian";
         eggs[69] = "Shulker";
         eggs[90] = "Pig";
         eggs[91] = "Sheep";
         eggs[92] = "Cow";
         eggs[93] = "Chicken";
         eggs[94] = "Squid";
         eggs[95] = "Wolf";
         eggs[96] = "MushroomCow";
         eggs[97] = "SnowMan";
         eggs[98] = "Ozelot";
         eggs[99] = "VillagerGolem";
         eggs[100] = "EntityHorse";
         eggs[101] = "Rabbit";
         eggs[120] = "Villager";
         eggs[200] = "EnderCrystal";
      }
   }

   private static class DataConverterTileEntity implements FabricDataFixer.DataConverter {
      private static final Map<String, String> a = Maps.newHashMap();

      DataConverterTileEntity() {
      }

      @Override
      public int getDataVersion() {
         return 704;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         String s = a.get(cmp.method_10558("id"));
         if (s != null) {
            cmp.method_10582("id", s);
         }

         return cmp;
      }

      static {
         a.put("Airportal", "minecraft:end_portal");
         a.put("Banner", "minecraft:banner");
         a.put("Beacon", "minecraft:beacon");
         a.put("Cauldron", "minecraft:brewing_stand");
         a.put("Chest", "minecraft:chest");
         a.put("Comparator", "minecraft:comparator");
         a.put("Control", "minecraft:command_block");
         a.put("DLDetector", "minecraft:daylight_detector");
         a.put("Dropper", "minecraft:dropper");
         a.put("EnchantTable", "minecraft:enchanting_table");
         a.put("EndGateway", "minecraft:end_gateway");
         a.put("EnderChest", "minecraft:ender_chest");
         a.put("FlowerPot", "minecraft:flower_pot");
         a.put("Furnace", "minecraft:furnace");
         a.put("Hopper", "minecraft:hopper");
         a.put("MobSpawner", "minecraft:mob_spawner");
         a.put("Music", "minecraft:noteblock");
         a.put("Piston", "minecraft:piston");
         a.put("RecordPlayer", "minecraft:jukebox");
         a.put("Sign", "minecraft:sign");
         a.put("Skull", "minecraft:skull");
         a.put("Structure", "minecraft:structure_block");
         a.put("Trap", "minecraft:dispenser");
      }
   }

   private static class DataConverterTotem implements FabricDataFixer.DataConverter {
      DataConverterTotem() {
      }

      @Override
      public int getDataVersion() {
         return 820;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("minecraft:totem".equals(cmp.method_10558("id"))) {
            cmp.method_10582("id", "minecraft:totem_of_undying");
         }

         return cmp;
      }
   }

   private static class DataConverterUUID implements FabricDataFixer.DataConverter {
      DataConverterUUID() {
      }

      @Override
      public int getDataVersion() {
         return 108;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if (cmp.method_10573("UUID", 8)) {
            cmp.method_25927("UUID", UUID.fromString(cmp.method_10558("UUID")));
         }

         return cmp;
      }
   }

   private static class DataConverterVBO implements FabricDataFixer.DataConverter {
      DataConverterVBO() {
      }

      @Override
      public int getDataVersion() {
         return 505;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         cmp.method_10582("useVbo", "true");
         return cmp;
      }
   }

   private static class DataConverterZombie implements FabricDataFixer.DataConverter {
      private static final Random a = new Random();

      DataConverterZombie() {
      }

      @Override
      public int getDataVersion() {
         return 502;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("Zombie".equals(cmp.method_10558("id")) && cmp.method_10577("IsVillager")) {
            if (!cmp.method_10573("ZombieType", 99)) {
               int i = -1;
               if (cmp.method_10573("VillagerProfession", 99)) {
                  try {
                     i = this.convert(cmp.method_10550("VillagerProfession"));
                  } catch (RuntimeException var4) {
                  }
               }

               if (i == -1) {
                  i = this.convert(a.nextInt(6));
               }

               cmp.method_10569("ZombieType", i);
            }

            cmp.method_10551("IsVillager");
         }

         return cmp;
      }

      private int convert(int i) {
         return i >= 0 && i < 6 ? i : -1;
      }
   }

   private static class DataConverterZombieType implements FabricDataFixer.DataConverter {
      DataConverterZombieType() {
      }

      @Override
      public int getDataVersion() {
         return 702;
      }

      @Override
      public class_2487 convert(class_2487 cmp) {
         if ("Zombie".equals(cmp.method_10558("id"))) {
            int i = cmp.method_10550("ZombieType");
            switch (i) {
               case 0:
               default:
                  break;
               case 1:
               case 2:
               case 3:
               case 4:
               case 5:
                  cmp.method_10582("id", "ZombieVillager");
                  cmp.method_10569("Profession", i - 1);
                  break;
               case 6:
                  cmp.method_10582("id", "Husk");
            }

            cmp.method_10551("ZombieType");
         }

         return cmp;
      }
   }

   public interface DataInspector {
      class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer);
   }

   private static class DataInspectorBlockEntity implements FabricDataFixer.DataInspector {
      private static final Map<String, String> b = Maps.newHashMap();
      private static final Map<String, String> c = Maps.newHashMap();

      DataInspectorBlockEntity() {
      }

      @Nullable
      private static String convertEntityId(int i, String s) {
         String key = class_2960.method_60654(s).toString();
         return i < 515 && b.containsKey(key) ? b.get(key) : c.get(key);
      }

      @Override
      public class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer) {
         if (!cmp.method_10573("tag", 10)) {
            return cmp;
         }

         class_2487 nbttagcompound1 = cmp.method_10562("tag");
         if (nbttagcompound1.method_10573("BlockEntityTag", 10)) {
            class_2487 nbttagcompound2 = nbttagcompound1.method_10562("BlockEntityTag");
            String s = cmp.method_10558("id");
            String s1 = convertEntityId(sourceVer, s);
            boolean flag;
            if (s1 == null) {
               flag = false;
            } else {
               flag = !nbttagcompound2.method_10545("id");
               nbttagcompound2.method_10582("id", s1);
            }

            FabricDataFixer.convert(FabricDataFixer.LegacyType.BLOCK_ENTITY, nbttagcompound2, sourceVer, targetVer);
            if (flag) {
               nbttagcompound2.method_10551("id");
            }
         }

         return cmp;
      }

      static {
         Map map = b;
         map.put("minecraft:furnace", "Furnace");
         map.put("minecraft:lit_furnace", "Furnace");
         map.put("minecraft:chest", "Chest");
         map.put("minecraft:trapped_chest", "Chest");
         map.put("minecraft:ender_chest", "EnderChest");
         map.put("minecraft:jukebox", "RecordPlayer");
         map.put("minecraft:dispenser", "Trap");
         map.put("minecraft:dropper", "Dropper");
         map.put("minecraft:sign", "Sign");
         map.put("minecraft:mob_spawner", "MobSpawner");
         map.put("minecraft:noteblock", "Music");
         map.put("minecraft:brewing_stand", "Cauldron");
         map.put("minecraft:enhanting_table", "EnchantTable");
         map.put("minecraft:command_block", "CommandBlock");
         map.put("minecraft:beacon", "Beacon");
         map.put("minecraft:skull", "Skull");
         map.put("minecraft:daylight_detector", "DLDetector");
         map.put("minecraft:hopper", "Hopper");
         map.put("minecraft:banner", "Banner");
         map.put("minecraft:flower_pot", "FlowerPot");
         map.put("minecraft:repeating_command_block", "CommandBlock");
         map.put("minecraft:chain_command_block", "CommandBlock");
         map.put("minecraft:standing_sign", "Sign");
         map.put("minecraft:wall_sign", "Sign");
         map.put("minecraft:piston_head", "Piston");
         map.put("minecraft:daylight_detector_inverted", "DLDetector");
         map.put("minecraft:unpowered_comparator", "Comparator");
         map.put("minecraft:powered_comparator", "Comparator");
         map.put("minecraft:wall_banner", "Banner");
         map.put("minecraft:standing_banner", "Banner");
         map.put("minecraft:structure_block", "Structure");
         map.put("minecraft:end_portal", "Airportal");
         map.put("minecraft:end_gateway", "EndGateway");
         map.put("minecraft:shield", "Shield");
         map = c;
         map.put("minecraft:furnace", "minecraft:furnace");
         map.put("minecraft:lit_furnace", "minecraft:furnace");
         map.put("minecraft:chest", "minecraft:chest");
         map.put("minecraft:trapped_chest", "minecraft:chest");
         map.put("minecraft:ender_chest", "minecraft:enderchest");
         map.put("minecraft:jukebox", "minecraft:jukebox");
         map.put("minecraft:dispenser", "minecraft:dispenser");
         map.put("minecraft:dropper", "minecraft:dropper");
         map.put("minecraft:sign", "minecraft:sign");
         map.put("minecraft:mob_spawner", "minecraft:mob_spawner");
         map.put("minecraft:noteblock", "minecraft:noteblock");
         map.put("minecraft:brewing_stand", "minecraft:brewing_stand");
         map.put("minecraft:enhanting_table", "minecraft:enchanting_table");
         map.put("minecraft:command_block", "minecraft:command_block");
         map.put("minecraft:beacon", "minecraft:beacon");
         map.put("minecraft:skull", "minecraft:skull");
         map.put("minecraft:daylight_detector", "minecraft:daylight_detector");
         map.put("minecraft:hopper", "minecraft:hopper");
         map.put("minecraft:banner", "minecraft:banner");
         map.put("minecraft:flower_pot", "minecraft:flower_pot");
         map.put("minecraft:repeating_command_block", "minecraft:command_block");
         map.put("minecraft:chain_command_block", "minecraft:command_block");
         map.put("minecraft:shulker_box", "minecraft:shulker_box");
         map.put("minecraft:white_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:orange_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:magenta_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:light_blue_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:yellow_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:lime_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:pink_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:gray_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:silver_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:cyan_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:purple_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:blue_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:brown_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:green_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:red_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:black_shulker_box", "minecraft:shulker_box");
         map.put("minecraft:bed", "minecraft:bed");
         map.put("minecraft:standing_sign", "minecraft:sign");
         map.put("minecraft:wall_sign", "minecraft:sign");
         map.put("minecraft:piston_head", "minecraft:piston");
         map.put("minecraft:daylight_detector_inverted", "minecraft:daylight_detector");
         map.put("minecraft:unpowered_comparator", "minecraft:comparator");
         map.put("minecraft:powered_comparator", "minecraft:comparator");
         map.put("minecraft:wall_banner", "minecraft:banner");
         map.put("minecraft:standing_banner", "minecraft:banner");
         map.put("minecraft:structure_block", "minecraft:structure_block");
         map.put("minecraft:end_portal", "minecraft:end_portal");
         map.put("minecraft:end_gateway", "minecraft:end_gateway");
         map.put("minecraft:shield", "minecraft:shield");
      }
   }

   private static class DataInspectorChunks implements FabricDataFixer.DataInspector {
      @Override
      public class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer) {
         if (cmp.method_10573("Level", 10)) {
            class_2487 nbttagcompound1 = cmp.method_10562("Level");
            if (nbttagcompound1.method_10573("Entities", 9)) {
               class_2499 nbttaglist = nbttagcompound1.method_10554("Entities", 10);

               for (int j = 0; j < nbttaglist.size(); j++) {
                  nbttaglist.method_10606(
                     j, FabricDataFixer.convert(FabricDataFixer.LegacyType.ENTITY, (class_2487)nbttaglist.method_10534(j), sourceVer, targetVer)
                  );
               }
            }

            if (nbttagcompound1.method_10573("TileEntities", 9)) {
               class_2499 nbttaglist = nbttagcompound1.method_10554("TileEntities", 10);

               for (int j = 0; j < nbttaglist.size(); j++) {
                  nbttaglist.method_10606(
                     j, FabricDataFixer.convert(FabricDataFixer.LegacyType.BLOCK_ENTITY, (class_2487)nbttaglist.method_10534(j), sourceVer, targetVer)
                  );
               }
            }
         }

         return cmp;
      }
   }

   private static class DataInspectorCommandBlock implements FabricDataFixer.DataInspector {
      class_2960 tileEntityCommand = FabricDataFixer.getKey("TileEntityCommand");

      @Override
      public class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer) {
         if (this.tileEntityCommand.equals(class_2960.method_60654(cmp.method_10558("id")))) {
            cmp.method_10582("id", "Control");
            FabricDataFixer.convert(FabricDataFixer.LegacyType.BLOCK_ENTITY, cmp, sourceVer, targetVer);
            cmp.method_10582("id", "MinecartCommandBlock");
         }

         return cmp;
      }
   }

   private static class DataInspectorEntity implements FabricDataFixer.DataInspector {
      private static final Logger a = LogManager.getLogger(FabricDataFixer.class);

      DataInspectorEntity() {
      }

      @Override
      public class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer) {
         class_2487 nbttagcompound1 = cmp.method_10562("tag");
         if (nbttagcompound1.method_10573("EntityTag", 10)) {
            class_2487 nbttagcompound2 = nbttagcompound1.method_10562("EntityTag");
            String s = cmp.method_10558("id");
            String s1;
            if ("minecraft:armor_stand".equals(s)) {
               s1 = sourceVer < 515 ? "ArmorStand" : "minecraft:armor_stand";
            } else {
               if (!"minecraft:spawn_egg".equals(s)) {
                  return cmp;
               }

               s1 = nbttagcompound2.method_10558("id");
            }

            boolean flag;
            if (s1 == null) {
               a.warn("Unable to resolve Entity for ItemInstance: {}", s);
               flag = false;
            } else {
               flag = !nbttagcompound2.method_10573("id", 8);
               nbttagcompound2.method_10582("id", s1);
            }

            FabricDataFixer.convert(FabricDataFixer.LegacyType.ENTITY, nbttagcompound2, sourceVer, targetVer);
            if (flag) {
               nbttagcompound2.method_10551("id");
            }
         }

         return cmp;
      }
   }

   private static class DataInspectorEntityPassengers implements FabricDataFixer.DataInspector {
      @Override
      public class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer) {
         if (cmp.method_10573("Passengers", 9)) {
            class_2499 nbttaglist = cmp.method_10554("Passengers", 10);

            for (int j = 0; j < nbttaglist.size(); j++) {
               nbttaglist.method_10606(j, FabricDataFixer.convert(FabricDataFixer.LegacyType.ENTITY, nbttaglist.method_10602(j), sourceVer, targetVer));
            }
         }

         return cmp;
      }
   }

   private static class DataInspectorItem extends FabricDataFixer.DataInspectorTagged {
      private final String[] keys;

      DataInspectorItem(String oclass, String... astring) {
         super(oclass);
         this.keys = astring;
      }

      @Override
      class_2487 inspectChecked(class_2487 nbttagcompound, int sourceVer, int targetVer) {
         for (String key : this.keys) {
            FabricDataFixer.convertItem(nbttagcompound, key, sourceVer, targetVer);
         }

         return nbttagcompound;
      }
   }

   private static class DataInspectorItemList extends FabricDataFixer.DataInspectorTagged {
      private final String[] keys;

      DataInspectorItemList(String oclass, String... astring) {
         super(oclass);
         this.keys = astring;
      }

      @Override
      class_2487 inspectChecked(class_2487 nbttagcompound, int sourceVer, int targetVer) {
         for (String s : this.keys) {
            FabricDataFixer.convertItems(nbttagcompound, s, sourceVer, targetVer);
         }

         return nbttagcompound;
      }
   }

   private static class DataInspectorLevelPlayer implements FabricDataFixer.DataInspector {
      @Override
      public class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer) {
         if (cmp.method_10573("Player", 10)) {
            FabricDataFixer.convertCompound(FabricDataFixer.LegacyType.PLAYER, cmp, "Player", sourceVer, targetVer);
         }

         return cmp;
      }
   }

   private static class DataInspectorMobSpawnerMinecart implements FabricDataFixer.DataInspector {
      class_2960 entityMinecartMobSpawner = FabricDataFixer.getKey("EntityMinecartMobSpawner");
      class_2960 tileEntityMobSpawner = FabricDataFixer.getKey("TileEntityMobSpawner");

      @Override
      public class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer) {
         String s = cmp.method_10558("id");
         if (this.entityMinecartMobSpawner.equals(class_2960.method_60654(s))) {
            cmp.method_10582("id", this.tileEntityMobSpawner.toString());
            FabricDataFixer.convert(FabricDataFixer.LegacyType.BLOCK_ENTITY, cmp, sourceVer, targetVer);
            cmp.method_10582("id", s);
         }

         return cmp;
      }
   }

   private static class DataInspectorMobSpawnerMobs implements FabricDataFixer.DataInspector {
      class_2960 tileEntityMobSpawner = FabricDataFixer.getKey("TileEntityMobSpawner");

      @Override
      public class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer) {
         if (this.tileEntityMobSpawner.equals(class_2960.method_60654(cmp.method_10558("id")))) {
            if (cmp.method_10573("SpawnPotentials", 9)) {
               class_2499 nbttaglist = cmp.method_10554("SpawnPotentials", 10);

               for (int j = 0; j < nbttaglist.size(); j++) {
                  class_2487 nbttagcompound1 = nbttaglist.method_10602(j);
                  FabricDataFixer.convertCompound(FabricDataFixer.LegacyType.ENTITY, nbttagcompound1, "Entity", sourceVer, targetVer);
               }
            }

            FabricDataFixer.convertCompound(FabricDataFixer.LegacyType.ENTITY, cmp, "SpawnData", sourceVer, targetVer);
         }

         return cmp;
      }
   }

   private static class DataInspectorPlayer implements FabricDataFixer.DataInspector {
      @Override
      public class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer) {
         FabricDataFixer.convertItems(cmp, "Inventory", sourceVer, targetVer);
         FabricDataFixer.convertItems(cmp, "EnderItems", sourceVer, targetVer);
         if (cmp.method_10573("ShoulderEntityLeft", 10)) {
            FabricDataFixer.convertCompound(FabricDataFixer.LegacyType.ENTITY, cmp, "ShoulderEntityLeft", sourceVer, targetVer);
         }

         if (cmp.method_10573("ShoulderEntityRight", 10)) {
            FabricDataFixer.convertCompound(FabricDataFixer.LegacyType.ENTITY, cmp, "ShoulderEntityRight", sourceVer, targetVer);
         }

         return cmp;
      }
   }

   private static class DataInspectorPlayerVehicle implements FabricDataFixer.DataInspector {
      @Override
      public class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer) {
         if (cmp.method_10573("RootVehicle", 10)) {
            class_2487 nbttagcompound1 = cmp.method_10562("RootVehicle");
            if (nbttagcompound1.method_10573("Entity", 10)) {
               FabricDataFixer.convertCompound(FabricDataFixer.LegacyType.ENTITY, nbttagcompound1, "Entity", sourceVer, targetVer);
            }
         }

         return cmp;
      }
   }

   private static class DataInspectorStructure implements FabricDataFixer.DataInspector {
      @Override
      public class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer) {
         if (cmp.method_10573("entities", 9)) {
            class_2499 nbttaglist = cmp.method_10554("entities", 10);

            for (int j = 0; j < nbttaglist.size(); j++) {
               class_2487 nbttagcompound1 = (class_2487)nbttaglist.method_10534(j);
               if (nbttagcompound1.method_10573("nbt", 10)) {
                  FabricDataFixer.convertCompound(FabricDataFixer.LegacyType.ENTITY, nbttagcompound1, "nbt", sourceVer, targetVer);
               }
            }
         }

         if (cmp.method_10573("blocks", 9)) {
            class_2499 nbttaglist = cmp.method_10554("blocks", 10);

            for (int j = 0; j < nbttaglist.size(); j++) {
               class_2487 nbttagcompound1 = (class_2487)nbttaglist.method_10534(j);
               if (nbttagcompound1.method_10573("nbt", 10)) {
                  FabricDataFixer.convertCompound(FabricDataFixer.LegacyType.BLOCK_ENTITY, nbttagcompound1, "nbt", sourceVer, targetVer);
               }
            }
         }

         return cmp;
      }
   }

   private abstract static class DataInspectorTagged implements FabricDataFixer.DataInspector {
      private final class_2960 key;

      DataInspectorTagged(String type) {
         this.key = FabricDataFixer.getKey(type);
      }

      @Override
      public class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer) {
         if (this.key.equals(class_2960.method_60654(cmp.method_10558("id")))) {
            cmp = this.inspectChecked(cmp, sourceVer, targetVer);
         }

         return cmp;
      }

      abstract class_2487 inspectChecked(class_2487 nbttagcompound, int sourceVer, int targetVer);
   }

   private static class DataInspectorVillagers implements FabricDataFixer.DataInspector {
      class_2960 entityVillager = FabricDataFixer.getKey("EntityVillager");

      @Override
      public class_2487 inspect(class_2487 cmp, int sourceVer, int targetVer) {
         if (this.entityVillager.equals(class_2960.method_60654(cmp.method_10558("id"))) && cmp.method_10573("Offers", 10)) {
            class_2487 nbttagcompound1 = cmp.method_10562("Offers");
            if (nbttagcompound1.method_10573("Recipes", 9)) {
               class_2499 nbttaglist = nbttagcompound1.method_10554("Recipes", 10);

               for (int j = 0; j < nbttaglist.size(); j++) {
                  class_2487 nbttagcompound2 = nbttaglist.method_10602(j);
                  FabricDataFixer.convertItem(nbttagcompound2, "buy", sourceVer, targetVer);
                  FabricDataFixer.convertItem(nbttagcompound2, "buyB", sourceVer, targetVer);
                  FabricDataFixer.convertItem(nbttagcompound2, "sell", sourceVer, targetVer);
                  nbttaglist.method_10606(j, nbttagcompound2);
               }
            }
         }

         return cmp;
      }
   }

   public enum LegacyType {
      LEVEL(class_1208.field_5710),
      PLAYER(class_1208.field_5715),
      CHUNK(class_1208.field_5726),
      BLOCK_ENTITY(class_1208.field_5727),
      ENTITY(class_1208.field_5729),
      ITEM_INSTANCE(class_1208.field_5712),
      OPTIONS(class_1208.field_5717),
      STRUCTURE(class_1208.field_5716);

      private final TypeReference type;

      LegacyType(TypeReference type) {
         this.type = type;
         FabricDataFixer.DFU_TO_LEGACY.put(type.typeName(), this);
      }

      public TypeReference getDFUType() {
         return this.type;
      }
   }

   private class WrappedDataFixer implements com.mojang.datafixers.DataFixer {
      private final com.mojang.datafixers.DataFixer realFixer;

      WrappedDataFixer(com.mojang.datafixers.DataFixer realFixer) {
         this.realFixer = realFixer;
      }

      public <T> Dynamic<T> update(TypeReference type, Dynamic<T> dynamic, int sourceVer, int targetVer) {
         FabricDataFixer.LegacyType legacyType = FabricDataFixer.DFU_TO_LEGACY.get(type.typeName());
         if (sourceVer < 1343 && legacyType != null) {
            class_2487 cmp = (class_2487)dynamic.getValue();
            int desiredVersion = Math.min(targetVer, 1343);
            cmp = this.convert(legacyType, cmp, sourceVer, desiredVersion);
            sourceVer = desiredVersion;
            dynamic = new Dynamic(FabricDataFixer.OPS_NBT, cmp);
         }

         return this.realFixer.update(type, dynamic, sourceVer, targetVer);
      }

      private class_2487 convert(FabricDataFixer.LegacyType type, class_2487 cmp, int sourceVer, int desiredVersion) {
         List<FabricDataFixer.DataConverter> converters = FabricDataFixer.this.converters.get(type);
         if (converters != null && !converters.isEmpty()) {
            for (FabricDataFixer.DataConverter converter : converters) {
               int dataVersion = converter.getDataVersion();
               if (dataVersion > sourceVer && dataVersion <= desiredVersion) {
                  cmp = converter.convert(cmp);
               }
            }
         }

         List<FabricDataFixer.DataInspector> inspectors = FabricDataFixer.this.inspectors.get(type);
         if (inspectors != null && !inspectors.isEmpty()) {
            for (FabricDataFixer.DataInspector inspector : inspectors) {
               cmp = inspector.inspect(cmp, sourceVer, desiredVersion);
            }
         }

         return cmp;
      }

      public Schema getSchema(int i) {
         return this.realFixer.getSchema(i);
      }
   }
}
