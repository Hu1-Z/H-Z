package bin.cnpcplus.mixin.controllers.data;

import net.minecraft.world.entity.player.Player;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.controllers.data.PlayerFactionData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerFactionData.class, remap = false)
public class MixinPlayerFactionDataDirty {
   @Inject(method = "increasePoints", at = @At("TAIL"), remap = false)
   private void cnpcplus$dirtyAfterIncrease(Player player, int factionId, int points, CallbackInfo ci) {
      if (player != null && !player.level().isClientSide) {
         PlayerData.get(player).updateClient = true;
      }
   }
}
