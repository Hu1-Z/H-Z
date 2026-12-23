package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = VehicleHudOverlay.class, remap = false)
public abstract class VehicleHudFuelIconMixin {
   @Shadow
   @Final
   private static ResourceLocation ENERGY;
   private static final ResourceLocation FCP_FUEL_ICON = ResourceLocation.fromNamespaceAndPath("fcp", "textures/overlay/vehicle/base/fcp_fuel_icon.png");

   @Redirect(
      method = "render",
      at = @At(
         value = "FIELD",
         target = "Lcom/atsuishio/superbwarfare/client/overlay/VehicleHudOverlay;ENERGY:Lnet/minecraft/resources/ResourceLocation;",
         opcode = 178
      )
   )
   private ResourceLocation fcp$fuelIcon() {
      LocalPlayer player = Minecraft.getInstance().player;
      Entity vehicle = player == null ? null : player.getVehicle();
      return vehicle != null && EntityType.getKey(vehicle.getType()).getNamespace().equals("fcp") ? FCP_FUEL_ICON : ENERGY;
   }
}
