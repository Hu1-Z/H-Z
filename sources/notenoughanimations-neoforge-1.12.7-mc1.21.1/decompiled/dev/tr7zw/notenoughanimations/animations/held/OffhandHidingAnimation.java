package dev.tr7zw.notenoughanimations.animations.held;

import dev.tr7zw.notenoughanimations.api.HeldAnimation;
import dev.tr7zw.notenoughanimations.util.AnimationUtil;
import dev.tr7zw.notenoughanimations.versionless.NEABaseMod;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShieldItem;

public class OffhandHidingAnimation implements HeldAnimation {
   private Set<Item> hideItemsForTheseBows = new HashSet<>();

   @Override
   public void onLoad() {
      this.hideItemsForTheseBows.clear();
      this.hideItemsForTheseBows.addAll(AnimationUtil.parseItemList(NEABaseMod.config.hideItemsForTheseBows));
   }

   @Override
   public boolean applyAnimation(HeldAnimation.HeldAnimationData data) {
      if (NEABaseMod.config.enableOffhandHiding
         && data.getEntity() instanceof AbstractClientPlayer player
         && !(player.getMainHandItem().getItem() instanceof ShieldItem)
         && !AnimationUtil.hasUsePriority(player.getMainHandItem())) {
         boolean mainHandProjectileWeapon = player.getMainHandItem().getItem() instanceof ProjectileWeaponItem;
         boolean offHandProjectileWeapon = player.getOffhandItem().getItem() instanceof ProjectileWeaponItem;
         if (!mainHandProjectileWeapon) {
            mainHandProjectileWeapon = this.hideItemsForTheseBows.contains(player.getMainHandItem().getItem());
         }

         if (!offHandProjectileWeapon) {
            offHandProjectileWeapon = this.hideItemsForTheseBows.contains(player.getOffhandItem().getItem());
         }

         boolean projectileWeaponEquipped = mainHandProjectileWeapon || offHandProjectileWeapon;
         boolean mainHandCharged = AnimationUtil.isChargedCrossbow(player.getMainHandItem());
         boolean offHandCharged = AnimationUtil.isChargedCrossbow(player.getOffhandItem());
         boolean isUsingItem = player.isUsingItem();
         if (!mainHandCharged && isUsingItem) {
            mainHandCharged = (float)(player.getMainHandItem().getUseDuration(player) - player.getUseItemRemainingTicks())
                  / CrossbowItem.getChargeDuration(player.getMainHandItem(), player)
               >= 1.0F;
         }

         if (!offHandCharged && isUsingItem) {
            offHandCharged = (float)(player.getOffhandItem().getUseDuration(player) - player.getUseItemRemainingTicks())
                  / CrossbowItem.getChargeDuration(player.getOffhandItem(), player)
               >= 1.0F;
         }

         ArmPose mainHandPose = AnimationUtil.getArmPose(player, InteractionHand.MAIN_HAND);
         ArmPose offHandPose = AnimationUtil.getArmPose(player, InteractionHand.OFF_HAND);
         if (!AnimationUtil.isUsingBothHands(mainHandPose)
            && !AnimationUtil.isUsingBothHands(offHandPose)
            && (!projectileWeaponEquipped || !mainHandCharged && !offHandCharged && !isUsingItem)) {
            return false;
         }

         if (mainHandPose.isTwoHanded()) {
            offHandPose = player.getOffhandItem().isEmpty() ? ArmPose.EMPTY : ArmPose.ITEM;
         }

         HumanoidArm mainArm = HumanoidArm.RIGHT;
         HumanoidArm offArm = HumanoidArm.LEFT;
         if (player.getMainArm() == HumanoidArm.LEFT) {
            mainArm = HumanoidArm.LEFT;
            offArm = HumanoidArm.RIGHT;
         }

         HumanoidArm arm = data.getArm();
         if (arm == mainArm && AnimationUtil.isUsingBothHands(offHandPose)) {
            return true;
         }

         if (arm == offArm && AnimationUtil.isUsingBothHands(mainHandPose)) {
            return true;
         }

         if (projectileWeaponEquipped
            && (mainHandCharged || offHandCharged || isUsingItem)
            && (!mainHandCharged && !offHandCharged || !isUsingItem)
            && !AnimationUtil.isUsingBothHands(mainHandPose)
            && !AnimationUtil.isUsingBothHands(offHandPose)) {
            if (arm == mainArm && offHandProjectileWeapon && !mainHandProjectileWeapon) {
               return true;
            }

            if (arm == offArm && mainHandProjectileWeapon) {
               return true;
            }
         }
      }

      return false;
   }
}
