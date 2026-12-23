package starlight_lnk.tacz_x_guns_lights_addon.integration.tacz;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class MuzzleAttachmentUtil {
   private MuzzleAttachmentUtil() {
   }

   public static boolean hasMuzzleDevice(ItemStack gun) {
      if (gun.isEmpty()) {
         return false;
      } else if (!(gun.getItem() instanceof IGun igun)) {
         return false;
      } else {
         ResourceLocation id = igun.getAttachmentId(gun, AttachmentType.MUZZLE);
         return id != null && !DefaultAssets.isEmptyAttachmentId(id);
      }
   }
}
