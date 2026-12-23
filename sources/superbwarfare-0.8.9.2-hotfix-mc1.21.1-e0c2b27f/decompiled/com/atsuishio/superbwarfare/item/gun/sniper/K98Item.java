package com.atsuishio.superbwarfare.item.gun.sniper;

import com.atsuishio.superbwarfare.client.GunRendererBuilder;
import com.atsuishio.superbwarfare.client.model.item.K98ItemModel;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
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

public class K98Item extends GunGeoItem {
   public K98Item() {
      super(new Properties().rarity(Rarity.RARE));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return GunRendererBuilder.simple(K98ItemModel::new);
   }

   private PlayState fireAnimPredicate(AnimationState<K98Item> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.k_98.idle"));
         } else {
            GunData data = GunData.from(stack);
            if (data.bolt.actionTimer.get() > 0) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.k_98.shift"));
            } else if (data.reload.empty()) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.k_98.reload_empty"));
            } else if (data.reload.stage() == 1 && data.reload.prepareTimer.get() > 0) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.k_98.prepare"));
            } else if (data.loadIndex.get() == 0 && data.reload.stage() == 2) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.k_98.iterativeload"));
            } else if (data.loadIndex.get() == 1 && data.reload.stage() == 2) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.k_98.iterativeload2"));
            } else {
               return data.reload.stage() == 3
                  ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.k_98.finish"))
                  : event.setAndContinue(RawAnimation.begin().thenLoop("animation.k_98.idle"));
            }
         }
      }
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      AnimationController<K98Item> fireAnimController = new AnimationController(this, "fireAnimController", 1, this::fireAnimPredicate);
      data.add(fireAnimController);
   }
}
