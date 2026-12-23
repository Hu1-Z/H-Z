package com.moulberry.axiom.mixin;

import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import net.minecraft.class_239;
import net.minecraft.class_310;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_310.class, priority = 907)
public class MixinMinecraftPickBlock {
   @Shadow
   @Nullable
   public class_239 field_1765;

   @Inject(method = "method_1511", at = @At("HEAD"), cancellable = true)
   public void pickBlock(CallbackInfo ci) {
      if (AxiomClient.isAxiomActive()) {
         if (BuilderToolManager.isToolSlotActive()) {
            BuilderToolManager.middleClick(this.field_1765);
            ci.cancel();
         }

         if (UserAction.MIDDLE_MOUSE.call(null) == UserAction.ActionResult.USED_STOP) {
            ci.cancel();
         }
      }
   }
}
