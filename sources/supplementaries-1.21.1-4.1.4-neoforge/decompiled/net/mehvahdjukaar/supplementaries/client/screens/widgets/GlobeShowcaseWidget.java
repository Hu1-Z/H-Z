package net.mehvahdjukaar.supplementaries.client.screens.widgets;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.client.gui.FrameClock;
import net.mehvahdjukaar.moonlight.api.client.gui.ConfigScreenExtensions.Showcase;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.client.GlobeManager;
import net.mehvahdjukaar.supplementaries.client.GlobeRenderData;
import net.mehvahdjukaar.supplementaries.common.block.tiles.GlobeBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

public class GlobeShowcaseWidget extends AbstractWidget {
   public static final Showcase SHOWCASE = new Showcase() {
      public AbstractWidget create(String modId, int x, int y, int width, int maxHeight) {
         return new GlobeShowcaseWidget(x, y, width, maxHeight);
      }

      public boolean replacesCarousel() {
         return false;
      }
   };
   private static final float GUI_TILT = 30.0F;
   private static final float GUI_YAW = 225.0F;
   private static final float GUI_SCALE = 0.625F;
   private static final float SLOT_FILL = 1.35F;
   private static final float MODEL_CENTER_Y = 0.4375F;
   private static final float DEG_PER_PIXEL = 2.0F;
   private static final float SECONDS_PER_TICK = 0.05F;
   private static final int DRAG_SLOP = 3;
   private final GlobeBlockTile tile;
   private final RandomSource random = RandomSource.create();
   private final GlobeRenderData defaultData;
   private float dragYaw;
   private float dragged;
   private float tickTimer;
   private final FrameClock clock = new FrameClock();

   public GlobeShowcaseWidget(int x, int y, int width, int height) {
      super(x, y, width, height, Component.translatable("block.supplementaries.globe"));
      this.tile = new GlobeBlockTile(BlockPos.ZERO, ModRegistry.GLOBE.get().defaultBlockState());
      String version = PlatHelper.getModVersion("supplementaries");
      this.defaultData = GlobeManager.seededRenderData(version == null ? 0L : version.hashCode());
      this.tile.setRenderData(this.defaultData);
   }

   private void refreshRenderData() {
      GlobeRenderData owned = GlobeManager.supporterRenderData(Minecraft.getInstance().getUser().getName());
      this.tile.setRenderData(owned == null ? this.defaultData : owned);
   }

   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      BlockEntityRenderer<GlobeBlockTile> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(this.tile);
      if (renderer != null) {
         this.refreshRenderData();
         float slot = Math.min(this.width, this.height) * 1.35F;
         PoseStack pose = graphics.pose();
         pose.pushPose();
         pose.translate(this.getX() + this.width / 2.0F, this.getY() + this.height / 2.0F, 150.0F);
         pose.scale(slot, -slot, slot);
         pose.mulPose(Axis.XP.rotationDegrees(30.0F));
         pose.mulPose(Axis.YP.rotationDegrees(225.0F + this.dragYaw));
         pose.scale(0.625F, 0.625F, 0.625F);
         pose.translate(-0.5F, -0.4375F, -0.5F);
         Lighting.setupFor3DItems();
         BufferSource buffer = graphics.bufferSource();
         Minecraft.getInstance().getBlockRenderer().renderSingleBlock(this.tile.getBlockState(), pose, buffer, 15728880, OverlayTexture.NO_OVERLAY);
         renderer.render(this.tile, this.advance(), pose, buffer, 15728880, OverlayTexture.NO_OVERLAY);
         graphics.flush();
         pose.popPose();
      }
   }

   private float advance() {
      this.tickTimer = this.tickTimer + this.clock.advance();

      while (this.tickTimer >= 0.05F) {
         this.tickTimer -= 0.05F;
         this.tile.decaySpin();
      }

      return this.tickTimer / 0.05F;
   }

   public void onClick(double mouseX, double mouseY) {
      this.dragged = 0.0F;
   }

   protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
      this.dragYaw += (float)dragX * 2.0F;
      this.dragged = this.dragged + (Math.abs((float)dragX) + Math.abs((float)dragY));
   }

   public void onRelease(double mouseX, double mouseY) {
      if (!(this.dragged > 3.0F)) {
         this.tile.spin();
         Minecraft.getInstance()
            .getSoundManager()
            .play(SimpleSoundInstance.forUI(ModSounds.GLOBE_SPIN.get(), MthUtils.nextWeighted(this.random, 0.2F) + 0.9F, 0.65F));
      }
   }

   public void playDownSound(SoundManager handler) {
   }

   protected void updateWidgetNarration(NarrationElementOutput output) {
      output.add(NarratedElementType.TITLE, this.getMessage());
   }
}
