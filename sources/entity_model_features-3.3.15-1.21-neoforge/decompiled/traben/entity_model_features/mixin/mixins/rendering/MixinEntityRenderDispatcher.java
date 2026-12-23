package traben.entity_model_features.mixin.mixins.rendering;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;
import traben.entity_model_features.models.animation.state.EMFState;

@Mixin(EntityRenderDispatcher.class)
public abstract class MixinEntityRenderDispatcher {
   private static final String RENDER_ETF = "render";
   private static final String SHADOW_RENDER_ETF = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;renderShadow(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/Entity;FFLnet/minecraft/world/level/LevelReader;F)V";

   @Inject(method = "render", at = @At("RETURN"))
   private <E extends Entity> void emf$endOfRender(CallbackInfo ci, @Local(argsOnly = true) E entity) {
      if (EMFState.announceModels) {
         EMFState.anounceModels(EMFState.state());
      }
   }

   @ModifyExpressionValue(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;getShadowRadius(Lnet/minecraft/world/entity/Entity;)F")
   )
   private float radius(float original) {
      EMFEntityRenderState state = EMFState.state();
      return state != null && !Float.isNaN(state.shadowSize()) ? state.shadowSize() : original;
   }

   @ModifyExpressionValue(
      method = "render",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;shadowStrength:F", opcode = 180)
   )
   private float strength(float original) {
      EMFEntityRenderState state = EMFState.state();
      return state != null && !Float.isNaN(state.shadowOpacity()) ? state.shadowOpacity() : original;
   }

   @Inject(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;renderShadow(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/Entity;FFLnet/minecraft/world/level/LevelReader;F)V"
      )
   )
   private void preShadow(CallbackInfo ci, @Local PoseStack poseStack, @Local(argsOnly = true) Entity entity) {
      EMFEntityRenderState state = EMFState.state();
      if (state != null && state.needsToModifyShadow()) {
         entity.setPos(
            entity.position().x + (Float.isNaN(state.shadowX()) ? 0.0F : state.shadowX()),
            entity.position().y,
            entity.position().z + (Float.isNaN(state.shadowZ()) ? 0.0F : state.shadowZ())
         );
         poseStack.translate(Float.isNaN(state.shadowX()) ? 0.0F : state.shadowX(), 0.0F, Float.isNaN(state.shadowZ()) ? 0.0F : state.shadowZ());
      }
   }

   @Inject(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;renderShadow(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/Entity;FFLnet/minecraft/world/level/LevelReader;F)V",
         shift = Shift.AFTER
      )
   )
   private void postShadow(CallbackInfo ci, @Local PoseStack poseStack, @Local(argsOnly = true) Entity entity) {
      EMFEntityRenderState state = EMFState.state();
      if (state != null && state.needsToModifyShadow()) {
         entity.setPos(
            entity.position().x + (Float.isNaN(state.shadowX()) ? 0.0F : -state.shadowX()),
            entity.position().y,
            entity.position().z + (Float.isNaN(state.shadowZ()) ? 0.0F : -state.shadowZ())
         );
         poseStack.translate(Float.isNaN(state.shadowX()) ? 0.0F : -state.shadowX(), 0.0F, Float.isNaN(state.shadowZ()) ? 0.0F : -state.shadowZ());
      }
   }

   @ModifyExpressionValue(method = "renderFlame", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getBbWidth()F"))
   private float width(float original, @Local PoseStack pose) {
      EMFEntityRenderState state = EMFState.state();
      if (state == null) {
         return original;
      }

      if (state.needsToModifyFire()) {
         pose.translate(
            Float.isNaN(state.fireX()) ? 0.0F : state.fireX(),
            Float.isNaN(state.fireY()) ? 0.0F : state.fireY(),
            Float.isNaN(state.fireZ()) ? 0.0F : state.fireZ()
         );
         if (!Float.isNaN(state.fireScale())) {
            return state.fireScale();
         }
      }

      return original;
   }

   @ModifyExpressionValue(method = "renderFlame", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getBbHeight()F"))
   private float height(float original) {
      EMFEntityRenderState state = EMFState.state();
      return state != null && !Float.isNaN(state.fireHeight()) ? state.fireHeight() : original;
   }
}
