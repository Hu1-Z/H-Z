package com.github.razorplay01.sway.mixin;

import com.github.razorplay01.sway.SwayRenderContext;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBlockRenderer.class)
public class ModelBlockRendererMixin {
   @Inject(
      method = "tesselateBlock(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;JILnet/neoforged/neoforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)V",
      at = @At("HEAD")
   )
   private void captureBlockPos(
      BlockAndTintGetter p_234380_,
      BakedModel p_234381_,
      BlockState p_234382_,
      BlockPos p_234383_,
      PoseStack p_234384_,
      VertexConsumer p_234385_,
      boolean p_234386_,
      RandomSource p_234387_,
      long p_234388_,
      int p_234389_,
      ModelData modelData,
      RenderType renderType,
      CallbackInfo ci
   ) {
      SwayRenderContext.setCurrentBlockPos(p_234383_);
   }

   @Inject(
      method = "tesselateBlock(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;JILnet/neoforged/neoforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)V",
      at = @At("RETURN")
   )
   private void clearBlockPos(
      BlockAndTintGetter p_234380_,
      BakedModel p_234381_,
      BlockState p_234382_,
      BlockPos p_234383_,
      PoseStack p_234384_,
      VertexConsumer p_234385_,
      boolean p_234386_,
      RandomSource p_234387_,
      long p_234388_,
      int p_234389_,
      ModelData modelData,
      RenderType renderType,
      CallbackInfo ci
   ) {
      SwayRenderContext.clear();
   }

   @Inject(
      method = "tesselateBlock(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;JI)V",
      at = @At("HEAD")
   )
   private void captureBlockPosDeprecated(
      BlockAndTintGetter p_234380_,
      BakedModel p_234381_,
      BlockState p_234382_,
      BlockPos p_234383_,
      PoseStack p_234384_,
      VertexConsumer p_234385_,
      boolean p_234386_,
      RandomSource p_234387_,
      long p_234388_,
      int p_234389_,
      CallbackInfo ci
   ) {
      SwayRenderContext.setCurrentBlockPos(p_234383_);
   }

   @Inject(
      method = "tesselateBlock(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;JI)V",
      at = @At("RETURN")
   )
   private void clearBlockPosDeprecated(
      BlockAndTintGetter p_234380_,
      BakedModel p_234381_,
      BlockState p_234382_,
      BlockPos p_234383_,
      PoseStack p_234384_,
      VertexConsumer p_234385_,
      boolean p_234386_,
      RandomSource p_234387_,
      long p_234388_,
      int p_234389_,
      CallbackInfo ci
   ) {
      SwayRenderContext.clear();
   }
}
