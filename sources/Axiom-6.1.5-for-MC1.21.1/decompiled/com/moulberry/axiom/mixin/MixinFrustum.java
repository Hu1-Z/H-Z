package com.moulberry.axiom.mixin;

import net.minecraft.class_4604;
import org.joml.FrustumIntersection;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_4604.class)
public class MixinFrustum {
   @Shadow
   private double field_20995;
   @Shadow
   private double field_20996;
   @Shadow
   private double field_20997;
   @Shadow
   @Final
   private FrustumIntersection field_40823;
   @Shadow
   private Vector4f field_34821;

   @Inject(method = "method_38557", at = @At("HEAD"), cancellable = true)
   public void offsetToFullyIncludeCameraCube(int i, CallbackInfoReturnable<class_4604> cir) {
      double d = Math.floor(this.field_20995 / i) * i;
      double e = Math.floor(this.field_20996 / i) * i;
      double f = Math.floor(this.field_20997 / i) * i;
      double g = Math.ceil(this.field_20995 / i) * i;
      double h = Math.ceil(this.field_20996 / i) * i;
      double j = Math.ceil(this.field_20997 / i) * i;
      int count = 0;

      while (
         this.field_40823
               .intersectAab(
                  (float)(d - this.field_20995),
                  (float)(e - this.field_20996),
                  (float)(f - this.field_20997),
                  (float)(g - this.field_20995),
                  (float)(h - this.field_20996),
                  (float)(j - this.field_20997)
               )
            != -2
      ) {
         this.field_20995 = this.field_20995 - this.field_34821.x() * 4.0F;
         this.field_20996 = this.field_20996 - this.field_34821.y() * 4.0F;
         this.field_20997 = this.field_20997 - this.field_34821.z() * 4.0F;
         if (count++ > 64) {
            cir.setReturnValue((class_4604)this);
            return;
         }
      }

      cir.setReturnValue((class_4604)this);
   }
}
