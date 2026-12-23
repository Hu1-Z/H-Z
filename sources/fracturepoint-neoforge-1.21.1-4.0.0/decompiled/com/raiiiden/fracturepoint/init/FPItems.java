package com.raiiiden.fracturepoint.init;

import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.item.AccessoryItem;
import com.raiiiden.fracturepoint.item.BackpackUpgradeItem;
import com.raiiiden.fracturepoint.item.BatteryItem;
import com.raiiiden.fracturepoint.item.FsbShieldItem;
import com.raiiiden.fracturepoint.item.GogglesItem;
import com.raiiiden.fracturepoint.item.LensItem;
import com.raiiiden.fracturepoint.item.MeleeWeaponItem;
import com.raiiiden.fracturepoint.item.PatchItem;
import com.raiiiden.fracturepoint.pack.AccessoryDefinition;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import com.raiiiden.fracturepoint.pack.PackContent;
import com.raiiiden.fracturepoint.pack.PatchDefinition;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent.RegisterHelper;

public final class FPItems {
   public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, "fracturepoint");
   private static final Map<ResourceLocation, Item> PACK_ITEMS = new LinkedHashMap<>();
   public static final DeferredHolder<Item, Item> RAW_FIBER = material("raw_fiber");
   public static final DeferredHolder<Item, Item> RESIN = material("resin");
   public static final DeferredHolder<Item, Item> STEEL_BLEND = material("steel_blend");
   public static final DeferredHolder<Item, Item> STEEL_PLATE = material("steel_plate");
   public static final DeferredHolder<Item, Item> KEVLAR_FIBER = material("kevlar_fiber");
   public static final DeferredHolder<Item, Item> WOVEN_KEVLAR = material("woven_kevlar");
   public static final DeferredHolder<Item, Item> CERAMIC_COMPOUND = material("ceramic_compound");
   public static final DeferredHolder<Item, Item> CERAMIC_TILE = material("ceramic_tile");
   public static final DeferredHolder<Item, Item> POLYMER_COMPOUND = material("polymer_compound");
   public static final DeferredHolder<Item, Item> POLYETHYLENE_SHEET = material("polyethylene_sheet");
   public static final DeferredHolder<Item, Item> COMPOSITE_MATERIAL = material("composite_material");
   public static final DeferredHolder<Item, Item> BACKPACK_UPGRADE_TIER2 = ITEMS.register("backpack_upgrade_tier2", () -> new BackpackUpgradeItem(2));
   public static final DeferredHolder<Item, Item> BACKPACK_UPGRADE_TIER3 = ITEMS.register("backpack_upgrade_tier3", () -> new BackpackUpgradeItem(3));
   public static final DeferredHolder<Item, Item> BATTERY = ITEMS.register("nvg_battery", BatteryItem::new);
   public static final DeferredHolder<Item, Item> SPARE_LENS = ITEMS.register("spare_lens", LensItem::new);
   public static final DeferredHolder<Item, Item> TAGILLA_MOLOT = ITEMS.register(
      "tagilla_molot",
      () -> new MeleeWeaponItem(
         7, -3.4F, 500, FracturePoint.id("geo/item/weapon/tagilla_molot.geo.json"), FracturePoint.id("textures/item/weapon/tagilla_molot.png")
      )
   );
   public static final DeferredHolder<Item, Item> FSB_SHIELD = ITEMS.register("fsb_shield", FsbShieldItem::new);
   public static final DeferredHolder<Item, Item> INDUSTRIAL_PRESS = ITEMS.register(
      "industrial_press", () -> new BlockItem((Block)FPBlocks.INDUSTRIAL_PRESS.get(), new Properties())
   );
   public static final DeferredHolder<Item, Item> BALLISTICS_BENCH = ITEMS.register(
      "ballistics_bench", () -> new BlockItem((Block)FPBlocks.BALLISTICS_BENCH.get(), new Properties())
   );

   private FPItems() {
   }

   private static DeferredHolder<Item, Item> material(String id) {
      return ITEMS.register(id, () -> new Item(new Properties()));
   }

   public static void registerPackItems(RegisterHelper<Item> helper) {
      for (GoggleDefinition goggles : PackContent.goggles()) {
         register(helper, goggles.registryName(), new GogglesItem(goggles));
      }

      for (PatchDefinition patch : PackContent.patches()) {
         register(helper, patch.registryName(), new PatchItem(patch));
      }

      for (AccessoryDefinition accessory : PackContent.accessories()) {
         register(helper, accessory.registryName(), new AccessoryItem(accessory));
      }
   }

   private static void register(RegisterHelper<Item> helper, ResourceLocation id, Item item) {
      if (!PACK_ITEMS.containsKey(id) && !ITEMS.getEntries().stream().anyMatch(entry -> entry.getId().equals(id))) {
         PACK_ITEMS.put(id, item);
         helper.register(id, item);
      } else {
         FracturePoint.LOGGER.error("Two pack items resolve to the same registry name {} - the second was skipped", id);
      }
   }

   public static Map<ResourceLocation, Item> packItems() {
      return Collections.unmodifiableMap(PACK_ITEMS);
   }
}
