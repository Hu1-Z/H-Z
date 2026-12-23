package com.raiiiden.packengine.common.init;

import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import com.raiiiden.packengine.pack.loader.PackEnginePack;
import com.raiiiden.packengine.pack.loader.PackEnginePackLoader;
import com.raiiiden.packengine.pack.registry.PackRegistry;
import com.raiiiden.packengine.platform.Platform;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

public final class PackEngineItems {
   public static final ResourceLocation TAB_ID = ResourceLocation.fromNamespaceAndPath("packengine", "packengine_tab");
   private static final Map<ResourceLocation, ItemDefinition> DEFINITIONS_BY_REGISTRY_ID = new LinkedHashMap<>();
   private static final Map<ResourceLocation, PackEngineItem> PACK_ITEMS = new LinkedHashMap<>();
   private static final Map<ResourceLocation, ArmorDefinition> ARMOR_BY_REGISTRY_ID = new LinkedHashMap<>();
   private static final Map<ResourceLocation, PackEngineArmorItem> ARMOR_ITEMS = new LinkedHashMap<>();
   private static boolean created;

   private PackEngineItems() {
   }

   public static synchronized void createPackItems() {
      if (!created) {
         created = true;

         for (PackEnginePack pack : PackEnginePackLoader.getLoadedPacks()) {
            for (ItemDefinition def : pack.getItems()) {
               ResourceLocation registryId = ResourceLocation.fromNamespaceAndPath("packengine", pack.getNamespace() + "_" + def.id());
               DEFINITIONS_BY_REGISTRY_ID.put(registryId, def);
               PackRegistry.register(ResourceLocation.fromNamespaceAndPath(pack.getNamespace(), def.id()), def);
            }

            for (ArmorDefinition def : pack.getArmor()) {
               ARMOR_BY_REGISTRY_ID.put(ResourceLocation.fromNamespaceAndPath("packengine", def.registryPath()), def);
            }
         }
      }
   }

   public static synchronized void registerAll(BiConsumer<ResourceLocation, Item> registrar) {
      DEFINITIONS_BY_REGISTRY_ID.forEach((id, def) -> {
         PackEngineItem item = PACK_ITEMS.computeIfAbsent(id, k -> Platform.get().createItem(def));
         registrar.accept(id, item);
      });
      ARMOR_BY_REGISTRY_ID.forEach((id, def) -> {
         PackEngineArmorItem item = ARMOR_ITEMS.computeIfAbsent(id, k -> Platform.get().createArmorItem(def));
         registrar.accept(id, item);
      });
   }

   public static CreativeModeTab buildTab(Builder builder) {
      return builder.title(Component.translatable("itemGroup.packengine_tab")).icon(() -> {
         if (!PACK_ITEMS.isEmpty()) {
            return new ItemStack((ItemLike)PACK_ITEMS.values().iterator().next());
         }

         List<PackEngineArmorItem> armor = armorForTab(null);
         return armor.isEmpty() ? new ItemStack(Items.PAPER) : new ItemStack((ItemLike)armor.get(0));
      }).displayItems((features, entries) -> {
         List<PackEngineArmorItem> armor = armorForTab(null);
         if (PACK_ITEMS.isEmpty() && armor.isEmpty()) {
            entries.accept(Items.PAPER);
         } else {
            for (PackEngineItem item : PACK_ITEMS.values()) {
               entries.accept(item);
            }

            for (PackEngineArmorItem item : armor) {
               entries.accept(item);
            }
         }
      }).build();
   }

   public static List<PackEngineArmorItem> armorForTab(@Nullable ResourceLocation tab) {
      List<PackEngineArmorItem> out = new ArrayList<>();
      ARMOR_ITEMS.forEach((id, item) -> {
         if (Objects.equals(item.definition().creativeTab(), tab)) {
            out.add(item);
         }
      });
      return out;
   }

   public static List<ResourceLocation> getArmorIds() {
      return Collections.unmodifiableList(new ArrayList<>(ARMOR_BY_REGISTRY_ID.keySet()));
   }

   public static List<PackEngineArmorItem> getArmorItems() {
      return Collections.unmodifiableList(new ArrayList<>(ARMOR_ITEMS.values()));
   }

   @Nullable
   public static ArmorDefinition armorDefinitionFor(ResourceLocation registryId) {
      return ARMOR_BY_REGISTRY_ID.get(registryId);
   }

   public static List<ResourceLocation> getPackItemIds() {
      return Collections.unmodifiableList(new ArrayList<>(DEFINITIONS_BY_REGISTRY_ID.keySet()));
   }

   public static List<PackEngineItem> getPackItems() {
      return Collections.unmodifiableList(new ArrayList<>(PACK_ITEMS.values()));
   }

   public static ItemDefinition definitionFor(ResourceLocation registryId) {
      return DEFINITIONS_BY_REGISTRY_ID.get(registryId);
   }
}
