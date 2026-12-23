package com.tacz.guns.client.event;

import com.github.exopandora.shouldersurfing.api.client.IShoulderSurfingCamera;
import com.github.exopandora.shouldersurfing.api.client.ShoulderSurfing;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.event.BeforeRenderHandEvent;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.client.other.KeepingItemRenderer;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.api.item.nbt.AttachmentItemDataAccessor;
import com.tacz.guns.api.modifier.ParameterizedCachePair;
import com.tacz.guns.client.renderer.item.AnimateGeoItemRenderer;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.index.ClientAttachmentVariantIndex;
import com.tacz.guns.client.resource.index.ClientGunIndex;
import com.tacz.guns.client.resource.pojo.display.gun.AdsCurve;
import com.tacz.guns.client.resource.pojo.display.gun.AdsFov;
import com.tacz.guns.client.util.ClientRegistryAccess;
import com.tacz.guns.compat.shouldersurfing.ShoulderSurfingCompat;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.resource.modifier.AttachmentCacheProperty;
import com.tacz.guns.resource.modifier.custom.RecoilModifier;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.util.math.Easing;
import com.tacz.guns.util.math.MathUtil;
import com.tacz.guns.util.math.SecondOrderDynamics;
import com.tacz.guns.util.time.GunTime;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.apache.commons.math3.analysis.polynomials.PolynomialSplineFunction;

@EventBusSubscriber(value = Dist.CLIENT, modid = "tacz")
public class CameraSetupEvent {
   public static final SecondOrderDynamics WORLD_FOV_DYNAMICS = new SecondOrderDynamics(0.5F, 1.2F, 0.5F, 0.0F);
   public static final SecondOrderDynamics ITEM_MODEL_FOV_DYNAMICS = new SecondOrderDynamics(0.5F, 1.2F, 0.5F, 0.0F);
   private static PolynomialSplineFunction pitchSplineFunction;
   private static PolynomialSplineFunction yawSplineFunction;
   private static long shootTimeStamp = -1L;
   private static double xRotO = 0.0;
   private static double yRotO = 0.0;

   @SubscribeEvent
   public static void applyLevelCameraAnimation(ComputeCameraAngles event) {
      if ((Boolean)Minecraft.getInstance().options.bobView().get()) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null) {
            ItemStack stack = KeepingItemRenderer.getRenderer().getCurrentItem();
            if (IClientItemExtensions.of(stack.getItem()).getCustomRenderer() instanceof AnimateGeoItemRenderer<?, ?> renderer) {
               renderer.applyLevelCameraAnimation(event, stack, player);
            }
         }
      }
   }

   @SubscribeEvent
   public static void applyItemInHandCameraAnimation(BeforeRenderHandEvent event) {
      if ((Boolean)Minecraft.getInstance().options.bobView().get()) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null) {
            ItemStack stack = KeepingItemRenderer.getRenderer().getCurrentItem();
            if (IClientItemExtensions.of(stack.getItem()).getCustomRenderer() instanceof AnimateGeoItemRenderer<?, ?> renderer) {
               renderer.applyItemInHandCameraAnimation(event, stack, player);
            }
         }
      }
   }

   @SubscribeEvent
   public static void applyScopeMagnification(ComputeFov event) {
      if (event.usedConfiguredFov()) {
         if (event.getCamera().getEntity() instanceof LivingEntity livingEntity) {
            ItemStack stack = KeepingItemRenderer.getRenderer().getCurrentItem();
            if (!(stack.getItem() instanceof IGun iGun)) {
               float fov = WORLD_FOV_DYNAMICS.update((float)event.getFOV());
               event.setFOV(fov);
               return;
            }

            float var10 = iGun.getAimingZoom(stack);
            AdsFov.Channel curve = TimelessAPI.getGunDisplay(stack).map(GunDisplayInstance::getAdsFov).map(AdsFov::getWorld).orElse(null);
            float fovProgress = getFovProgress(livingEntity, (float)event.getPartialTick(), curve);
            float targetFov = (float)MathUtil.magnificationToFov(1.0F + (var10 - 1.0F) * fovProgress, event.getFOV());
            float smoothedFov = WORLD_FOV_DYNAMICS.update(targetFov);
            event.setFOV(curve != null && !curve.isSmooth() ? targetFov : smoothedFov);
         }
      }
   }

   @SubscribeEvent
   public static void applyGunModelFovModifying(ComputeFov event) {
      if (!event.usedConfiguredFov()) {
         if (event.getCamera().getEntity() instanceof LivingEntity livingEntity) {
            ItemStack stack = KeepingItemRenderer.getRenderer().getCurrentItem();
            if (!(stack.getItem() instanceof IGun iGun)) {
               float fov = ITEM_MODEL_FOV_DYNAMICS.update((float)event.getFOV());
               event.setFOV(fov);
               return;
            }

            ResourceLocation scopeItemId = iGun.getAttachmentId(stack, AttachmentType.SCOPE);
            if (scopeItemId.equals(DefaultAssets.EMPTY_ATTACHMENT_ID)) {
               scopeItemId = iGun.getBuiltInAttachmentId(stack, AttachmentType.SCOPE);
            }

            Optional<GunDisplayInstance> gunDisplay = TimelessAPI.getGunDisplay(stack);
            float modelFov = gunDisplay.map(GunDisplayInstance::getModelFov).orElse((float)event.getFOV());
            CompoundTag scopeTag = iGun.getAttachmentTag(stack, AttachmentType.SCOPE);
            int zoomNumber = AttachmentItemDataAccessor.getZoomNumberFromTag(scopeTag);
            Optional<ClientAttachmentVariantIndex> scopeVariant = TimelessAPI.getClientAttachmentVariantIndex(
               iGun.getAttachment(ClientRegistryAccess.registries(), stack, AttachmentType.SCOPE)
            );
            ResourceLocation resolvedScopeItemId = scopeItemId;
            float modifiedFov = scopeVariant.<Float>map(index -> {
               float[] viewsFov = index.getViewsFov();
               return viewsFov[zoomNumber % viewsFov.length];
            }).orElseGet(() -> TimelessAPI.getClientAttachmentIndex(resolvedScopeItemId).map(index -> {
               float[] viewsFov = index.getViewsFov();
               return viewsFov[zoomNumber % viewsFov.length];
            }).orElse(gunDisplay.map(GunDisplayInstance::getZoomModelFov).orElse(modelFov)));
            AdsFov.Channel curve = gunDisplay.map(GunDisplayInstance::getAdsFov).map(AdsFov::getModel).orElse(null);
            float fovProgress = getFovProgress(livingEntity, (float)event.getPartialTick(), curve);
            float targetFov = Mth.lerp(fovProgress, modelFov, modifiedFov);
            float smoothedFov = ITEM_MODEL_FOV_DYNAMICS.update(targetFov);
            event.setFOV(curve != null && !curve.isSmooth() ? targetFov : smoothedFov);
         }
      }
   }

   private static float getFovProgress(LivingEntity entity, float partialTick, AdsCurve curve) {
      float progress = entity instanceof LocalPlayer localPlayer
         ? IClientPlayerGunOperator.fromLocalPlayer(localPlayer).getClientAimingProgress(partialTick)
         : IGunOperator.fromLivingEntity(entity).getSynAimingProgress();
      return curve == null ? (float)Easing.easeInExpo(progress) : curve.evaluate(progress);
   }

   @SubscribeEvent
   public static void initialCameraRecoil(GunFireEvent event) {
      if (event.getLogicalSide().isClient()) {
         LivingEntity shooter = event.getShooter();
         LocalPlayer player = Minecraft.getInstance().player;
         if (!shooter.equals(player)) {
            return;
         }

         ItemStack mainHandItem = player.getMainHandItem();
         if (!(mainHandItem.getItem() instanceof IGun iGun)) {
            return;
         }

         AttachmentCacheProperty cacheProperty = IGunOperator.fromLivingEntity(player).getCacheProperty();
         if (cacheProperty == null) {
            return;
         }

         ResourceLocation gunId = iGun.getGunId(mainHandItem);
         Optional<ClientGunIndex> gunIndexOptional = TimelessAPI.getClientGunIndex(gunId);
         if (gunIndexOptional.isEmpty()) {
            return;
         }

         ClientGunIndex gunIndex = gunIndexOptional.get();
         GunData gunData = gunIndex.getGunData();
         ParameterizedCachePair<Float, Float> attachmentRecoilModifier = cacheProperty.getCache(RecoilModifier.ID);
         IClientPlayerGunOperator clientPlayerGunOperator = IClientPlayerGunOperator.fromLocalPlayer(player);
         float partialTicks = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
         float aimingProgress = clientPlayerGunOperator.getClientAimingProgress(partialTicks);
         float zoom = iGun.getAimingZoom(mainHandItem);
         float aimingRecoilModifier = 1.0F - aimingProgress + aimingProgress / (float)Math.min(Math.sqrt(zoom), 1.5);
         if (!player.isSwimming() && player.getPose() == Pose.SWIMMING) {
            aimingRecoilModifier *= gunData.getCrawlRecoilMultiplier();
         }

         pitchSplineFunction = gunData.getRecoil().genPitchSplineFunction((float)attachmentRecoilModifier.left().eval(aimingRecoilModifier));
         yawSplineFunction = gunData.getRecoil().genYawSplineFunction((float)attachmentRecoilModifier.right().eval(aimingRecoilModifier));
         shootTimeStamp = GunTime.nowMillis();
         xRotO = 0.0;
         yRotO = 0.0;
      }
   }

   @SubscribeEvent
   public static void applyCameraRecoil(ComputeCameraAngles event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         long timeTotal = GunTime.nowMillis() - shootTimeStamp;
         if (shootTimeStamp >= 0L && timeTotal >= 0L && pitchSplineFunction != null && pitchSplineFunction.isValidPoint(timeTotal)) {
            double value = pitchSplineFunction.value(timeTotal);
            if (ShoulderSurfingCompat.isInstalled() && ShoulderSurfing.getInstance().isShoulderSurfing()) {
               IShoulderSurfingCamera camera = ShoulderSurfing.getInstance().getCamera();
               camera.setXRot(camera.getXRot() - (float)(value - xRotO));
            } else {
               player.setXRot(player.getXRot() - (float)(value - xRotO));
            }

            xRotO = value;
         }

         if (shootTimeStamp >= 0L && timeTotal >= 0L && yawSplineFunction != null && yawSplineFunction.isValidPoint(timeTotal)) {
            double value = yawSplineFunction.value(timeTotal);
            if (ShoulderSurfingCompat.isInstalled() && ShoulderSurfing.getInstance().isShoulderSurfing()) {
               IShoulderSurfingCamera camera = ShoulderSurfing.getInstance().getCamera();
               camera.setYRot(camera.getYRot() - (float)(value - yRotO));
            } else {
               player.setYRot(player.getYRot() - (float)(value - yRotO));
            }

            yRotO = value;
         }
      }
   }

   public static void resetTimestamp() {
      shootTimeStamp = -1L;
      pitchSplineFunction = null;
      yawSplineFunction = null;
      xRotO = 0.0;
      yRotO = 0.0;
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onComputeMovementFov(ComputeFovModifierEvent event) {
      if ((Boolean)RenderConfig.DISABLE_MOVEMENT_ATTRIBUTE_FOV.get()) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null) {
            float f = 1.0F;
            if (player.getMainHandItem().getItem() instanceof AbstractGunItem) {
               if (player.getAbilities().flying) {
                  f *= 1.1F;
               }

               event.setNewFovModifier(player.isSprinting() ? 1.15F * f : f);
            }
         }
      }
   }
}
