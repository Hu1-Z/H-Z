package com.duffopuffo.weatherglass.neoforge.mixin;

import com.duffopuffo.weatherglass.client.WipeSway;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
abstract class ThirdPersonArmMixin {
   @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
   private void weatherglass$wipe(
      LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch, CallbackInfo ci
   ) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && (entity == mc.player || entity.getId() == WipeSway.devModelId)) {
         float[] angles = WipeSway.armAngles();
         if (angles != null) {
            HumanoidArm main = (HumanoidArm)mc.options.mainHand().get();
            PlayerModel<?> model = (PlayerModel<?>)this;
            ModelPart arm = main == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
            float outward = main == HumanoidArm.RIGHT ? 1.0F : -1.0F;
            float in = angles[2];
            float raised = (float) (-Math.PI / 2) + headPitch * (float) (Math.PI / 180.0) + angles[1];
            float across = outward * (-0.15F + angles[0]) + headYaw * (float) (Math.PI / 180.0);
            arm.xRot = Mth.lerp(in, arm.xRot, raised);
            arm.yRot = Mth.lerp(in, arm.yRot, across);
            arm.zRot = Mth.lerp(in, arm.zRot, 0.0F);
         }
      }
   }
}
