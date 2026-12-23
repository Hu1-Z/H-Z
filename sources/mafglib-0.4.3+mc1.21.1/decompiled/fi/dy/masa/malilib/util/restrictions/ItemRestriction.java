package fi.dy.masa.malilib.util.restrictions;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.util.StringUtils;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class ItemRestriction extends UsageRestriction<Item> {
   @Override
   protected void setValuesForList(Set<Item> set, List<String> names) {
      for (String name : names) {
         ResourceLocation rl = null;

         try {
            rl = ResourceLocation.tryParse(name);
         } catch (Exception var7) {
         }

         Item item = rl != null ? (Item)BuiltInRegistries.ITEM.get(rl) : null;
         if (item != null) {
            set.add(item);
         } else {
            MaLiLib.LOGGER.warn(StringUtils.translate("malilib.error.invalid_item_blacklist_entry", name));
         }
      }
   }
}
