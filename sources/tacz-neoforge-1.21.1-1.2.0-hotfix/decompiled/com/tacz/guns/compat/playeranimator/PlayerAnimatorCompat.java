package com.tacz.guns.compat.playeranimator;

import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.compat.playeranimator.animation.AnimationDataRegisterFactory;
import com.tacz.guns.compat.playeranimator.animation.AnimationManager;
import com.tacz.guns.compat.playeranimator.animation.PlayerAnimatorAssetManager;
import com.tacz.guns.compat.playeranimator.animation.PlayerAnimatorLoader;
import com.tacz.guns.compat.playeranimator.animation.PlayerAnimatorModelState;
import java.io.File;
import java.util.function.Consumer;
import java.util.zip.ZipFile;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

public class PlayerAnimatorCompat {
   public static ResourceLocation LOWER_ANIMATION = ResourceLocation.fromNamespaceAndPath("tacz", "lower_animation");
   public static ResourceLocation LOOP_UPPER_ANIMATION = ResourceLocation.fromNamespaceAndPath("tacz", "loop_upper_animation");
   public static ResourceLocation ONCE_UPPER_ANIMATION = ResourceLocation.fromNamespaceAndPath("tacz", "once_upper_animation");
   public static ResourceLocation ROTATION_ANIMATION = ResourceLocation.fromNamespaceAndPath("tacz", "rotation");
   private static final String MOD_ID = "playeranimator";
   private static boolean INSTALLED = false;

   public static void init() {
      INSTALLED = ModList.get().isLoaded("playeranimator");
      if (isInstalled()) {
         AnimationDataRegisterFactory.registerData();
         NeoForge.EVENT_BUS.register(new AnimationManager());
      }
   }

   public static boolean loadAnimationFromZip(ZipFile zipFile, String zipPath) {
      return isInstalled() ? PlayerAnimatorLoader.load(zipFile, zipPath) : false;
   }

   public static void loadAnimationFromFile(File file) {
      if (isInstalled()) {
         PlayerAnimatorLoader.load(file);
      }
   }

   public static void clearAllAnimationCache() {
      if (isInstalled()) {
         PlayerAnimatorAssetManager.get().clearAll();
      }
   }

   public static boolean hasPlayerAnimator3rd(LivingEntity livingEntity, GunDisplayInstance display) {
      return isInstalled() && livingEntity instanceof AbstractClientPlayer ? AnimationManager.hasPlayerAnimator3rd(display) : false;
   }

   public static boolean canPlayAnimation(LivingEntity entity) {
      return IGun.getIGunOrNull(entity.getMainHandItem()) != null
         && entity.getPose() != Pose.SLEEPING
         && !entity.onClimbable()
         && !entity.isSwimming()
         && entity.getPose() != Pose.FALL_FLYING;
   }

   public static void stopAllAnimation(LivingEntity livingEntity) {
      if (isInstalled() && livingEntity instanceof AbstractClientPlayer player) {
         AnimationManager.stopAllAnimation(player);
      }
   }

   public static void stopAllAnimation(LivingEntity livingEntity, int fadeTime) {
      if (isInstalled() && livingEntity instanceof AbstractClientPlayer player) {
         AnimationManager.stopAllAnimation(player, fadeTime);
      }
   }

   public static void playAnimation(LivingEntity livingEntity, GunDisplayInstance display, float limbSwingAmount) {
      if (isInstalled() && livingEntity instanceof AbstractClientPlayer player) {
         AnimationManager.playLowerAnimation(player, display, limbSwingAmount);
         AnimationManager.playLoopUpperAnimation(player, display, limbSwingAmount);
         AnimationManager.playRotationAnimation(player, display);
      }
   }

   public static boolean isInstalled() {
      return INSTALLED;
   }

   public static Runnable captureModelState(PlayerModel<?> model) {
      return isInstalled() ? PlayerAnimatorModelState.capture(model) : () -> {};
   }

   public static void registerReloadListener(Consumer<PreparableReloadListener> register) {
      if (isInstalled()) {
         register.accept(PlayerAnimatorAssetManager.get());
      }
   }
}
