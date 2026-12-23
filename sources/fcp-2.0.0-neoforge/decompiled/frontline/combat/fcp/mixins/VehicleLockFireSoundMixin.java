package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientEventHandler.class, remap = false)
public abstract class VehicleLockFireSoundMixin {
   @Inject(method = "playVehicleClientSounds", at = @At("HEAD"), cancellable = true)
   private void fcp$noSoundWithoutLock(Player player, VehicleEntity vehicle, CallbackInfo ci) {
      if (ClientEventHandler.lockingEntityVehicle == null && vehicle instanceof CamoVehicleBase camo && camo.lockOnly(vehicle.getSeatIndex(player))) {
         ci.cancel();
      }
   }
}
