package traben.entity_model_features.mixin.mixins.rendering;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import traben.entity_model_features.EMFManager;
import traben.entity_model_features.models.IEMFModel;
import traben.entity_model_features.models.animation.state.EMFState;
import traben.entity_model_features.models.parts.EMFModelPartRoot;

@Mixin(LivingEntityRenderer.class)
public abstract class MixinLivingEntityRenderer<T extends LivingEntity, M extends EntityModel<T>> extends EntityRenderer<T> implements RenderLayerParent<T, M> {
   @Shadow
   protected M model;
   private static final String RENDER = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

   @Shadow
   public abstract M getModel();

   protected MixinLivingEntityRenderer(Context ctx) {
      super(ctx);
   }

   @ModifyExpressionValue(
      method = "getRenderType",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getTextureLocation(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/resources/ResourceLocation;"
      )
   )
   private ResourceLocation emf$getTextureRedirect(ResourceLocation original) {
      if (((IEMFModel)this.model).emf$isEMFModel()) {
         EMFModelPartRoot root = ((IEMFModel)this.model).emf$getEMFRootModel();
         if (root != null) {
            ResourceLocation texture = root.getTopLevelJemTexture();
            if (texture != null) {
               return texture;
            }
         }
      }

      return original;
   }

   @Inject(
      method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;")
   )
   private void emf$grabEntity(CallbackInfo ci, @Share("stateCaptureStatic") LocalRef<EMFState.EMFStateStaticSnapshot> stateCaptureStatic) {
      EMFState.isLayerPhase = true;
      EMFState.isMainPhase = false;
      if (this.getModel() instanceof IEMFModel emf && emf.emf$isEMFModel()) {
         emf.emf$getEMFRootModel().isMainModel = true;
      }

      stateCaptureStatic.set(EMFState.captureStatics());
   }

   @Inject(
      method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At(value = "INVOKE", target = "Ljava/util/Iterator;next()Ljava/lang/Object;")
   )
   private void emf$eachFeatureLoop(CallbackInfo ci, @Share("stateCaptureStatic") LocalRef<EMFState.EMFStateStaticSnapshot> stateCaptureStatic) {
      EMFManager.getInstance().entityRenderCount++;
      EMFState.isLayerPhase = true;
      if (stateCaptureStatic.get() != null) {
         ((EMFState.EMFStateStaticSnapshot)stateCaptureStatic.get()).restoreStatics();
      }
   }

   @Inject(
      method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("HEAD")
   )
   private void emf$preRender(CallbackInfo ci) {
      EMFState.isLayerPhase = false;
      EMFState.isMainPhase = true;
   }

   @Inject(
      method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("TAIL")
   )
   private void emf$postRender(CallbackInfo ci, @Share("stateCaptureStatic") LocalRef<EMFState.EMFStateStaticSnapshot> stateCaptureStatic) {
      EMFState.isLayerPhase = false;
      EMFState.isMainPhase = false;
      if (stateCaptureStatic.get() != null) {
         ((EMFState.EMFStateStaticSnapshot)stateCaptureStatic.get()).restoreStatics();
      }
   }
}
