package snownee.kiwi;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.jetbrains.annotations.Nullable;
import snownee.kiwi.item.ItemCategoryFiller;
import snownee.kiwi.util.KUtil;

public class GroupSetting {
   private final String[] groups;
   private final String @Nullable [] after;
   private final List<ItemCategoryFiller> fillers = Lists.newArrayList();

   public static GroupSetting of(KiwiModule.Category category, @Nullable GroupSetting preset) {
      if (preset != null) {
         if (category.value().length == 0 && category.after().length == 0) {
            return preset;
         }

         if (category.value().length == 0) {
            return new GroupSetting(preset.groups, category.after());
         }
      }

      return new GroupSetting(category.value(), category.after());
   }

   public GroupSetting(String[] groups, String @Nullable [] after) {
      this.groups = groups;
      this.after = after != null && after.length != 0 ? after : null;
   }

   @Override
   public String toString() {
      return new ToStringBuilder(this).append("groups", Arrays.toString(this.groups)).append("after", Arrays.toString(this.after)).toString();
   }

   public void apply(ItemCategoryFiller filler) {
      this.fillers.add(filler);
   }

   public void postApply() {
      List<ResourceKey<CreativeModeTab>> tabKeys = Stream.of(this.groups).map($ -> {
         ResourceKey<CreativeModeTab> tab = Kiwi.getGroup($);
         return tab != null ? tab : ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.parse($));
      }).toList();
      IEventBus eventBus = Objects.requireNonNull(ModContext.get("kiwi").modContainer.getEventBus());

      for (ResourceKey<CreativeModeTab> tabKey : tabKeys) {
         eventBus.addListener(
            event -> {
               if (event.getTabKey().equals(tabKey)) {
                  List<Item> afterItems = this.after == null
                     ? List.of()
                     : Stream.of(this.after)
                        .map(KUtil::RL)
                        .filter(Objects::nonNull)
                        .<Item>map(BuiltInRegistries.ITEM::get)
                        .filter(Predicate.not(Items.AIR::equals))
                        .toList();
                  List<ItemStack> items = Lists.newArrayList();

                  for (ItemCategoryFiller filler : this.fillers) {
                     CreativeModeTab tab = (CreativeModeTab)BuiltInRegistries.CREATIVE_MODE_TAB.get(tabKey);
                     if (tab != null) {
                        filler.fillItemCategory(tab, event.getFlags(), event.hasPermissions(), items);
                     }
                  }

                  items = getEnabledStacks(items, event.getFlags());
                  addAfter(items, event, afterItems);
               }
            }
         );
      }
   }

   private static void addAfter(List<ItemStack> toAdd, BuildCreativeModeTabContentsEvent event, Collection<Item> afterItems) {
      ObjectSortedSet<ItemStack> parentEntries = event.getParentEntries();
      ItemStack lastFound = ItemStack.EMPTY;

      for (Item item : afterItems) {
         ItemStack stack = new ItemStack(item);
         if (parentEntries.contains(stack)) {
            lastFound = stack;
         }
      }

      ItemStack prev = ItemStack.EMPTY;

      for (int i = 0; i < toAdd.size(); i++) {
         ItemStack item = toAdd.get(i);
         if (i == 0) {
            if (lastFound.isEmpty()) {
               event.accept(item, TabVisibility.PARENT_AND_SEARCH_TABS);
            } else {
               event.insertAfter(lastFound, item, TabVisibility.PARENT_AND_SEARCH_TABS);
            }
         } else {
            event.insertAfter(prev, item, TabVisibility.PARENT_AND_SEARCH_TABS);
         }

         prev = item;
      }
   }

   private static List<ItemStack> getEnabledStacks(List<ItemStack> newStacks, FeatureFlagSet enabledFeatures) {
      return newStacks.stream().allMatch($ -> isEnabled($, enabledFeatures))
         ? newStacks
         : newStacks.stream().filter($ -> isEnabled($, enabledFeatures)).toList();
   }

   private static boolean isEnabled(ItemStack stack, FeatureFlagSet enabledFeatures) {
      return stack.getItem().isEnabled(enabledFeatures);
   }
}
