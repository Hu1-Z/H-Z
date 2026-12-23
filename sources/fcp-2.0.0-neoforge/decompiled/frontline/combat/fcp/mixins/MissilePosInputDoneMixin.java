package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.client.screens.MissilePosInputScreen;
import com.atsuishio.superbwarfare.client.screens.MissilePosInputScreen.DoneButton;
import frontline.combat.fcp.entity.vehicle.Himars.HimarsEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DoneButton.class)
public abstract class MissilePosInputDoneMixin {
   @Inject(method = "onPress", at = @At("HEAD"))
   private void fcp$defaultHeight(CallbackInfo ci) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.player.getVehicle() instanceof HimarsEntity himars) {
         if (mc.screen instanceof MissilePosInputScreen screen) {
            EditBox y = screen.getPosY();
            if (y.getValue().isBlank()) {
               y.setValue(String.valueOf(himars.blockPosition().getY()));
            }
         }
      }
   }
}
