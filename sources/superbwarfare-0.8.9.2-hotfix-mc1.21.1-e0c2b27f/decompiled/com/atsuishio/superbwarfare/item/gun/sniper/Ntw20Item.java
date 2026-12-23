package com.atsuishio.superbwarfare.item.gun.sniper;

import com.atsuishio.superbwarfare.client.renderer.gun.Ntw20Renderer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModRarities;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.tools.GunsTool;
import com.atsuishio.superbwarfare.tools.NBTTool;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class Ntw20Item extends GunGeoItem {
   public Ntw20Item() {
      super(new Properties().rarity(ModRarities.LEGENDARY));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return Ntw20Renderer::new;
   }

   private PlayState fireAnimPredicate(AnimationState<Ntw20Item> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.ntw_20.idle"));
         } else {
            GunData data = GunData.from(stack);
            if (data.bolt.actionTimer.get() > 0) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.ntw_20.shift"));
            } else if (data.reload.empty()) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.ntw_20.reload_empty"));
            } else {
               return data.reload.normal()
                  ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.ntw_20.reload_normal"))
                  : event.setAndContinue(RawAnimation.begin().thenLoop("animation.ntw_20.idle"));
            }
         }
      }
   }

   private PlayState editPredicate(AnimationState<Ntw20Item> event) {
      if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.ntw_20.idle"));
      } else {
         return ClientEventHandler.isEditing
            ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.ntw_20.edit"))
            : event.setAndContinue(RawAnimation.begin().thenLoop("animation.ntw_20.idle"));
      }
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      AnimationController<Ntw20Item> fireAnimController = new AnimationController(this, "fireAnimController", 0, this::fireAnimPredicate);
      data.add(fireAnimController);
      AnimationController<Ntw20Item> editController = new AnimationController(this, "editController", 1, this::editPredicate);
      data.add(editController);
   }

   @Override
   public boolean canAdjustZoom(GunData data) {
      return data.attachment.get(AttachmentType.SCOPE) == 3;
   }

   @Override
   public double getCustomZoom(GunData data) {
      int scopeType = data.attachment.get(AttachmentType.SCOPE);

      return switch (scopeType) {
         case 2 -> 2.25;
         case 3 -> GunsTool.getGunDoubleTag(NBTTool.getTag(data.stack), "CustomZoom");
         default -> 0.0;
      };
   }

   @Override
   public int getCustomMagazine(GunData data) {
      return switch (data.attachment.get(AttachmentType.MAGAZINE)) {
         case 1 -> 3;
         case 2 -> 6;
         default -> 0;
      };
   }

   @Override
   public boolean isOpenBolt(@NotNull GunData data) {
      return true;
   }

   @Override
   public boolean hasBulletInBarrel(@NotNull GunData data) {
      return true;
   }

   @Override
   public boolean hasCustomMagazine(@NotNull GunData data) {
      return true;
   }

   @Override
   public boolean hasCustomScope(@NotNull GunData data) {
      return true;
   }

   @Override
   public boolean hasBipod(@NotNull GunData data) {
      return true;
   }

   @Override
   public boolean canEditAttachments(@NotNull GunData data) {
      return true;
   }
}
