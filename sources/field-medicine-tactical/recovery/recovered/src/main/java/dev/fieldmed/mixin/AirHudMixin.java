package dev.fieldmed.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.fieldmed.client.FieldMedicineClient;
import net.minecraft.client.gui.Gui;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Gui.class})
abstract class AirHudMixin {
   @WrapOperation(
      method = {"renderAirLevel"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/player/Player;getAirSupply()I"
      )}
   )
   private int fieldmed$injuredAir(Player var1, Operation<Integer> var2) {
      return FieldMedicineClient.displayedAir(var1, (Integer)var2.call(new Object[]{var1}));
   }
}
