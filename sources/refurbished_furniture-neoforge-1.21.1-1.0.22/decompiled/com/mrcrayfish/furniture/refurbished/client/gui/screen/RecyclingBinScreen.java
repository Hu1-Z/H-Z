package com.mrcrayfish.furniture.refurbished.client.gui.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mrcrayfish.furniture.refurbished.Components;
import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.client.gui.widget.IconButton;
import com.mrcrayfish.furniture.refurbished.client.gui.widget.OnOffSlider;
import com.mrcrayfish.furniture.refurbished.client.util.ScreenHelper;
import com.mrcrayfish.furniture.refurbished.inventory.RecycleBinMenu;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageTogglePower;
import com.mrcrayfish.furniture.refurbished.network.message.MessageWithdrawExperience;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import java.text.DecimalFormat;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.joml.Matrix4f;

public class RecyclingBinScreen extends ElectricityContainerScreen<RecycleBinMenu> {
   private static final DecimalFormat FORMAT = new DecimalFormat("0.###");
   private static final ResourceLocation RECYCLING_BIN_TEXTURE = Utils.resource("textures/gui/container/recycle_bin.png");
   private OnOffSlider slider;
   private Button withdrawButton;

   public RecyclingBinScreen(RecycleBinMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.imageHeight = 193;
      this.inventoryLabelY = this.imageHeight - 94;
   }

   protected void init() {
      super.init();
      this.slider = (OnOffSlider)this.addRenderableWidget(
         new OnOffSlider(
            this.leftPos + this.imageWidth - 22 - 6,
            this.topPos + 5,
            Components.GUI_TOGGLE_POWER,
            btn -> Network.getPlay().sendToServer(new MessageTogglePower())
         )
      );
      this.withdrawButton = (Button)this.addRenderableWidget(
         new IconButton(
            this.leftPos + 7,
            this.topPos + 75,
            20,
            10,
            162,
            Components.GUI_WITHDRAW_EXPERIENCE,
            btn -> Network.getPlay().sendToServer(new MessageWithdrawExperience())
         )
      );
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.slider.setEnabled(((RecycleBinMenu)this.menu).isEnabled());
      this.withdrawButton.active = this.getExperiencePoints() >= 1.0;
      super.render(graphics, mouseX, mouseY, partialTick);
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   @Override
   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      super.renderBg(graphics, partialTick, mouseX, mouseY);
      graphics.blit(RECYCLING_BIN_TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
      if (((RecycleBinMenu)this.menu).getProcessTime() >= 0) {
         int maxProcessTime = (Integer)Config.SERVER.recycleBin.processingTime.get();
         int width = (int)Math.ceil(25.0F * ((float)((RecycleBinMenu)this.menu).getProcessTime() / maxProcessTime));
         graphics.blit(RECYCLING_BIN_TEXTURE, this.leftPos + 85, this.topPos + 28, 176, 0, width, 17);
      }

      int maxLevel = (Integer)Config.SERVER.recycleBin.maximumExperienceLevels.get();
      double currentLevel = Mth.clamp(this.getExperienceLevel(), 0.0, maxLevel);
      Component levelLabel = Utils.translation("gui", "experience_level", FORMAT.format(currentLevel), maxLevel);
      int labelWidth = this.minecraft.font.width(levelLabel) / 2;
      Matrix4f matrix = graphics.pose().last().pose();
      this.minecraft
         .font
         .drawInBatch8xOutline(
            levelLabel.getVisualOrderText(), this.leftPos + 68 - labelWidth, this.topPos + 60, -3604593, -13819646, matrix, graphics.bufferSource(), 15728880
         );
      this.drawExperienceFluid(graphics, (float)(currentLevel / maxLevel));
      if (ScreenHelper.isMouseWithinBounds(mouseX, mouseY, this.leftPos + 118, this.topPos + 22, 32, 48)) {
         this.setTooltipForNextRenderPass(Utils.translation("gui", "experience_points", (int)this.getExperiencePoints()));
      }
   }

   private double getExperiencePoints() {
      return ((RecycleBinMenu)this.menu).getRecycledCount() * (Double)Config.SERVER.recycleBin.experiencePerItem.get();
   }

   private double getExperienceLevel() {
      double points = this.getExperiencePoints();
      if (points <= 352.0) {
         return Math.sqrt(points + 9.0) - 3.0;
      } else {
         return points <= 1507.0
            ? 8.1 + Math.sqrt(0.4 * (points - 195.975))
            : 18.055555555555557 + Math.sqrt(0.2222222222222222 * (points - 752.9861111111111));
      }
   }

   private void drawExperienceFluid(GuiGraphics graphics, float amount) {
      int yOffset = 48 - (int)(48.0F * amount);
      int height = (int)(48.0F * amount);
      float animation = (Mth.sin((float)Util.getMillis() / 500.0F) + 1.0F) / 2.0F;
      this.drawBlitWithAlpha(graphics, this.leftPos + 118, this.topPos + 22 + yOffset, 176, 17, 32, height, animation);
      this.drawBlitWithAlpha(graphics, this.leftPos + 118, this.topPos + 22 + yOffset, 208, 17, 32, height, 1.0F - animation);
   }

   private void drawBlitWithAlpha(GuiGraphics graphics, int x, int y, int u, int v, int width, int height, float alpha) {
      float scale = 0.00390625F;
      RenderSystem.enableBlend();
      RenderSystem.setShaderTexture(0, RECYCLING_BIN_TEXTURE);
      RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
      Matrix4f matrix = graphics.pose().last().pose();
      BufferBuilder builder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      builder.addVertex(matrix, x, y, 0.0F).setUv(u * scale, v * scale).setColor(1.0F, 1.0F, 1.0F, alpha);
      builder.addVertex(matrix, x, y + height, 0.0F).setUv(u * scale, (v + height) * scale).setColor(1.0F, 1.0F, 1.0F, alpha);
      builder.addVertex(matrix, x + width, y + height, 0.0F).setUv((u + width) * scale, (v + height) * scale).setColor(1.0F, 1.0F, 1.0F, alpha);
      builder.addVertex(matrix, x + width, y, 0.0F).setUv((u + width) * scale, v * scale).setColor(1.0F, 1.0F, 1.0F, alpha);
      MeshData data = builder.build();
      if (data != null) {
         BufferUploader.drawWithShader(data);
      }

      RenderSystem.disableBlend();
   }
}
