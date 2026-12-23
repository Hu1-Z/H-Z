package net.geforcemods.securitycraft.mixin.camera;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
   @WrapOperation(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isControlledCamera()Z"))
   private boolean securitycraft$onIsControlledCamera(LocalPlayer player, Operation<Boolean> original) {
      return PlayerUtils.isPlayerMountedOnCamera(player) ? true : (Boolean)original.call(new Object[]{player});
   }
}
