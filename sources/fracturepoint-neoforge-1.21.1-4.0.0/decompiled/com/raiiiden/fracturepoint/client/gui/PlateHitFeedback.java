package com.raiiiden.fracturepoint.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.raiiiden.fracturepoint.FracturePoint;
import net.minecraft.Util;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;

@EventBusSubscriber(modid = "fracturepoint", bus = Bus.GAME, value = Dist.CLIENT)
public final class PlateHitFeedback {
   private static final ResourceLocation TEXTURE = FracturePoint.id("textures/gui/plate_hit.png");
   private static final long FLASH_MS = 420L;
   private static final long KICK_MS = 260L;
   private static final float KICK_DEGREES = 2.2F;
   private static long hitAt = -1L;
   private static boolean front;
   private static float strength;
   private static boolean broke;
   private static float rollSign = 1.0F;
   public static final Layer OVERLAY = (graphics, delta) -> {
      int width = graphics.guiWidth();
      int height = graphics.guiHeight();
      float fade = remaining(420L);
      if (!(fade <= 0.0F) && !Minecraft.getInstance().options.hideGui) {
         float alpha = fade * (broke ? 0.75F : 0.35F + 0.35F * strength);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         if (broke) {
            graphics.setColor(0.85F, 0.2F, 0.15F, alpha);
         } else {
            graphics.setColor(0.8F, 0.82F, 0.85F, alpha);
         }

         graphics.blit(TEXTURE, 0, 0, 0.0F, 0.0F, width, height, width, height);
         graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.disableBlend();
      }
   };

   private PlateHitFeedback() {
   }

   public static void hit(boolean frontPlate, float hitStrength, boolean plateBroke) {
      hitAt = Util.getMillis();
      front = frontPlate;
      strength = Mth.clamp(hitStrength, 0.0F, 1.0F);
      broke = plateBroke;
      rollSign = (hitAt & 1L) == 0L ? 1.0F : -1.0F;
   }

   private static float remaining(long duration) {
      if (hitAt < 0L) {
         return 0.0F;
      }

      long elapsed = Util.getMillis() - hitAt;
      if (elapsed >= duration) {
         return 0.0F;
      }

      float t = 1.0F - (float)elapsed / (float)duration;
      return t * t;
   }

   @SubscribeEvent
   public static void onCameraAngles(ComputeCameraAngles event) {
      float kick = remaining(260L);
      if (!(kick <= 0.0F)) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.options.getCameraType() == CameraType.FIRST_PERSON) {
            float amount = kick * 2.2F * (0.4F + 0.6F * strength) * ((Double)minecraft.options.damageTiltStrength().get()).floatValue();
            event.setPitch(event.getPitch() + (front ? -amount : amount * 0.7F));
            event.setRoll(event.getRoll() + rollSign * amount * 0.5F);
         }
      }
   }
}
