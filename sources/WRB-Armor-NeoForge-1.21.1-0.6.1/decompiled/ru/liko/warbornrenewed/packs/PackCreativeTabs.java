package ru.liko.warbornrenewed.packs;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import ru.liko.warbornrenewed.platform.Services;
import ru.liko.warbornrenewed.registry.ModItems;

public class PackCreativeTabs {
   public static final DeferredRegister<CreativeModeTab> PACK_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "warbornrenewed");

   public static void registerPackTabs() {
      for (String packName : WarbornPackManager.getPackNames()) {
         PackDef packInfo = WarbornPackManager.getPackInfo(packName);
         String tabTitle = packInfo != null && packInfo.getTabName() != null ? packInfo.getTabName() : "WRB: " + formatPackName(packName);
         PACK_TABS.register(
            "pack_" + packName,
            () -> CreativeModeTab.builder()
               .title(Component.literal(tabTitle))
               .icon(() -> createIconStack(packName, packInfo))
               .displayItems((params, output) -> {
                  for (ArmorDef def : WarbornPackManager.getPackDefs(packName)) {
                     Item item = getItemForType(def.getType());
                     if (item != null) {
                        ItemStack stack = new ItemStack(item);
                        Services.ITEM_DATA.setArmorPackId(stack, def.getId());
                        output.accept(stack);
                     }
                  }
               })
               .build()
         );
      }
   }

   public static void register(IEventBus eventBus) {
      PACK_TABS.register(eventBus);
   }

   private static ItemStack createIconStack(String packName, PackDef packInfo) {
      if (packInfo != null && packInfo.getIconItem() != null) {
         String iconId = packInfo.getIconItem();
         ArmorDef armorDef = WarbornPackManager.getArmorDef(iconId);
         if (armorDef != null) {
            Item item = getItemForType(armorDef.getType());
            if (item != null) {
               ItemStack stack = new ItemStack(item);
               Services.ITEM_DATA.setArmorPackId(stack, armorDef.getId());
               return stack;
            }
         }

         ResourceLocation iconLoc;
         if (iconId.contains(":")) {
            iconLoc = ResourceLocation.parse(iconId);
         } else {
            iconLoc = ResourceLocation.parse("warbornrenewed:" + iconId);
         }

         Item iconItem = (Item)BuiltInRegistries.ITEM.get(iconLoc);
         if (iconItem != null && iconItem != Items.AIR) {
            ItemStack stack = new ItemStack(iconItem);
            if (!iconId.contains(":") || iconId.startsWith("warbornrenewed:")) {
               String cleanId = iconId.contains(":") ? iconId.split(":")[1] : iconId;
               if (WarbornPackManager.getArmorDef(cleanId) != null) {
                  Services.ITEM_DATA.setArmorPackId(stack, cleanId);
               }
            }

            return stack;
         }
      }

      List<ArmorDef> defs = WarbornPackManager.getPackDefs(packName);
      if (!defs.isEmpty()) {
         Item item = getItemForType(defs.get(0).getType());
         if (item != null) {
            ItemStack stack = new ItemStack(item);
            Services.ITEM_DATA.setArmorPackId(stack, defs.get(0).getId());
            return stack;
         }
      }

      return new ItemStack(Items.LEATHER_HELMET);
   }

   private static Item getItemForType(String type) {
      if (type == null) {
         return (Item)ModItems.PACK_HELMET.get();
      }

      return switch (type.toLowerCase()) {
         case "chestplate" -> (CustomPackArmorItem)ModItems.PACK_CHESTPLATE.get();
         case "leggings" -> (CustomPackArmorItem)ModItems.PACK_LEGGINGS.get();
         case "boots" -> (CustomPackArmorItem)ModItems.PACK_BOOTS.get();
         default -> (CustomPackArmorItem)ModItems.PACK_HELMET.get();
      };
   }

   private static String formatPackName(String packName) {
      String[] parts = packName.split("[_\\-]");
      StringBuilder sb = new StringBuilder();

      for (String part : parts) {
         if (!part.isEmpty()) {
            if (sb.length() > 0) {
               sb.append(' ');
            }

            sb.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
               sb.append(part.substring(1));
            }
         }
      }

      return sb.toString();
   }
}
