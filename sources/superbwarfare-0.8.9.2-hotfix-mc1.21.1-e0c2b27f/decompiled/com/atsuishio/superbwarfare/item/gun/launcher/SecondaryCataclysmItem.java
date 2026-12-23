package com.atsuishio.superbwarfare.item.gun.launcher;

import com.atsuishio.superbwarfare.client.GunRendererBuilder;
import com.atsuishio.superbwarfare.client.TooltipTool;
import com.atsuishio.superbwarfare.client.model.item.SecondaryCataclysmItemModel;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModRarities;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.phys.Vec3;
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

public class SecondaryCataclysmItem extends GunGeoItem {
   public SecondaryCataclysmItem() {
      super(new Properties().fireResistant().rarity(ModRarities.VIRTUAL));
   }

   @ParametersAreNonnullByDefault
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      tooltipComponents.add(Component.empty());
      tooltipComponents.add(Component.translatable("des.superbwarfare.secondary_cataclysm_1").withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC));
      TooltipTool.addHideText(tooltipComponents, Component.empty());
      TooltipTool.addHideText(tooltipComponents, Component.translatable("des.superbwarfare.trachelium_3").withStyle(ChatFormatting.WHITE));
      TooltipTool.addHideText(tooltipComponents, Component.translatable("des.superbwarfare.secondary_cataclysm_2").withStyle(Style.EMPTY.withColor(6863350)));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return GunRendererBuilder.simple(SecondaryCataclysmItemModel::new);
   }

   private PlayState reloadAnimPredicate(AnimationState<SecondaryCataclysmItem> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.secondary_cataclysm.idle"));
         } else {
            GunData data = GunData.from(stack);
            if (data.reload.stage() == 1 && data.reload.prepareLoadTimer.get() > 0) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.secondary_cataclysm.prepare"));
            } else if (data.loadIndex.get() == 0 && data.reload.stage() == 2) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.secondary_cataclysm.iterativeload"));
            } else if (data.loadIndex.get() == 1 && data.reload.stage() == 2) {
               return event.setAndContinue(RawAnimation.begin().thenPlay("animation.secondary_cataclysm.iterativeload2"));
            } else {
               return data.reload.stage() == 3
                  ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.secondary_cataclysm.finish"))
                  : event.setAndContinue(RawAnimation.begin().thenLoop("animation.secondary_cataclysm.idle"));
            }
         }
      }
   }

   private PlayState meleePredicate(AnimationState<SecondaryCataclysmItem> event) {
      if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.secondary_cataclysm.idle"));
      } else {
         return ClientEventHandler.gunMelee > 0
            ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.secondary_cataclysm.hit"))
            : event.setAndContinue(RawAnimation.begin().thenLoop("animation.secondary_cataclysm.idle"));
      }
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      AnimationController<SecondaryCataclysmItem> reloadAnimController = new AnimationController(this, "reloadAnimController", 1, this::reloadAnimPredicate);
      data.add(reloadAnimController);
      AnimationController<SecondaryCataclysmItem> meleeController = new AnimationController(this, "meleeController", 0, this::meleePredicate);
      data.add(meleeController);
   }

   @Override
   public double getCustomDamage(GunData data) {
      ItemStack stack = data.stack;
      IEnergyStorage cap = (IEnergyStorage)stack.getCapability(EnergyStorage.ITEM);
      return cap != null && cap.getEnergyStored() > 0 ? 2.5 * data.getDefault().damage : 0.0;
   }

   @Override
   public boolean shootBullet(@NotNull ShootParameters parameters) {
      GunData data = parameters.data;
      ServerLevel level = parameters.level;
      Vec3 shootPosition = parameters.shootPosition;
      Vec3 shootDirection = parameters.shootDirection;
      boolean zoom = parameters.zoom;
      ItemStack stack = data.stack;
      IEnergyStorage stackCap = (IEnergyStorage)stack.getCapability(EnergyStorage.ITEM);
      boolean hasEnoughEnergy = stackCap != null && stackCap.getEnergyStored() >= 3000;
      boolean isChargedFire = hasEnoughEnergy;
      if (!super.shootBullet(parameters)) {
         return false;
      }

      ParticleTool.sendParticle(
         level,
         ParticleTypes.CLOUD,
         shootPosition.x + 1.8 * shootDirection.x,
         shootPosition.y - 0.35 + 1.8 * shootDirection.y,
         shootPosition.z + 1.8 * shootDirection.z,
         4,
         0.1,
         0.1,
         0.1,
         0.002,
         true
      );
      if (isChargedFire) {
         IEnergyStorage itemCap = (IEnergyStorage)stack.getCapability(EnergyStorage.ITEM);
         if (itemCap != null) {
            itemCap.extractEnergy(3000, false);
         }
      }

      return true;
   }

   @Override
   public void playFireSounds(GunData data, Entity shooter, boolean zoom) {
      IEnergyStorage cap = (IEnergyStorage)data.stack.getCapability(EnergyStorage.ITEM);
      if (cap != null && cap.getEnergyStored() > 3000) {
         float soundRadius = data.get(GunProp.SOUND_RADIUS).floatValue();
         shooter.playSound((SoundEvent)ModSounds.SECONDARY_CATACLYSM_FIRE_3P_CHARGE.get(), soundRadius * 0.4F, 1.0F);
         shooter.playSound((SoundEvent)ModSounds.SECONDARY_CATACLYSM_FAR_CHARGE.get(), soundRadius * 0.7F, 1.0F);
         shooter.playSound((SoundEvent)ModSounds.SECONDARY_CATACLYSM_VERYFAR_CHARGE.get(), soundRadius, 1.0F);
      } else {
         super.playFireSounds(data, shooter, zoom);
      }
   }
}
