package sereneseasons.init;

import glitchcore.util.Environment;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import sereneseasons.api.SSBlocks;
import sereneseasons.api.SSItems;
import sereneseasons.item.CalendarItem;

public class ModItems {
   public static void setup(BiConsumer<ResourceLocation, Item> func) {
      registerItems(func);
      registerBlockItems(func);
      if (Environment.isClient()) {
         ModClient.registerItemProperties();
      }
   }

   public static void registerItems(BiConsumer<ResourceLocation, Item> func) {
      SSItems.SS_ICON = register(func, "ss_icon", new Item(new Properties()));
      SSItems.CALENDAR = register(func, "calendar", new CalendarItem(new Properties().stacksTo(1)));
   }

   public static void registerBlockItems(BiConsumer<ResourceLocation, Item> func) {
      SSItems.SEASON_SENSOR = register(func, "season_sensor", new BlockItem(SSBlocks.SEASON_SENSOR, new Properties()));
   }

   private static Item register(BiConsumer<ResourceLocation, Item> func, String name, Item item) {
      func.accept(ResourceLocation.fromNamespaceAndPath("sereneseasons", name), item);
      return item;
   }
}
