package top.cnpcplus.mixin;

import noppes.npcs.controllers.ScriptContainer;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.script.tools.ScriptApiRegistry;

@Mixin(value = ScriptContainer.class, remap = false)
public abstract class MixinScriptEngineGlobals {
   @Inject(method = "<clinit>", at = @At("TAIL"), require = 1)
   private static void cnpcplus$globals(CallbackInfo ci) {
      ScriptContainer.Data.put("CNPCPlusLog", LoggerFactory.getLogger("cnpcplus.script"));
      ScriptApiRegistry.bind(ScriptContainer.Data);
   }
}
