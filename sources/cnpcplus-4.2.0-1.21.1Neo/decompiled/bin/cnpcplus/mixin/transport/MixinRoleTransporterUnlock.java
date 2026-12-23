package bin.cnpcplus.mixin.transport;

import net.minecraft.world.entity.player.Player;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.controllers.data.TransportLocation;
import noppes.npcs.roles.RoleTransporter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RoleTransporter.class, remap = false)
public class MixinRoleTransporterUnlock {
   @Inject(method = "unlock", at = @At("TAIL"), remap = false)
   private void cnpcplus$saveAfterUnlock(Player player, TransportLocation loc, CallbackInfo ci) {
      if (player != null && !player.level().isClientSide) {
         try {
            PlayerData.get(player).save(false);
         } catch (Exception var5) {
         }
      }
   }
}
