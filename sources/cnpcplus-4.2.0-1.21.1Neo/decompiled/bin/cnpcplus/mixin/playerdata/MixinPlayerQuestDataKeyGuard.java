package bin.cnpcplus.mixin.playerdata;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.data.PlayerQuestData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerQuestData.class, remap = false)
public class MixinPlayerQuestDataKeyGuard {
   @Inject(method = "loadNBTData", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$guardMissingKey(CompoundTag mainCompound, CallbackInfo ci) {
      if (mainCompound != null) {
         if (!mainCompound.contains("QuestData")) {
            ci.cancel();
         }
      }
   }
}
