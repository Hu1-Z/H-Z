package com.moulberry.axiom.mixin.render;

import com.moulberry.axiom.displayentity.DisplayEntityManipulator;
import net.minecraft.class_8113;
import net.minecraft.class_8138;
import net.minecraft.class_8113.class_8229;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_8138.class)
public class MixinDisplayRenderer {
   @Redirect(
      method = "method_49051(Lnet/minecraft/class_8113;FFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_8113;method_49777()Lnet/minecraft/class_8113$class_8229;")
   )
   public class_8229 render_renderState(class_8113 instance) {
      return DisplayEntityManipulator.getModifiedRenderState(instance);
   }
}
