package fi.dy.masa.malilib.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import fi.dy.masa.malilib.MaLiLib;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.tuple.Pair;

public class CachedBlockTags {
   private static final CachedBlockTags INSTANCE = new CachedBlockTags();
   private final HashMap<CachedTagKey, CachedBlockTags.Entry> entries = new HashMap<>();

   public static CachedBlockTags getInstance() {
      return INSTANCE;
   }

   private CachedBlockTags() {
   }

   public void build(CachedTagKey key, @Nonnull List<String> list) {
      if (list.isEmpty()) {
         MaLiLib.LOGGER.warn("CachedBlockTags#build: list for '{}' is empty.", key.toString());
      } else {
         CachedBlockTags.Entry entry = new CachedBlockTags.Entry(list);
         CachedBlockTags.Entry oldEntry = this.entries.put(key, entry);
         if (oldEntry != null) {
            oldEntry.clear();
         }

         MaLiLib.debugLog("CachedBlockTags#build: New tag list: '{}'", key.toString());
      }
   }

   @Nullable
   public CachedBlockTags.Entry get(CachedTagKey key) {
      return this.entries.containsKey(key) ? this.entries.get(key) : null;
   }

   public void clearEntry(CachedTagKey key) {
      if (this.entries.containsKey(key)) {
         this.entries.get(key).clear();
         MaLiLib.debugLog("CachedBlockTags#clearEntry: Clear tag list Entry: '{}'", key.toString());
      }
   }

   public void clear() {
      this.entries.forEach((name, entry) -> entry.clear());
      MaLiLib.debugLog("CachedBlockTags#clear: Clear all");
   }

   public List<CachedTagKey> matchAny(Holder<Block> block) {
      List<CachedTagKey> list = new ArrayList<>();
      this.entries.forEach((key, entry) -> {
         if (entry.contains(block)) {
            list.add(key);
         }
      });
      return list;
   }

   public List<CachedTagKey> matchAny(Block block) {
      List<CachedTagKey> list = new ArrayList<>();
      this.entries.forEach((key, entry) -> {
         if (entry.contains(block)) {
            list.add(key);
         }
      });
      return list;
   }

   public List<CachedTagKey> matchAny(BlockState state) {
      List<CachedTagKey> list = new ArrayList<>();
      this.entries.forEach((key, entry) -> {
         if (entry.contains(state)) {
            list.add(key);
         }
      });
      return list;
   }

   public boolean match(CachedTagKey key, Holder<Block> block) {
      CachedBlockTags.Entry entry = this.get(key);
      if (entry != null) {
         return entry.contains(block);
      }

      MaLiLib.LOGGER.warn("CachedBlockTags#match(BlockEntry): Invalid tag list '{}'", key.toString());
      return false;
   }

   public boolean match(CachedTagKey key, Block block) {
      CachedBlockTags.Entry entry = this.get(key);
      if (entry != null) {
         return entry.contains(block);
      }

      MaLiLib.LOGGER.warn("CachedBlockTags#match(Block): Invalid tag list '{}'", key.toString());
      return false;
   }

   public boolean match(CachedTagKey key, BlockState state) {
      CachedBlockTags.Entry entry = this.get(key);
      if (entry != null) {
         return entry.contains(state);
      }

      MaLiLib.LOGGER.warn("CachedBlockTags#match(State): Invalid tag list '{}'", key.toString());
      return false;
   }

   public Optional<Pair<HolderSet<Block>, Holder<Block>>> matchPair(CachedTagKey key, Holder<Block> block) {
      CachedBlockTags.Entry entry = this.get(key);
      if (entry != null) {
         Pair<HolderSet<Block>, Holder<Block>> pair = entry.matchPair(block);
         return pair.getLeft() == null && pair.getRight() == null ? Optional.empty() : Optional.of(pair);
      } else {
         MaLiLib.LOGGER.warn("CachedBlockTags#matchPair(BlockEntry): Invalid tag list '{}'", key.toString());
         return Optional.empty();
      }
   }

   public Optional<Pair<HolderSet<Block>, Holder<Block>>> matchPair(CachedTagKey key, Block block) {
      CachedBlockTags.Entry entry = this.get(key);
      if (entry != null) {
         Pair<HolderSet<Block>, Holder<Block>> pair = entry.matchPair(block);
         return pair.getLeft() == null && pair.getRight() == null ? Optional.empty() : Optional.of(pair);
      } else {
         MaLiLib.LOGGER.warn("CachedBlockTags#matchPair(Block): Invalid tag list '{}'", key.toString());
         return Optional.empty();
      }
   }

   public Optional<Pair<HolderSet<Block>, Holder<Block>>> matchPair(CachedTagKey key, BlockState state) {
      CachedBlockTags.Entry entry = this.get(key);
      if (entry != null) {
         Pair<HolderSet<Block>, Holder<Block>> pair = entry.matchPair(state);
         return pair.getLeft() == null && pair.getRight() == null ? Optional.empty() : Optional.of(pair);
      } else {
         MaLiLib.LOGGER.warn("CachedBlockTags#matchPair(State): Invalid tag list '{}'", key.toString());
         return Optional.empty();
      }
   }

   public JsonElement toJson() {
      JsonObject obj = new JsonObject();
      this.entries.forEach((key, entry) -> obj.add(key.toString(), entry.toJson()));
      return obj;
   }

   public void fromJson(JsonObject obj) {
      this.entries.clear();

      for (String key : obj.keySet()) {
         if (obj.isJsonArray()) {
            CachedBlockTags.Entry entry = CachedBlockTags.Entry.fromJson(obj.get(key));
            CachedTagKey tagKey = CachedTagKey.fromString(key);
            if (entry != null) {
               this.entries.put(tagKey, entry);
            }
         }
      }
   }

   public static class Entry {
      private final HashSet<Holder<Block>> blocks = new HashSet<>();
      private final HashSet<HolderSet<Block>> tags = new HashSet<>();

      public Entry() {
      }

      public Entry(List<String> list) {
         this();
         this.insertFromList(list);
      }

      public void insertBlock(Holder<Block> block) {
         this.blocks.add(block);
      }

      public void insertBlock(Block block) {
         this.insertBlock(BuiltInRegistries.BLOCK.wrapAsHolder(block));
      }

      public void insertTag(TagKey<Block> tag) {
         if (Minecraft.getInstance().level != null) {
            HolderLookup<Block> wrapper = Minecraft.getInstance().level.registryAccess().lookupOrThrow(BuiltInRegistries.BLOCK.key());
            wrapper.get(tag).ifPresent(this.tags::add);
         }
      }

      public void insertFromString(String entry) {
         if (entry.startsWith("#")) {
            ResourceLocation id = ResourceLocation.tryParse(entry.substring(1));
            if (id != null) {
               TagKey<Block> tag = TagKey.create(Registries.BLOCK, id);
               if (tag != null) {
                  this.insertTag(tag);
               } else {
                  MaLiLib.LOGGER.warn("CachedBlockTags.Entry#insertFromString: Invalid block tag '{}'", entry);
               }
            } else {
               MaLiLib.LOGGER.warn("CachedBlockTags.Entry#insertFromString: Invalid block tag id '{}'", entry);
            }
         } else {
            ResourceLocation id = ResourceLocation.tryParse(entry);
            if (id != null) {
               Block block = (Block)BuiltInRegistries.BLOCK.get(id);
               if (block != null) {
                  this.insertBlock(block);
               } else {
                  MaLiLib.LOGGER.warn("CachedBlockTags.Entry#insertFromString: Invalid block '{}'", entry);
               }
            } else {
               MaLiLib.LOGGER.warn("CachedBlockTags.Entry#insertFromString: Invalid block id '{}'", entry);
            }
         }
      }

      public void insertFromList(List<String> list) {
         if (list.isEmpty()) {
            MaLiLib.LOGGER.warn("CachedBlockTags.Entry#insertFromList: List is empty.");
         } else {
            for (String entry : list) {
               this.insertFromString(entry);
            }
         }
      }

      public boolean contains(Holder<Block> entry) {
         for (HolderSet<Block> listEntry : this.tags) {
            if (listEntry.contains(entry)) {
               return true;
            }
         }

         return this.blocks.contains(entry);
      }

      public boolean contains(Block block) {
         return this.contains(BuiltInRegistries.BLOCK.wrapAsHolder(block));
      }

      public boolean contains(BlockState state) {
         return this.contains(state.getBlock());
      }

      public Pair<HolderSet<Block>, Holder<Block>> matchPair(Holder<Block> entry) {
         for (HolderSet<Block> listEntry : this.tags) {
            if (listEntry.contains(entry)) {
               return Pair.of(listEntry, null);
            }
         }

         return this.blocks.contains(entry) ? Pair.of(null, entry) : Pair.of(null, null);
      }

      public Pair<HolderSet<Block>, Holder<Block>> matchPair(Block block) {
         return this.matchPair(BuiltInRegistries.BLOCK.wrapAsHolder(block));
      }

      public Pair<HolderSet<Block>, Holder<Block>> matchPair(BlockState state) {
         return this.matchPair(state.getBlock());
      }

      public List<String> toList() {
         List<String> list = new ArrayList<>();
         this.blocks.forEach(entry -> list.add(entry.getRegisteredName()));
         this.tags.forEach(entry -> list.add("#" + entry.unwrapKey().toString()));
         return list;
      }

      public JsonElement toJson() {
         JsonArray arr = new JsonArray();
         this.blocks.forEach(entry -> arr.add(new JsonPrimitive(entry.getRegisteredName())));
         this.tags.forEach(entry -> arr.add(new JsonPrimitive("#" + entry.unwrapKey().toString())));
         return arr;
      }

      @Nullable
      public static CachedBlockTags.Entry fromJson(JsonElement element) {
         if (!element.isJsonArray()) {
            return null;
         }

         JsonArray arr = element.getAsJsonArray();
         List<String> list = new ArrayList<>();

         for (int i = 0; i < arr.size(); i++) {
            list.add(arr.get(i).getAsString());
         }

         CachedBlockTags.Entry entry = new CachedBlockTags.Entry();
         entry.insertFromList(list);
         return entry;
      }

      public void clear() {
         this.blocks.clear();
         this.tags.clear();
      }
   }
}
