package sereneseasons.init;

import com.google.common.collect.ImmutableList;
import java.lang.reflect.Field;
import java.util.function.BiConsumer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab.Row;
import sereneseasons.api.SSItems;

public class ModCreativeTab {
   public static void registerCreativeTabs(BiConsumer<ResourceLocation, CreativeModeTab> func) {
      ImmutableList<Item> ITEM_BLACKLIST = ImmutableList.of(SSItems.SS_ICON);
      CreativeModeTab tab = CreativeModeTab.builder(Row.TOP, 0)
         .icon(() -> new ItemStack(SSItems.SS_ICON))
         .title(Component.translatable("itemGroup.tabSereneSeasons"))
         .displayItems((displayParameters, output) -> {
            for (Field field : SSItems.class.getFields()) {
               if (field.getType() == Item.class) {
                  try {
                     Item item = (Item)field.get(null);
                     if (!ITEM_BLACKLIST.contains(item)) {
                        output.accept(new ItemStack(item));
                     }
                  } catch (IllegalAccessException var8) {
                  }
               }
            }
         })
         .build();
      register(func, "main", tab);
   }

   private static CreativeModeTab register(BiConsumer<ResourceLocation, CreativeModeTab> func, String name, CreativeModeTab tab) {
      func.accept(ResourceLocation.fromNamespaceAndPath("sereneseasons", name), tab);
      return tab;
   }
}
