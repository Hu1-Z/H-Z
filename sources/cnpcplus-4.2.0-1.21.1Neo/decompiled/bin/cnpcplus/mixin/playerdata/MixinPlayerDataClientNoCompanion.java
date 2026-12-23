package bin.cnpcplus.mixin.playerdata;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.data.PlayerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerData.class, remap = false)
public class MixinPlayerDataClientNoCompanion {
   @Inject(method = "setNBT", at = @At("HEAD"), remap = false)
   private void cnpcplus$stripCompanionOnClient(Provider provider, CompoundTag data, CallbackInfo ci) {
      PlayerData self = (PlayerData)this;
      if (self.player != null && self.player.level().isClientSide) {
         data.remove("PlayerCompanion");
      }
   }
}
