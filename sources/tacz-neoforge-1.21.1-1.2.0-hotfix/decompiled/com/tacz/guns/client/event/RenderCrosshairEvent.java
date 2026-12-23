package com.tacz.guns.client.event;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.animation.statemachine.AnimationStateContext;
import com.tacz.guns.api.client.animation.statemachine.AnimationStateMachine;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ReloadState;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gui.GunRefitScreen;
import com.tacz.guns.client.renderer.crosshair.CrosshairType;
import com.tacz.guns.compat.shouldersurfing.ShoulderSurfingCompat;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.util.time.GunTime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(value = Dist.CLIENT, modid = "tacz")
public class RenderCrosshairEvent {
   private static final ResourceLocation HIT_ICON = ResourceLocation.fromNamespaceAndPath("tacz", "textures/crosshair/hit/hit_marker.png");
   private static final long KEEP_TIME = 300L;
   private static boolean isRefitScreen = false;
   private static long hitTimestamp = -1L;
   private static long killTimestamp = -1L;
   private static long headShotTimestamp = -1L;

   @SubscribeEvent(receiveCanceled = true)
   public static void onRenderCrosshair(Pre event) {
      if (event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player == null || player.isSpectator()) {
            return;
         }

         if (!IGun.mainHandHoldGun(player)) {
            return;
         }

         event.setCanceled(true);
         Window window = Minecraft.getInstance().getWindow();
         renderHitMarker(event.getGuiGraphics(), window);
         ReloadState reloadState = IGunOperator.fromLivingEntity(player).getSynReloadState();
         if (reloadState.getStateType().isReloading()) {
            return;
         }

         if (isRefitScreen) {
            return;
         }

         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof IGun)) {
            return;
         }

         IClientPlayerGunOperator playerGunOperator = IClientPlayerGunOperator.fromLocalPlayer(player);
         TimelessAPI.getGunDisplay(stack).ifPresent(gunIndex -> {
            if (playerGunOperator.getClientAimingProgress(event.getPartialTick().getGameTimeDeltaPartialTick(false)) > 0.9) {
               boolean forceShow = gunIndex.isShowCrosshair();
               boolean shoulderSurfingForceShow = ShoulderSurfingCompat.showCrosshair();
               if (!forceShow && !shoulderSurfingForceShow) {
                  return;
               }
            }

            AnimationStateMachine<?> animationStateMachine = gunIndex.getAnimationStateMachine();
            if (animationStateMachine == null) {
               renderCrosshair(event.getGuiGraphics(), Minecraft.getInstance().getWindow());
            } else {
               AnimationStateContext context = animationStateMachine.getContext();
               if (context == null || !context.shouldHideCrossHair()) {
                  renderCrosshair(event.getGuiGraphics(), window);
               }
            }
         });
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   @SubscribeEvent
   public static void onRenderTick(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre event) {
      isRefitScreen = Minecraft.getInstance().screen instanceof GunRefitScreen;
   }

   private static void renderCrosshair(GuiGraphics graphics, Window window) {
      Options options = Minecraft.getInstance().options;
      boolean shoulderSurfingForceShow = ShoulderSurfingCompat.showCrosshair();
      if (options.getCameraType().isFirstPerson() || shoulderSurfingForceShow) {
         if (!options.hideGui) {
            MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;
            if (gameMode != null) {
               if (gameMode.getPlayerMode() != GameType.SPECTATOR) {
                  int width = window.getGuiScaledWidth();
                  int height = window.getGuiScaledHeight();
                  ResourceLocation location = CrosshairType.getTextureLocation((CrosshairType)RenderConfig.CROSSHAIR_TYPE.get());
                  RenderSystem.enableBlend();
                  RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.9F);
                  float x = width / 2.0F - 8.0F;
                  float y = height / 2.0F - 8.0F;
                  graphics.blit(location, (int)x, (int)y, 0.0F, 0.0F, 16, 16, 16, 16);
               }
            }
         }
      }
   }

   private static void renderHitMarker(GuiGraphics graphics, Window window) {
      long remainHitTime = GunTime.nowMillis() - hitTimestamp;
      long remainKillTime = GunTime.nowMillis() - killTimestamp;
      float offset = ((Double)RenderConfig.HIT_MARKET_START_POSITION.get()).floatValue();
      float fadeTime;
      if (!GunTime.isWithin(killTimestamp, 300L)) {
         if (!GunTime.isWithin(hitTimestamp, 300L)) {
            return;
         }

         fadeTime = (float)remainHitTime;
      } else {
         offset += (float)remainKillTime * 4.0F / 300.0F;
         fadeTime = (float)remainKillTime;
      }

      int width = window.getGuiScaledWidth();
      int height = window.getGuiScaledHeight();
      float x = width / 2.0F - 8.0F;
      float y = height / 2.0F - 8.0F;
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
      if (!GunTime.isWithin(headShotTimestamp, 300L)) {
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F - fadeTime / 300.0F);
      } else {
         RenderSystem.setShaderColor(1.0F, 0.0F, 0.0F, 1.0F - fadeTime / 300.0F);
      }

      graphics.blit(HIT_ICON, (int)(x - offset), (int)(y - offset), 0.0F, 0.0F, 8, 8, 16, 16);
      graphics.blit(HIT_ICON, (int)(x + 8.0F + offset), (int)(y - offset), 8.0F, 0.0F, 8, 8, 16, 16);
      graphics.blit(HIT_ICON, (int)(x - offset), (int)(y + 8.0F + offset), 0.0F, 8.0F, 8, 8, 16, 16);
      graphics.blit(HIT_ICON, (int)(x + 8.0F + offset), (int)(y + 8.0F + offset), 8.0F, 8.0F, 8, 8, 16, 16);
   }

   public static void markHitTimestamp() {
      hitTimestamp = GunTime.nowMillis();
   }

   public static void markKillTimestamp() {
      killTimestamp = GunTime.nowMillis();
   }

   public static void markHeadShotTimestamp() {
      headShotTimestamp = GunTime.nowMillis();
   }

   public static void resetTimestamps() {
      hitTimestamp = -1L;
      killTimestamp = -1L;
      headShotTimestamp = -1L;
   }
}
