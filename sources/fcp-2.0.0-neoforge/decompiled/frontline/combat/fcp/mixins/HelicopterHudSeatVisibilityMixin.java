package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.client.overlay.weapon.HelicopterHud;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.client.overlay.HelicopterHudSeats;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HelicopterHud.class, remap = false)
public abstract class HelicopterHudSeatVisibilityMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void fcp$hideForGunnerSeats(
      VehicleEntity vehicle, LocalPlayer player, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight, CallbackInfo ci
   ) {
      if (vehicle != null && player != null) {
         if (HelicopterHudSeats.isStockHudHidden(vehicle, vehicle.getSeatIndex(player))) {
            ci.cancel();
         }
      }
   }
}
