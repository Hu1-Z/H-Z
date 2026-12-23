package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VehicleHudOverlay.class, remap = false)
public abstract class VehicleHudSeatVisibilityMixin {
   private static final Map<String, List<Integer>> NO_WEAPON_PANEL_SEATS = Map.of(
      "uh60_minigun",
      List.of(2, 3),
      "venom",
      List.of(1),
      "venom_gunship",
      List.of(1, 2, 3),
      "venom_door_guns",
      List.of(1, 2, 3),
      "huey_m60_door_guns",
      List.of(2, 3),
      "huey_m60_gunship",
      List.of(2, 3),
      "huey_m134_door_guns",
      List.of(2, 3),
      "huey_m134_gunship",
      List.of(2, 3),
      "mi17_door_guns",
      List.of(2, 3),
      "mi8_door_guns",
      List.of(2)
   );

   @Inject(method = "renderWeaponInfo", at = @At("HEAD"), cancellable = true)
   private void fcp$hideWeaponPanelForGunnerSeats(GuiGraphics guiGraphics, VehicleEntity vehicle, int w, int h, CallbackInfo ci) {
      if (vehicle != null) {
         List<Integer> hiddenSeats = NO_WEAPON_PANEL_SEATS.get(EntityType.getKey(vehicle.getType()).getPath());
         if (hiddenSeats != null) {
            Player player = Minecraft.getInstance().player;
            if (player != null) {
               if (hiddenSeats.contains(vehicle.getSeatIndex(player))) {
                  ci.cancel();
               }
            }
         }
      }
   }
}
