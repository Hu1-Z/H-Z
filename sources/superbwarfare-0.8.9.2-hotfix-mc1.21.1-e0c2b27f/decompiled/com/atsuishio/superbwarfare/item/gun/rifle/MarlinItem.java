package com.atsuishio.superbwarfare.item.gun.rifle;

import com.atsuishio.superbwarfare.client.GunRendererBuilder;
import com.atsuishio.superbwarfare.client.model.item.MarlinItemModel;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import java.util.Map;
import java.util.function.Consumer;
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

public class MarlinItem extends GunGeoItem {
   public MarlinItem() {
      super(new Properties().rarity(Rarity.COMMON));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return GunRendererBuilder.simple(MarlinItemModel::new);
   }

   private PlayState fireAnimPredicate(AnimationState<MarlinItem> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.marlin.idle"));
         } else {
            GunData data = GunData.from(stack);
            if (data.bolt.actionTimer.get() > 0) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.marlin.shift"));
            } else if (data.reload.stage() == 1 && data.reload.prepareTimer.get() > 0) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.marlin.prepare"));
            } else if (data.loadIndex.get() == 0 && data.reload.stage() == 2) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.marlin.iterativeload"));
            } else if (data.loadIndex.get() == 1 && data.reload.stage() == 2) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.marlin.iterativeload2"));
            } else {
               return data.reload.stage() == 3
                  ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.marlin.finish"))
                  : event.setAndContinue(RawAnimation.begin().thenLoop("animation.marlin.idle"));
            }
         }
      }
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      AnimationController<MarlinItem> fireAnimController = new AnimationController(this, "fireAnimController", 1, this::fireAnimPredicate);
      data.add(fireAnimController);
   }

   @Override
   public void whenNoAmmo(GunData data) {
      data.closeStrike.set(true);
   }

   @Override
   public void addBoltTimeBehavior(Map<Integer, Consumer<GunData>> behaviors) {
      super.addBoltTimeBehavior(behaviors);
      behaviors.put(7, data -> data.closeStrike.set(false));
   }
}
