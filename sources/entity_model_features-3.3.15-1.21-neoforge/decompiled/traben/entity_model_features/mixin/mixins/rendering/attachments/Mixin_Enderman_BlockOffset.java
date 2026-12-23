package traben.entity_model_features.mixin.mixins.rendering.attachments;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.client.renderer.entity.layers.CarriedBlockLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import traben.entity_model_features.models.IEMFModel;
import traben.entity_model_features.models.animation.EMFAttachment;
import traben.entity_model_features.models.parts.EMFModelPartRoot;

@Mixin(CarriedBlockLayer.class)
public abstract class Mixin_Enderman_BlockOffset extends RenderLayer {
   public Mixin_Enderman_BlockOffset() {
      super(null);
   }

   @Inject(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/monster/EnderMan;FFFFFF)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionf;)V", ordinal = 0)
   )
   private void offsetBlock(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
      IEMFModel model = (IEMFModel)this.getParentModel();
      if (model.emf$isEMFModel()) {
         EMFModelPartRoot root = model.emf$getEMFRootModel();
         Consumer<PoseStack> positioner = root.getPositionerForAttachment(EMFAttachment.Type.ENDERMAN);
         if (positioner != null) {
            positioner.accept(poseStack);
         }
      }
   }
}
