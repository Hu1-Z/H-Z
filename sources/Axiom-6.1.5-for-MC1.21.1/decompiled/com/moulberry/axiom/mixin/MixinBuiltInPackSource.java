package com.moulberry.axiom.mixin;

import com.moulberry.axiom.i18n.LocalizationSource;
import java.util.function.Consumer;
import net.minecraft.class_1065;
import net.minecraft.class_3288;
import net.minecraft.class_7678;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_7678.class, priority = 900)
public class MixinBuiltInPackSource {
   @Inject(method = "method_14453", at = @At("RETURN"))
   public void loadPacks(Consumer<class_3288> consumer, CallbackInfo ci) {
      if (this instanceof class_1065) {
         LocalizationSource.INSTANCE.method_14453(consumer);
      }
   }
}
