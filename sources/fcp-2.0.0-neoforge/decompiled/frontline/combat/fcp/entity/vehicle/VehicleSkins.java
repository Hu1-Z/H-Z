package frontline.combat.fcp.entity.vehicle;

import com.atsuishio.superbwarfare.data.vehicle_skin.SkinInfo;
import com.atsuishio.superbwarfare.data.vehicle_skin.VehicleSkin;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public final class VehicleSkins {
   private static final String LEGACY_CAMO_KEY = "CamoType";
   private static final String DEFAULT_SKIN_ID = "vanilla";
   private static final ResourceLocation MISSING = ResourceLocation.fromNamespaceAndPath("fcp", "textures/entity/missing.png");

   private VehicleSkins() {
   }

   public static ResourceLocation currentTexture(VehicleEntity vehicle) {
      SkinInfo skin = VehicleSkin.getSkin(vehicle);
      if (skin == null) {
         skin = firstSkin(vehicle);
      }

      if (skin == null) {
         return MISSING;
      }

      ResourceLocation texture = ResourceLocation.tryParse(skin.getTexture());
      return texture != null ? texture : MISSING;
   }

   public static void migrateLegacyCamo(VehicleEntity vehicle, CompoundTag compound) {
      if (vehicle.getSkinId().isBlank()) {
         if (compound.contains("CamoType")) {
            List<SkinInfo> skins = skins(vehicle);
            if (!skins.isEmpty()) {
               int index = compound.getInt("CamoType");
               if (index < 0 || index >= skins.size()) {
                  index = 0;
               }

               String id = skins.get(index).getId();
               vehicle.setSkinId("vanilla".equals(id) ? "" : id);
            }
         }
      }
   }

   private static SkinInfo firstSkin(VehicleEntity vehicle) {
      List<SkinInfo> skins = skins(vehicle);
      return skins.isEmpty() ? null : skins.get(0);
   }

   private static List<SkinInfo> skins(VehicleEntity vehicle) {
      return VehicleSkin.getSkins(vehicle.getType()).getSkins();
   }
}
