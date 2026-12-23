package com.moulberry.axiom.mixin.world_properties;

import com.moulberry.axiom.hooks.ServerPlayerExt;
import com.moulberry.axiom.world_properties.AxiomGameRules;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_1928.class_4310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_3222.class)
public abstract class MixinServerPlayer implements ServerPlayerExt {
   @Unique
   private boolean noPhysicalTrigger = false;

   @Shadow
   public abstract class_3218 method_51469();

   @Inject(method = "method_5679", at = @At("HEAD"), cancellable = true)
   public void isInvulnerableTo(CallbackInfoReturnable<Boolean> cir) {
      class_3218 level = this.method_51469();
      if (level != null && ((class_4310)level.method_8450().method_20746(AxiomGameRules.RULE_PLAYERINVULNERABILITY)).method_20753()) {
         cir.setReturnValue(true);
      }
   }

   @Override
   public void axiom$setNoPhysicalTrigger(boolean noPhysicalTrigger) {
      this.noPhysicalTrigger = noPhysicalTrigger;
   }

   @Override
   public boolean axiom$isNoPhysicalTrigger() {
      return this.noPhysicalTrigger;
   }
}
