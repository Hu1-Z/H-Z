package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.network.message.send.ChangeVehicleSeatMessage;
import com.atsuishio.superbwarfare.network.message.send.SwitchVehicleWeaponMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
   @Shadow
   @Nullable
   public LocalPlayer player;
   @Shadow
   @Final
   public Options options;

   @Inject(method = "handleKeybinds()V", at = @At("HEAD"), cancellable = true)
   private void handleKeybinds(CallbackInfo ci) {
      if (this.player != null && this.player.getVehicle() instanceof VehicleEntity vehicle) {
         int var5 = -1;

         for (int seatIndex = 0; seatIndex < 9; seatIndex++) {
            if (this.options.keyHotbarSlots[seatIndex].isDown()) {
               var5 = seatIndex;
               break;
            }
         }

         if (var5 != -1) {
            if (vehicle.getMaxPassengers() > 1
               && ModKeyMappings.CHANGE_SEAT.isDown()
               && var5 < vehicle.getMaxPassengers()
               && vehicle.getNthEntity(var5) == null) {
               ci.cancel();
               this.options.keyHotbarSlots[var5].consumeClick();
               MinecraftUtil.sendPacketToServer(new ChangeVehicleSeatMessage(var5));
               vehicle.changeSeat(this.player, var5);
            } else {
               int seatIndex = vehicle.getSeatIndex(this.player);
               if (vehicle.banHand(this.player)) {
                  ci.cancel();
                  this.options.keyHotbarSlots[var5].consumeClick();
                  if (!ModKeyMappings.CHANGE_SEAT.isDown()
                     && vehicle.hasWeapon(seatIndex)
                     && vehicle.getWeaponIndex(seatIndex) != var5
                     && ClientEventHandler.switchVehicleWeaponCooldown <= 0) {
                     MinecraftUtil.sendPacketToServer(new SwitchVehicleWeaponMessage(seatIndex, var5, false));
                     ClientEventHandler.switchVehicleWeaponCooldown = 3;
                  }
               }
            }
         }
      }
   }
}
