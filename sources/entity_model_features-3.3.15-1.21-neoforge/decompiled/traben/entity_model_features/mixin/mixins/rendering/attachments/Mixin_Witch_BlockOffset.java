package traben.entity_model_features.mixin.mixins.rendering.attachments;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.layers.CrossedArmsItemLayer;
import net.minecraft.client.renderer.entity.layers.WitchItemLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import traben.entity_model_features.models.IEMFModel;
import traben.entity_model_features.models.animation.EMFAttachment;
import traben.entity_model_features.models.parts.EMFModelPartRoot;

@Mixin(WitchItemLayer.class)
public abstract class Mixin_Witch_BlockOffset extends CrossedArmsItemLayer {
   private static final String RENDER_METHOD = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V";

   public Mixin_Witch_BlockOffset() {
      super(null, null);
   }

   @WrapWithCondition(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/geom/ModelPart;translateAndRotate(Lcom/mojang/blaze3d/vertex/PoseStack;)V", ordinal = 0)
   )
   private boolean offsetBlock(
      ModelPart instance, PoseStack arg, @Local(argsOnly = true) PoseStack poseStack, @Share("needsCancel") LocalBooleanRef needsCancel
   ) {
      IEMFModel model = (IEMFModel)this.getParentModel();
      if (model.emf$isEMFModel()) {
         EMFModelPartRoot root = model.emf$getEMFRootModel();
         Consumer<PoseStack> positioner = root.getPositionerForAttachment(EMFAttachment.Type.WITCH);
         if (positioner != null) {
            positioner.accept(poseStack);
            needsCancel.set(true);
            return false;
         }
      }

      return true;
   }

   @WrapWithCondition(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/geom/ModelPart;translateAndRotate(Lcom/mojang/blaze3d/vertex/PoseStack;)V", ordinal = 1)
   )
   private boolean cancel(ModelPart instance, PoseStack arg, @Share("needsCancel") LocalBooleanRef needsCancel) {
      return !needsCancel.get();
   }
}
