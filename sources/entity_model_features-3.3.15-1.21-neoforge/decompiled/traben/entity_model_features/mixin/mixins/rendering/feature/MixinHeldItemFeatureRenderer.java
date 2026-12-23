package traben.entity_model_features.mixin.mixins.rendering.feature;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import traben.entity_model_features.models.animation.state.EMFState;

@Mixin(ItemInHandLayer.class)
public class MixinHeldItemFeatureRenderer {
   private static final String RENDER_ARM = "renderArmWithItem";
   private static final String TRANSLATE = "Lnet/minecraft/client/model/ArmedModel;translateToHand(Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V";

   @Inject(method = "renderArmWithItem", at = @At("HEAD"))
   private void emf$setHand(CallbackInfo ci, @Local HumanoidArm arm) {
      EMFState.isInHand = true;
      EMFState.isInLeftHand = arm == HumanoidArm.LEFT;
   }

   @Inject(
      method = "renderArmWithItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/ArmedModel;translateToHand(Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V"
      )
   )
   private void emf$transform(CallbackInfo ci) {
      EMFState.isInHandItemLayerTransform = true;
      EMFState.hasDoneArmOverride = null;
   }

   @Inject(
      method = "renderArmWithItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/ArmedModel;translateToHand(Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V",
         shift = Shift.AFTER
      )
   )
   private void emf$transform2(CallbackInfo ci) {
      EMFState.isInHandItemLayerTransform = false;
   }

   @Inject(method = "renderArmWithItem", at = @At("TAIL"))
   private void emf$unsetHand(CallbackInfo ci) {
      EMFState.isInHand = false;
      EMFState.isInLeftHand = null;
   }
}
