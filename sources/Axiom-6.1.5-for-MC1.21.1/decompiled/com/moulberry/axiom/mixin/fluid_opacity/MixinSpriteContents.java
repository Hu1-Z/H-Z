package com.moulberry.axiom.mixin.fluid_opacity;

import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.hooks.SpriteContentsExt;
import java.util.function.IntUnaryOperator;
import net.minecraft.class_1011;
import net.minecraft.class_4725;
import net.minecraft.class_7764;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(class_7764.class)
public abstract class MixinSpriteContents implements SpriteContentsExt {
   @Shadow
   private class_1011[] field_40540;
   @Shadow
   @Final
   private class_1011 field_40539;
   @Unique
   private int opacity = 255;

   @Shadow
   public abstract void method_45808(int var1);

   @Override
   public void axiom$setOpacity(int opacity, int x, int y) {
      if (this.opacity != opacity) {
         this.opacity = opacity;
         int originalMipLevels = this.field_40540.length;
         class_1011 newImage;
         if (opacity >= 255) {
            newImage = this.field_40539;
         } else if (opacity <= 0) {
            newImage = new class_1011(this.field_40539.method_4307(), this.field_40539.method_4323(), true);
         } else {
            IntUnaryOperator operator = rgba -> {
               int alpha = rgba >> 24 & 0xFF;
               alpha = alpha * opacity / 255;
               return rgba & 16777215 | alpha << 24;
            };
            newImage = new class_1011(this.field_40539.method_4307(), this.field_40539.method_4323(), false);
            newImage.method_4317(this.field_40539);
            newImage.method_51596(operator);
         }

         this.field_40540 = class_4725.method_24102(new class_1011[]{newImage}, originalMipLevels - 1);
      }
   }

   @Mixin(Dummy.class)
   private static class MixinSpriteContentsAnimatedTexture {
   }

   @Mixin(Dummy.class)
   private static class MixinSpriteContentsAnimationState {
   }
}
