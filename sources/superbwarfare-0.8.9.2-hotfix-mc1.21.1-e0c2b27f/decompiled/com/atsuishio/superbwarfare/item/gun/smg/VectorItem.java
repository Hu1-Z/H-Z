package com.atsuishio.superbwarfare.item.gun.smg;

import com.atsuishio.superbwarfare.client.renderer.gun.VectorItemRenderer;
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

public class VectorItem extends GunGeoItem {
   public VectorItem() {
      super(new Properties().rarity(Rarity.EPIC));
   }

   private PlayState idlePredicate(AnimationState<VectorItem> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.vector.idle"));
         } else {
            GunData data = GunData.from(stack);
            boolean drum = data.attachment.get(AttachmentType.MAGAZINE) == 2;
            if (data.reload.empty()) {
               return drum
                  ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.vector.reload_empty_drum"))
                  : event.setAndContinue(RawAnimation.begin().thenPlay("animation.vector.reload_empty"));
            } else if (data.reload.normal()) {
               return drum
                  ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.vector.reload_normal_drum"))
                  : event.setAndContinue(RawAnimation.begin().thenPlay("animation.vector.reload_normal"));
            } else {
               return event.setAndContinue(RawAnimation.begin().thenLoop("animation.vector.idle"));
            }
         }
      }
   }

   private PlayState editPredicate(AnimationState<VectorItem> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.vector.idle"));
         } else {
            return ClientEventHandler.isEditing
               ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.vector.edit"))
               : event.setAndContinue(RawAnimation.begin().thenLoop("animation.vector.idle"));
         }
      }
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      AnimationController<VectorItem> idleController = new AnimationController(this, "idleController", 2, this::idlePredicate);
      data.add(idleController);
      AnimationController<VectorItem> editController = new AnimationController(this, "editController", 1, this::editPredicate);
      data.add(editController);
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return VectorItemRenderer::new;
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
      return scopeType == 2 ? 0.75 : 0.0;
   }

   @Override
   public int getCustomMagazine(GunData data) {
      int magType = data.attachment.get(AttachmentType.MAGAZINE);

      return switch (magType) {
         case 1 -> 20;
         case 2 -> 57;
         default -> 0;
      };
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
