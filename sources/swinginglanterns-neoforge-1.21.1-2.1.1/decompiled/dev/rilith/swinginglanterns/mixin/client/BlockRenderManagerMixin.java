package dev.rilith.swinginglanterns.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.rilith.swinginglanterns.client.util.ClientLanternChainHelper;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockRenderDispatcher.class)
public class BlockRenderManagerMixin {
   @Inject(method = "renderBlock", at = @At("HEAD"), cancellable = true)
   private void swinginglanterns$skipChain(
      BlockState state,
      BlockPos pos,
      BlockAndTintGetter world,
      PoseStack matrices,
      VertexConsumer vertexConsumer,
      boolean cull,
      RandomSource random,
      CallbackInfo ci
   ) {
      if (ClientLanternChainHelper.shouldHideChain(world, pos, state)) {
         ci.cancel();
      }
   }
}
