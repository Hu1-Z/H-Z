package com.vinlanx.explosionoverhaul.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class IntroSplashScreen extends Screen {
   private static final ResourceLocation SPRITE_SHEET = ResourceLocation.fromNamespaceAndPath("explosionoverhaul", "intro_gui/screen.png");
   private static final int FRAME_WIDTH = 1280;
   private static final int FRAME_HEIGHT = 720;
   private static final int COLUMNS = 14;
   private static final int ROWS = 14;
   private static final int TOTAL_FRAMES = 196;
   private static final int FPS = 24;
   private SpriteSheetAnimator animator;
   private IntroMusicManager musicManager;
   private long lastFrameTime = System.currentTimeMillis();
   private boolean animationFinished = false;

   public IntroSplashScreen() {
      super(Component.literal("Intro"));
   }

   protected void init() {
      super.init();
      this.animator = new SpriteSheetAnimator(SPRITE_SHEET, 1280, 720, 14, 14, 196, 24);
      this.animator.load();
      this.animator.play();
      this.musicManager = IntroMusicManager.getInstance();
      this.musicManager.start();
   }

   public void tick() {
      super.tick();
      long currentTime = System.currentTimeMillis();
      float deltaTime = (float)(currentTime - this.lastFrameTime) / 1000.0F;
      this.lastFrameTime = currentTime;
      if (this.animator != null) {
         this.animator.tick(deltaTime);
         if (this.animator.hasReachedLastFrame() && !this.animationFinished) {
            this.animationFinished = true;
            this.transitionToFirstTimeScreen();
         }
      }

      if (this.musicManager != null) {
         this.musicManager.tick(deltaTime);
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

      if (this.musicManager != null) {
         this.musicManager.stopBoomSound();
      }
   }

   private void skipToNext() {
      this.animationFinished = true;
      this.transitionToFirstTimeScreen();
   }

   private void transitionToFirstTimeScreen() {
      Minecraft mc = Minecraft.getInstance();
      if (!(mc.screen instanceof TitleScreen)) {
         mc.execute(() -> {
            if (mc.screen instanceof TitleScreen) {
               mc.setScreen(new VinlanxSplashScreen());
            } else {
               mc.setScreen(new VinlanxSplashScreen());
            }
         });
      } else {
         mc.setScreen(new VinlanxSplashScreen());
      }
   }
}
