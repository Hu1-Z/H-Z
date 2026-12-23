package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.supplementaries.client.renderers.VertexModels;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BubbleBlockTile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;

public class BubbleBlockTileRenderer implements BlockEntityRenderer<BubbleBlockTile> {
   public BubbleBlockTileRenderer(Context context) {
   }

   public void render(BubbleBlockTile tile, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
      poseStack.pushPose();
      poseStack.translate(0.5, 0.5, 0.5);
      float scale = tile.getScale(partialTicks);
      poseStack.scale(scale, scale, scale);
      VertexConsumer cons = buffer.getBuffer(Minecraft.useShaderTransparency() ? Sheets.translucentItemSheet() : Sheets.translucentCullBlockSheet());
      VertexModels.renderBubble(cons, poseStack, light, tile.getBlockPos(), tile.getLevel(), partialTicks);
      poseStack.popPose();
   }
}
