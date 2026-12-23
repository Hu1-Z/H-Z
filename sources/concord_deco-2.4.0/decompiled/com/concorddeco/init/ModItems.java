package com.concorddeco.init;

import com.concorddeco.item.ArtilleryNotebookItem;
import com.concorddeco.item.BarbedWireItem;
import com.concorddeco.item.BinocularsItem;
import com.concorddeco.item.CamoNetToolItem;
import com.concorddeco.item.ClutterToolItem;
import com.concorddeco.item.DoorValveItem;
import com.concorddeco.item.DugoutToolItem;
import com.concorddeco.item.GuideBookItem;
import com.concorddeco.item.WireCuttersItem;
import com.concorddeco.platform.Reg;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;

public final class ModItems {
   public static final Reg<Item> BINOCULARS = ModRegistries.ITEMS
      .register("binoculars", () -> new BinocularsItem(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
   public static final Reg<Item> ARTILLERY_NOTEBOOK = ModRegistries.ITEMS
      .register("artillery_notebook", () -> new ArtilleryNotebookItem(new Properties().stacksTo(1)));
   public static final Reg<Item> BARBED_WIRE = ModRegistries.ITEMS.register("barbed_wire", () -> new BarbedWireItem(new Properties().durability(64)));
   public static final Reg<Item> WIRE_CUTTERS = ModRegistries.ITEMS.register("wire_cutters", () -> new WireCuttersItem(new Properties().durability(238)));
   public static final Reg<Item> DOOR_VALVE = ModRegistries.ITEMS.register("door_valve", () -> new DoorValveItem(new Properties().stacksTo(16)));
   public static final Reg<Item> CLUTTER_TOOL = ModRegistries.ITEMS.register("clutter_tool", () -> new ClutterToolItem(new Properties().stacksTo(1)));
   public static final Reg<Item> DUGOUT_TOOL = ModRegistries.ITEMS.register("dugout_tool", () -> new DugoutToolItem(new Properties().stacksTo(1)));
   public static final Reg<Item> CAMO_NET_TOOL = ModRegistries.ITEMS.register("camo_net_tool", () -> new CamoNetToolItem(new Properties().stacksTo(1), false));
   public static final Reg<Item> TAUT_CAMO_NET_TOOL = ModRegistries.ITEMS
      .register("taut_camo_net_tool", () -> new CamoNetToolItem(new Properties().stacksTo(1), true));
   public static final Reg<Item> GUIDE_BOOK = ModRegistries.ITEMS.register("guide_book", () -> new GuideBookItem(new Properties().stacksTo(1)));
   public static final List<ModItems.WorkbenchItem> WORKBENCH = List.of(
      new ModItems.WorkbenchItem(BINOCULARS, Category.OPTICS),
      new ModItems.WorkbenchItem(ARTILLERY_NOTEBOOK, Category.OPTICS),
      new ModItems.WorkbenchItem(BARBED_WIRE, Category.FORTIFICATIONS),
      new ModItems.WorkbenchItem(WIRE_CUTTERS, Category.FORTIFICATIONS),
      new ModItems.WorkbenchItem(DOOR_VALVE, Category.FORTIFICATIONS),
      new ModItems.WorkbenchItem(DUGOUT_TOOL, Category.FORTIFICATIONS),
      new ModItems.WorkbenchItem(CAMO_NET_TOOL, Category.FORTIFICATIONS),
      new ModItems.WorkbenchItem(TAUT_CAMO_NET_TOOL, Category.FORTIFICATIONS),
      new ModItems.WorkbenchItem(CLUTTER_TOOL, Category.DECOR)
   );

   private ModItems() {
   }

   public static boolean isWorkbenchItem(Item item) {
      return WORKBENCH.stream().anyMatch(entry -> entry.item().get() == item);
   }

   static void bootstrap() {
   }

   public record WorkbenchItem(Reg<Item> item, Category category) {
   }
}
