package com.raiiiden.fracturepoint.init;

import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.FracturePack;
import com.raiiiden.fracturepoint.pack.FracturePackLoader;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.fracturepoint.pack.ItemInfo;
import com.raiiiden.fracturepoint.pack.TabDefinition;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent.RegisterHelper;

public final class FPTabs {
   private static final Set<ResourceLocation> TAB_IDS = new HashSet<>();
   private static final Set<String> SLOT_WORDS = Set.of("helmet", "chestplate", "vest", "uniform", "leggings", "boots", "shoulderpads", "backpack", "balaclava");

   private FPTabs() {
   }

   public static void registerPackTabs(RegisterHelper<CreativeModeTab> helper) {
      ResourceLocation previous = null;

      for (FracturePack pack : FracturePackLoader.packs()) {
         for (TabDefinition tab : pack.tabs()) {
            List<ResourceLocation> members = members(pack, tab);
            Builder builder = CreativeModeTab.builder().title(tab.name()).icon(() -> icon(tab, members)).displayItems((features, output) -> {
               for (ResourceLocation id : members) {
                  Item item = (Item)BuiltInRegistries.ITEM.get(id);
                  if (item != null && item != Items.AIR) {
                     output.accept(item);
                  }
               }
            });
            if (previous != null) {
               builder.withTabsBefore(new ResourceKey[]{ResourceKey.create(Registries.CREATIVE_MODE_TAB, previous)});
            }

            helper.register(tab.registryName(), builder.build());
            TAB_IDS.add(tab.registryName());
            previous = tab.registryName();
         }
      }
   }

   public static void armorFirst(BuildCreativeModeTabContentsEvent event) {
      if (TAB_IDS.contains(event.getTabKey().location())) {
         List<ItemStack> armor = new ArrayList<>();
         ObjectBidirectionalIterator i = event.getParentEntries().iterator();

         while (i.hasNext()) {
            ItemStack stack = (ItemStack)i.next();
            if (stack.getItem() instanceof PackEngineArmorItem) {
               armor.add(stack);
            }
         }

         armor = sortArmor(armor);

         for (int ix = armor.size() - 1; ix >= 0; ix--) {
            ItemStack stack = armor.get(ix);
            TabVisibility visibility = event.getSearchEntries().contains(stack) ? TabVisibility.PARENT_AND_SEARCH_TABS : TabVisibility.PARENT_TAB_ONLY;
            event.remove(stack, TabVisibility.PARENT_AND_SEARCH_TABS);
            event.insertFirst(stack, visibility);
         }
      }
   }

   static List<ItemStack> sortArmor(List<ItemStack> armor) {
      List<String[]> parts = new ArrayList<>();
      Set<String> families = new HashSet<>();

      for (ItemStack stack : armor) {
         String[] split = split(id(stack));
         parts.add(split);
         families.add(split[0]);
      }

      Map<String, Integer> setOrder = new HashMap<>();
      List<Integer> order = new ArrayList<>();

      for (int i = 0; i < armor.size(); i++) {
         String[] split = parts.get(i);
         String faction = split[0].split("_")[0];
         if (families.contains(faction)) {
            split[0] = faction;
         }

         setOrder.putIfAbsent(split[0], setOrder.size());
         setOrder.putIfAbsent(split[0] + "|" + split[1], setOrder.size());
         order.add(i);
      }

      order.sort(
         Comparator.<Integer>comparingInt(ix -> setOrder.get(parts.get(ix)[0]))
            .thenComparingInt(ix -> setOrder.get(parts.get(ix)[0] + "|" + parts.get(ix)[1]))
            .thenComparingInt(ix -> rank(armor.get(ix)))
            .thenComparingInt(ix -> ix)
      );
      List<ItemStack> sorted = new ArrayList<>();

      for (int i : order) {
         sorted.add(armor.get(i));
      }

      return sorted;
   }

   private static String id(ItemStack stack) {
      ArmorDefinition definition = Gear.of(stack);
      return definition != null ? definition.info().id() : ((PackEngineArmorItem)stack.getItem()).definition().id();
   }

   private static String[] split(String id) {
      String[] words = id.split("_");
      int first = -1;
      int last = -1;

      for (int i = 0; i < words.length; i++) {
         if (SLOT_WORDS.contains(words[i])) {
            if (first < 0) {
               first = i;
            }

            last = i;
         }
      }

      if (first < 0) {
         return new String[]{id, ""};
      }

      String family = first == 0 ? words[0] : String.join("_", Arrays.copyOfRange(words, 0, first));
      return new String[]{family, String.join("_", Arrays.copyOfRange(words, last + 1, words.length))};
   }

   private static int rank(ItemStack stack) {
      ArmorDefinition definition = Gear.of(stack);
      if (definition == null) {
         return 7;
      }

      return switch (definition.category()) {
         case HELMET, HEADGEAR, MASK -> 0;
         case CHESTPLATE, VEST -> 1;
         case SHOULDERPADS -> 2;
         case BACKPACK -> 3;
         case UNIFORM -> 4;
         case LEGGINGS -> 5;
         case BOOTS -> 6;
         default -> 7;
      };
   }

   private static List<ResourceLocation> members(FracturePack pack, TabDefinition tab) {
      List<ResourceLocation> members = new ArrayList<>();
      List<ItemInfo> infos = new ArrayList<>();
      pack.goggles().forEach(definition -> infos.add(definition.info()));
      pack.patches().forEach(definition -> infos.add(definition.info()));
      pack.accessories().forEach(definition -> infos.add(definition.info()));
      String fallback = pack.tabs().get(0).id();

      for (ItemInfo info : infos) {
         String wanted = info.creativeTab().isBlank() ? fallback : info.creativeTab();
         if (wanted.equals(tab.id())) {
            members.add(info.registryName());
         }
      }

      members.addAll(tab.extraItems());
      return members;
   }

   private static ItemStack icon(TabDefinition tab, List<ResourceLocation> members) {
      ResourceLocation id = tab.icon() != null ? tab.icon() : (members.isEmpty() ? null : members.get(0));
      Item item = id == null ? null : (Item)BuiltInRegistries.ITEM.get(id);
      return item != null && item != Items.AIR ? new ItemStack(item) : new ItemStack(Items.IRON_CHESTPLATE);
   }
}
