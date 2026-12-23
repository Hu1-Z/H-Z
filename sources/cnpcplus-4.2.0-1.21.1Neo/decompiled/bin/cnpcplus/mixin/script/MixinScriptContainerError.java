package bin.cnpcplus.mixin.script;

import bin.cnpcplus.script.ScriptError;
import bin.cnpcplus.script.ScriptErrorAccess;
import bin.cnpcplus.script.ScriptPageState;
import java.io.PrintWriter;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.ScriptContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ScriptContainer.class, remap = false)
public abstract class MixinScriptContainerError implements ScriptErrorAccess {
   @Shadow(remap = false)
   public String script;
   @Unique
   private ScriptError cnpcplus$error;

   @Override
   public ScriptError cnpcplus$error() {
      return this.cnpcplus$error;
   }

   @Override
   public void cnpcplus$clearError() {
      this.cnpcplus$error = null;
   }

   @Redirect(
      method = "run(Ljava/lang/String;Ljava/lang/Object;)V",
      at = @At(value = "INVOKE", target = "Ljava/lang/Throwable;printStackTrace(Ljava/io/PrintWriter;)V"),
      require = 1
   )
   private void cnpcplus$captureError(Throwable error, PrintWriter writer) {
      this.cnpcplus$error = ScriptError.from(this.script, error);
      ScriptPageState.of((ScriptContainer)this).nativeError(error);
      error.printStackTrace(writer);
   }

   @Inject(method = "save(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;", at = @At("RETURN"), require = 1)
   private void cnpcplus$saveError(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
      if (this.cnpcplus$error != null && this.cnpcplus$error.matches(this.script)) {
         ((CompoundTag)cir.getReturnValue()).put("CNPCPlusScriptError", this.cnpcplus$error.save());
      } else {
         ((CompoundTag)cir.getReturnValue()).remove("CNPCPlusScriptError");
      }
   }

   @Inject(method = "load(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"), require = 1)
   private void cnpcplus$loadError(CompoundTag tag, CallbackInfo ci) {
      this.cnpcplus$error = ScriptError.load(tag.getCompound("CNPCPlusScriptError"));
   }
}
