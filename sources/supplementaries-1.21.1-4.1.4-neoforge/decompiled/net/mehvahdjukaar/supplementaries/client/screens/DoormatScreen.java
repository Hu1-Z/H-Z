package net.mehvahdjukaar.supplementaries.client.screens;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.client.util.TextUtil;
import net.mehvahdjukaar.supplementaries.common.block.blocks.DoormatBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.DoormatBlockTile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

public class DoormatScreen extends TextHolderEditScreen<DoormatBlockTile> {
   private final BlockState state = (BlockState)this.tile.getBlockState().getBlock().defaultBlockState().setValue(DoormatBlock.FACING, Direction.EAST);

   private DoormatScreen(DoormatBlockTile tile) {
      super(tile, Component.translatable("gui.supplementaries.doormat.edit"));
   }

   public static void open(DoormatBlockTile tile) {
      Minecraft.getInstance().setScreen(new DoormatScreen(tile));
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      super.render(graphics, mouseX, mouseY, partialTicks);
      Lighting.setupForFlatItems();
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 40, -1);
      BufferSource bufferSource = this.minecraft.renderBuffers().bufferSource();
      PoseStack poseStack = graphics.pose();
      poseStack.pushPose();
      poseStack.translate(this.width / 2.0, 0.0, 50.0);
      poseStack.scale(93.75F, -93.75F, 93.75F);
      poseStack.translate(0.0, -1.25, 0.0);
      poseStack.pushPose();
      poseStack.mulPose(RotHlpr.Y90);
      poseStack.translate(0.0, -0.5, -0.5);
      poseStack.mulPose(RotHlpr.Z90);
      BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
      blockRenderer.renderSingleBlock(this.state, graphics.pose(), bufferSource, 15728880, OverlayTexture.NO_OVERLAY);
      poseStack.popPose();
      boolean blink = this.updateCounter / 6 % 2 == 0;
      poseStack.translate(0.0, 0.04166666604578495, 0.0675);
      poseStack.scale(0.010416667F, -0.010416667F, 0.010416667F);
      TextUtil.renderGuiText(
         this.tile.textHolder.getGUIRenderTextProperties(),
         this.messages[this.textHolderIndex],
         this.font,
         graphics,
         this.textInputUtil.getCursorPos(),
         this.textInputUtil.getSelectionPos(),
         this.lineIndex,
         blink,
         15
      );
      poseStack.popPose();
      Lighting.setupFor3DItems();
   }
}
