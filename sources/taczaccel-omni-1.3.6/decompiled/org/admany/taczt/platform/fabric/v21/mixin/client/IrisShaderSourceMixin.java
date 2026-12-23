package org.admany.taczt.platform.fabric.v21.mixin.client;

import org.admany.taczt.platform.fabric.v21.client.gpu.IrisDirectSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.pipeline.programs.ShaderCreator", remap = false)
public abstract class IrisShaderSourceMixin {
   @ModifyArg(
      method = "create",
      at = @At(
         value = "INVOKE",
         target = "Lnet/irisshaders/iris/pipeline/programs/ShaderCreator$IrisProgramResourceFactory;<init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V"
      ),
      index = 1,
      require = 0
   )
   private static String taczt$directSource(String source) {
      return IrisDirectSource.patch(source);
   }
}
