package bin.cnpcplus.mixin.playerdata;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.data.PlayerBankData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerBankData.class, remap = false)
public class MixinPlayerBankDataKeyGuard {
   @Inject(method = "loadNBTData", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$guardMissingKey(Provider lookupProvider, CompoundTag compound, CallbackInfo ci) {
      if (compound != null) {
         if (!compound.contains("BankData")) {
            ci.cancel();
         }
      }
   }
}
