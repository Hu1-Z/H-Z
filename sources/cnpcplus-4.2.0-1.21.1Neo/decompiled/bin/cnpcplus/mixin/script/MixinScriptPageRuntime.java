package bin.cnpcplus.mixin.script;

import bin.cnpcplus.script.ScriptPageAccess;
import bin.cnpcplus.script.ScriptPageState;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.HashSet;
import javax.script.ScriptEngine;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.IScriptHandler;
import noppes.npcs.controllers.ScriptContainer;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.api.script.ScriptLanguageApi;
import top.cnpcplus.api.script.ScriptPageApi;

@Mixin(value = ScriptContainer.class, remap = false)
public abstract class MixinScriptPageRuntime implements ScriptPageAccess {
   @Shadow
   private IScriptHandler handler;
   @Shadow
   private ScriptEngine engine;
   @Shadow
   private String currentScriptLanguage;
   @Shadow
   private boolean init;
   @Shadow
   private HashSet<String> unknownFunctions;
   @Shadow
   public String fullscript;
   @Shadow
   public boolean errored;
   @Shadow
   public long lastCreated;
   @Unique
   private ScriptPageState cnpcplus$page;

   @Override
   public ScriptPageState cnpcplus$pageState() {
      return this.cnpcplus$page;
   }

   @Override
   public IScriptHandler cnpcplus$handler() {
      return this.handler;
   }

   @Override
   public ScriptEngine cnpcplus$engine() {
      return this.engine;
   }

   @Override
   public void cnpcplus$resetExecutor() {
      this.engine = null;
      this.currentScriptLanguage = null;
      this.init = false;
      this.unknownFunctions.clear();
      this.fullscript = "";
      this.lastCreated = 0L;
      this.errored = false;
   }

   @Inject(method = "<init>", at = @At("RETURN"), require = 1)
   private void cnpcplus$createState(IScriptHandler handler, CallbackInfo ci) {
      this.cnpcplus$page = new ScriptPageState((ScriptContainer)this, handler);
   }

   @Inject(method = "load(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("HEAD"), require = 1)
   private void cnpcplus$beforeLoad(CompoundTag tag, CallbackInfo ci) {
      this.cnpcplus$page.invalidate(ScriptPageApi.ResetReason.RELOAD);
   }

   @Inject(method = "load(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"), require = 1)
   private void cnpcplus$loadPage(CompoundTag tag, CallbackInfo ci) {
      this.cnpcplus$page.load(tag);
   }

   @Inject(method = "save(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;", at = @At("HEAD"), require = 1)
   private void cnpcplus$beforeSave(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
      this.cnpcplus$page.refresh();
   }

   @Inject(method = "save(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;", at = @At("RETURN"), require = 1)
   private void cnpcplus$savePage(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
      this.cnpcplus$page.save((CompoundTag)cir.getReturnValue());
   }

   @Redirect(
      method = "run(Ljava/lang/String;Ljava/lang/Object;)V",
      at = @At(value = "INVOKE", target = "Lnoppes/npcs/controllers/IScriptHandler;getLanguage()Ljava/lang/String;"),
      require = 1
   )
   private String cnpcplus$effectiveLanguage(IScriptHandler handler) {
      return this.cnpcplus$page.effectiveLanguage();
   }

   @WrapMethod(method = "setEngine(Ljava/lang/String;)V")
   private void cnpcplus$selectEngine(String language, Operation<Void> original) {
      try {
         original.call(new Object[]{ScriptLanguageApi.engineName(language)});
      } catch (RuntimeException | LinkageError failure) {
         this.cnpcplus$page.invalidate(ScriptPageApi.ResetReason.EXPLICIT);
         this.errored = true;
         this.cnpcplus$page.nativeError(failure);
         LoggerFactory.getLogger("cnpcplus.script").error("Cannot create script engine {}", language, failure);
      }

      if (this.engine == null && this.errored && this.cnpcplus$page.diagnostic() == null) {
         this.cnpcplus$page.nativeError(new IllegalStateException("Script language unavailable: " + language));
      }
   }
}
