package net.mehvahdjukaar.moonlight.core.misc;

import java.util.ArrayList;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.item.ILoomItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class LoomSlotIcons {
   private static List<ResourceLocation> icons = null;

   public static List<ResourceLocation> get() {
      if (icons == null) {
         List<ResourceLocation> found = new ArrayList<>();
         found.add(ILoomItem.DEFAULT_LOOM_ICON);

         for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof ILoomItem loom) {
               ResourceLocation icon = loom.getLoomSlotIcon();
               if (icon != null && !found.contains(icon)) {
                  found.add(icon);
               }
            }
         }

         icons = found;
      }

      return icons;
   }

   public static boolean hasCustom() {
      return get().size() > 1;
   }
}
