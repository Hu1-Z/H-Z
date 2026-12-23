package bin.cnpcplus.mixin;

import noppes.npcs.CustomNpcsPermissions;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = CustomNpcsPermissions.class, remap = false)
public class CustomNpcsPermissionsMixin {
   @Redirect(method = "registerNodes", at = @At(value = "INVOKE", target = "Lorg/apache/logging/log4j/Logger;info(Ljava/lang/String;)V"))
   private void cnpcplus$silenceInfo(Logger logger, String message) {
   }
}
