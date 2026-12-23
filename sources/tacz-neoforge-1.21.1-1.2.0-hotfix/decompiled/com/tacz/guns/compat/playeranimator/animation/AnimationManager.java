package com.tacz.guns.compat.playeranimator.animation;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.event.common.GunDrawEvent;
import com.tacz.guns.api.event.common.GunMeleeEvent;
import com.tacz.guns.api.event.common.GunReloadEvent;
import com.tacz.guns.api.event.common.GunShootEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.compat.playeranimator.PlayerAnimatorCompat;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess.PlayerAssociatedAnimationData;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre;

public class AnimationManager {
   private static final Map<AbstractClientPlayer, Integer> LAST_UPDATE_TICK = new WeakHashMap<>();

   @SubscribeEvent
   public void onClientTick(Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null && !minecraft.isPaused()) {
         for (AbstractClientPlayer player : minecraft.level.players()) {
            updateAnimation(player);
         }
      }
   }

   @SubscribeEvent
   public void onRenderPlayer(Pre event) {
      if (event.getEntity() instanceof AbstractClientPlayer player) {
         updateAnimation(player);
      }
   }

   private static void updateAnimation(AbstractClientPlayer player) {
      Integer previousTick = LAST_UPDATE_TICK.get(player);
      if (previousTick == null || previousTick != player.tickCount && !Minecraft.getInstance().isPaused()) {
         LAST_UPDATE_TICK.put(player, player.tickCount);
         if (!PlayerAnimatorCompat.canPlayAnimation(player)) {
            stopAllAnimation(player);
         } else {
            GunDisplayInstance display = TimelessAPI.getGunDisplay(player.getMainHandItem()).orElse(null);
            if (display != null && hasPlayerAnimator3rd(display)) {
               playLowerAnimation(player, display, player.walkAnimation.speed());
               playLoopUpperAnimation(player, display, player.walkAnimation.speed());
               playRotationAnimation(player, display);
            } else {
               stopAllAnimation(player);
            }
         }
      }
   }

   public static boolean hasPlayerAnimator3rd(GunDisplayInstance display) {
      ResourceLocation location = display.getPlayerAnimator3rd();
      return location == null ? false : PlayerAnimatorAssetManager.get().containsKey(location);
   }

   public static boolean isFlying(AbstractClientPlayer player) {
      return !player.onGround() && player.getAbilities().flying;
   }

   public static void playRotationAnimation(AbstractClientPlayer player, GunDisplayInstance display) {
      String animationName = "empty";
      ResourceLocation dataId = PlayerAnimatorCompat.ROTATION_ANIMATION;
      ResourceLocation animator3rd = display.getPlayerAnimator3rd();
      if (animator3rd != null) {
         if (PlayerAnimatorAssetManager.get().containsKey(animator3rd)) {
            PlayerAnimatorAssetManager.get().getAnimations(animator3rd, animationName).ifPresentOrElse(keyframeAnimation -> {
               PlayerAssociatedAnimationData associatedData = PlayerAnimationAccess.getPlayerAssociatedData(player);
               PlayerAnimationLayer modifierLayer = (PlayerAnimationLayer)associatedData.get(dataId);
               if (modifierLayer != null) {
                  if (!(modifierLayer.getAnimation() instanceof RotationAnimation current && current.isActive() && current.getData() == keyframeAnimation)) {
                     modifierLayer.setAnimationImmediately(new RotationAnimation(keyframeAnimation, AdjustmentYRotModifier.getModifier(player)));
                  }
               }
            }, () -> stopAnimation(player, dataId, 8));
         }
      }
   }

   public static void playLowerAnimation(AbstractClientPlayer player, GunDisplayInstance display, float limbSwingAmount) {
      if (isPlayerLie(player)) {
         stopAnimation(player, PlayerAnimatorCompat.LOWER_ANIMATION, 8);
      } else if (player.getVehicle() != null) {
         playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, "ride_lower");
      } else if (isFlying(player)) {
         playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, "hold_lower");
      } else if (player.isSprinting()) {
         if (player.getPose() == Pose.CROUCHING) {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, "crouch_walk_lower");
         } else {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, "run_lower");
         }
      } else if (limbSwingAmount > 0.05) {
         if (player.getPose() == Pose.CROUCHING) {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, "crouch_walk_lower");
         } else {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, "walk_lower");
         }
      } else {
         if (player.getPose() == Pose.CROUCHING) {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, "crouch_lower");
         } else {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOWER_ANIMATION, "hold_lower");
         }
      }
   }

   public static void playLoopUpperAnimation(AbstractClientPlayer player, GunDisplayInstance display, float limbSwingAmount) {
      IGunOperator operator = IGunOperator.fromLivingEntity(player);
      float aimingProgress = operator.getSynAimingProgress();
      if (aimingProgress <= 0.0F) {
         if (!isFlying(player) && player.isSprinting()) {
            if (isPlayerLie(player)) {
               playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, "lie_move");
            } else if (player.getPose() == Pose.CROUCHING) {
               playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, "crouch_walk_upper");
            } else {
               playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, "run_upper");
            }

            return;
         }

         if (!isFlying(player) && limbSwingAmount > 0.05) {
            if (isPlayerLie(player)) {
               playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, "lie_move");
            } else if (player.getPose() == Pose.CROUCHING) {
               playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, "crouch_walk_upper");
            } else {
               playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, "walk_upper");
            }

            return;
         }

         if (isPlayerLie(player)) {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, "lie");
         } else {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, "hold_upper");
         }
      } else if (isPlayerLie(player)) {
         if (!isFlying(player) && limbSwingAmount > 0.05) {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, "lie_move");
         } else {
            playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, "lie_aim");
         }
      } else {
         playLoopAnimation(player, display, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, "aim_upper");
      }
   }

   public static void playLoopAnimation(AbstractClientPlayer player, GunDisplayInstance display, ResourceLocation dataId, String animationName) {
      ResourceLocation animator3rd = display.getPlayerAnimator3rd();
      if (animator3rd != null) {
         if (PlayerAnimatorAssetManager.get().containsKey(animator3rd)) {
            PlayerAnimatorAssetManager.get().getAnimations(animator3rd, animationName).ifPresent(keyframeAnimation -> {
               PlayerAssociatedAnimationData associatedData = PlayerAnimationAccess.getPlayerAssociatedData(player);
               ModifierLayer<IAnimation> modifierLayer = (ModifierLayer<IAnimation>)associatedData.get(dataId);
               if (modifierLayer != null) {
                  if (modifierLayer.getAnimation() instanceof KeyframeAnimationPlayer animationPlayer && animationPlayer.isActive()) {
                     if (animationPlayer.getData().extraData.get("name") instanceof String name && !animationName.equals(name)) {
                        AbstractFadeModifier fadeModifier = AbstractFadeModifier.standardFadeIn(8, Ease.INOUTSINE);
                        modifierLayer.replaceAnimationWithFade(fadeModifier, new KeyframeAnimationPlayer(keyframeAnimation));
                     }
                  } else {
                     AbstractFadeModifier fadeModifier = AbstractFadeModifier.standardFadeIn(8, Ease.INOUTSINE);
                     modifierLayer.replaceAnimationWithFade(fadeModifier, new KeyframeAnimationPlayer(keyframeAnimation));
                  }
               }
            });
         }
      }
   }

   public static void playOnceAnimation(AbstractClientPlayer player, GunDisplayInstance display, ResourceLocation dataId, String animationName) {
      ResourceLocation animator3rd = display.getPlayerAnimator3rd();
      if (animator3rd != null) {
         if (PlayerAnimatorAssetManager.get().containsKey(animator3rd)) {
            PlayerAnimatorAssetManager.get().getAnimations(animator3rd, animationName).ifPresent(keyframeAnimation -> {
               PlayerAssociatedAnimationData associatedData = PlayerAnimationAccess.getPlayerAssociatedData(player);
               ModifierLayer<IAnimation> modifierLayer = (ModifierLayer<IAnimation>)associatedData.get(dataId);
               if (modifierLayer != null) {
                  IAnimation animation = modifierLayer.getAnimation();
                  if (animation == null || !animation.isActive()) {
                     AbstractFadeModifier fadeModifier = AbstractFadeModifier.standardFadeIn(8, Ease.INOUTSINE);
                     modifierLayer.replaceAnimationWithFade(fadeModifier, new KeyframeAnimationPlayer(keyframeAnimation));
                  }
               }
            });
         }
      }
   }

   public static void stopAllAnimation(AbstractClientPlayer player) {
      stopAllAnimation(player, 8);
   }

   public static void stopAllAnimation(AbstractClientPlayer player, int fadeTime) {
      stopAnimation(player, PlayerAnimatorCompat.LOWER_ANIMATION, fadeTime);
      stopAnimation(player, PlayerAnimatorCompat.LOOP_UPPER_ANIMATION, fadeTime);
      stopAnimation(player, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, fadeTime);
      stopAnimation(player, PlayerAnimatorCompat.ROTATION_ANIMATION, fadeTime);
   }

   private static void stopAnimation(AbstractClientPlayer player, ResourceLocation dataId, int fadeTime) {
      PlayerAssociatedAnimationData associatedData = PlayerAnimationAccess.getPlayerAssociatedData(player);
      ModifierLayer<IAnimation> modifierLayer = (ModifierLayer<IAnimation>)associatedData.get(dataId);
      if (modifierLayer != null) {
         if (fadeTime <= 0) {
            if (modifierLayer instanceof PlayerAnimationLayer layer) {
               layer.clearAnimation();
            } else {
               modifierLayer.setAnimation(null);
            }
         } else {
            if (modifierLayer.getAnimation() != null) {
               AbstractFadeModifier fadeModifier = AbstractFadeModifier.standardFadeIn(fadeTime, Ease.INOUTSINE);
               modifierLayer.replaceAnimationWithFade(fadeModifier, null);
            }
         }
      }
   }

   private static boolean isPlayerLie(AbstractClientPlayer player) {
      return !player.isSwimming() && player.getPose() == Pose.SWIMMING;
   }

   @SubscribeEvent
   public void onFire(GunShootEvent event) {
      if (!event.getLogicalSide().isServer()) {
         if (event.getShooter() instanceof AbstractClientPlayer player) {
            ItemStack gunItemStack = event.getGunItemStack();
            IGun iGun = IGun.getIGunOrNull(gunItemStack);
            if (iGun != null) {
               TimelessAPI.getGunDisplay(gunItemStack).ifPresent(index -> {
                  IGunOperator operator = IGunOperator.fromLivingEntity(player);
                  float aimingProgress = operator.getSynAimingProgress();
                  if (aimingProgress <= 0.0F) {
                     if (isPlayerLie(player)) {
                        playOnceAnimation(player, index, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, "lie_normal_fire");
                     } else {
                        playOnceAnimation(player, index, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, "normal_fire_upper");
                     }
                  } else if (isPlayerLie(player)) {
                     playOnceAnimation(player, index, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, "lie_aim_fire");
                  } else {
                     playOnceAnimation(player, index, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, "aim_fire_upper");
                  }
               });
            }
         }
      }
   }

   @SubscribeEvent
   public void onReload(GunReloadEvent event) {
      if (!event.getLogicalSide().isServer()) {
         if (event.getEntity() instanceof AbstractClientPlayer player) {
            ItemStack gunItemStack = event.getGunItemStack();
            IGun iGun = IGun.getIGunOrNull(gunItemStack);
            if (iGun != null) {
               TimelessAPI.getGunDisplay(gunItemStack).ifPresent(index -> {
                  if (isPlayerLie(player)) {
                     playOnceAnimation(player, index, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, "lie_reload");
                  } else {
                     playOnceAnimation(player, index, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, "reload_upper");
                  }
               });
            }
         }
      }
   }

   @SubscribeEvent
   public void onMelee(GunMeleeEvent event) {
      if (!event.getLogicalSide().isServer()) {
         LivingEntity shooter = event.getShooter();
         if (shooter instanceof AbstractClientPlayer player) {
            ItemStack gunItemStack = event.getGunItemStack();
            IGun iGun = IGun.getIGunOrNull(gunItemStack);
            if (iGun != null) {
               int randomIndex = shooter.getRandom().nextInt(3);

               String animationName = switch (randomIndex) {
                  case 0 -> "melee_upper";
                  case 1 -> "melee_2_upper";
                  default -> "melee_3_upper";
               };
               TimelessAPI.getGunDisplay(gunItemStack)
                  .ifPresent(index -> playOnceAnimation(player, index, PlayerAnimatorCompat.ONCE_UPPER_ANIMATION, animationName));
            }
         }
      }
   }

   @SubscribeEvent
   public void onDraw(GunDrawEvent event) {
      if (!event.getLogicalSide().isServer()) {
         if (event.getEntity() instanceof AbstractClientPlayer player) {
            ItemStack currentGunItem = event.getCurrentGunItem();
            ItemStack previousGunItem = event.getPreviousGunItem();
            LAST_UPDATE_TICK.remove(player);
            if (currentGunItem.getItem() instanceof IGun || previousGunItem.getItem() instanceof IGun) {
               stopAllAnimation(player);
            }
         }
      }
   }
}
