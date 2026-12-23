package com.copycatsplus.copycats;

import com.copycatsplus.copycats.config.FeatureToggle;
import com.copycatsplus.copycats.neoforge.CCCreativeTabsImpl;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab.DisplayItemsGenerator;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.CreativeModeTab.Output;
import org.jetbrains.annotations.NotNull;

public class CCCreativeTabs {
   public static final List<@NotNull ItemProviderEntry<? extends FeatureElement, ? extends FeatureElement>> DECORATIVE = List.of(
      CCBlocks.COPYCAT_BLOCK,
      CCBlocks.COPYCAT_SLAB,
      CCBlocks.COPYCAT_STAIRS,
      CCBlocks.COPYCAT_VERTICAL_STAIRS,
      CCBlocks.COPYCAT_FENCE,
      CCBlocks.COPYCAT_WALL,
      CCBlocks.COPYCAT_VERTICAL_STEP,
      CCBlocks.COPYCAT_BEAM,
      CCBlocks.COPYCAT_SLICE,
      CCBlocks.COPYCAT_VERTICAL_SLICE,
      CCBlocks.COPYCAT_CORNER_SLICE,
      CCBlocks.COPYCAT_GHOST_BLOCK,
      CCBlocks.COPYCAT_LAYER,
      CCBlocks.COPYCAT_HALF_PANEL,
      CCBlocks.COPYCAT_PANE,
      CCBlocks.COPYCAT_FLAT_PANE,
      CCBlocks.COPYCAT_BYTE,
      CCBlocks.COPYCAT_BYTE_PANEL,
      CCBlocks.COPYCAT_BOARD,
      CCItems.COPYCAT_CATWALK,
      CCItems.COPYCAT_BOX,
      CCBlocks.COPYCAT_HALF_LAYER,
      CCBlocks.COPYCAT_VERTICAL_HALF_LAYER,
      CCBlocks.COPYCAT_STACKED_HALF_LAYER,
      CCBlocks.COPYCAT_SLOPE,
      CCBlocks.COPYCAT_VERTICAL_SLOPE,
      CCBlocks.COPYCAT_SLOPE_LAYER
   );
   public static final List<ItemProviderEntry<? extends FeatureElement, ? extends FeatureElement>> FUNCTIONAL = List.of(
      CCBlocks.COPYCAT_DOOR,
      CCBlocks.COPYCAT_IRON_DOOR,
      CCBlocks.COPYCAT_SLIDING_DOOR,
      CCBlocks.COPYCAT_FOLDING_DOOR,
      CCBlocks.COPYCAT_TRAPDOOR,
      CCBlocks.COPYCAT_IRON_TRAPDOOR,
      CCBlocks.COPYCAT_FENCE_GATE,
      CCBlocks.COPYCAT_WOODEN_BUTTON,
      CCBlocks.COPYCAT_STONE_BUTTON,
      CCBlocks.COPYCAT_WOODEN_PRESSURE_PLATE,
      CCBlocks.COPYCAT_STONE_PRESSURE_PLATE,
      CCBlocks.COPYCAT_LIGHT_WEIGHTED_PRESSURE_PLATE,
      CCBlocks.COPYCAT_HEAVY_WEIGHTED_PRESSURE_PLATE,
      CCBlocks.COPYCAT_LADDER,
      CCBlocks.COPYCAT_FLUID_PIPE,
      CCBlocks.COPYCAT_SHAFT,
      CCBlocks.COPYCAT_COGWHEEL,
      CCBlocks.COPYCAT_LARGE_COGWHEEL
   );

   @ExpectPlatform
   @Transformed
   public static void setCreativeTab() {
      CCCreativeTabsImpl.setCreativeTab();
   }

   @ExpectPlatform
   @Transformed
   public static CreativeModeTab getBaseTab() {
      return CCCreativeTabsImpl.getBaseTab();
   }

   @ExpectPlatform
   @Transformed
   public static ResourceKey<CreativeModeTab> getBaseTabKey() {
      return CCCreativeTabsImpl.getBaseTabKey();
   }

   @ExpectPlatform
   @Transformed
   public static CreativeModeTab getFunctionalTab() {
      return CCCreativeTabsImpl.getFunctionalTab();
   }

   @ExpectPlatform
   @Transformed
   public static ResourceKey<CreativeModeTab> getFunctionalTabKey() {
      return CCCreativeTabsImpl.getFunctionalTabKey();
   }

   public record AdvancedDisplayGenerator(
      List<ItemProviderEntry<? extends FeatureElement, ? extends FeatureElement>> items, Supplier<CreativeModeTab> currentTab
   ) implements DisplayItemsGenerator {
      private List<CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering> makeOrderings() {
         List<CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering> orderings = new ReferenceArrayList();
         Map<ItemProviderEntry<?, ?>, ItemProviderEntry<?, ?>> simpleBeforeOrderings = Map.of(
            CCBlocks.COPYCAT_WOODEN_BUTTON,
            CCBlocks.COPYCAT_STONE_BUTTON,
            CCBlocks.COPYCAT_WOODEN_PRESSURE_PLATE,
            CCBlocks.COPYCAT_STONE_PRESSURE_PLATE,
            CCBlocks.COPYCAT_LIGHT_WEIGHTED_PRESSURE_PLATE,
            CCBlocks.COPYCAT_HEAVY_WEIGHTED_PRESSURE_PLATE
         );
         Map<ItemProviderEntry<?, ?>, ItemProviderEntry<?, ?>> simpleAfterOrderings = Map.of(
            CCBlocks.COPYCAT_IRON_TRAPDOOR,
            CCBlocks.COPYCAT_TRAPDOOR,
            CCBlocks.COPYCAT_IRON_DOOR,
            CCBlocks.COPYCAT_DOOR,
            CCBlocks.COPYCAT_SLIDING_DOOR,
            CCBlocks.COPYCAT_FOLDING_DOOR
         );
         simpleBeforeOrderings.forEach((entry, otherEntry) -> {
            if (this.items.contains(entry) && this.items.contains(otherEntry)) {
               orderings.add(CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering.before(entry.asItem(), otherEntry.asItem()));
            }
         });
         simpleAfterOrderings.forEach((entry, otherEntry) -> {
            if (this.items.contains(entry) && this.items.contains(otherEntry)) {
               orderings.add(CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering.after(entry.asItem(), otherEntry.asItem()));
            }
         });
         return orderings;
      }

      public void accept(ItemDisplayParameters parameters, Output output) {
         List<CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering> orderings = this.makeOrderings();
         List<Item> itemList = new LinkedList<>(this.items.stream().map(ItemProviderEntry::asItem).toList());
         applyOrderings(itemList, orderings);

         for (Item item : itemList) {
            if (FeatureToggle.isEnabled(BuiltInRegistries.ITEM.getKey(item))) {
               output.accept(item);
            }
         }
      }

      private static void applyOrderings(List<Item> items, List<CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering> orderings) {
         for (CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering ordering : orderings) {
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

               if (ordering.type() == CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering.Type.AFTER) {
                  items.add(anchorIndex + 1, item);
               } else {
                  items.add(anchorIndex, item);
               }
            }
         }
      }

      private record ItemOrdering(Item item, Item anchor, CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering.Type type) {
         public static CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering before(Item item, Item anchor) {
            return new CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering(item, anchor, CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering.Type.BEFORE);
         }

         public static CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering after(Item item, Item anchor) {
            return new CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering(item, anchor, CCCreativeTabs.AdvancedDisplayGenerator.ItemOrdering.Type.AFTER);
         }

         public enum Type {
            BEFORE,
            AFTER;
         }
      }
   }
}
