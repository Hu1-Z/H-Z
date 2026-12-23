package net.mehvahdjukaar.supplementaries.mixins;

import net.mehvahdjukaar.supplementaries.client.cannon.CannonRiderRenderer;
import net.mehvahdjukaar.supplementaries.common.entities.ICannonRider;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
   @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
   private void suppl$poseForFlight(
      LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci
   ) {
      PlayerModel<?> model = (PlayerModel<?>)this;
      if (CannonRiderRenderer.isRenderingFromInsideCannon()) {
         model.head.setRotation(0.0F, 0.0F, 0.0F);
         model.hat.copyFrom(model.head);
      } else if (entity instanceof ICannonRider rider && rider.supplementaries$getCannonFlight().isFlying()) {
         model.head.setRotation((float) (-Math.PI / 2), 0.0F, 0.0F);
         model.rightArm.setRotation((float) Math.PI, 0.0F, -0.2F);
         model.leftArm.setRotation((float) Math.PI, 0.0F, 0.2F);
         float flutter = Mth.sin(ageInTicks * 0.8F) * 0.08F;
         model.rightLeg.setRotation(flutter, 0.0F, 0.0F);
         model.leftLeg.setRotation(-flutter, 0.0F, 0.0F);
         model.hat.copyFrom(model.head);
         model.rightSleeve.copyFrom(model.rightArm);
         model.leftSleeve.copyFrom(model.leftArm);
         model.rightPants.copyFrom(model.rightLeg);
         model.leftPants.copyFrom(model.leftLeg);
      }
   }
}
