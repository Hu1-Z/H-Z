package signplates.compat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import signplates.PlateAppearance;
import signplates.PlateCatalog;
import signplates.PlateStyle;
import signplates.PlateTint;

public final class PlateBrowserStacks {
   public static List<ItemStack> all() {
      ArrayList<ItemStack> stacks = new ArrayList<>();

      for (int i = 0; i < PlateCatalog.SYMBOLS.size(); i++) {
         stacks.add(PlateStyle.stack(new PlateAppearance(i, 1, 1, PlateTint.NONE, false)));
      }

      return List.copyOf(stacks);
   }

   private PlateBrowserStacks() {
   }
}
