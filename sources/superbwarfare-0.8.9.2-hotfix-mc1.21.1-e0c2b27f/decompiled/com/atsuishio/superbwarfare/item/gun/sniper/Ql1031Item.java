package com.atsuishio.superbwarfare.item.gun.sniper;

import com.atsuishio.superbwarfare.client.TooltipTool;
import com.atsuishio.superbwarfare.client.renderer.gun.Ql1031ItemRenderer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModRarities;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.tools.GunsTool;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class Ql1031Item extends GunGeoItem {
   public Ql1031Item() {
      super(new Properties().rarity(ModRarities.VIRTUAL));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return Ql1031ItemRenderer::new;
   }

   @ParametersAreNonnullByDefault
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      tooltipComponents.add(Component.empty());
      tooltipComponents.add(Component.translatable("des.superbwarfare.ql_1031_1").withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC));
      TooltipTool.addHideText(tooltipComponents, Component.empty());
      TooltipTool.addHideText(tooltipComponents, Component.translatable("des.superbwarfare.trachelium_3").withStyle(ChatFormatting.WHITE));
      TooltipTool.addHideText(tooltipComponents, Component.translatable("des.superbwarfare.ql_1031_2").withStyle(Style.EMPTY.withColor(16772327)));
   }

   @OnlyIn(Dist.CLIENT)
   private PlayState editPredicate(AnimationState<Ql1031Item> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof GunItem)) {
            return PlayState.STOP;
         } else if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.ql_1031.idle"));
         } else {
            return ClientEventHandler.isEditing
               ? event.setAndContinue(RawAnimation.begin().thenPlay("animation.ql_1031.edit"))
               : event.setAndContinue(RawAnimation.begin().thenLoop("animation.ql_1031.idle"));
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   private PlayState chargePredicate(AnimationState<Ql1031Item> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      }

      ItemStack stack = player.getMainHandItem();
      if (stack.getItem() instanceof GunItem gunItem) {
         if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.ql_1031.idle"));
         }

         GunData data = GunData.from(stack);
         return ClientEventHandler.holdingFireKey && gunItem.canShoot(data, player) && data.selectedFireModeInfo().name.equals("Hold")
            ? event.setAndContinue(RawAnimation.begin().thenLoop("animation.ql_1031.charge"))
            : event.setAndContinue(RawAnimation.begin().thenLoop("animation.ql_1031.idle"));
      } else {
         return PlayState.STOP;
      }
   }

   @Override
   public void afterShoot(@NotNull ShootParameters parameters) {
      super.afterShoot(parameters);
      GunData data = parameters.data;
      ServerLevel level = parameters.level;
      Vec3 shootPosition = parameters.shootPosition;
      Vec3 shootDirection = parameters.shootDirection;
      if (data.selectedFireModeInfo().name.equals("Hold")) {
         for (int i = 0; i < 40; i += 2) {
            Vec3 pos = shootPosition.add(shootDirection.normalize().scale(1.0 + 0.5 * i + 0.05 * i * i));
            ParticleTool.sendParticle(level, ParticleTypes.CHERRY_LEAVES, pos.x, pos.y - 0.12, pos.z, 1, 0.04, 0.04, 0.04, 1.0, false);
         }
      }
   }

   @Override
   public void registerControllers(ControllerRegistrar data) {
      AnimationController<Ql1031Item> editController = new AnimationController(this, "editController", 1, this::editPredicate);
      AnimationController<Ql1031Item> chargeController = new AnimationController(this, "chargeController", 1, this::chargePredicate);
      data.add(editController);
      data.add(chargeController);
   }

   @Override
   public boolean canSwitchScope(GunData data) {
      return data.attachment.get(AttachmentType.SCOPE) == 2;
   }

   @Override
   public double getCustomZoom(GunData data) {
      int scopeType = data.attachment.get(AttachmentType.SCOPE);

      return switch (scopeType) {
         case 2 -> data.tag.getBoolean("ScopeAlt") ? 0.0 : 2.75;
         case 3 -> GunsTool.getGunDoubleTag(data.tag, "CustomZoom");
         default -> 0.0;
      };
   }

   @Override
   public boolean canAdjustZoom(GunData data) {
      return data.attachment.get(AttachmentType.SCOPE) == 3;
   }

   @Override
   public boolean hasBulletInBarrel(@NotNull GunData data) {
      return true;
   }

   @Override
   public boolean hasCustomBarrel(@NotNull GunData data) {
      return true;
   }

   @Override
   public boolean hasCustomGrip(@NotNull GunData data) {
      return true;
   }

   @Override
   public boolean hasCustomScope(@NotNull GunData data) {
      return true;
   }

   @Override
   public boolean hasCustomStock(@NotNull GunData data) {
      return true;
   }

   @Override
   public boolean canEditAttachments(@NotNull GunData data) {
      return true;
   }
}
