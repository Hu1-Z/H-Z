package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import frontline.combat.fcp.entity.vehicle.GroundContact;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GeoVehicleRenderer.class)
public abstract class GeoVehicleRendererGroundMixin {
   @Inject(method = "rotateVehicleAxis", at = @At("HEAD"), remap = false)
   private void fcp$groundShift(VehicleEntity entity, PoseStack poseStack, float entityYaw, float partialTicks, CallbackInfo ci) {
      if (entity instanceof GroundContact contact) {
         poseStack.translate(0.0F, contact.fcp$groundOffset(partialTicks), 0.0F);
      }
   }
}
