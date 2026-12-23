package top.cnpcplus.mixin;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.controllers.data.Dialog;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.text.TextStyles;

@Mixin(value = Dialog.class, remap = false)
public abstract class MixinDialogTextStyles {
   @Shadow
   public String text;

   @Inject(method = "readNBTPartial", at = @At("RETURN"), require = 1)
   private void cnpcplus$read(Provider lookup, CompoundTag tag, CallbackInfo ci) {
      TextStyles.read(this, "CNPCPlusDialogTextSpans", this.text, tag);
   }

   @Inject(method = "writeToNBTPartial", at = @At("RETURN"), require = 1)
   private void cnpcplus$save(Provider lookup, CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
      TextStyles.save(this, "CNPCPlusDialogTextSpans", this.text, (CompoundTag)cir.getReturnValue());
   }

   @Inject(method = "copy", at = @At("RETURN"), require = 1)
   private void cnpcplus$copy(Player player, CallbackInfoReturnable<Dialog> cir) {
      TextStyles.put(cir.getReturnValue(), "CNPCPlusDialogTextSpans", TextStyles.get(this, "CNPCPlusDialogTextSpans", this.text));
   }
}
