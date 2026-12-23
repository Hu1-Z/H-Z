package com.tacz.guns.client.event;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.animation.statemachine.LuaAnimationStateMachine;
import com.tacz.guns.client.animation.statemachine.GunAnimationStateContext;
import com.tacz.guns.client.renderer.item.AnimateGeoItemRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Pre;
import net.neoforged.neoforge.client.event.RenderFrameEvent.Post;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

@EventBusSubscriber(value = Dist.CLIENT, modid = "tacz")
public class TickAnimationEvent {
   @SubscribeEvent
   public static void tickAnimation(Pre event) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack mainHandItem = player.getMainHandItem();
         TimelessAPI.getGunDisplay(mainHandItem).ifPresent(gunIndex -> {
            LuaAnimationStateMachine<GunAnimationStateContext> animationStateMachine = gunIndex.getAnimationStateMachine();
            if (animationStateMachine != null) {
               if (player.input == null) {
                  animationStateMachine.trigger("idle");
               } else {
                  if (!player.isMovingSlowly() && player.isSprinting()) {
                     animationStateMachine.trigger("run");
                  } else if (!player.isMovingSlowly() && player.input.getMoveVector().length() > 0.01) {
                     animationStateMachine.trigger("walk");
                  } else {
                     animationStateMachine.trigger("idle");
                  }
               }
            }
         });
      }
   }

   @SubscribeEvent
   public static void tickAnimation(Post event) {
      if (!Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null) {
            ItemStack mainHandItem = player.getMainHandItem();
            if (IClientItemExtensions.of(mainHandItem.getItem()).getCustomRenderer() instanceof AnimateGeoItemRenderer<?, ?> renderer) {
               if (renderer.needReInit(mainHandItem)) {
                  renderer.tryInit(mainHandItem, player, event.getPartialTick().getGameTimeDeltaPartialTick(false));
               }

               renderer.visualUpdate(mainHandItem);
            }
         }
      }
   }
}
