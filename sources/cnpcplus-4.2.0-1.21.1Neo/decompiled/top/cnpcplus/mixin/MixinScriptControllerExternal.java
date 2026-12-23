package top.cnpcplus.mixin;

import java.util.Map;
import noppes.npcs.controllers.ScriptController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.persist.ExternalScriptStore;

@Mixin(value = ScriptController.class, remap = false)
public class MixinScriptControllerExternal {
   @Shadow
   public Map<String, String> scripts;

   @Inject(method = "loadCategories", at = @At("RETURN"), order = 1100)
   private void cnpcplus$loadExternalScripts(CallbackInfo ci) {
      Map<String, String> external = ExternalScriptStore.loadAll();
      if (!external.isEmpty()) {
         this.scripts.putAll(external);
      }
   }
}
