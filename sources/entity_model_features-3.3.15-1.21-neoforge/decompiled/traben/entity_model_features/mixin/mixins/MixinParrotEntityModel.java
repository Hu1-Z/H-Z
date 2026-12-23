package traben.entity_model_features.mixin.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.ParrotModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.layers.ParrotOnShoulderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import traben.entity_model_features.EMF;
import traben.entity_model_features.models.EMFModelHandler;
import traben.entity_model_features.models.animation.state.EMFState;
import traben.entity_model_features.utils.EMFUtils;

@Mixin(ParrotOnShoulderLayer.class)
public class MixinParrotEntityModel {
   @Unique
   private static final ModelLayerLocation emf$parrot_shoulder = new ModelLayerLocation(EMFUtils.res("minecraft", "parrot"), "shoulder");
   private static final String RENDER_METHOD = "method_17958";

   @ModifyExpressionValue(
      method = "<init>",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/geom/EntityModelSet;bakeLayer(Lnet/minecraft/client/model/geom/ModelLayerLocation;)Lnet/minecraft/client/model/geom/ModelPart;"
      )
   )
   private ModelPart emf$injectParrotShoulderLayer(ModelPart original) {
      return EMF.testForForgeLoadingError()
         ? original
         : EMFModelHandler.getInstance().injectIntoModelRootGetter(emf$parrot_shoulder, ParrotModel.createBodyLayer().bakeRoot());
   }

   @Inject(method = "lambda$render$1", at = @At("HEAD"))
   private void emf$parrot1(CallbackInfo ci, @Local(argsOnly = true) boolean isLeft) {
      EMFState.isInShoulderMethod = true;
      EMFState.isLeftShoulder = isLeft;
   }

   @Inject(method = "lambda$render$1", at = @At("TAIL"))
   private void emf$parrot2(CallbackInfo ci) {
      EMFState.isInShoulderMethod = false;
   }
}
