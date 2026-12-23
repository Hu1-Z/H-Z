package dev.rilith.swinginglanterns.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.rilith.swinginglanterns.client.util.ClientLanternChainHelper;
import dev.rilith.swinginglanterns.client.util.ClientLanternRenderHelper;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBlockRenderer.class)
public class BlockModelRendererMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void swinginglanterns$skipChain(
      BlockAndTintGetter world,
      BakedModel model,
      BlockState state,
      BlockPos pos,
      PoseStack matrices,
      VertexConsumer consumer,
      boolean cull,
      RandomSource random,
      long seed,
      int overlay,
      CallbackInfo ci
   ) {
      if (!ClientLanternRenderHelper.isFullSizeRenderActive() && ClientLanternChainHelper.shouldHideChain(world, pos, state)) {
         ci.cancel();
      }
   }

   @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private BakedModel swinginglanterns$renderStaticLanternMicroscopically(
      BakedModel originalModel,
      BlockAndTintGetter world,
      BakedModel model,
      BlockState state,
      BlockPos pos,
      PoseStack matrices,
      VertexConsumer consumer,
      boolean cull,
      RandomSource random,
      long seed,
      int overlay
   ) {
      return !ClientLanternRenderHelper.shouldRenderStaticLanternMicroscopically(world, state)
         ? originalModel
         : ClientLanternRenderHelper.wrapMicroscopic(originalModel);
   }
}
