package fi.dy.masa.malilib.mixin.input;

import com.mojang.blaze3d.platform.Window;
import fi.dy.masa.malilib.event.InputEventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MixinMouse {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   private double accumulatedScrollX;
   @Shadow
   private double accumulatedScrollY;

   @Inject(method = "onMove(JDD)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/MouseHandler;ignoreFirstMove:Z", ordinal = 0))
   private void hookOnMouseMove(long handle, double xpos, double ypos, CallbackInfo ci) {
      Window window = this.minecraft.getWindow();
      int mouseX = (int)(((MouseHandler)this).xpos() * window.getGuiScaledWidth() / window.getScreenWidth());
      int mouseY = (int)(((MouseHandler)this).ypos() * window.getGuiScaledHeight() / window.getScreenHeight());
      ((InputEventHandler)InputEventHandler.getInputManager()).onMouseMove(mouseX, mouseY, this.minecraft);
   }

   @Inject(
      method = "onScroll(JDD)V",
      cancellable = true,
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;", ordinal = 0)
   )
   private void hookOnMouseScroll(long handle, double xOffset, double yOffset, CallbackInfo ci) {
      Window window = this.minecraft.getWindow();
      int mouseX = (int)(((MouseHandler)this).xpos() * window.getGuiScaledWidth() / window.getScreenWidth());
      int mouseY = (int)(((MouseHandler)this).ypos() * window.getGuiScaledHeight() / window.getScreenHeight());
      if (((InputEventHandler)InputEventHandler.getInputManager()).onMouseScroll(mouseX, mouseY, xOffset, yOffset, this.minecraft)) {
         this.accumulatedScrollX = 0.0;
         this.accumulatedScrollY = 0.0;
         ci.cancel();
      }
   }

   @Inject(method = "onPress(JIII)V", cancellable = true, at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;ON_OSX:Z", ordinal = 0))
   private void hookOnMouseClick(long handle, int button, int action, int mods, CallbackInfo ci) {
      Window window = this.minecraft.getWindow();
      int mouseX = (int)(((MouseHandler)this).xpos() * window.getGuiScaledWidth() / window.getScreenWidth());
      int mouseY = (int)(((MouseHandler)this).ypos() * window.getGuiScaledHeight() / window.getScreenHeight());
      if (((InputEventHandler)InputEventHandler.getInputManager()).onMouseClick(mouseX, mouseY, button, action, this.minecraft)) {
         ci.cancel();
      }
   }
}
