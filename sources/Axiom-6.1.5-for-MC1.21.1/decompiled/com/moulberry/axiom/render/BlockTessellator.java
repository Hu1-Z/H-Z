package com.moulberry.axiom.render;

import com.moulberry.axiom.core_rendering.AxiomRenderPipeline;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.utils.AxiomVertexFormats;
import com.moulberry.axiom.utils.EmptyBlockAndTintGetter;
import java.util.function.Function;
import net.minecraft.class_1059;
import net.minecraft.class_1060;
import net.minecraft.class_1087;
import net.minecraft.class_1920;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2464;
import net.minecraft.class_2680;
import net.minecraft.class_2682;
import net.minecraft.class_276;
import net.minecraft.class_287;
import net.minecraft.class_310;
import net.minecraft.class_3610;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_4696;
import net.minecraft.class_5819;
import net.minecraft.class_776;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4597.class_4598;
import org.jetbrains.annotations.Nullable;

public class BlockTessellator {
   public static final BlockTessellator SHARED = new BlockTessellator(true, false);
   private final class_5819 randomSource = class_5819.method_43049(0L);
   private class_776 renderManager = class_310.method_1551().method_1541();
   private class_4587 poseStack = new class_4587();
   private final boolean useAmbientOcclusion;
   private final boolean cacheModel;

   public BlockTessellator(boolean useAmbientOcclusion, boolean cacheModel) {
      this.useAmbientOcclusion = useAmbientOcclusion;
      this.cacheModel = cacheModel;
      this.reset();
   }

   public void reset() {
      this.renderManager = class_310.method_1551().method_1541();
   }

   public void tessellateBlockAndLiquidOffsetMod16(class_287 bufferBuilder, class_2338 blockPos, class_1920 region, class_2680 blockState) {
      this.tessellateBlockAndLiquidOffsetMod16WithBuffers(l -> bufferBuilder, blockPos, region, blockState);
   }

   public void tessellateBlockAndLiquidOffsetMod16WithBuffers(
      Function<ChunkRenderOverrider.AxiomChunkOverrideLayer, class_287> bufferBuilders, class_2338 blockPos, class_1920 region, class_2680 blockState
   ) {
      class_2464 renderShape = blockState.method_26217();
      float x = blockPos.method_10263() & 15;
      float y = blockPos.method_10264() & 15;
      float z = blockPos.method_10260() & 15;
      if (renderShape == class_2464.field_11458) {
         class_1087 bakedModel = this.renderManager.method_3349(blockState);
         this.poseStack.method_22903();
         this.poseStack.method_46416(x, y, z);
         if (!this.cacheModel) {
            class_243 offset = blockState.method_26226(class_2682.field_12294, blockPos);
            this.poseStack.method_46416((float)offset.field_1352, (float)offset.field_1351, (float)offset.field_1350);
         }

         class_1921 chunkRenderType = class_4696.method_23679(blockState);
         class_287 bufferBuilder = bufferBuilders.apply(ChunkRenderOverrider.AxiomChunkOverrideLayer.fromVanilla(chunkRenderType));
         if (this.useAmbientOcclusion && blockState.method_26213() == 0 && bakedModel.method_4708()) {
            this.renderManager
               .method_3350()
               .method_3361(
                  region,
                  bakedModel,
                  blockState,
                  blockPos,
                  this.poseStack,
                  bufferBuilder,
                  true,
                  this.randomSource,
                  blockState.method_26190(blockPos),
                  class_4608.field_21444
               );
         } else {
            this.renderManager
               .method_3350()
               .method_3373(
                  region,
                  bakedModel,
                  blockState,
                  blockPos,
                  this.poseStack,
                  bufferBuilder,
                  true,
                  this.randomSource,
                  blockState.method_26190(blockPos),
                  class_4608.field_21444
               );
         }

         this.poseStack.method_22909();
      }

      class_3610 fluid = blockState.method_26227();
      if (!fluid.method_15769()) {
         class_1921 renderType = class_4696.method_23680(fluid);
         class_287 bufferBuilder = bufferBuilders.apply(ChunkRenderOverrider.AxiomChunkOverrideLayer.fromVanilla(renderType));
         this.renderManager.method_3352(blockPos, region, bufferBuilder, blockState, fluid);
      }
   }

   public void tessellateSingleBlock(class_4588 bufferBuilder, class_2338 blockPos, class_2680 blockState, class_4587 poseStack) {
      class_2464 renderShape = blockState.method_26217();
      if (renderShape == class_2464.field_11458) {
         if (!this.cacheModel) {
            class_243 offset = blockState.method_26226(class_2682.field_12294, blockPos);
            poseStack.method_46416((float)offset.field_1352, (float)offset.field_1351, (float)offset.field_1350);
         }

         class_1087 bakedModel = this.renderManager.method_3349(blockState);
         if (this.useAmbientOcclusion && blockState.method_26213() == 0 && bakedModel.method_4708()) {
            this.renderManager
               .method_3350()
               .method_3361(
                  EmptyBlockAndTintGetter.INSTANCE,
                  bakedModel,
                  blockState,
                  blockPos,
                  poseStack,
                  bufferBuilder,
                  true,
                  this.randomSource,
                  blockState.method_26190(blockPos),
                  class_4608.field_21444
               );
         } else {
            this.renderManager
               .method_3350()
               .method_3373(
                  EmptyBlockAndTintGetter.INSTANCE,
                  bakedModel,
                  blockState,
                  blockPos,
                  poseStack,
                  bufferBuilder,
                  true,
                  this.randomSource,
                  blockState.method_26190(blockPos),
                  class_4608.field_21444
               );
         }
      }

      class_3610 fluid = blockState.method_26227();
      if (!fluid.method_15769()) {
         InjectPoseVertexConsumer injectPoseVertexConsumer = new InjectPoseVertexConsumer(poseStack, bufferBuilder);
         this.renderManager.method_3352(class_2338.field_10980, EmptyBlockAndTintGetter.INSTANCE, injectPoseVertexConsumer, blockState, fluid);
      }
   }

   public void renderBlock(AxiomRenderPipeline pipeline, class_2680 blockState, class_2338 blockPos, class_4587 poseStack, @Nullable class_276 renderTarget) {
      class_2464 renderShape = blockState.method_26217();
      if (renderShape == class_2464.field_11458 || !blockState.method_26227().method_15769()) {
         try (AxiomVertexData vertexData = new AxiomVertexData()) {
            vertexData.update(
               class_5596.field_27382, AxiomVertexFormats.AXIOM_BLOCK, builder -> this.tessellateSingleBlock(builder, blockPos, blockState, poseStack)
            );
            class_1060 textureManager = class_310.method_1551().method_1531();
            textureManager.method_4619(class_1059.field_5275).method_4527(false, true);
            AxiomRenderer.setMainTexture(class_1059.field_5275);
            AxiomRenderer.renderPipeline(pipeline, renderTarget, vertexData.upload());
         }
      } else if (renderShape != class_2464.field_11455) {
         class_4598 multiBufferSource = class_310.method_1551().method_22940().method_23000();
         class_310.method_1551().method_1541().method_3353(blockState, poseStack, multiBufferSource, 15728880, class_4608.field_21444);
         multiBufferSource.method_22993();
      }
   }
}
