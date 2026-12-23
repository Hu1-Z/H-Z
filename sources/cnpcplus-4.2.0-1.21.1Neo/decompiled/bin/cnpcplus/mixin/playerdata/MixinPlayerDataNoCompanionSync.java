package bin.cnpcplus.mixin.playerdata;

import noppes.npcs.controllers.data.PlayerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = PlayerData.class, remap = false)
public class MixinPlayerDataNoCompanionSync {
   @Redirect(method = "getNBT", at = @At(value = "INVOKE", target = "Lnoppes/npcs/controllers/data/PlayerData;hasCompanion()Z"), remap = false)
   private boolean cnpcplus$skipCompanion(PlayerData instance) {
      return false;
   }
}
