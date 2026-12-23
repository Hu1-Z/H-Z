package com.atsuishio.superbwarfare.item.gun;

import com.atsuishio.superbwarfare.client.PoseTool;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.CustomRendererItem;
import com.atsuishio.superbwarfare.resource.gun.DefaultGunResource;
import com.atsuishio.superbwarfare.resource.gun.GunAnimation;
import com.atsuishio.superbwarfare.resource.gun.GunResource;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

@EventBusSubscriber(modid = "superbwarfare")
public abstract class GunGeoItem extends GunItem implements GeoItem, CustomRendererItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   protected final RandomSource random = RandomSource.create();

   public GunGeoItem(Properties properties) {
      super(properties.stacksTo(1));
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   public boolean isPerspectiveAware() {
      return true;
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @OnlyIn(Dist.CLIENT)
   public ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack stack) {
      return PoseTool.pose(entityLiving, hand, stack);
   }

   @OnlyIn(Dist.CLIENT)
   protected PlayState animationPredicate(AnimationState<GunGeoItem> event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return PlayState.STOP;
      }

      ItemStack stack = player.getMainHandItem();
      if (!(stack.getItem() instanceof GunItem)) {
         return PlayState.STOP;
      }

      GunResource resource = GunResource.from(stack);
      GunData data = GunData.from(stack);
      DefaultGunResource defaultResource = resource.compute();
      if (defaultResource == null) {
         return PlayState.STOP;
      }

      GunAnimation animation = defaultResource.animation;
      if (animation != null && animation.idle != null) {
         if (event.getData(DataTickets.ITEM_RENDER_PERSPECTIVE) != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return event.setAndContinue(RawAnimation.begin().thenLoop(animation.idle));
         }

         if (animation.edit != null && ClientEventHandler.isEditing) {
            return event.setAndContinue(RawAnimation.begin().thenPlay(animation.edit));
         }

         if (animation.bolt != null && data.bolt.actionTimer.get() > 0) {
            return event.setAndContinue(RawAnimation.begin().thenPlay(animation.bolt));
         }

         if (data.reloading()) {
            if (animation.reload != null) {
               return event.setAndContinue(RawAnimation.begin().thenPlay(animation.reload));
            }

            if (animation.reloadNormal != null && data.reload.normal()) {
               return event.setAndContinue(RawAnimation.begin().thenPlay(animation.reloadNormal));
            }

            if (animation.reloadEmpty != null && data.reload.empty()) {
               return event.setAndContinue(RawAnimation.begin().thenPlay(animation.reloadEmpty));
            }
         }

         if (animation.melee != null && ClientEventHandler.gunMelee > 0) {
            return event.setAndContinue(RawAnimation.begin().thenPlay(animation.melee));
         } else if (animation.fire != null && ClientEventHandler.holdingFireKey && data.canShoot(player)) {
            return event.setAndContinue(RawAnimation.begin().thenLoop(animation.fire));
         } else {
            return player.isSprinting()
                  && player.onGround()
                  && ClientEventHandler.noSprintTicks == 0.0F
                  && ClientEventHandler.drawTime < 0.01
                  && animation.run != null
               ? event.setAndContinue(RawAnimation.begin().thenLoop(animation.run))
               : event.setAndContinue(RawAnimation.begin().thenLoop(animation.idle));
         }
      } else {
         return PlayState.STOP;
      }
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController(this, "animationController", 1, this::animationPredicate));
   }

   @SubscribeEvent
   private static void registerGunExtensions(RegisterClientExtensionsEvent event) {
      for (Item item : BuiltInRegistries.ITEM) {
         if (item instanceof GunGeoItem gun) {
            event.registerItem(new IClientItemExtensions() {
               private final BlockEntityWithoutLevelRenderer renderer = (BlockEntityWithoutLevelRenderer)gun.getRenderer().get();

               @NotNull
               public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                  return this.renderer;
               }

               @ParametersAreNonnullByDefault
               public ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack stack) {
                  return gun.getArmPose(entityLiving, hand, stack);
               }
            }, new Item[]{item});
         }
      }
   }
}
