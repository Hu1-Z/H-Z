package com.vinlanx.explosionoverhaul.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.vinlanx.explosionoverhaul.Config;
import com.vinlanx.explosionoverhaul.ExplosionOverhaul;
import com.vinlanx.explosionoverhaul.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class FirstTimeScreen extends Screen {
   private static final ResourceLocation SPRITE_REALISTIC = ResourceLocation.fromNamespaceAndPath("explosionoverhaul", "intro_gui/gui_screen_1.png");
   private static final ResourceLocation SPRITE_VANILLA = ResourceLocation.fromNamespaceAndPath("explosionoverhaul", "intro_gui/gui_screen_2.png");
   private static final ResourceLocation SPRITE_REALISTIC_2 = ResourceLocation.fromNamespaceAndPath("explosionoverhaul", "intro_gui/gui_screen_3.png");
   private static final ResourceLocation SPRITE_STYLE_256 = ResourceLocation.fromNamespaceAndPath("explosionoverhaul", "intro_gui/gui_screen_1.png");
   private static final ResourceLocation SPRITE_STYLE_64 = ResourceLocation.fromNamespaceAndPath("explosionoverhaul", "intro_gui/gui_screen_4.png");
   private static final int FRAME_WIDTH = 854;
   private static final int FRAME_HEIGHT = 480;
   private static final int COLUMNS = 10;
   private static final int ROWS = 10;
   private static final int TOTAL_FRAMES = 61;
   private static final int FPS = 15;
   private static final int COLOR_BG = -15921907;
   private static final int COLOR_ACCENT_ORANGE = -881908;
   private static final int COLOR_ACCENT_RED = -4250588;
   private static final int COLOR_ACCENT_ROSE = -2529701;
   private static final int COLOR_ACCENT_DARK_RED = -10939115;
   private FirstTimeScreen.ScreenState currentState = FirstTimeScreen.ScreenState.CHOOSING_MODE;
   private Config.Client.ParticleRenderMode selectedRenderMode = null;
   private SpriteSheetAnimator realisticAnimator;
   private SpriteSheetAnimator vanillaAnimator;
   private SpriteSheetAnimator realistic2Animator;
   private SpriteSheetAnimator style256Animator;
   private SpriteSheetAnimator style64Animator;
   private boolean shouldSwitchState = false;
   private FirstTimeScreen.ScreenState nextState = FirstTimeScreen.ScreenState.CHOOSING_MODE;
   private int leftBoxX;
   private int leftBoxY;
   private int leftBoxW;
   private int leftBoxH;
   private int rightBoxX;
   private int rightBoxY;
   private int rightBoxW;
   private int rightBoxH;
   private int bottomBoxX;
   private int bottomBoxY;
   private int bottomBoxW;
   private int bottomBoxH;
   private int backButtonX;
   private int backButtonY;
   private int backButtonW;
   private int backButtonH;
   private boolean backButtonHovered = false;
   private float backButtonScale = 1.0F;
   private float leftHoverScale = 1.0F;
   private float rightHoverScale = 1.0F;
   private float bottomHoverScale = 1.0F;
   private static final float HOVER_SCALE_TARGET = 1.05F;
   private static final float SCALE_SPEED = 0.15F;
   private boolean leftHovered = false;
   private boolean rightHovered = false;
   private boolean bottomHovered = false;
   private long lastFrameTime = System.currentTimeMillis();
   private float transitionAlpha = 1.0F;
   private boolean isTransitioning = false;
   private static final float TRANSITION_DURATION = 0.8F;
   private float transitionTime = 0.0F;
   private List<BackgroundParticle> particles = new ArrayList<>();
   private RandomSource random = RandomSource.create();
   private float backgroundTime = 0.0F;
   private IntroMusicManager musicManager;
   private static final float FADE_IN_DURATION = 5.0F;
   private static final float FADE_OUT_DURATION = 3.0F;
   private float fadeTime = 0.0F;
   private boolean fadingIn = true;
   private boolean fadingOut = false;
   private float screenAlpha = 0.0F;
   private float fadeOutStartAlpha = 1.0F;
   private long fadeOutStartMillis = -1L;
   private static final long FORCE_CLOSE_BUFFER_MS = 2000L;

   public FirstTimeScreen() {
      super(Component.literal("First Time Setup"));
   }

   protected void init() {
      super.init();
      this.fadingIn = true;
      this.fadingOut = false;
      this.fadeTime = 0.0F;
      this.screenAlpha = 0.0F;
      this.lastFrameTime = System.currentTimeMillis();
      this.leftHovered = false;
      this.rightHovered = false;
      this.bottomHovered = false;
      this.backButtonHovered = false;
      this.backButtonScale = 1.0F;
      this.musicManager = IntroMusicManager.getInstance();
      if (this.currentState == FirstTimeScreen.ScreenState.CHOOSING_MODE) {
         this.realisticAnimator = new SpriteSheetAnimator(SPRITE_REALISTIC, 854, 480, 10, 10, 61, 15);
         this.vanillaAnimator = new SpriteSheetAnimator(SPRITE_VANILLA, 854, 480, 10, 10, 61, 15);
         this.realistic2Animator = new SpriteSheetAnimator(SPRITE_REALISTIC_2, 854, 480, 10, 10, 61, 15);
         this.realisticAnimator.load();
         this.vanillaAnimator.load();
         this.realistic2Animator.load();
      } else if (this.currentState == FirstTimeScreen.ScreenState.CHOOSING_STYLE) {
         this.style256Animator = new SpriteSheetAnimator(SPRITE_STYLE_256, 854, 480, 10, 10, 61, 15);
         this.style64Animator = new SpriteSheetAnimator(SPRITE_STYLE_64, 854, 480, 10, 10, 61, 15);
         this.style256Animator.load();
         this.style64Animator.load();
         ExplosionOverhaul.LOGGER
            .warn("Style selection screen loaded. Ensure gui_screen_4.png and gui_screen_5.png exist in intro_gui folder for proper animations.");
      }

      int maxWidth = (int)(this.width * 0.3F);
      int maxHeight = (int)(this.height * 0.44F);
      float aspectRatio = 1.7777778F;
      int displayWidth;
      int displayHeight;
      if (maxWidth / aspectRatio <= maxHeight) {
         displayWidth = maxWidth;
         displayHeight = (int)(maxWidth / aspectRatio);
      } else {
         displayHeight = maxHeight;
         displayWidth = (int)(maxHeight * aspectRatio);
      }

      if (this.currentState == FirstTimeScreen.ScreenState.CHOOSING_MODE) {
         int gap = (int)(this.width * 0.03F);
         int totalWidth = displayWidth * 2 + gap;
         int startX = (this.width - totalWidth) / 2;
         int startY = (this.height - displayHeight) / 2 - (int)(this.height * 0.15F);
         this.leftBoxX = startX;
         this.leftBoxY = startY;
         this.leftBoxW = displayWidth;
         this.leftBoxH = displayHeight;
         this.rightBoxX = startX + displayWidth + gap;
         this.rightBoxY = startY;
         this.rightBoxW = displayWidth;
         this.rightBoxH = displayHeight;
         this.bottomBoxX = (this.width - displayWidth) / 2;
         this.bottomBoxY = startY + displayHeight + (int)(this.height * 0.08F);
         this.bottomBoxW = displayWidth;
         this.bottomBoxH = displayHeight;
      } else if (this.currentState == FirstTimeScreen.ScreenState.CHOOSING_STYLE) {
         int gap = (int)(this.width * 0.03F);
         int totalWidth = displayWidth * 2 + gap;
         int startX = (this.width - totalWidth) / 2;
         int startY = (this.height - displayHeight) / 2;
         this.leftBoxX = startX;
         this.leftBoxY = startY;
         this.leftBoxW = displayWidth;
         this.leftBoxH = displayHeight;
         this.rightBoxX = startX + displayWidth + gap;
         this.rightBoxY = startY;
         this.rightBoxW = displayWidth;
         this.rightBoxH = displayHeight;
         this.bottomBoxX = 0;
         this.bottomBoxY = 0;
         this.bottomBoxW = 0;
         this.bottomBoxH = 0;
         this.backButtonW = (int)(this.width * 0.1F);
         this.backButtonH = (int)(this.height * 0.08F);
         this.backButtonX = (int)(this.width * 0.02F);
         this.backButtonY = this.height - this.backButtonH - (int)(this.height * 0.02F);
      }

      for (int i = 0; i < 40; i++) {
         this.particles.add(BackgroundParticle.createSpark(this.random, this.width, this.height));
      }

      for (int i = 0; i < 15; i++) {
         this.particles.add(BackgroundParticle.createEmber(this.random, this.width, this.height));
      }

      for (int i = 0; i < 8; i++) {
         this.particles.add(BackgroundParticle.createSmoke(this.random, this.width, this.height));
      }
   }

   public void tick() {
      super.tick();
      long currentTime = System.currentTimeMillis();
      float rawDeltaTime = (float)(currentTime - this.lastFrameTime) / 1000.0F;
      this.lastFrameTime = currentTime;
      float deltaTime = Math.min(rawDeltaTime, 0.1F);
      this.backgroundTime += deltaTime;
      if (this.isTransitioning) {
         this.transitionTime += deltaTime;
         float progress = Math.min(1.0F, this.transitionTime / 0.8F);
         if (this.transitionTime < 0.4F) {
            this.transitionAlpha = 1.0F - progress * 2.0F;
         } else {
            this.transitionAlpha = (progress - 0.5F) * 2.0F;
            if (this.transitionTime >= 0.4F && !this.shouldSwitchState) {
               this.shouldSwitchState = true;
               if (this.currentState == FirstTimeScreen.ScreenState.CHOOSING_MODE) {
                  if (this.realisticAnimator != null) {
                     this.realisticAnimator.close();
                  }

                  if (this.vanillaAnimator != null) {
                     this.vanillaAnimator.close();
                  }

                  if (this.realistic2Animator != null) {
                     this.realistic2Animator.close();
                  }

                  this.nextState = FirstTimeScreen.ScreenState.CHOOSING_STYLE;
               } else if (this.currentState == FirstTimeScreen.ScreenState.CHOOSING_STYLE) {
                  if (this.style256Animator != null) {
                     this.style256Animator.close();
                  }

                  if (this.style64Animator != null) {
                     this.style64Animator.close();
                  }

                  this.nextState = FirstTimeScreen.ScreenState.CHOOSING_MODE;
               }

               this.currentState = this.nextState;
               this.init();
            }
         }

         if (this.transitionTime >= 0.8F) {
            this.isTransitioning = false;
            this.transitionAlpha = 1.0F;
            this.transitionTime = 0.0F;
            this.shouldSwitchState = false;
         }
      }

      if (this.fadingIn) {
         this.fadeTime += deltaTime;
         float progress = Math.min(1.0F, this.fadeTime / 5.0F);
         this.screenAlpha = this.easeOutCubic(progress);
         if (this.fadeTime >= 5.0F) {
            this.fadingIn = false;
            this.screenAlpha = 1.0F;
         }
      } else if (this.fadingOut) {
         this.fadeTime += deltaTime;
         float progress = Math.min(1.0F, this.fadeTime / 3.0F);
         this.screenAlpha = this.fadeOutStartAlpha * (1.0F - this.easeInCubic(progress));
         if (this.fadeTime >= 3.0F) {
            boolean musicStillFading = this.musicManager != null && this.musicManager.isFadingOut();
            if (!musicStillFading) {
               ExplosionOverhaul.LOGGER.info("Screen and music fade out complete. Opening TitleScreen.");
               this.cleanupAnimators();
               Minecraft.getInstance().setScreen(new TitleScreen());
            } else {
               ExplosionOverhaul.LOGGER.info("Waiting for music to finish fading...");
            }
         }

         if (this.fadeOutStartMillis > 0L) {
            long elapsed = System.currentTimeMillis() - this.fadeOutStartMillis;
            long threshold = 5000L;
            if (elapsed > threshold) {
               ExplosionOverhaul.LOGGER.warn("Fade out timeout exceeded ({} ms). Forcing close and opening TitleScreen.", elapsed);
               if (this.musicManager != null) {
                  this.musicManager.stop();
               }

               this.cleanupAnimators();
               this.fadingOut = false;
               this.fadeOutStartMillis = -1L;
               Minecraft.getInstance().setScreen(new TitleScreen());
               return;
            }
         }
      }

      if (this.musicManager != null) {
         this.musicManager.tick(deltaTime);
      }

      if (this.currentState == FirstTimeScreen.ScreenState.CHOOSING_MODE) {
         if (this.realisticAnimator != null) {
            this.realisticAnimator.tick(deltaTime);
         }

         if (this.vanillaAnimator != null) {
            this.vanillaAnimator.tick(deltaTime);
         }

         if (this.realistic2Animator != null) {
            this.realistic2Animator.tick(deltaTime);
         }
      } else if (this.currentState == FirstTimeScreen.ScreenState.CHOOSING_STYLE) {
         if (this.style256Animator != null) {
            this.style256Animator.tick(deltaTime);
         }

         if (this.style64Animator != null) {
            this.style64Animator.tick(deltaTime);
         }
      }

      this.leftHoverScale = Mth.lerp(0.15F, this.leftHoverScale, this.leftHovered ? 1.05F : 1.0F);
      this.rightHoverScale = Mth.lerp(0.15F, this.rightHoverScale, this.rightHovered ? 1.05F : 1.0F);
      this.bottomHoverScale = Mth.lerp(0.15F, this.bottomHoverScale, this.bottomHovered ? 1.05F : 1.0F);
      this.particles.removeIf(p -> {
         p.tick(deltaTime);
         return p.isDead() || p.x < -50.0F || p.x > this.width + 50 || p.y < -50.0F || p.y > this.height + 50;
      });
      if (this.random.nextFloat() < 0.15F) {
         this.particles.add(BackgroundParticle.createSpark(this.random, this.width, this.height));
      }

      if (this.random.nextFloat() < 0.05F) {
         this.particles.add(BackgroundParticle.createEmber(this.random, this.width, this.height));
      }

      if (this.random.nextFloat() < 0.02F) {
         this.particles.add(BackgroundParticle.createSmoke(this.random, this.width, this.height));
      }

      if (this.random.nextFloat() < 0.01F) {
         this.particles.add(BackgroundParticle.createFlash(this.random, this.width, this.height));
      }
   }

   private void cleanupAnimators() {
      if (this.realisticAnimator != null) {
         this.realisticAnimator.close();
      }

      if (this.vanillaAnimator != null) {
         this.vanillaAnimator.close();
      }

      if (this.realistic2Animator != null) {
         this.realistic2Animator.close();
      }

      if (this.style256Animator != null) {
         this.style256Animator.close();
      }

      if (this.style64Animator != null) {
         this.style64Animator.close();
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      graphics.fill(0, 0, this.width, this.height, -16777216);
      if (!(this.screenAlpha < 0.01F)) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         float renderAlpha = this.screenAlpha * this.transitionAlpha;
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, renderAlpha);
         graphics.pose().pushPose();
         this.renderCinematicBackground(graphics, partialTick, renderAlpha);
         if (this.currentState == FirstTimeScreen.ScreenState.CHOOSING_MODE) {
            this.renderModeSelection(graphics, mouseX, mouseY, renderAlpha);
         } else if (this.currentState == FirstTimeScreen.ScreenState.CHOOSING_STYLE) {
            this.renderStyleSelection(graphics, mouseX, mouseY, renderAlpha);
         }

         graphics.pose().popPose();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   private void renderModeSelection(GuiGraphics graphics, int mouseX, int mouseY, float renderAlpha) {
      String title = "Choose Your Explosion Style";
      int titleWidth = this.font.width(title);
      int titleX = (this.width - titleWidth) / 2;
      int titleY = this.leftBoxY - 40;
      int titleAlpha = (int)(renderAlpha * 255.0F) << 24;
      graphics.drawString(this.font, title, titleX + 2, titleY + 2, 15895308 | (int)(64.0F * renderAlpha) << 24, false);
      graphics.drawString(this.font, title, titleX + 1, titleY + 1, 15895308 | (int)(128.0F * renderAlpha) << 24, false);
      graphics.drawString(this.font, title, titleX, titleY, 15895308 | titleAlpha, true);
      String subtitle = "You can change this anytime in the config";
      int subtitleWidth = this.font.width(subtitle);
      graphics.drawString(this.font, subtitle, (this.width - subtitleWidth) / 2, titleY + 15, 13421772 | titleAlpha, false);
      String psNote = "P.S. Colors in the game may differ from the animations because compression has altered the colors";
      int psWidth = this.font.width(psNote);
      int psColor = 10066329 | titleAlpha;
      graphics.drawString(this.font, psNote, (this.width - psWidth) / 2, titleY + 30, psColor, false);
      if (!this.isTransitioning) {
         boolean wasLeftHovered = this.leftHovered;
         boolean wasRightHovered = this.rightHovered;
         boolean wasBottomHovered = this.bottomHovered;
         this.leftHovered = this.isMouseOver(mouseX, mouseY, this.leftBoxX, this.leftBoxY, this.leftBoxW, this.leftBoxH);
         this.rightHovered = this.isMouseOver(mouseX, mouseY, this.rightBoxX, this.rightBoxY, this.rightBoxW, this.rightBoxH);
         this.bottomHovered = this.isMouseOver(mouseX, mouseY, this.bottomBoxX, this.bottomBoxY, this.bottomBoxW, this.bottomBoxH);
         if (this.leftHovered && !wasLeftHovered) {
            this.realisticAnimator.reset();
            this.realisticAnimator.play();
         } else if (!this.leftHovered && wasLeftHovered) {
            this.realisticAnimator.reset();
         }

         if (this.rightHovered && !wasRightHovered) {
            this.vanillaAnimator.reset();
            this.vanillaAnimator.play();
         } else if (!this.rightHovered && wasRightHovered) {
            this.vanillaAnimator.reset();
         }

         if (this.bottomHovered && !wasBottomHovered) {
            this.realistic2Animator.reset();
            this.realistic2Animator.play();
         } else if (!this.bottomHovered && wasBottomHovered) {
            this.realistic2Animator.reset();
         }
      }

      this.renderBox(
         graphics,
         this.leftBoxX,
         this.leftBoxY,
         this.leftBoxW,
         this.leftBoxH,
         this.leftHoverScale,
         this.realisticAnimator,
         "REALISTIC",
         this.leftHovered,
         -881908,
         renderAlpha
      );
      this.renderBox(
         graphics,
         this.rightBoxX,
         this.rightBoxY,
         this.rightBoxW,
         this.rightBoxH,
         this.rightHoverScale,
         this.vanillaAnimator,
         "VANILLA-LIKE",
         this.rightHovered,
         -4250588,
         renderAlpha
      );
      this.renderBox(
         graphics,
         this.bottomBoxX,
         this.bottomBoxY,
         this.bottomBoxW,
         this.bottomBoxH,
         this.bottomHoverScale,
         this.realistic2Animator,
         "REALISTIC 2",
         this.bottomHovered,
         -2529701,
         renderAlpha
      );
   }

   private void renderStyleSelection(GuiGraphics graphics, int mouseX, int mouseY, float renderAlpha) {
      String title = "Choose Render Style";
      int titleWidth = this.font.width(title);
      int titleX = (this.width - titleWidth) / 2;
      int titleY = this.leftBoxY - 40;
      int titleAlpha = (int)(renderAlpha * 255.0F) << 24;
      graphics.drawString(this.font, title, titleX + 2, titleY + 2, 15895308 | (int)(64.0F * renderAlpha) << 24, false);
      graphics.drawString(this.font, title, titleX + 1, titleY + 1, 15895308 | (int)(128.0F * renderAlpha) << 24, false);
      graphics.drawString(this.font, title, titleX, titleY, 15895308 | titleAlpha, true);
      String subtitle = "Higher quality requires more VRAM";
      int subtitleWidth = this.font.width(subtitle);
      graphics.drawString(this.font, subtitle, (this.width - subtitleWidth) / 2, titleY + 15, 13421772 | titleAlpha, false);
      if (!this.isTransitioning) {
         boolean wasLeftHovered = this.leftHovered;
         boolean wasRightHovered = this.rightHovered;
         boolean wasBackHovered = this.backButtonHovered;
         this.leftHovered = this.isMouseOver(mouseX, mouseY, this.leftBoxX, this.leftBoxY, this.leftBoxW, this.leftBoxH);
         this.rightHovered = this.isMouseOver(mouseX, mouseY, this.rightBoxX, this.rightBoxY, this.rightBoxW, this.rightBoxH);
         this.backButtonHovered = this.isMouseOver(mouseX, mouseY, this.backButtonX, this.backButtonY, this.backButtonW, this.backButtonH);
         this.bottomHovered = false;
         if (this.leftHovered && !wasLeftHovered) {
            this.style256Animator.reset();
            this.style256Animator.play();
         } else if (!this.leftHovered && wasLeftHovered) {
            this.style256Animator.reset();
         }

         if (this.rightHovered && !wasRightHovered) {
            this.style64Animator.reset();
            this.style64Animator.play();
         } else if (!this.rightHovered && wasRightHovered) {
            this.style64Animator.reset();
         }

         if ((!this.backButtonHovered || wasBackHovered) && !this.backButtonHovered && wasBackHovered) {
         }
      }

      this.backButtonScale = Mth.lerp(0.15F, this.backButtonScale, this.backButtonHovered ? 1.05F : 1.0F);
      this.renderBox(
         graphics,
         this.leftBoxX,
         this.leftBoxY,
         this.leftBoxW,
         this.leftBoxH,
         this.leftHoverScale,
         this.style256Animator,
         "256 PIXELS",
         this.leftHovered,
         -881908,
         renderAlpha
      );
      this.renderBox(
         graphics,
         this.rightBoxX,
         this.rightBoxY,
         this.rightBoxW,
         this.rightBoxH,
         this.rightHoverScale,
         this.style64Animator,
         "64 PIXELS",
         this.rightHovered,
         -4250588,
         renderAlpha
      );
      this.renderBackButton(graphics, renderAlpha);
   }

   private void renderBox(
      GuiGraphics graphics,
      int x,
      int y,
      int width,
      int height,
      float scale,
      SpriteSheetAnimator animator,
      String label,
      boolean hovered,
      int accentColor,
      float alpha
   ) {
      graphics.pose().pushPose();
      int centerX = x + width / 2;
      int centerY = y + height / 2;
      graphics.pose().translate(centerX, centerY, 0.0F);
      graphics.pose().scale(scale, scale, 1.0F);
      graphics.pose().translate(-width / 2, -height / 2, 0.0F);
      if (hovered) {
         int glowSize = 4;
         int glowAlpha = (int)(128.0F * alpha) << 24;
         graphics.fill(-glowSize, -glowSize, width + glowSize, height + glowSize, accentColor & 16777215 | glowAlpha);
      }

      int bgAlpha = (int)(255.0F * alpha) << 24;
      graphics.fill(0, 0, width, height, 5838101 | bgAlpha);
      if (animator != null && animator.getTextureLocation() != null) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
         RenderSystem.setShaderTexture(0, animator.getTextureLocation());
         graphics.blit(animator.getTextureLocation(), 0, 0, 0.0F, 0.0F, width, height, width, height);
         graphics.flush();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      } else {
         int placeholderTextColor = (int)(150.0F * alpha) << 24 | -1;
         String placeholder = "[Image not found]";
         int placeholderWidth = this.font.width(placeholder);
         graphics.drawString(this.font, placeholder, (width - placeholderWidth) / 2, height / 2 - 5, placeholderTextColor, false);
      }

      int borderColor = hovered ? accentColor : -2529701;
      int borderAlpha = (int)(255.0F * alpha) << 24;
      int fadedBorderColor = borderColor & 16777215 | borderAlpha;
      graphics.fill(0, 0, width, 2, fadedBorderColor);
      graphics.fill(0, height - 2, width, height, fadedBorderColor);
      graphics.fill(0, 0, 2, height, fadedBorderColor);
      graphics.fill(width - 2, 0, width, height, fadedBorderColor);
      graphics.pose().popPose();
      int labelAlpha = (int)(255.0F * alpha) << 24;
      int labelColor = hovered ? accentColor : -1;
      int fadedLabelColor = labelColor & 16777215 | labelAlpha;
      int labelWidth = this.font.width(label);
      graphics.drawString(this.font, label, x + (width - labelWidth) / 2, y + height + 10, fadedLabelColor, true);
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (!this.fadingOut && !this.isTransitioning) {
         if (button == 0) {
            if (this.currentState == FirstTimeScreen.ScreenState.CHOOSING_MODE) {
               if (this.isMouseOver((int)mouseX, (int)mouseY, this.leftBoxX, this.leftBoxY, this.leftBoxW, this.leftBoxH)) {
                  this.selectRealisticMode();
                  return true;
               }

               if (this.isMouseOver((int)mouseX, (int)mouseY, this.rightBoxX, this.rightBoxY, this.rightBoxW, this.rightBoxH)) {
                  this.selectVanillaLike();
                  return true;
               }

               if (this.isMouseOver((int)mouseX, (int)mouseY, this.bottomBoxX, this.bottomBoxY, this.bottomBoxW, this.bottomBoxH)) {
                  this.selectRealistic2Mode();
                  return true;
               }
            } else if (this.currentState == FirstTimeScreen.ScreenState.CHOOSING_STYLE) {
               if (this.isMouseOver((int)mouseX, (int)mouseY, this.leftBoxX, this.leftBoxY, this.leftBoxW, this.leftBoxH)) {
                  this.selectStyle256();
                  return true;
               }

               if (this.isMouseOver((int)mouseX, (int)mouseY, this.rightBoxX, this.rightBoxY, this.rightBoxW, this.rightBoxH)) {
                  this.selectStyle64();
                  return true;
               }

               if (this.isMouseOver((int)mouseX, (int)mouseY, this.backButtonX, this.backButtonY, this.backButtonW, this.backButtonH)) {
                  this.goBack();
                  return true;
               }
            }
         }

         return super.mouseClicked(mouseX, mouseY, button);
      } else {
         return true;
      }
   }

   private void selectRealisticMode() {
      this.playButtonSound();
      this.selectedRenderMode = Config.Client.ParticleRenderMode.REALISTIC;
      this.isTransitioning = true;
      this.transitionTime = 0.0F;
      this.transitionAlpha = 1.0F;
   }

   private void selectRealistic2Mode() {
      this.playButtonSound();
      this.selectedRenderMode = Config.Client.ParticleRenderMode.REALISTIC_2;
      this.isTransitioning = true;
      this.transitionTime = 0.0F;
      this.transitionAlpha = 1.0F;
   }

   private void selectStyle256() {
      this.playButtonSound();
      Config.CLIENT.glowTextureQuality.set(Config.Client.GlowTextureQuality.QUALITY_256);
      Config.CLIENT.particleRenderMode.set(this.selectedRenderMode);
      this.saveAndClose();
   }

   private void selectStyle64() {
      this.playButtonSound();
      Config.CLIENT.glowTextureQuality.set(Config.Client.GlowTextureQuality.QUALITY_64);
      Config.CLIENT.particleRenderMode.set(this.selectedRenderMode);
      this.saveAndClose();
   }

   private boolean isMouseOver(int mouseX, int mouseY, int x, int y, int width, int height) {
      return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
   }

   private void selectVanillaLike() {
      this.playButtonSound();
      Config.CLIENT.particleRenderMode.set(Config.Client.ParticleRenderMode.VANILA);
      this.saveAndClose();
   }

   private void goBack() {
      this.playButtonSound();
      this.isTransitioning = true;
      this.transitionTime = 0.0F;
      this.transitionAlpha = 1.0F;
      this.selectedRenderMode = null;
   }

   private void saveAndClose() {
      Config.CLIENT.firstLaunchComplete.set(true);
      Config.CLIENT_SPEC.save();
      ExplosionTextureManager.getInstance().reload();
      if (this.musicManager != null && this.musicManager.isPlaying()) {
         ExplosionOverhaul.LOGGER.info("Starting music and screen fade out (duration: {} seconds)", 3.0F);
         this.musicManager.startFadeOut();
      }

      if (this.fadingIn) {
         this.fadingIn = false;
         ExplosionOverhaul.LOGGER.info("Interrupting fade in (was at {:.1f}%) to start fade out from current alpha", this.screenAlpha * 100.0F);
      }

      this.fadeOutStartAlpha = this.screenAlpha;
      this.fadingOut = true;
      this.fadeTime = 0.0F;
      this.fadeOutStartMillis = System.currentTimeMillis();
   }

   private void renderCinematicBackground(GuiGraphics graphics, float partialTick, float globalAlpha) {
      int bgAlpha1 = (int)(255.0F * globalAlpha) << 24;
      int bgColor1 = bgAlpha1;
      int bgColor2 = 855309 | bgAlpha1;
      graphics.fillGradient(0, 0, this.width, this.height / 2, bgColor1, bgColor2);
      graphics.fillGradient(0, this.height / 2, this.width, this.height, bgColor2, bgColor1);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();

      for (BackgroundParticle p : this.particles) {
         float particleAlpha = p.getAlpha();
         float finalAlpha = particleAlpha * globalAlpha;
         int colorWithAlpha = p.color & 16777215 | (int)(finalAlpha * 255.0F) << 24;
         switch (p.type) {
            case SPARK:
               float sparkLen = p.size * 3.0F;
               float sparkAngle = (float)Math.atan2(p.vy, p.vx);
               int ex = (int)(p.x + Math.cos(sparkAngle) * sparkLen);
               int ey = (int)(p.y + Math.sin(sparkAngle) * sparkLen);
               this.drawLine(graphics, (int)p.x, (int)p.y, ex, ey, colorWithAlpha);
               break;
            case EMBER:
               int emberSize = (int)p.size;
               graphics.fill((int)p.x - emberSize, (int)p.y - emberSize, (int)p.x + emberSize, (int)p.y + emberSize, colorWithAlpha);
               break;
            case FLASH:
               int flashSize = (int)(p.size * 0.7F);
               int flashColor = colorWithAlpha & 16777215 | (int)(finalAlpha * 180.0F) << 24;
               graphics.fill((int)p.x - flashSize, (int)p.y - flashSize, (int)p.x + flashSize, (int)p.y + flashSize, flashColor);
               break;
            case SMOKE:
               int smokeSize = (int)p.size;
               int smokeColor = colorWithAlpha & 16777215 | (int)(finalAlpha * 60.0F) << 24;
               graphics.fill((int)p.x - smokeSize, (int)p.y - smokeSize, (int)p.x + smokeSize, (int)p.y + smokeSize, smokeColor);
         }
      }

      int vignetteSteps = 15;

      for (int i = 0; i < vignetteSteps; i++) {
         float ratio = (float)i / vignetteSteps;
         int vignetteAlpha = (int)(ratio * ratio * 180.0F * globalAlpha);
         int vignetteColor = vignetteAlpha << 24;
         int thickness = 4;
         graphics.fill(0, i * thickness, this.width, (i + 1) * thickness, vignetteColor);
         graphics.fill(0, this.height - (i + 1) * thickness, this.width, this.height - i * thickness, vignetteColor);
         graphics.fill(i * thickness, 0, (i + 1) * thickness, this.height, vignetteColor);
         graphics.fill(this.width - (i + 1) * thickness, 0, this.width - i * thickness, this.height, vignetteColor);
      }

      for (int i = 0; i < 150; i++) {
         int gx = this.random.nextInt(this.width);
         int gy = this.random.nextInt(this.height);
         int grainAlpha = (int)((20 + this.random.nextInt(30)) * globalAlpha);
         int grainColor = grainAlpha << 24 | 16777215;
         graphics.fill(gx, gy, gx + 1, gy + 1, grainColor);
      }

      for (int y = 0; y < this.height; y += 4) {
         graphics.fill(0, y, this.width, y + 1, 134217728);
      }

      RenderSystem.disableBlend();
   }

   private void drawLine(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color) {
      int dx = Math.abs(x2 - x1);
      int dy = Math.abs(y2 - y1);
      int sx = x1 < x2 ? 1 : -1;
      int sy = y1 < y2 ? 1 : -1;
      int err = dx - dy;

      for (int steps = 0; steps < 200; steps++) {
         graphics.fill(x1, y1, x1 + 1, y1 + 1, color);
         if (x1 == x2 && y1 == y2) {
            break;
         }

         int e2 = 2 * err;
         if (e2 > -dy) {
            err -= dy;
            x1 += sx;
         }

         if (e2 < dx) {
            err += dx;
            y1 += sy;
         }
      }
   }

   public void onClose() {
      if (!this.fadingOut) {
         this.cleanupAnimators();
         super.onClose();
      }
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return keyCode == 256 ? true : super.keyPressed(keyCode, scanCode, modifiers);
   }

   public boolean isPauseScreen() {
      return true;
   }

   private float easeOutCubic(float x) {
      return 1.0F - (float)Math.pow(1.0F - x, 3.0);
   }

   private float easeInCubic(float x) {
      return x * x * x;
   }

   private void renderBackButton(GuiGraphics graphics, float alpha) {
      graphics.pose().pushPose();
      int centerX = this.backButtonX + this.backButtonW / 2;
      int centerY = this.backButtonY + this.backButtonH / 2;
      graphics.pose().translate(centerX, centerY, 0.0F);
      graphics.pose().scale(this.backButtonScale, this.backButtonScale, 1.0F);
      graphics.pose().translate(-this.backButtonW / 2, -this.backButtonH / 2, 0.0F);
      if (this.backButtonHovered) {
         int glowSize = 3;
         int glowAlpha = (int)(128.0F * alpha) << 24;
         graphics.fill(-glowSize, -glowSize, this.backButtonW + glowSize, this.backButtonH + glowSize, 15895308 | glowAlpha);
      }

      int bgAlpha = (int)(255.0F * alpha) << 24;
      graphics.fill(0, 0, this.backButtonW, this.backButtonH, 5838101 | bgAlpha);
      int borderColor = this.backButtonHovered ? -881908 : -2529701;
      int borderAlpha = (int)(255.0F * alpha) << 24;
      int fadedBorderColor = borderColor & 16777215 | borderAlpha;
      graphics.fill(0, 0, this.backButtonW, 2, fadedBorderColor);
      graphics.fill(0, this.backButtonH - 2, this.backButtonW, this.backButtonH, fadedBorderColor);
      graphics.fill(0, 0, 2, this.backButtonH, fadedBorderColor);
      graphics.fill(this.backButtonW - 2, 0, this.backButtonW, this.backButtonH, fadedBorderColor);
      graphics.pose().popPose();
      String buttonText = "BACK";
      int textWidth = this.font.width(buttonText);
      int textColor = this.backButtonHovered ? -881908 : -1;
      int textAlpha = (int)(255.0F * alpha) << 24;
      int fadedTextColor = textColor & 16777215 | textAlpha;
      graphics.drawString(
         this.font, buttonText, this.backButtonX + (this.backButtonW - textWidth) / 2, this.backButtonY + (this.backButtonH - 8) / 2, fadedTextColor, true
      );
   }

   private void playButtonSound() {
      try {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.getSoundManager() != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.BUTTON_SOUND.get(), 1.0F, 1.0F));
         }
      } catch (Exception e) {
         ExplosionOverhaul.LOGGER.warn("Failed to play button sound", e);
      }
   }

   private enum ScreenState {
      CHOOSING_MODE,
      CHOOSING_STYLE,
      FADING_OUT;
   }
}
