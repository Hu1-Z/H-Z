package traben.entity_model_features.mixin.mixins.rendering.attachments;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.client.renderer.entity.layers.FoxHeldItemLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import traben.entity_model_features.models.IEMFModel;
import traben.entity_model_features.models.animation.EMFAttachment;
import traben.entity_model_features.models.parts.EMFModelPartRoot;

@Mixin(FoxHeldItemLayer.class)
public abstract class Mixin_Fox_BlockOffset extends RenderLayer {
   private static final String MULPOSE = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionf;)V";

   public Mixin_Fox_BlockOffset() {
      super(null);
   }

   @WrapWithCondition(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/Fox;FFFFFF)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0)
   )
   private boolean offsetBlock(
      PoseStack instance, float f, float g, float h, @Local(argsOnly = true) PoseStack poseStack, @Share("cancelRestOfHead") LocalBooleanRef cancelRestOfHead
   ) {
      IEMFModel model = (IEMFModel)this.getParentModel();
      if (model.emf$isEMFModel()) {
         EMFModelPartRoot root = model.emf$getEMFRootModel();
         Consumer<PoseStack> positioner = root.getPositionerForAttachment(EMFAttachment.Type.FOX);
         if (positioner != null) {
            positioner.accept(poseStack);
            cancelRestOfHead.set(true);
            return false;
         }
      }

      return true;
   }

   @WrapWithCondition(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/Fox;FFFFFF)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionf;)V", ordinal = 0)
   )
   private boolean offsetBlock3(PoseStack instance, Quaternionf quaternionfc, @Share("cancelRestOfHead") LocalBooleanRef cancelRestOfHead) {
      return !cancelRestOfHead.get();
   }

   @WrapWithCondition(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/Fox;FFFFFF)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionf;)V", ordinal = 1)
   )
   private boolean offsetBlock4(PoseStack instance, Quaternionf quaternionfc, @Share("cancelRestOfHead") LocalBooleanRef cancelRestOfHead) {
      return !cancelRestOfHead.get();
   }

   @WrapWithCondition(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/Fox;FFFFFF)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionf;)V", ordinal = 2)
   )
   private boolean offsetBlock5(PoseStack instance, Quaternionf quaternionfc, @Share("cancelRestOfHead") LocalBooleanRef cancelRestOfHead) {
      return !cancelRestOfHead.get();
   }
}
