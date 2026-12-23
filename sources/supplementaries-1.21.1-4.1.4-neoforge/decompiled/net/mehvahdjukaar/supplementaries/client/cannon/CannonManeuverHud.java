package net.mehvahdjukaar.supplementaries.client.cannon;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import net.mehvahdjukaar.moonlight.api.entity.ITileEntityCarry;
import net.mehvahdjukaar.supplementaries.common.block.cannon.ShootingMode;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class CannonManeuverHud implements Layer {
   public static final CannonManeuverHud INSTANCE = new CannonManeuverHud();
   protected final Minecraft mc = Minecraft.getInstance();

   protected CannonManeuverHud() {
   }

   private static void renderTrajectoryIcons(GuiGraphics graphics, int screenWidth, int screenHeight) {
      int iconLeft = screenWidth / 2 + 96;
      int iconTop = screenHeight - 22;
      int iconW = 14;

      ResourceLocation tr = switch (CannonController.getShootingMode()) {
         case DOWN -> ModTextures.CANNON_TRAJECTORY_0_SPRITE;
         case UP -> ModTextures.CANNON_TRAJECTORY_1_SPRITE;
         default -> ModTextures.CANNON_TRAJECTORY_2_SPRITE;
      };
      graphics.blitSprite(tr, iconLeft, iconTop, iconW, iconW);
      iconLeft = screenWidth / 2 - 110;
      ResourceLocation tr2 = CannonController.showsTrajectory ? ModTextures.CANNON_TRAJECTORY_SHOWN_SPRITE : ModTextures.CANNON_TRAJECTORY_HIDDEN_SPRITE;
      graphics.blitSprite(tr2, iconLeft, iconTop, iconW, iconW);
   }

   private static void renderBarrelOverlay(GuiGraphics graphics) {
      int w = graphics.guiWidth();
      int h = graphics.guiHeight();
      int size = Math.min(w, h);
      int left = (w - size) / 2;
      int top = (h - size) / 2;
      int right = left + size;
      int bottom = top + size;
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.depthMask(false);
      int barrelBorderColor = -16777216;
      graphics.blit(ModTextures.CANNON_OVERLAY_TEXTURE, left, top, -90, 0.0F, 0.0F, size, size, size, size);
      graphics.fill(RenderType.guiOverlay(), 0, 0, w, top, -90, barrelBorderColor);
      graphics.fill(RenderType.guiOverlay(), 0, bottom, w, h, -90, barrelBorderColor);
      graphics.fill(RenderType.guiOverlay(), 0, top, left, bottom, -90, barrelBorderColor);
      graphics.fill(RenderType.guiOverlay(), right, top, w, bottom, -90, barrelBorderColor);
      RenderSystem.depthMask(true);
   }

   public static void renderCrossHair(GuiGraphics graphics) {
      int w = 9;
      ResourceLocation hitType;
      if (CannonController.getShootingMode() == ShootingMode.STRAIGHT) {
         hitType = ModTextures.CANNON_CROSSHAIR_AIM_SPRITE;
      } else if (CannonController.trajectory != null && !CannonController.trajectory.miss()) {
         hitType = ModTextures.CANNON_CROSSHAIR_HIT_SPRITE;
      } else {
         hitType = ModTextures.CANNON_CROSSHAIR_MISS_SPRITE;
      }

      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SourceFactor.ONE_MINUS_DST_COLOR, DestFactor.ONE_MINUS_SRC_COLOR, SourceFactor.ONE, DestFactor.ZERO);
      graphics.blitSprite(hitType, (graphics.guiWidth() - w) / 2, (graphics.guiHeight() - w) / 2, w, w);
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
   }

   public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
      if (!this.mc.options.hideGui) {
         if (this.mc.options.getCameraType().isFirstPerson() && CannonBlockTile.riddenBy(this.mc.player) != null) {
            renderBarrelOverlay(graphics);
         }

         if (CannonController.isActive()) {
            CannonBlockTile cannon = CannonController.cannon;
            this.setupOverlayRenderState();
            int screenWidth = graphics.guiWidth();
            int screenHeight = graphics.guiHeight();
            this.renderHotBar(graphics, screenWidth, screenHeight, cannon);
            this.renderBar(graphics, screenWidth, screenHeight, cannon, deltaTracker.getGameTimeDeltaPartialTick(false));
            if (!CannonController.isFirstPersonAiming()) {
               renderTrajectoryIcons(graphics, screenWidth, screenHeight);
            }

            RenderSystem.enableDepthTest();
         } else if (this.mc.player.getVehicle() instanceof ITileEntityCarry tc && tc.getCarriedTileEntity() instanceof CannonBlockTile cbt) {
            this.setupOverlayRenderState();
            int screenWidth = graphics.guiWidth();
            int screenHeight = graphics.guiHeight();
            this.renderBar(graphics, screenWidth, screenHeight, cbt, deltaTracker.getGameTimeDeltaPartialTick(false));
            RenderSystem.enableDepthTest();
         }
      }
   }

   private void renderHotBar(GuiGraphics graphics, int screenWidth, int screenHeight, CannonBlockTile cannon) {
      int left = screenWidth / 2 - 91;
      graphics.pose().pushPose();
      graphics.pose().translate(0.0F, 0.0F, -90.0F);
      graphics.blitSprite(ModTextures.CANNON_HOTBAR_SPRITE, left, screenHeight - 22, 182, 22);
      graphics.pose().popPose();
      Player player = Minecraft.getInstance().player;
      int yPos = screenHeight - 16 - 3;
      if (cannon.getRider() instanceof AbstractClientPlayer rider) {
         renderFace(graphics, left + 1 + 47 + 2, yPos, rider);
      } else {
         this.renderSlot(graphics, left + 1 + 47 + 2, yPos, player, cannon.getProjectile(), 1);
      }

      this.renderSlot(graphics, left + 1 + 113 + 2, yPos, player, cannon.getFuel(), 1);
   }

   private static void renderFace(GuiGraphics graphics, int x, int y, AbstractClientPlayer rider) {
      ResourceLocation skin = rider.getSkin().texture();
      RenderSystem.enableBlend();
      graphics.blit(skin, x, y, 16, 16, 8.0F, 8.0F, 8, 8, 64, 64);
      graphics.blit(skin, x, y, 16, 16, 40.0F, 8.0F, 8, 8, 64, 64);
      RenderSystem.disableBlend();
   }

   private void renderBar(GuiGraphics graphics, int screenWidth, int screenHeight, CannonBlockTile cannon, float partialTicks) {
      int xpBarLeft = screenWidth / 2 - 91;
      float c = 1.0F - cannon.getCooldownAnimation(partialTicks);
      int k = (int)(c * 183.0F);
      int xpBarTop = screenHeight - 32 + 3;
      graphics.blitSprite(ModTextures.CANNON_CHARGE_BACKGROUND_SPRITE, xpBarLeft, xpBarTop, 182, 5);
      float f = cannon.getFiringAnimation(partialTicks);
      float min = 0.7F;
      if (f > 0.0F) {
         f = 1.0F - f;
         float red = Math.min(f * 0.4F + min, 1.0F);
         float green = Math.min(min - f * 0.4F * min, 1.0F);
         float blue = min;
         RenderSystem.setShaderColor(red, green, min - f * blue, 1.0F);
      } else {
         RenderSystem.setShaderColor(min, min, min, 1.0F);
      }

      graphics.blitSprite(ModTextures.CANNON_CHARGE_PROGRESS_SPRITE, 183, 5, 0, 0, xpBarLeft, xpBarTop, k, 5);
      byte power = cannon.getPowerLevel();

      int color = switch (power) {
         case 2 -> 16755200;
         case 3 -> 16746496;
         case 4 -> 16737792;
         default -> 16763904;
      };
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      String s = String.valueOf(power);
      int i1 = (screenWidth - this.mc.font.width(s)) / 2;
      int j1 = screenHeight - 31 - 4;
      graphics.drawString(this.mc.font, s, i1 + 1, j1, 0, false);
      graphics.drawString(this.mc.font, s, i1 - 1, j1, 0, false);
      graphics.drawString(this.mc.font, s, i1, j1 + 1, 0, false);
      graphics.drawString(this.mc.font, s, i1, j1 - 1, 0, false);
      graphics.drawString(this.mc.font, s, i1, j1, color, false);
   }

   public void setupOverlayRenderState() {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableDepthTest();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
   }

   private void renderSlot(GuiGraphics guiGraphics, int x, int y, Player player, ItemStack itemStack, int seed) {
      if (!itemStack.isEmpty()) {
         guiGraphics.renderItem(player, itemStack, x, y, seed);
         guiGraphics.renderItemDecorations(this.mc.font, itemStack, x, y);
      }
   }
}
