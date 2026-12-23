package com.atsuishio.superbwarfare.item.gun.shotgun;

import com.atsuishio.superbwarfare.client.renderer.gun.M870ItemRenderer;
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
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class M870Item extends GunGeoItem {
   public M870Item() {
      super(new Properties().rarity(Rarity.RARE));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return M870ItemRenderer::new;
   }

   private PlayState fireAnimPredicate(AnimationState<M870Item> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.m_870.idle"));
         } else {
            GunData data = GunData.from(stack);
            if (data.bolt.actionTimer.get() > 0) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.m_870.shift"));
            } else if (data.reload.stage() == 1 && data.reload.prepareLoadTimer.get() > 0) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.m_870.preparealt"));
            } else if (data.reload.stage() == 1 && data.reload.prepareTimer.get() > 0) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.m_870.prepare"));
            } else if (data.loadIndex.get() == 0 && data.reload.stage() == 2) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.m_870.iterativeload"));
            } else if (data.loadIndex.get() == 1 && data.reload.stage() == 2) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.m_870.iterativeload2"));
            } else {
               return data.reload.stage() == 3
                  ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.m_870.finish"))
                  : event.setAndContinue(RawAnimation.begin().thenLoop("animation.m_870.idle"));
            }
         }
      }
   }

   private PlayState editPredicate(AnimationState<M870Item> event) {
      if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.m_870.idle"));
      } else {
         return ClientEventHandler.isEditing
            ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.m_870.edit"))
            : event.setAndContinue(RawAnimation.begin().thenLoop("animation.m_870.idle"));
      }
   }

   private PlayState meleePredicate(AnimationState<M870Item> event) {
      if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.m_870.idle"));
      } else {
         return ClientEventHandler.gunMelee > 0
            ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.m_870.hit"))
            : event.setAndContinue(RawAnimation.begin().thenLoop("animation.m_870.idle"));
      }
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      AnimationController<M870Item> fireAnimController = new AnimationController(this, "fireAnimController", 1, this::fireAnimPredicate);
      data.add(fireAnimController);
      AnimationController<M870Item> meleeController = new AnimationController(this, "meleeController", 0, this::meleePredicate);
      data.add(meleeController);
      AnimationController<M870Item> editController = new AnimationController(this, "editController", 1, this::editPredicate);
      data.add(editController);
   }

   @Override
   public int @NotNull [] getValidScopes() {
      return new int[]{0, 1};
   }

   @Override
   public int @NotNull [] getValidBarrels() {
      return new int[]{0, 2};
   }

   @Override
   public int[] getValidGrips() {
      return new int[]{0, 1};
   }

   @Override
   public int getCustomBoltActionTime(@NotNull GunData data) {
      int gripType = data.attachment.get(AttachmentType.GRIP);
      return gripType == 1 ? -2 : super.getCustomBoltActionTime(data);
   }

   @Override
   public boolean hasCustomBarrel(@NotNull GunData data) {
      return true;
   }

   @Override
   public boolean hasCustomScope(@NotNull GunData data) {
      return true;
   }

   @Override
   public boolean hasCustomGrip(GunData data) {
      return true;
   }

   @Override
   public boolean canEditAttachments(@NotNull GunData data) {
      return true;
   }
}
