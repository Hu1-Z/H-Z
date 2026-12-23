package com.sk89q.worldedit.world.registry;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.io.Resources;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extension.factory.BlockFactory;
import com.sk89q.worldedit.extension.input.InputParseException;
import com.sk89q.worldedit.extension.input.ParserContext;
import com.sk89q.worldedit.extension.platform.Capability;
import com.sk89q.worldedit.internal.util.LogManagerCompat;
import com.sk89q.worldedit.math.Vector3;
import com.sk89q.worldedit.util.gson.VectorAdapter;
import com.sk89q.worldedit.util.io.ResourceLoader;
import com.sk89q.worldedit.world.DataFixer;
import com.sk89q.worldedit.world.block.BlockState;
import com.sk89q.worldedit.world.item.ItemType;
import com.sk89q.worldedit.world.item.ItemTypes;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import org.apache.logging.log4j.Logger;

public final class LegacyMapper {
   private static final Logger LOGGER = LogManagerCompat.getLogger();
   private static LegacyMapper INSTANCE;
   private final ResourceLoader resourceLoader;
   private final Map<String, BlockState> stringToBlockMap = new HashMap<>();
   private final Multimap<BlockState, String> blockToStringMap = HashMultimap.create();
   private final Map<String, ItemType> stringToItemMap = new HashMap<>();
   private final Multimap<ItemType, String> itemToStringMap = HashMultimap.create();

   private LegacyMapper() {
      this.resourceLoader = WorldEdit.getInstance().getPlatformManager().queryCapability(Capability.CONFIGURATION).getResourceLoader();

      try {
         this.loadFromResource();
      } catch (Throwable e) {
         LOGGER.warn("Failed to load the built-in legacy id registry", e);
      }
   }

   private void loadFromResource() throws IOException {
      GsonBuilder gsonBuilder = new GsonBuilder();
      gsonBuilder.registerTypeAdapter(Vector3.class, new VectorAdapter());
      Gson gson = gsonBuilder.disableHtmlEscaping().create();
      URL url = this.resourceLoader.getResource(LegacyMapper.class, "legacy.json");
      if (url == null) {
         throw new IOException("Could not find legacy.json");
      }

      String data = Resources.toString(url, Charset.defaultCharset());
      LegacyMapper.LegacyDataFile dataFile = (LegacyMapper.LegacyDataFile)gson.fromJson(data, (new TypeToken<LegacyMapper.LegacyDataFile>() {}).getType());
      DataFixer fixer = WorldEdit.getInstance().getPlatformManager().queryCapability(Capability.WORLD_EDITING).getDataFixer();
      ParserContext parserContext = new ParserContext();
      parserContext.setPreferringWildcard(false);
      parserContext.setRestricted(false);
      parserContext.setTryLegacy(false);

      for (Entry<String, String> blockEntry : dataFile.blocks.entrySet()) {
         String id = blockEntry.getKey();
         String value = blockEntry.getValue();
         BlockState state = null;
         BlockFactory blockFactory = WorldEdit.getInstance().getBlockFactory();
         if (fixer != null) {
            try {
               String newEntry = fixer.fixUp(DataFixer.FixTypes.BLOCK_STATE, value, 1631);
               state = blockFactory.parseFromInput(newEntry, parserContext).toImmutableState();
            } catch (InputParseException var15) {
            }
         }

         if (state == null) {
            try {
               state = blockFactory.parseFromInput(value, parserContext).toImmutableState();
            } catch (InputParseException var16) {
            }
         }

         if (state == null) {
            LOGGER.debug("Unknown block: " + value);
         } else {
            this.blockToStringMap.put(state, id);
            this.stringToBlockMap.put(id, state);
         }
      }

      for (Entry<String, String> itemEntry : dataFile.items.entrySet()) {
         String id = itemEntry.getKey();
         String value = itemEntry.getValue();
         ItemType type = ItemTypes.get(value);
         if (type == null && fixer != null) {
            value = fixer.fixUp(DataFixer.FixTypes.ITEM_TYPE, value, 1631);
            type = ItemTypes.get(value);
         }

         if (type == null) {
            LOGGER.debug("Unknown item: " + value);
         } else {
            this.itemToStringMap.put(type, id);
            this.stringToItemMap.put(id, type);
         }
      }
   }

   @Nullable
   public ItemType getItemFromLegacy(int legacyId) {
      return this.getItemFromLegacy(legacyId, 0);
   }

   @Nullable
   public ItemType getItemFromLegacy(int legacyId, int data) {
      return this.stringToItemMap.get(legacyId + ":" + data);
   }

   @Nullable
   public int[] getLegacyFromItem(ItemType itemType) {
      if (this.itemToStringMap.containsKey(itemType)) {
         String value = (String)this.itemToStringMap.get(itemType).stream().findFirst().get();
         return Arrays.stream(value.split(":")).mapToInt(Integer::parseInt).toArray();
      } else {
         return null;
      }
   }

   @Nullable
   public BlockState getBlockFromLegacy(int legacyId) {
      return this.getBlockFromLegacy(legacyId, 0);
   }

   @Nullable
   public BlockState getBlockFromLegacy(int legacyId, int data) {
      return this.stringToBlockMap.get(legacyId + ":" + data);
   }

   @Nullable
   public int[] getLegacyFromBlock(BlockState blockState) {
      if (this.blockToStringMap.containsKey(blockState)) {
         String value = (String)this.blockToStringMap.get(blockState).stream().findFirst().get();
         return Arrays.stream(value.split(":")).mapToInt(Integer::parseInt).toArray();
      } else {
         return null;
      }
   }

   public static LegacyMapper getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new LegacyMapper();
      }

      return INSTANCE;
   }

   private static class LegacyDataFile {
      private Map<String, String> blocks;
      private Map<String, String> items;
   }
}
