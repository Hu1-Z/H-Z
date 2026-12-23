package com.atsuishio.superbwarfare.item.gun.rifle;

import com.atsuishio.superbwarfare.client.renderer.gun.Qbz191ItemRenderer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.tools.GunsTool;
import com.atsuishio.superbwarfare.tools.NBTTool;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class Qbz191Item extends GunGeoItem {
   public Qbz191Item() {
      super(new Properties().rarity(Rarity.EPIC));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return Qbz191ItemRenderer::new;
   }

   private PlayState idlePredicate(AnimationState<Qbz191Item> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      }

      ItemStack stack = player.getMainHandItem();
      if (!(stack.getItem() instanceof GunItem)) {
         return PlayState.STOP;
      }

      if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.qbz_191.idle"));
      }

      GunData data = GunData.from(stack);
      boolean drum = data.attachment.get(AttachmentType.MAGAZINE) == 2;
      boolean grip = data.attachment.get(AttachmentType.GRIP) == 1;
      if (data.reload.empty()) {
         if (drum) {
            return grip
               ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.qbz_191.reload_empty_drum_grip"))
               : event.setAndContinue(RawAnimation.begin().thenPlay("animation.qbz_191.reload_empty_drum"));
         } else {
            return grip
               ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.qbz_191.reload_empty_grip"))
               : event.setAndContinue(RawAnimation.begin().thenPlay("animation.qbz_191.reload_empty"));
         }
      } else if (data.reload.normal()) {
         if (drum) {
            return grip
               ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.qbz_191.reload_normal_drum_grip"))
               : event.setAndContinue(RawAnimation.begin().thenPlay("animation.qbz_191.reload_normal_drum"));
         } else {
            return grip
               ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.qbz_191.reload_normal_grip"))
               : event.setAndContinue(RawAnimation.begin().thenPlay("animation.qbz_191.reload_normal"));
         }
      } else {
         return grip
            ? event.setAndContinue(RawAnimation.begin().thenLoop("animation.qbz_191.idle_grip"))
            : event.setAndContinue(RawAnimation.begin().thenLoop("animation.qbz_191.idle"));
      }
   }

   private PlayState editPredicate(AnimationState<Qbz191Item> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.qbz_191.idle"));
         } else {
            return ClientEventHandler.isEditing
               ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.qbz_191.edit"))
               : event.setAndContinue(RawAnimation.begin().thenLoop("animation.qbz_191.idle"));
         }
      }
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      AnimationController<Qbz191Item> idleController = new AnimationController(this, "idleController", 3, this::idlePredicate);
      data.add(idleController);
      AnimationController<Qbz191Item> editController = new AnimationController(this, "editController", 1, this::editPredicate);
      data.add(editController);
   }

   @ParametersAreNonnullByDefault
   @Override
   public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, world, entity, slot, selected);
      GunData data = GunData.from(stack);
      int magType = data.attachment.get(AttachmentType.MAGAZINE);
      if (magType == 1) {
         CompoundTag tag = data.attachment();
         tag.putInt("Magazine", 2);
      }

      int gripType = data.attachment.get(AttachmentType.GRIP);
      if (gripType == 3) {
         CompoundTag tag = data.attachment();
         tag.putInt("Grip", 0);
      }
   }

   @Override
   public int[] getValidMagazines() {
      return new int[]{0, 2};
   }

   @Override
   public int[] getValidGrips() {
      return new int[]{0, 1, 2};
   }

   @Override
   public int getCustomMagazine(GunData data) {
      int magType = data.attachment.get(AttachmentType.MAGAZINE);
      return magType == 2 ? 45 : 0;
   }

   @Override
   public double getCustomZoom(GunData data) {
      int scopeType = data.attachment.get(AttachmentType.SCOPE);

      return switch (scopeType) {
         case 2 -> 1.75;
         case 3 -> GunsTool.getGunDoubleTag(NBTTool.getTag(data.stack), "CustomZoom");
         default -> 0.0;
      };
   }

   @Override
   public boolean canAdjustZoom(GunData data) {
      return data.attachment.get(AttachmentType.SCOPE) == 3;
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
   public boolean hasBipod(GunData data) {
      return data.attachment.get(AttachmentType.GRIP) == 1;
   }

   @Override
   public void whenNoAmmo(GunData data) {
      data.holdOpen.set(true);
   }

   @Override
   public void addReloadTimeBehavior(Map<Integer, Consumer<GunData>> behaviors) {
      super.addReloadTimeBehavior(behaviors);
      behaviors.put(14, data -> data.holdOpen.set(false));
   }

   @Override
   public boolean canEditAttachments(GunData data) {
      return true;
   }
}
