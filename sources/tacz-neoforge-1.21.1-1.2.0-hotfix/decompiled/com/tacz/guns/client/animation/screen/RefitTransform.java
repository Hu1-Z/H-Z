package com.tacz.guns.client.animation.screen;

import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.client.gui.GunRefitScreen;
import com.tacz.guns.util.time.GunTime;
import java.util.Objects;
import javax.annotation.Nonnull;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent.Pre;

@EventBusSubscriber(value = Dist.CLIENT, modid = "tacz")
public class RefitTransform {
   private static final float REFIT_SCREEN_TRANSFORM_TIMES = 0.25F;
   private static float refitScreenTransformProgress = 1.0F;
   private static long refitScreenTransformTimestamp = -1L;
   private static AttachmentType oldTransformType = AttachmentType.NONE;
   private static AttachmentType currentTransformType = AttachmentType.NONE;
   private static float refitScreenOpeningProgress = 0.0F;
   private static long refitScreenOpeningTimestamp = -1L;

   public static void init() {
      refitScreenTransformProgress = 1.0F;
      refitScreenTransformTimestamp = GunTime.nowMillis();
      oldTransformType = AttachmentType.NONE;
      currentTransformType = AttachmentType.NONE;
   }

   public static void resetTimestamps() {
      refitScreenTransformProgress = 1.0F;
      refitScreenTransformTimestamp = -1L;
      refitScreenOpeningProgress = 0.0F;
      refitScreenOpeningTimestamp = -1L;
      oldTransformType = AttachmentType.NONE;
      currentTransformType = AttachmentType.NONE;
   }

   public static boolean isActive() {
      return Minecraft.getInstance().screen instanceof GunRefitScreen || refitScreenOpeningProgress > 0.0F;
   }

   public static boolean shouldSuppressMouseTurn() {
      return !(Minecraft.getInstance().screen instanceof GunRefitScreen) && refitScreenOpeningProgress > 0.0F;
   }

   public static float getOpeningProgress() {
      return refitScreenOpeningProgress;
   }

   @Nonnull
   public static AttachmentType getOldTransformType() {
      return Objects.requireNonNullElse(oldTransformType, AttachmentType.NONE);
   }

   @Nonnull
   public static AttachmentType getCurrentTransformType() {
      return Objects.requireNonNullElse(currentTransformType, AttachmentType.NONE);
   }

   public static float getTransformProgress() {
      return refitScreenTransformProgress;
   }

   public static boolean changeRefitScreenView(AttachmentType attachmentType) {
      if (refitScreenTransformProgress == 1.0F && refitScreenOpeningProgress == 1.0F) {
         oldTransformType = currentTransformType;
         currentTransformType = attachmentType;
         refitScreenTransformProgress = 0.0F;
         refitScreenTransformTimestamp = GunTime.nowMillis();
         return true;
      } else {
         return false;
      }
   }

   @SubscribeEvent
   public static void tickInterpolation(Pre event) {
      if (refitScreenOpeningTimestamp == -1L) {
         refitScreenOpeningTimestamp = GunTime.nowMillis();
      }

      if (Minecraft.getInstance().screen instanceof GunRefitScreen) {
         refitScreenOpeningProgress = refitScreenOpeningProgress + (float)(GunTime.nowMillis() - refitScreenOpeningTimestamp) / 250.0F;
         if (refitScreenOpeningProgress > 1.0F) {
            refitScreenOpeningProgress = 1.0F;
         }
      } else {
         refitScreenOpeningProgress = refitScreenOpeningProgress - (float)(GunTime.nowMillis() - refitScreenOpeningTimestamp) / 250.0F;
         if (refitScreenOpeningProgress < 0.0F) {
            refitScreenOpeningProgress = 0.0F;
         }
      }

      refitScreenOpeningTimestamp = GunTime.nowMillis();
      if (refitScreenTransformTimestamp == -1L) {
         refitScreenTransformTimestamp = GunTime.nowMillis();
      }

      refitScreenTransformProgress = refitScreenTransformProgress + (float)(GunTime.nowMillis() - refitScreenTransformTimestamp) / 250.0F;
      if (refitScreenTransformProgress > 1.0F) {
         refitScreenTransformProgress = 1.0F;
      }

      refitScreenTransformTimestamp = GunTime.nowMillis();
   }
}
