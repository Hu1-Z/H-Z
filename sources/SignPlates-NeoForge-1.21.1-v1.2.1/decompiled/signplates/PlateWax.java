package signplates;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class PlateWax {
   private PlateWax() {
   }

   public static boolean isWaxed(ItemStack stack) {
      CustomData data = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
      return data != null && data.copyTag().getBoolean("sign_plates:waxed");
   }

   public static void set(ItemStack stack, boolean waxed) {
      if (waxed || stack.has(DataComponents.CUSTOM_DATA)) {
         CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (waxed) {
               tag.putBoolean("sign_plates:waxed", true);
            } else {
               tag.remove("sign_plates:waxed");
            }
         });
      }
   }
}
