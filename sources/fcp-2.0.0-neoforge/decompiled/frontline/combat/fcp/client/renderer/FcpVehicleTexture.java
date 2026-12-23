package frontline.combat.fcp.client.renderer;

import com.atsuishio.superbwarfare.client.renderer.SmartTextureBrightener;
import com.atsuishio.superbwarfare.client.renderer.TextureBrightnessHandler;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import net.minecraft.resources.ResourceLocation;

public final class FcpVehicleTexture {
   private static final float THERMAL_BRIGHTNESS = 3.0F;
   private static final float WRECK_BRIGHTNESS = 0.3F;

   private FcpVehicleTexture() {
   }

   public static ResourceLocation resolve(VehicleEntity entity, ResourceLocation texture) {
      if (ClientEventHandler.activeThermalImaging) {
         return SmartTextureBrightener.getSmartBrightenedTexture(texture, 3.0F);
      } else {
         return entity.isWreck() ? TextureBrightnessHandler.INSTANCE.getBrightenedTexture(texture, 0.3F) : texture;
      }
   }
}
