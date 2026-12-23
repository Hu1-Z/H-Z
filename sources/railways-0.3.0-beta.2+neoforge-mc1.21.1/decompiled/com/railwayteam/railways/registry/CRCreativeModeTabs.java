package com.railwayteam.railways.registry;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.buffer.BlockStateBlockItemGroup;
import com.railwayteam.railways.content.conductor.ConductorCapItem;
import com.railwayteam.railways.multiloader.Env;
import com.railwayteam.railways.registry.neoforge.CRCreativeModeTabsImpl;
import com.railwayteam.railways.registry.neoforge.CRCreativeModeTabsRegistrateDisplayItemsGeneratorImpl;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CreativeModeTab.DisplayItemsGenerator;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.level.block.Block;

public class CRCreativeModeTabs {
   public static ResourceKey<CreativeModeTab> getBaseTabKey() {
      return CRCreativeModeTabsImpl.getBaseTabKey();
   }

   public static ResourceKey<CreativeModeTab> getTracksTabKey() {
      return CRCreativeModeTabsImpl.getTracksTabKey();
   }

   public static ResourceKey<CreativeModeTab> getPalettesTabKey() {
      return CRCreativeModeTabsImpl.getPalettesTabKey();
   }

   public static void register() {
   }

   public static void devLogTabCounts() {
      try {
         CreateRegistrate reg = Railways.registrate();
         ResourceKey<CreativeModeTab> mainKey = getBaseTabKey();
         ResourceKey<CreativeModeTab> tracksKey = getTracksTabKey();
         ResourceKey<CreativeModeTab> palettesKey = getPalettesTabKey();
         int mainItems = 0;
         int mainBlocks = 0;
         int tracksItems = 0;
         int tracksBlocks = 0;
         int palettesItems = 0;
         int palettesBlocks = 0;

         for (RegistryEntry<Item, Item> e : reg.getAll(Registries.ITEM)) {
            if (CRCreativeModeTabsRegistrateDisplayItemsGeneratorImpl.isInCreativeTab(e, mainKey)) {
               mainItems++;
            }

            if (CRCreativeModeTabsRegistrateDisplayItemsGeneratorImpl.isInCreativeTab(e, tracksKey)) {
               tracksItems++;
            }

            if (CRCreativeModeTabsRegistrateDisplayItemsGeneratorImpl.isInCreativeTab(e, palettesKey)) {
               palettesItems++;
            }
         }

         for (RegistryEntry<Block, Block> e : reg.getAll(Registries.BLOCK)) {
            if (CRCreativeModeTabsRegistrateDisplayItemsGeneratorImpl.isInCreativeTab(e, mainKey)) {
               mainBlocks++;
            }

            if (CRCreativeModeTabsRegistrateDisplayItemsGeneratorImpl.isInCreativeTab(e, tracksKey)) {
               tracksBlocks++;
            }

            if (CRCreativeModeTabsRegistrateDisplayItemsGeneratorImpl.isInCreativeTab(e, palettesKey)) {
               palettesBlocks++;
            }
         }

         Railways.LOGGER
            .info(
               "[Dev] Creative tab assignment -> main: {} items, {} blocks | tracks: {} items, {} blocks | palettes: {} items, {} blocks",
               new Object[]{mainItems, mainBlocks, tracksItems, tracksBlocks, palettesItems, palettesBlocks}
            );
      } catch (Throwable t) {
         Railways.LOGGER.debug("[Dev] Failed to log creative tab assignment counts", t);
      }
   }

   public static final class RegistrateDisplayItemsGenerator implements DisplayItemsGenerator {
      private final CRCreativeModeTabs.Tabs tab;
      private static final DyeColor[] COLOR_ORDER = new DyeColor[]{
         DyeColor.RED,
         DyeColor.ORANGE,
         DyeColor.YELLOW,
         DyeColor.LIME,
         DyeColor.GREEN,
         DyeColor.LIGHT_BLUE,
         DyeColor.CYAN,
         DyeColor.BLUE,
         DyeColor.PURPLE,
         DyeColor.MAGENTA,
         DyeColor.PINK,
         DyeColor.BROWN,
         DyeColor.BLACK,
         DyeColor.GRAY,
         DyeColor.LIGHT_GRAY,
         DyeColor.WHITE
      };

      public RegistrateDisplayItemsGenerator(CRCreativeModeTabs.Tabs tab) {
         this.tab = tab;
      }

      private static Predicate<Item> makeExclusionPredicate() {
         Set<Item> exclusions = new ReferenceOpenHashSet();

         for (ItemProviderEntry<?, ?> entry : List.of()) {
            exclusions.add(entry.asItem());
         }

         return item -> exclusions.contains(item) || item instanceof SequencedAssemblyItem;
      }

      private static List<CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering> makeOrderings() {
         List<CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering> orderings = new ReferenceArrayList();
         Map<ItemProviderEntry<?, ?>, ItemProviderEntry<?, ?>> simpleBeforeOrderings = Map.of();
         Map<ItemProviderEntry<?, ?>, ItemProviderEntry<?, ?>> simpleAfterOrderings = Map.of(
            CRBlocks.CONDUCTOR_WHISTLE_FLAG,
            (ItemProviderEntry<?, ?>)CRItems.ITEM_CONDUCTOR_CAP.get(DyeColor.RED),
            CRItems.REMOTE_LENS,
            CRBlocks.CONDUCTOR_WHISTLE_FLAG,
            CRBlocks.CONDUCTOR_VENT,
            CRItems.REMOTE_LENS,
            CRBlocks.MANGROVE_TRACK,
            CRBlocks.SPRUCE_TRACK,
            CRBlocks.CRIMSON_TRACK,
            CRBlocks.WARPED_TRACK
         );
         simpleBeforeOrderings.forEach(
            (entry, otherEntry) -> orderings.add(CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering.before(entry.asItem(), otherEntry.asItem()))
         );
         simpleAfterOrderings.forEach(
            (entry, otherEntry) -> orderings.add(CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering.after(entry.asItem(), otherEntry.asItem()))
         );
         return orderings;
      }

      private static Function<Item, ItemStack> makeStackFunc() {
         Map<Item, Function<Item, ItemStack>> factories = new Reference2ReferenceOpenHashMap();
         Map<ItemProviderEntry<?, ?>, Function<Item, ItemStack>> simpleFactories = Map.of();
         simpleFactories.forEach((entry, factory) -> factories.put(entry.asItem(), (Function<Item, ItemStack>)factory));
         return item -> {
            Function<Item, ItemStack> factory = factories.get(item);
            return factory != null ? factory.apply(item) : new ItemStack(item);
         };
      }

      private static Function<Item, TabVisibility> makeVisibilityFunc() {
         Map<Item, TabVisibility> visibilities = new Reference2ObjectOpenHashMap();
         Map<ItemProviderEntry<?, ?>, TabVisibility> simpleVisibilities = Map.of();
         simpleVisibilities.forEach((entryx, factory) -> visibilities.put(entryx.asItem(), factory));

         for (ItemEntry<ConductorCapItem> entry : CRItems.ITEM_CONDUCTOR_CAP.values()) {
            ConductorCapItem item = (ConductorCapItem)entry.get();
            if (item.color != DyeColor.RED) {
               visibilities.put(item, TabVisibility.SEARCH_TAB_ONLY);
            }
         }

         return itemx -> {
            TabVisibility visibility = visibilities.get(itemx);
            return visibility != null ? visibility : TabVisibility.PARENT_AND_SEARCH_TABS;
         };
      }

      public void accept(ItemDisplayParameters pParameters, Output output) {
         Predicate<Item> exclusionPredicate = makeExclusionPredicate();
         List<CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering> orderings = makeOrderings();
         Function<Item, ItemStack> stackFunc = makeStackFunc();
         Function<Item, TabVisibility> visibilityFunc = makeVisibilityFunc();
         ResourceKey<CreativeModeTab> tab = this.tab.getKey();
         List<Item> items = new LinkedList<>();
         Predicate<Item> is3d = Env.unsafeRunForDist(
            () -> () -> item -> Minecraft.getInstance().getItemRenderer().getModel(new ItemStack(item), null, null, 0).isGui3d(), () -> () -> item -> false
         );
         items.addAll(this.collectItems(tab, is3d, true, exclusionPredicate));
         items.addAll(this.collectBlocks(tab, exclusionPredicate));
         items.addAll(this.collectItems(tab, is3d, false, exclusionPredicate));
         Railways.LOGGER.info("[Dev] Creative tab {} will display {} entries", tab.location(), items.size());
         applyOrderings(items, orderings);
         outputAll(output, items, stackFunc, visibilityFunc);
      }

      private List<Item> collectBlocks(ResourceKey<CreativeModeTab> tab, Predicate<Item> exclusionPredicate) {
         List<Item> items = new ReferenceArrayList();

         for (RegistryEntry<Block, Block> entry : Railways.registrate().getAll(Registries.BLOCK)) {
            if (isInCreativeTab(entry, tab)) {
               Object obj = entry.get();
               if (obj instanceof BlockStateBlockItemGroup.GroupedBlock) {
                  BlockStateBlockItemGroup<?, ?> group = BlockStateBlockItemGroup.get(entry.getId());

                  for (ItemEntry<?> itemEntry : group.getItems()) {
                     Item item = ((Item)itemEntry.get()).asItem();
                     if (item != Items.AIR && !exclusionPredicate.test(item)) {
                        items.add(item);
                     }
                  }
               } else if (obj instanceof Block block) {
                  Item item = block.asItem();
                  if (item != Items.AIR && !exclusionPredicate.test(item)) {
                     items.add(item);
                  }
               }
            }
         }

         return new ReferenceArrayList(new ReferenceLinkedOpenHashSet(items));
      }

      private List<Item> collectItems(ResourceKey<CreativeModeTab> tab, Predicate<Item> is3d, boolean special, Predicate<Item> exclusionPredicate) {
         List<Item> items = new ReferenceArrayList();

         for (RegistryEntry<Item, ?> entry : Railways.registrate().getAll(Registries.ITEM)) {
            if (isInCreativeTab(entry, tab)) {
               Item item = (Item)entry.get();
               if (!(item instanceof BlockItem) && is3d.test(item) == special && !exclusionPredicate.test(item)) {
                  items.add(item);
               }
            }
         }

         return items;
      }

      private static boolean isInCreativeTab(RegistryEntry<?, ?> entry, ResourceKey<CreativeModeTab> tab) {
         return CRCreativeModeTabsRegistrateDisplayItemsGeneratorImpl.isInCreativeTab(entry, tab);
      }

      private static void applyOrderings(List<Item> items, List<CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering> orderings) {
         for (CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering ordering : orderings) {
            int anchorIndex = items.indexOf(ordering.anchor());
            if (anchorIndex != -1) {
               Item item = ordering.item();
               int itemIndex = items.indexOf(item);
               if (itemIndex != -1) {
                  items.remove(itemIndex);
                  if (itemIndex < anchorIndex) {
                     anchorIndex--;
                  }
               }

               if (ordering.type() == CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering.Type.AFTER) {
                  items.add(anchorIndex + 1, item);
               } else {
                  items.add(anchorIndex, item);
               }
            }
         }
      }

      private static void outputAll(Output output, List<Item> items, Function<Item, ItemStack> stackFunc, Function<Item, TabVisibility> visibilityFunc) {
         for (Item item : items) {
            output.accept(stackFunc.apply(item), visibilityFunc.apply(item));
         }
      }

      private record ItemOrdering(Item item, Item anchor, CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering.Type type) {
         public static CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering before(Item item, Item anchor) {
            return new CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering(
               item, anchor, CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering.Type.BEFORE
            );
         }

         public static CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering after(Item item, Item anchor) {
            return new CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering(
               item, anchor, CRCreativeModeTabs.RegistrateDisplayItemsGenerator.ItemOrdering.Type.AFTER
            );
         }

         public enum Type {
            BEFORE,
            AFTER;
         }
      }
   }

   public record TabInfo(ResourceKey<CreativeModeTab> key, CreativeModeTab tab) {
   }

   public enum Tabs {
      MAIN(CRCreativeModeTabs::getBaseTabKey),
      TRACK(CRCreativeModeTabs::getTracksTabKey),
      PALETTES(CRCreativeModeTabs::getPalettesTabKey);

      private final Supplier<ResourceKey<CreativeModeTab>> keySupplier;

      Tabs(Supplier<ResourceKey<CreativeModeTab>> keySupplier) {
         this.keySupplier = keySupplier;
      }

      public ResourceKey<CreativeModeTab> getKey() {
         return this.keySupplier.get();
      }
   }
}
