package com.atsuishio.superbwarfare.item.gun.smg;

import com.atsuishio.superbwarfare.client.renderer.gun.Mp5ItemRenderer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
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

public class Mp5Item extends GunGeoItem {
   public Mp5Item() {
      super(new Properties().rarity(Rarity.RARE));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return Mp5ItemRenderer::new;
   }

   private PlayState idlePredicate(AnimationState<Mp5Item> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.mp5.idle"));
         } else {
            GunData data = GunData.from(stack);
            boolean drum = data.attachment.get(AttachmentType.MAGAZINE) == 2;
            if (data.reload.empty()) {
               return drum
                  ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.mp5.reload_empty_drum"))
                  : event.setAndContinue(RawAnimation.begin().thenPlay("animation.mp5.reload_empty"));
            } else if (data.reload.normal()) {
               return drum
                  ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.mp5.reload_normal_drum"))
                  : event.setAndContinue(RawAnimation.begin().thenPlay("animation.mp5.reload_normal"));
            } else {
               return event.setAndContinue(RawAnimation.begin().thenLoop("animation.mp5.idle"));
            }
         }
      }
   }

   private PlayState editPredicate(AnimationState<Mp5Item> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.mp5.idle"));
         } else {
            return ClientEventHandler.isEditing
               ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.mp5.edit"))
               : event.setAndContinue(RawAnimation.begin().thenLoop("animation.mp5.idle"));
         }
      }
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      AnimationController<Mp5Item> idleController = new AnimationController(this, "idleController", 2, this::idlePredicate);
      data.add(idleController);
      AnimationController<Mp5Item> editController = new AnimationController(this, "editController", 1, this::editPredicate);
      data.add(editController);
   }

   @Override
   public int[] getValidMagazines() {
      return new int[]{0, 2};
   }

   @Override
   public int[] getValidScopes() {
      return new int[]{0, 1, 2};
   }

   @Override
   public int[] getValidGrips() {
      return new int[]{0, 1, 2};
   }

   @Override
   public double getCustomZoom(GunData data) {
      int scopeType = data.attachment.get(AttachmentType.SCOPE);
      return scopeType == 2 ? 2.75 : 0.0;
   }

   @Override
   public int getCustomMagazine(GunData data) {
      int magType = data.attachment.get(AttachmentType.MAGAZINE);
      return magType == 2 ? 20 : 0;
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
   public boolean hasCustomBarrel(GunData data) {
      return true;
   }

   @Override
   public boolean hasCustomGrip(GunData data) {
      return true;
   }

   @Override
   public boolean hasCustomMagazine(GunData data) {
      return true;
   }

   @Override
   public boolean hasCustomScope(GunData data) {
      return true;
   }

   @Override
   public boolean hasCustomStock(GunData data) {
      return true;
   }

   @Override
   public boolean canEditAttachments(GunData data) {
      return true;
   }
}
