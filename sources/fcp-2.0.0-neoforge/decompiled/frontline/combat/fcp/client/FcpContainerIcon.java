package frontline.combat.fcp.client;

import com.atsuishio.superbwarfare.item.container.ContainerBlockItem;
import frontline.combat.fcp.FCP;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class FcpContainerIcon {
   private static final Map<String, ResourceLocation> CACHE = new HashMap<>();

   private FcpContainerIcon() {
   }

   public static ResourceLocation getIcon(ItemStack stack) {
      if (stack != null && stack.getItem() instanceof ContainerBlockItem) {
         CompoundTag tag = FCP.blockEntityData(stack);
         if (tag != null && tag.contains("EntityType")) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString("EntityType"));
            if (id != null && "fcp".equals(id.getNamespace())) {
               String key = id.getPath();
               ResourceLocation hit = CACHE.get(key);
               if (hit != null) {
                  return hit;
               } else {
                  ResourceLocation path = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/vehicle_icon/container/" + key + ".png");
                  if (Minecraft.getInstance().getResourceManager().getResource(path).isPresent()) {
                     CACHE.put(key, path);
                     return path;
                  } else {
                     return null;
                  }
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }
}
