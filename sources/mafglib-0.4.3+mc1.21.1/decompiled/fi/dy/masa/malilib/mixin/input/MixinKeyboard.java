package fi.dy.masa.malilib.mixin.input;

import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.util.IF3KeyStateSetter;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class MixinKeyboard implements IF3KeyStateSetter {
   @Shadow
   private boolean handledDebugKey;
   @Shadow
   @Final
   private Minecraft minecraft;

   @Override
   public void malilib$setF3KeyState(boolean value) {
      this.handledDebugKey = value;
   }

   @Inject(
      method = "keyPress(JIIII)V",
      cancellable = true,
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/KeyboardHandler;debugCrashKeyTime:J", ordinal = 0)
   )
   private void onKeyboardInput(long windowPointer, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
      if (((InputEventHandler)InputEventHandler.getInputManager()).onKeyInput(key, scanCode, modifiers, action, this.minecraft)) {
         ci.cancel();
      }
   }
}
