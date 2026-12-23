package noppes.npcs.mixin;

import net.minecraft.Util;
import noppes.npcs.util.CustomNPCsScheduler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Util.class)
public class MixinExecutorUtil {
   @Inject(method = "shutdownExecutors", at = @At("TAIL"))
   private static void shutdownExecutors(CallbackInfo ci) {
      CustomNPCsScheduler.shutDown();
   }
}
