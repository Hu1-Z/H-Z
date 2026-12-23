package com.atsuishio.superbwarfare.item.gun.machinegun;

import com.atsuishio.superbwarfare.client.GunRendererBuilder;
import com.atsuishio.superbwarfare.client.model.item.M2HBItemModel;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModEnumExtensions;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class M2HBItem extends GunGeoItem {
   public M2HBItem() {
      super(new Properties().rarity(Rarity.RARE));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return GunRendererBuilder.simple(M2HBItemModel::new);
   }

   @Override
   public ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack stack) {
      return !stack.isEmpty() && entityLiving.getUsedItemHand() == hand ? ModEnumExtensions.Client.getM2Pose() : ArmPose.EMPTY;
   }

   private PlayState fireAnimPredicate(AnimationState<M2HBItem> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.m_2_hb.idle"));
         } else {
            return ClientEventHandler.firePosTimer > 0.0 && ClientEventHandler.firePosTimer < 0.45
               ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.m_2_hb.fire"))
               : event.setAndContinue(RawAnimation.begin().thenLoop("animation.m_2_hb.idle"));
         }
      }
   }

   private PlayState idlePredicate(AnimationState<M2HBItem> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.m_2_hb.idle"));
         } else if (GunData.from(stack).reload.empty()) {
            return event.setAndContinue(RawAnimation.begin().thenPlay("animation.m_2_hb.reload_empty"));
         } else {
            return GunData.from(stack).reload.normal()
               ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.m_2_hb.reload_normal"))
               : event.setAndContinue(RawAnimation.begin().thenLoop("animation.m_2_hb.idle"));
         }
      }
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      AnimationController<M2HBItem> fireAnimController = new AnimationController(this, "fireAnimController", 0, this::fireAnimPredicate);
      data.add(fireAnimController);
      AnimationController<M2HBItem> idleController = new AnimationController(this, "idleController", 4, this::idlePredicate);
      data.add(idleController);
   }

   @Override
   public boolean isOpenBolt(GunData data) {
      return true;
   }

   @Override
   public boolean hasBulletInBarrel(GunData data) {
      return true;
   }

   @Override
   public int hideBulletChainBelowShots() {
      return 5;
   }

   @Override
   public void addReloadTimeBehavior(Map<Integer, Consumer<GunData>> behaviors) {
      super.addReloadTimeBehavior(behaviors);
      behaviors.put(70, data -> data.hideBulletChain.reset());
   }
}
