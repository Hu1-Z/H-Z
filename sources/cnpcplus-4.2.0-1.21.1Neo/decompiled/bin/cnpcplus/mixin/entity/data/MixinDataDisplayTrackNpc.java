package bin.cnpcplus.mixin.entity.data;

import noppes.npcs.controllers.VisibilityController;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.entity.data.DataDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DataDisplay.class, remap = false)
public class MixinDataDisplayTrackNpc {
   @Shadow(remap = false)
   EntityNPCInterface npc;

   @Inject(method = "setVisible", at = @At("TAIL"), remap = false)
   private void cnpcplus$trackNpc(CallbackInfo ci) {
      if (this.npc != null && !this.npc.isClientSide()) {
         VisibilityController.instance.trackNpc(this.npc);
      }
   }
}
