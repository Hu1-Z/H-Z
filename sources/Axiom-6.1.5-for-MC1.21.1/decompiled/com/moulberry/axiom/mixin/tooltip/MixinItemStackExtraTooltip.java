package com.moulberry.axiom.mixin.tooltip;

import com.moulberry.axiom.hooks.BlockItemStatePropertiesExt;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_9275;
import net.minecraft.class_9322;
import net.minecraft.class_9334;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1799.class)
public abstract class MixinItemStackExtraTooltip implements class_9322 {
   @Inject(method = "method_57363", at = @At("HEAD"))
   public void addAttributeTooltips(Consumer<class_2561> consumer, class_1657 player, CallbackInfo ci) {
      class_9275 properties = (class_9275)this.method_57824(class_9334.field_49623);
      if (properties != null) {
         ((BlockItemStatePropertiesExt)properties).axiom$addToTooltip(consumer, Set.of());
      }
   }
}
