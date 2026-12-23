package noppes.npcs.mixin;

import com.google.common.base.MoreObjects;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.PlayerSkin;
import noppes.npcs.client.controllers.ClientSkinController;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInfo.class)
public abstract class NetworkPlayerInfoMixin {
   @Shadow
   @Final
   private GameProfile profile;

   @Inject(at = @At("RETURN"), method = "getSkin", cancellable = true)
   public void getSkinLocation(CallbackInfoReturnable<PlayerSkin> cir) {
      cir.setReturnValue(
         (PlayerSkin)MoreObjects.firstNonNull(
            ClientSkinController.getSkinForPlayer(this.profile.getName(), (PlayerSkin)cir.getReturnValue()), (PlayerSkin)cir.getReturnValue()
         )
      );
   }
}
