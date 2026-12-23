package top.cnpcplus.mixin;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.data.DataTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = DataTransform.class, remap = false)
public class MixinDataTransformFullReplace {
   @Redirect(
      method = "transform",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/NBTTags;NBTMerge(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;",
         ordinal = 0
      ),
      remap = false
   )
   private CompoundTag cnpcplus$fullReplaceDisplay(CompoundTag current, CompoundTag targetSnapshot) {
      return targetSnapshot;
   }

   @Redirect(
      method = "transform",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/NBTTags;NBTMerge(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;",
         ordinal = 1
      ),
      remap = false
   )
   private CompoundTag cnpcplus$fullReplaceModelData(CompoundTag currentModelData, CompoundTag targetModelData) {
      return targetModelData;
   }
}
