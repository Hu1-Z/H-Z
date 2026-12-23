package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.client.screens.MissilePosInputScreen;
import frontline.combat.fcp.entity.vehicle.Himars.HimarsEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MissilePosInputScreen.class)
public abstract class MissilePosInputScreenMixin {
   @Shadow(remap = false)
   private boolean init;
   @Unique
   private boolean fcp$heightReset;

   @Shadow(remap = false)
   public abstract EditBox getPosY();

   @Inject(method = "tick", at = @At("TAIL"))
   private void fcp$himarsHeight(CallbackInfo ci) {
      if (!this.fcp$heightReset && this.init) {
         this.fcp$heightReset = true;
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null && player.getVehicle() instanceof HimarsEntity himars) {
            EditBox y = this.getPosY();
            y.setValue("");
            y.setHint(Component.literal(String.valueOf(himars.blockPosition().getY())));
         }
      }
   }
}
