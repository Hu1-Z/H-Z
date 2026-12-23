package bin.cnpcplus.mixin.playerdata;

import bin.cnpcplus.playerdata.PlayerDataStore;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.controllers.data.PlayerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerData.class, remap = false)
public class MixinPlayerDataByUuid {
   @Inject(method = "get", at = @At("HEAD"), cancellable = true, require = 1)
   private static void cnpcplus$getByUuid(Player player, CallbackInfoReturnable<PlayerData> cir) {
      if (player != null && !player.level().isClientSide) {
         cir.setReturnValue(PlayerDataStore.get(player));
      }
   }
}
