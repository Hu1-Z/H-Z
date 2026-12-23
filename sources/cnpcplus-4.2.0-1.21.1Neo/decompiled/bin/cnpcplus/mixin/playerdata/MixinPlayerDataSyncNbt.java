package bin.cnpcplus.mixin.playerdata;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.data.PlayerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerData.class, remap = false)
public class MixinPlayerDataSyncNbt {
   @Inject(method = "getSyncNBT", at = @At("TAIL"), remap = false, require = 1)
   private void cnpcplus$addMissingData(CallbackInfoReturnable<CompoundTag> cir) {
      CompoundTag compound = (CompoundTag)cir.getReturnValue();
      PlayerData self = (PlayerData)this;
      if (self.player != null) {
         try {
            self.bankData.saveNBTData(self.player.registryAccess(), compound);
         } catch (Exception var5) {
         }
      }

      self.transportData.saveNBTData(compound);
      self.mailData.saveNBTData(compound);
   }
}
