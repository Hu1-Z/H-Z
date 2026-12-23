package com.yuushya.registries;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

public class YuushyaCreativeModeTab {
   private static final Map<String, RegistrySupplier<CreativeModeTab>> TABS = new HashMap<>();
   public static final DeferredRegister<CreativeModeTab> REGISTER_TABS = DeferredRegister.create("yuushya", Registries.CREATIVE_MODE_TAB);
   public static final RegistrySupplier<CreativeModeTab> YUUSHYA_ITEM = create(
      "item", () -> YuushyaRegistries.ITEMS.getInstanceOrDefault("form_trans_item", Items.APPLE)
   );

   private YuushyaCreativeModeTab() {
   }

   public static RegistrySupplier<CreativeModeTab> _create(String name, Supplier<Item> item) {
      return REGISTER_TABS.register(
         ResourceLocation.fromNamespaceAndPath("yuushya", name),
         () -> CreativeTabRegistry.create(Component.translatable("itemGroup.yuushya." + name), () -> new ItemStack((ItemLike)item.get()))
      );
   }

   public static RegistrySupplier<CreativeModeTab> create(String name, Supplier<Item> item) {
      if (!TABS.containsKey(name)) {
         TABS.put(name, _create(name, item));
      }

      return TABS.get(name);
   }

   public static void register(String name, String icon) {
      create(
         name,
         () -> icon.contains(":")
            ? (Item)BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(icon))
            : YuushyaRegistries.ITEMS.getInstanceOrDefault(icon, Items.APPLE)
      );
   }

   public static RegistrySupplier<CreativeModeTab> toGroup(String creativeModeTab) {
      return TABS.getOrDefault(creativeModeTab, YUUSHYA_ITEM);
   }
}
