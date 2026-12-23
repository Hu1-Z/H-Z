package net.mehvahdjukaar.moonlight.api.trades;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.mehvahdjukaar.moonlight.api.MoonlightRegistry;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.trades.platform.ItemListingManagerImpl;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.moonlight.core.Moonlight;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public class ItemListingManager extends SimpleJsonResourceReloadListener {
   private static volatile ItemListingManager.TradeChanges currentChanges = ItemListingManager.TradeChanges.EMPTY;
   private final Provider registryAccess;

   @Internal
   public static void init() {
      registerSerializer(Moonlight.res("simple"), SimpleItemListing.CODEC);
      registerSerializer(Moonlight.res("remove_all_non_data"), RemoveNonDataListingListing.CODEC);
      registerSerializer(Moonlight.res("no_op"), NoOpListing.CODEC);
      registerSerializer(Moonlight.res("villager_type_variant"), BiomeVariantItemListing.CODEC);
   }

   public ItemListingManager(Provider provider) {
      super(new Gson(), "moonlight/villager_trade");
      this.registryAccess = provider;
   }

   protected void apply(Map<ResourceLocation, JsonElement> jsons, ResourceManager resourceManager, ProfilerFiller profiler) {
      ItemListingManager.TradeChanges changes = new ItemListingManager.TradeChanges(new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>());
      DynamicOps<JsonElement> ops = ForgeHelper.<JsonElement>conditionalOps(JsonOps.INSTANCE, this.registryAccess, this);

      for (Entry<ResourceLocation, JsonElement> e : jsons.entrySet()) {
         JsonElement json = e.getValue();
         ResourceLocation id = e.getKey();
         if (!id.getPath().contains("/")) {
            Moonlight.LOGGER.error("Invalid villager trade id: {}. Must be in format <profession>/<trade>", id);
         } else {
            ResourceLocation targetId = id.withPath(p -> p.substring(0, p.lastIndexOf(47)));
            Optional<VillagerProfession> profession = BuiltInRegistries.VILLAGER_PROFESSION.getOptional(targetId);
            if (profession.isPresent()) {
               ModItemListing trade = parseOrThrow(json, id, ops).orElse(null);
               if (trade != null && !(trade instanceof NoOpListing)) {
                  if (trade instanceof RemoveNonDataListingListing rl) {
                     changes.tradesRemoved.computeIfAbsent(profession.get(), k -> new ArrayList<>()).add(rl);
                  } else {
                     changes.tradesAdded.computeIfAbsent(profession.get(), k -> new ArrayList<>()).add(trade);
                  }
               }
            } else {
               Optional<EntityType<?>> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(targetId);
               if (entityType.isPresent()) {
                  ModItemListing trade = parseOrThrow(json, id, ops).orElse(null);
                  if (trade != null && !(trade instanceof NoOpListing)) {
                     if (trade instanceof RemoveNonDataListingListing rl) {
                        changes.specialTradesRemoved.computeIfAbsent(entityType.get(), k -> new ArrayList<>()).add(rl);
                     } else {
                        changes.specialTradesAdded.computeIfAbsent(entityType.get(), k -> new ArrayList<>()).add(trade);
                     }
                  }
               } else {
                  Moonlight.LOGGER.warn("Unknown villager type: {}", targetId);
               }
            }
         }
      }

      currentChanges = changes;
      rebuildTrades();
      int added = changes.specialTradesAdded.values().stream().mapToInt(List::size).sum() + changes.tradesAdded.values().stream().mapToInt(List::size).sum();
      int removed = changes.tradesRemoved.values().stream().mapToInt(List::size).sum()
         + changes.specialTradesRemoved.values().stream().mapToInt(List::size).sum();
      if (added > 0) {
         Moonlight.LOGGER.info("Applied {} data villager trades", added);
      }

      if (removed > 0) {
         Moonlight.LOGGER.info("Applied {} data villager trade removals", removed);
      }
   }

   @NotNull
   private static Int2ObjectMap<ItemListing[]> getTradeMapForProfession(VillagerProfession profession) {
      return VillagerTrades.TRADES.computeIfAbsent(profession, k -> new Int2ObjectArrayMap());
   }

   @Internal
   public static void modifyVillagerTrades(VillagerProfession profession, Int2ObjectMap<List<ItemListing>> trades) {
      ItemListingManager.TradeChanges changes = currentChanges;
      modifyTrades(trades, changes.tradesRemoved.get(profession), changes.tradesAdded.get(profession));
   }

   @Internal
   public static void modifyWandererTrades(List<ItemListing> generic, List<ItemListing> rare) {
      ItemListingManager.TradeChanges changes = currentChanges;
      Int2ObjectMap<List<ItemListing>> trades = new Int2ObjectArrayMap();
      trades.put(1, generic);
      trades.put(2, rare);
      modifyTrades(trades, changes.specialTradesRemoved.get(EntityType.WANDERING_TRADER), changes.specialTradesAdded.get(EntityType.WANDERING_TRADER));
      if (rare.isEmpty()) {
         rare.add((e, r) -> null);
      }
   }

   private static void modifyTrades(
      Int2ObjectMap<List<ItemListing>> trades, @Nullable List<RemoveNonDataListingListing> removals, @Nullable List<ModItemListing> additions
   ) {
      if (removals != null) {
         ObjectIterator var3 = trades.int2ObjectEntrySet().iterator();

         while (var3.hasNext()) {
            it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry<List<ItemListing>> e = (it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry<List<ItemListing>>)var3.next();
            int level = e.getIntKey();
            ((List)e.getValue()).removeIf(listingx -> {
               for (RemoveNonDataListingListing r : removals) {
                  if (r.matches(level, listingx)) {
                     return true;
                  }
               }

               return false;
            });
         }
      }

      if (additions != null) {
         for (ModItemListing listing : additions) {
            ((List)trades.computeIfAbsent(listing.getLevel(), k -> new ArrayList())).add(listing);
         }
      }
   }

   private static Optional<? extends ModItemListing> parseOrThrow(JsonElement j, ResourceLocation id, DynamicOps<JsonElement> ops) {
      return (Optional<? extends ModItemListing>)ForgeHelper.conditionalCodec(ModItemListing.CODEC).parse(ops, j).getOrThrow();
   }

   public static List<? extends ItemListing> getVillagerListings(VillagerProfession profession, int level) {
      ItemListing[] array = (ItemListing[])getTradeMapForProfession(profession).get(level);
      return array == null ? List.of() : Arrays.stream(array).toList();
   }

   public static List<? extends ItemListing> getSpecialListings(EntityType<?> entityType, int level, Provider provider) {
      if (entityType == EntityType.WANDERING_TRADER) {
         ItemListing[] array = (ItemListing[])VillagerTrades.WANDERING_TRADER_TRADES.get(level);
         return array == null ? List.of() : Arrays.stream(array).toList();
      }

      List<ModItemListing> special = currentChanges.specialTradesAdded.get(entityType);
      if (special == null) {
         return List.of();
      }

      List<ItemListing> listings = new ArrayList<>();

      for (ModItemListing listing : special) {
         if (listing.getLevel() == level) {
            listings.add(listing);
         }
      }

      return listings;
   }

   @Deprecated(forRemoval = true)
   public static List<? extends ItemListing> getSpecialListings(EntityType<?> entityType, int level) {
      return getSpecialListings(entityType, level, Utils.hackyGetRegistryAccess());
   }

   public static void registerSerializer(ResourceLocation id, MapCodec<? extends ModItemListing> trade) {
      RegHelper.register(id, () -> trade, MoonlightRegistry.VILLAGER_TRADES_REGISTRY.key());
   }

   public static void registerSimple(ResourceLocation id, ItemListing instance, int level) {
      ItemListingManager.SpecialListing specialListing = new ItemListingManager.SpecialListing(instance, level);
      registerSerializer(id, specialListing.getCodec());
   }

   private static void rebuildTrades() {
      ItemListingManagerImpl.rebuildTrades();
   }

   private static class SpecialListing implements ModItemListing {
      private final MapCodec<ModItemListing> codec = MapCodec.unit(this);
      private final ItemListing listing;
      private final int level;

      public SpecialListing(ItemListing listing, int level) {
         this.listing = listing;
         this.level = level;
      }

      @Override
      public MapCodec<? extends ModItemListing> getCodec() {
         return this.codec;
      }

      @Nullable
      public MerchantOffer getOffer(Entity trader, RandomSource random) {
         return this.listing.getOffer(trader, random);
      }

      @Override
      public int getLevel() {
         return this.level;
      }
   }

   private record TradeChanges(
      Map<EntityType<?>, List<ModItemListing>> specialTradesAdded,
      Map<VillagerProfession, List<ModItemListing>> tradesAdded,
      Map<EntityType<?>, List<RemoveNonDataListingListing>> specialTradesRemoved,
      Map<VillagerProfession, List<RemoveNonDataListingListing>> tradesRemoved
   ) {
      private static final ItemListingManager.TradeChanges EMPTY = new ItemListingManager.TradeChanges(Map.of(), Map.of(), Map.of(), Map.of());
   }
}
