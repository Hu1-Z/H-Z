package net.luckystudio.cozyhome.item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.item.custom.CushionItem;
import net.luckystudio.cozyhome.item.custom.DyeableCushionItem;
import net.luckystudio.cozyhome.item.custom.PaintBrushItem;
import net.luckystudio.cozyhome.registry.ModRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.registries.RegisterEvent;

public class ModItems {
   private static final List<ModRegistries.LazyEntry<Item>> ITEMS = new ArrayList<>();
   private static boolean queued = false;
   public static Item PAINT_BRUSH;
   public static Item CUSHION;
   public static Item HAY_CUSHION;
   public static Item TRADER_CUSHION;

   private static void queueItems() {
      if (!queued) {
         queued = true;
         registerItem("paint_brush", () -> PAINT_BRUSH = new PaintBrushItem(new Properties()));
         registerItem("cushion", () -> CUSHION = new DyeableCushionItem(new Properties()));
         registerItem("hay_cushion", () -> HAY_CUSHION = new CushionItem(new Properties()));
         registerItem("trader_cushion", () -> TRADER_CUSHION = new CushionItem(new Properties().rarity(Rarity.UNCOMMON)));
      }
   }

   private static void registerItem(String name, Supplier<? extends Item> supplier) {
      ModRegistries.queueLazy(ITEMS, name, supplier);
   }

   public static void onRegister(RegisterEvent event) {
      queueItems();
      ModRegistries.registerAllLazy(event, Registries.ITEM, ITEMS);
   }

   public static void registerModItems() {
      CozyHome.LOGGER.info("Registering Mod Items for cozyhome");
   }
}
