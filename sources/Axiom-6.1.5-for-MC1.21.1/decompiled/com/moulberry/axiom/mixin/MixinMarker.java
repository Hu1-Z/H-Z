package com.moulberry.axiom.mixin;

import com.moulberry.axiom.hooks.MarkerEntityExt;
import net.minecraft.class_1297;
import net.minecraft.class_2487;
import net.minecraft.class_6335;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(class_6335.class)
public abstract class MixinMarker extends class_1297 implements MarkerEntityExt {
   @Shadow
   private class_2487 field_33458;

   public MixinMarker() {
      super(null, null);
   }

   @Override
   public class_2487 axiom$getData() {
      return this.field_33458;
   }
}
