package com.tacz.guns.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.nbt.AttachmentItemDataAccessor;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import com.tacz.guns.config.client.ZoomConfig;
import com.tacz.guns.config.sync.SyncConfig;
import com.tacz.guns.util.math.Easing;
import com.tacz.guns.util.math.MathUtil;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
   @WrapOperation(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
   public void reduceSensitivity(LocalPlayer player, double yaw, double pitch, Operation<Void> original) {
      ItemStack mainHandItem = player.getMainHandItem();
      IGun iGun = IGun.getIGunOrNull(mainHandItem);
      if (iGun == null) {
         original.call(new Object[]{player, yaw, pitch});
      } else {
         ResourceLocation scopeId = iGun.getAttachmentId(mainHandItem, AttachmentType.SCOPE);
         if (scopeId.equals(DefaultAssets.EMPTY_ATTACHMENT_ID)) {
            scopeId = iGun.getBuiltInAttachmentId(mainHandItem, AttachmentType.SCOPE);
         }

         float zoomLevel = 1.0F;
         if (DefaultAssets.isEmptyAttachmentId(scopeId)) {
            zoomLevel = TimelessAPI.getGunDisplay(mainHandItem).map(GunDisplayInstance::getIronZoom).orElse(1.0F);
         } else {
            Optional<ClientAttachmentIndex> optional = TimelessAPI.getClientAttachmentIndex(scopeId);
            if (optional.isPresent()) {
               float[] zoom = optional.get().getZoom();
               if (zoom != null && zoom.length > 0) {
                  CompoundTag attachmentTag = iGun.getAttachmentTag(mainHandItem, AttachmentType.SCOPE);
                  zoomLevel = zoom[AttachmentItemDataAccessor.getZoomNumberFromTag(attachmentTag) % zoom.length];
               }
            }
         }

         Minecraft minecraft = Minecraft.getInstance();
         float progress = IGunOperator.fromLivingEntity(player).getSynAimingProgress();
         float fovProgress = (float)Easing.easeInExpo(progress);
         double sensitivityMultiplier = (Double)ZoomConfig.ZOOM_SENSITIVITY_BASE_MULTIPLIER.get();
         sensitivityMultiplier = 1.0 + (sensitivityMultiplier - 1.0) * progress;
         double originalFov = ((Integer)minecraft.options.fov().get()).intValue();
         double currentFov = MathUtil.magnificationToFov(1.0F + (zoomLevel - 1.0F) * fovProgress, originalFov);
         double coefficient = (Double)ZoomConfig.SCREEN_DISTANCE_COEFFICIENT.get();
         double denominator = MathUtil.zoomSensitivityRatio(currentFov, originalFov, coefficient) * sensitivityMultiplier;
         double finalYaw = yaw * denominator;
         double finalPitch = getCrawlPitch(player, pitch * denominator);
         original.call(new Object[]{player, finalYaw, finalPitch});
      }
   }

   @Unique
   private static double getCrawlPitch(LocalPlayer player, double pitch) {
      boolean crawling = !player.isSwimming() && player.getPose() == Pose.SWIMMING;
      if (!crawling) {
         return pitch;
      }

      double minPitch = -(Double)SyncConfig.CRAWL_MAX_UP_ANGLE.get();
      double maxPitch = (Double)SyncConfig.CRAWL_MAX_DOWN_ANGLE.get();
      double currentPitch = player.getXRot();
      double minInput = Math.min(0.0, (minPitch - currentPitch) / 0.15F);
      double maxInput = Math.max(0.0, (maxPitch - currentPitch) / 0.15F);
      return Mth.clamp(pitch, minInput, maxInput);
   }
}
