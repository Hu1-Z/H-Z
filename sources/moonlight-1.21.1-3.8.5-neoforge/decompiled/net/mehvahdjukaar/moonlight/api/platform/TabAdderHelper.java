package net.mehvahdjukaar.moonlight.api.platform;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.configs.ModConfigHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

public class TabAdderHelper {
   private static final Predicate<String> NOTHING_ENABLED = f -> false;
   private RegHelper.ItemToTabEvent event;
   private final Predicate<String> isFeatureEnabled;

   public TabAdderHelper(RegHelper.ItemToTabEvent event, ModConfigHolder configs) {
      this(event, configs::isFeatureEnabled);
   }

   public TabAdderHelper(RegHelper.ItemToTabEvent event, Predicate<String> isFeatureEnabled) {
      this.event = event;
      this.isFeatureEnabled = isFeatureEnabled;
   }

   public TabAdderHelper intoSingleTab(@Nullable RegSupplier<CreativeModeTab> tab) {
      return this.intoSingleTab(tab == null ? null : tab.getKey());
   }

   public TabAdderHelper intoSingleTab(@Nullable ResourceKey<CreativeModeTab> tab) {
      if (tab != null) {
         this.event = new TabAdderHelper.SingleTabRedirect(this.event, tab);
      }

      return this;
   }

   public TabAdderHelper when(boolean condition) {
      return condition ? this : new TabAdderHelper(this.event, NOTHING_ENABLED);
   }

   public RegHelper.ItemToTabEvent event() {
      return this.event;
   }

   public static boolean anyItemTagExists(String... tags) {
      for (String t : tags) {
         if (BuiltInRegistries.ITEM.getTag(TagKey.create(Registries.ITEM, ResourceLocation.parse(t))).isPresent()) {
            return true;
         }
      }

      return false;
   }

   public void before(TagKey<Item> target, ResourceKey<CreativeModeTab> tab, String feature, Supplier<?>... items) {
      this.before(i -> i.is(target), tab, feature, items);
   }

   public void before(ItemLike target, ResourceKey<CreativeModeTab> tab, String feature, Supplier<?>... items) {
      this.before(i -> i.is(target.asItem()), tab, feature, items);
   }

   public void before(String targetId, ResourceKey<CreativeModeTab> tab, String feature, Supplier<?>... items) {
      find(targetId).ifPresent(target -> this.before(target, tab, feature, items));
   }

   public void before(Predicate<ItemStack> target, ResourceKey<CreativeModeTab> tab, String feature, Supplier<?>... items) {
      if (this.isFeatureEnabled.test(feature)) {
         unwrap(items, stacks -> this.event.addBefore(tab, target, stacks));
      }
   }

   public void after(TagKey<Item> target, ResourceKey<CreativeModeTab> tab, String feature, Supplier<?>... items) {
      this.after(i -> i.is(target), tab, feature, items);
   }

   public void after(ItemLike target, ResourceKey<CreativeModeTab> tab, String feature, Supplier<?>... items) {
      this.after(i -> i.is(target.asItem()), tab, feature, items);
   }

   public void after(String targetId, ResourceKey<CreativeModeTab> tab, String feature, Supplier<?>... items) {
      find(targetId).ifPresent(target -> this.after(target, tab, feature, items));
   }

   public void after(Predicate<ItemStack> target, ResourceKey<CreativeModeTab> tab, String feature, Supplier<?>... items) {
      if (this.isFeatureEnabled.test(feature)) {
         unwrap(items, stacks -> this.event.addAfter(tab, target, stacks));
      }
   }

   public void add(ResourceKey<CreativeModeTab> tab, String feature, Supplier<?>... items) {
      if (this.isFeatureEnabled.test(feature)) {
         unwrap(items, stacks -> this.event.add(tab, stacks));
      }
   }

   private static Optional<Item> find(String itemId) {
      return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(itemId));
   }

   private static void unwrap(Supplier<?>[] items, Consumer<ItemStack[]> action) {
      List<ItemStack> stacks = new ArrayList<>();

      for (Supplier<?> s : items) {
         flatten(s.get(), stacks);
      }

      if (!stacks.isEmpty()) {
         action.accept(stacks.toArray(ItemStack[]::new));
      }
   }

   private static void flatten(Object o, List<ItemStack> out) {
      if (o instanceof ItemStack stack) {
         out.add(stack);
      } else if (o instanceof ItemLike item) {
         ItemStack stack = item.asItem().getDefaultInstance();
         if (stack.isEmpty()) {
            throw new IllegalStateException(
               "Tried to add empty item " + item + " to a creative tab. Something probably called asItem before items were registered"
            );
         }

         out.add(stack);
      } else if (o instanceof Collection) {
         for (Object i : (Collection)o) {
            flatten(i, out);
         }
      } else {
         if (!(o instanceof Object[] a)) {
            throw new IllegalArgumentException("Don't know how to add " + o + " to a creative tab");
         }

         for (Object i : a) {
            flatten(i, out);
         }
      }
   }

   private record SingleTabRedirect(RegHelper.ItemToTabEvent parent, ResourceKey<CreativeModeTab> target, List<ItemStack> alreadyAdded)
      implements RegHelper.ItemToTabEvent {
      SingleTabRedirect(RegHelper.ItemToTabEvent parent, ResourceKey<CreativeModeTab> target) {
         this(parent, target, new ArrayList<>());
      }

      @Override
      public ItemDisplayParameters getParameters() {
         return this.parent.getParameters();
      }

      @Override
      public CreativeModeTab getTab() {
         return this.parent.getTab();
      }

      @Override
      public void addItems(ResourceKey<CreativeModeTab> tab, @Nullable Predicate<ItemStack> anchor, boolean after, List<ItemStack> items) {
         List<ItemStack> unseen = new ArrayList<>();

         for (ItemStack stack : items) {
            if (this.isNew(stack)) {
               unseen.add(stack);
            }
         }

         if (!unseen.isEmpty()) {
            this.parent.addItems(this.target, null, true, unseen);
         }
      }

      @Override
      public void remove(ResourceKey<CreativeModeTab> tab, Predicate<ItemStack> condition) {
         this.parent.remove(tab, condition);
      }

      private boolean isNew(ItemStack stack) {
         for (ItemStack s : this.alreadyAdded) {
            if (ItemStack.isSameItemSameComponents(s, stack)) {
               return false;
            }
         }

         this.alreadyAdded.add(stack);
         return true;
      }
   }
}
