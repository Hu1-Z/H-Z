package dev.rilith.swinginglanterns.mixin;

import dev.rilith.swinginglanterns.util.StateFacts;
import net.minecraft.core.Holder.Reference;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Reference.class)
public class HolderTagBindingMixin {
   @Inject(method = "setTags", at = @At("TAIL"))
   private void swinginglanterns$tagsChanged(CallbackInfo ci) {
      StateFacts.invalidate();
   }
}
