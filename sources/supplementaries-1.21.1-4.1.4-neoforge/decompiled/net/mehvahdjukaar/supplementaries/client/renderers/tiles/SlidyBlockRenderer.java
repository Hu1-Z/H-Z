package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.tiles.MovingSlidyBlockEntity;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class SlidyBlockRenderer implements BlockEntityRenderer<MovingSlidyBlockEntity> {
   private final BlockRenderDispatcher blockRenderer;

   public SlidyBlockRenderer(Context context) {
      this.blockRenderer = context.getBlockRenderDispatcher();
   }

   public void render(
      MovingSlidyBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay
   ) {
      Level level = blockEntity.getLevel();
      if (level != null) {
         BlockPos blockPos = blockEntity.getBlockPos().relative(blockEntity.getMovementDirection().getOpposite());
         BlockState blockState = blockEntity.getMovedState();
         if (!blockState.isAir()) {
            poseStack.pushPose();
            poseStack.translate(blockEntity.getXOff(partialTick), blockEntity.getYOff(partialTick), blockEntity.getZOff(partialTick));
            this.renderBlock(blockPos, blockState, poseStack, bufferSource, level, false, packedOverlay);
            poseStack.popPose();
            return;
         }
      }

      Supplementaries.error();
   }

   private void renderBlock(
      BlockPos pos, BlockState state, PoseStack poseStack, MultiBufferSource bufferSource, Level level, boolean extended, int packedOverlay
   ) {
      RenderType renderType = ItemBlockRenderTypes.getMovingBlockRenderType(state);
      VertexConsumer vertexConsumer = bufferSource.getBuffer(renderType);
      this.blockRenderer
         .getModelRenderer()
         .tesselateBlock(
            level,
            this.blockRenderer.getBlockModel(state),
            state,
            pos,
            poseStack,
            vertexConsumer,
            extended,
            RandomSource.create(),
            state.getSeed(pos),
            packedOverlay
         );
   }

   public int getViewDistance() {
      return 68;
   }
}
