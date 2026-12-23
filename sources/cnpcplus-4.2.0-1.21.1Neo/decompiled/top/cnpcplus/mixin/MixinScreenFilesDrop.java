package top.cnpcplus.mixin;

import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.transport.client.TransportDropHandler;

@Mixin(value = Screen.class, remap = false)
public abstract class MixinScreenFilesDrop {
   @Inject(method = "onFilesDrop", at = @At("HEAD"))
   private void cnpcplus$forward(List<Path> paths, CallbackInfo ci) {
      TransportDropHandler.accept(paths);
   }
}
