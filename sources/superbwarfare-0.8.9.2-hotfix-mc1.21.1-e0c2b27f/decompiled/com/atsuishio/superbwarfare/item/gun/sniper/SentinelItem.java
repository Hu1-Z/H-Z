package com.atsuishio.superbwarfare.item.gun.sniper;

import com.atsuishio.superbwarfare.client.renderer.gun.SentinelItemRenderer;
import com.atsuishio.superbwarfare.client.tooltip.component.SentinelImageComponent;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class SentinelItem extends GunGeoItem {
   public SentinelItem() {
      super(new Properties().rarity(Rarity.EPIC));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return SentinelItemRenderer::new;
   }

   private PlayState fireAnimPredicate(AnimationState<SentinelItem> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.sentinel.idle"));
         } else {
            GunData data = GunData.from(stack);
            if (data.bolt.actionTimer.get() > 0) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.sentinel.shift"));
            } else if (data.reload.empty()) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.sentinel.reload_empty"));
            } else if (data.reload.normal()) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.sentinel.reload_normal"));
            } else {
               return data.charging()
                  ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.sentinel.charge"))
                  : event.setAndContinue(RawAnimation.begin().thenLoop("animation.sentinel.idle"));
            }
         }
      }
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      AnimationController<SentinelItem> fireAnimController = new AnimationController(this, "fireAnimController", 1, this::fireAnimPredicate);
      data.add(fireAnimController);
   }

   @Override
   public double getCustomDamage(GunData data) {
      ItemStack stack = data.stack;
      IEnergyStorage cap = (IEnergyStorage)stack.getCapability(EnergyStorage.ITEM);
      return cap != null && cap.getEnergyStored() > 0 ? 0.2857142857142857 * data.getDefault().damage : 0.0;
   }

   @Override
   public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, level, entity, slot, selected);
      IEnergyStorage cap = (IEnergyStorage)stack.getCapability(EnergyStorage.ITEM);
      if (cap != null && cap.getEnergyStored() > 0) {
         cap.extractEnergy(1, false);
      }
   }

   @NotNull
   @Override
   public Optional<TooltipComponent> getTooltipImage(@NotNull ItemStack pStack) {
      return Optional.of(new SentinelImageComponent(pStack));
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
   public void afterShoot(@NotNull ShootParameters parameters) {
      super.afterShoot(parameters);
      GunData data = parameters.data;
      IEnergyStorage cap = (IEnergyStorage)data.stack.getCapability(EnergyStorage.ITEM);
      if (cap != null) {
         cap.extractEnergy(3000, false);
      }
   }

   @Override
   public void playFireSounds(GunData data, Entity shooter, boolean zoom) {
      IEnergyStorage cap = (IEnergyStorage)data.stack.getCapability(EnergyStorage.ITEM);
      if (cap != null && cap.getEnergyStored() > 0) {
         float soundRadius = data.get(GunProp.SOUND_RADIUS).floatValue();
         shooter.playSound((SoundEvent)ModSounds.SENTINEL_CHARGE_FAR.get(), soundRadius * 0.7F, 1.0F);
         shooter.playSound((SoundEvent)ModSounds.SENTINEL_CHARGE_FIRE_3P.get(), soundRadius * 0.4F, 1.0F);
         shooter.playSound((SoundEvent)ModSounds.SENTINEL_CHARGE_VERYFAR.get(), soundRadius, 1.0F);
      } else {
         super.playFireSounds(data, shooter, zoom);
      }
   }
}
