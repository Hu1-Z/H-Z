package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientMouseHandler;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
   @Unique
   private static double sbw121$x;
   @Unique
   private static double sbw121$y;

   @ModifyVariable(method = "turnPlayer(D)V", at = @At(value = "STORE", opcode = 57), ordinal = 1)
   private double sensitivity(double original) {
      return ClientMouseHandler.changeSensitivity(original);
   }

   @ModifyVariable(method = "turnPlayer(D)V", at = @At(value = "STORE", opcode = 57), ordinal = 4)
   private double modifyD0(double d) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player == null) {
         return d;
      }

      if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
         return d;
      }

      if (player.getVehicle() instanceof VehicleEntity vehicle) {
         sbw121$x = d;
         double i = 0.0;
         if (vehicle.getRoll() < 0.0F) {
            i = 1.0;
         } else if (vehicle.getRoll() > 0.0F) {
            i = -1.0;
         }

         if (Mth.abs(vehicle.getRoll()) > 90.0F) {
            i *= 1.0F - (Mth.abs(vehicle.getRoll()) - 90.0F) / 90.0F;
         }

         return (1.0F - Mth.abs(vehicle.getRoll()) / 90.0F) * d + Mth.abs(vehicle.getRoll()) / 90.0F * sbw121$y * i;
      } else {
         return d;
      }
   }

   @ModifyVariable(method = "turnPlayer(D)V", at = @At(value = "STORE", opcode = 57), ordinal = 5)
   private double modifyD1(double d) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player == null) {
         return d;
      } else if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
         return d;
      } else if (player.getVehicle() instanceof VehicleEntity vehicle) {
         sbw121$y = d;
         return (1.0F - Mth.abs(vehicle.getRoll()) / 90.0F) * d + Mth.abs(vehicle.getRoll()) / 90.0F * sbw121$x * (vehicle.getRoll() < 0.0F ? -1 : 1);
      } else {
         return d;
      }
   }
}
