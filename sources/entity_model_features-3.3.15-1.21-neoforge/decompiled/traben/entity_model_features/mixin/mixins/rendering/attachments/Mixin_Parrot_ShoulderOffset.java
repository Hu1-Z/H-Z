package traben.entity_model_features.mixin.mixins.rendering.attachments;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.client.renderer.entity.layers.ParrotOnShoulderLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import traben.entity_model_features.EMF;
import traben.entity_model_features.config.EMFConfig;
import traben.entity_model_features.models.IEMFModel;
import traben.entity_model_features.models.animation.EMFAttachment;
import traben.entity_model_features.models.parts.EMFModelPartRoot;

@Mixin(ParrotOnShoulderLayer.class)
public abstract class Mixin_Parrot_ShoulderOffset extends RenderLayer {
   private static final String RENDER_METHOD = "method_17958";

   public Mixin_Parrot_ShoulderOffset() {
      super(null);
   }

   @WrapWithCondition(method = "lambda$render$1", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0))
   private boolean offsetBlock(PoseStack instance, float f, float g, float h, @Local(argsOnly = true) boolean isLeft) {
      IEMFModel model = (IEMFModel)this.getParentModel();
      if (model.emf$isEMFModel()) {
         EMFModelPartRoot root = model.emf$getEMFRootModel();
         Consumer<PoseStack> positioner = root.getPositionerForAttachment(isLeft ? EMFAttachment.Type.PARROT_LEFT : EMFAttachment.Type.PARROT_RIGHT);
         if (positioner != null) {
            positioner.accept(instance);
            return false;
         }

         if (((EMFConfig)EMF.config().getConfig()).parrotShoulderPositionAnimatesByDefault) {
            positioner = root.getPositionerForAttachment(isLeft ? EMFAttachment.Type.PARROT_LEFT_AUTO : EMFAttachment.Type.PARROT_RIGHT_AUTO);
            if (positioner != null) {
               PoseStack tempMatrix = new PoseStack();
               positioner.accept(tempMatrix);
               Vector4f pos = new Vector4f(isLeft ? 0.4F : -0.4F, -1.5F, 0.0F, 1.0F);
               tempMatrix.last().pose().transform(pos);
               instance.translate(pos.x(), -1.5F + pos.y(), pos.z());
               return false;
            }
         }
      }

      return true;
   }
}
