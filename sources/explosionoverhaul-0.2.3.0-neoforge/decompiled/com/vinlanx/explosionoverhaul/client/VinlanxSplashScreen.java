package com.vinlanx.explosionoverhaul.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.vinlanx.explosionoverhaul.ExplosionOverhaul;
import com.vinlanx.explosionoverhaul.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class VinlanxSplashScreen extends Screen {
   private static final ResourceLocation SPRITE_SHEET = ResourceLocation.fromNamespaceAndPath("explosionoverhaul", "intro_gui/vinlanx_screen.png");
   private static final int FRAME_WIDTH = 1280;
   private static final int FRAME_HEIGHT = 720;
   private static final int COLUMNS = 12;
   private static final int ROWS = 12;
   private static final int TOTAL_FRAMES = 126;
   private static final int FPS = 24;
   private SpriteSheetAnimator animator;
   private boolean animationFinished = false;
   private long lastFrameTime = System.currentTimeMillis();
   private SimpleSoundInstance boomSoundInstance;

   public VinlanxSplashScreen() {
      super(Component.literal("Vinlanx Intro"));
   }

   protected void init() {
      super.init();
      this.animator = new SpriteSheetAnimator(SPRITE_SHEET, 1280, 720, 12, 12, 126, 24);
      this.animator.load();
      this.animator.play();

      try {
         SoundManager soundManager = Minecraft.getInstance().getSoundManager();
         this.boomSoundInstance = SimpleSoundInstance.forUI(ModSounds.INTRO_BOOM_2.get(), 1.0F, 1.0F);
         soundManager.play(this.boomSoundInstance);
      } catch (Exception e) {
         ExplosionOverhaul.LOGGER.warn("Failed to play intro_boom_2: {}", e.toString());
      }
   }

   public void tick() {
      super.tick();
      long currentTime = System.currentTimeMillis();
      float deltaTime = (float)(currentTime - this.lastFrameTime) / 1000.0F;
      this.lastFrameTime = currentTime;
      if (this.animator != null) {
         this.animator.tick(deltaTime);
         if (!this.animationFinished && this.animator.hasReachedLastFrame()) {
            this.animationFinished = true;
            this.transitionToFirstTimeScreen();
         }
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      graphics.fill(0, 0, this.width, this.height, -16777216);
      if (this.animator != null) {
         ResourceLocation texture = this.animator.getTextureLocation();
         if (texture != null) {
            float targetAspectRatio = 1.7777778F;
            float screenAspectRatio = (float)this.width / this.height;
            int displayWidth;
            int displayHeight;
            if (screenAspectRatio > targetAspectRatio) {
               displayHeight = this.height;
               displayWidth = (int)(displayHeight * targetAspectRatio);
            } else {
               displayWidth = this.width;
               displayHeight = (int)(displayWidth / targetAspectRatio);
            }

            int x = (this.width - displayWidth) / 2;
            int y = (this.height - displayHeight) / 2;
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, texture);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            graphics.blit(texture, x, y, displayWidth, displayHeight, 0.0F, 0.0F, 1280, 720, 1280, 720);
            graphics.flush();
            RenderSystem.disableBlend();
         }
      }
   }

   public boolean shouldCloseOnEsc() {
      return true;
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256) {
         this.skipToNext();
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      this.skipToNext();
      return true;
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void removed() {
      super.removed();
      if (this.animator != null) {
         this.animator.close();
      }

      if (this.boomSoundInstance != null) {
         try {
            Minecraft.getInstance().getSoundManager().stop(this.boomSoundInstance);
         } catch (Exception e) {
            ExplosionOverhaul.LOGGER.warn("Failed to stop intro_boom_2: {}", e.toString());
         }
      }
   }

   private void skipToNext() {
      this.animationFinished = true;
      this.transitionToFirstTimeScreen();
   }

   private void transitionToFirstTimeScreen() {
      Minecraft mc = Minecraft.getInstance();
      mc.setScreen(new GuideSlidesScreen());
   }
}
