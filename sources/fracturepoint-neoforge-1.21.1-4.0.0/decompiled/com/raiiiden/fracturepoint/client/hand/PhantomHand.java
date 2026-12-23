package com.raiiiden.fracturepoint.client.hand;

import com.mojang.blaze3d.vertex.PoseStack;
import com.raiiiden.packengine.client.PackEngineRig;
import com.raiiiden.packengine.common.item.PackEngineItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderHandEvent;

public final class PhantomHand {
   private static ItemStack stack = ItemStack.EMPTY;
   private static int remaining;
   private static boolean keepHeld;
   private static final String RIG = "fracturepoint_phantom";

   private PhantomHand() {
   }

   public static void start(ItemStack template, String animation, int duration) {
      start(template, animation, duration, false);
   }

   public static void start(ItemStack template, String animation, int duration, boolean keepHeld) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null && !template.isEmpty() && duration > 0 && template.getItem() instanceof PackEngineItem) {
         stack = PackEngineRig.stack(template.getItem(), "fracturepoint_phantom");
         remaining = duration;
         PhantomHand.keepHeld = keepHeld;
         if (!PackEngineRig.play(stack, animation, 0)) {
            clear();
         }
      } else {
         clear();
      }
   }

   public static void clear() {
      stack = ItemStack.EMPTY;
      remaining = 0;
      keepHeld = false;
   }

   public static boolean isActive() {
      return !stack.isEmpty();
   }

   public static void tick() {
      if (!stack.isEmpty()) {
         if (--remaining <= 0) {
            clear();
         }
      }
   }

   public static void render(RenderHandEvent event) {
      if (!stack.isEmpty()) {
         if (!keepHeld) {
            event.setCanceled(true);
         }

         if (event.getHand() == InteractionHand.MAIN_HAND) {
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer player = minecraft.player;
            if (player != null) {
               PoseStack poseStack = event.getPoseStack();
               poseStack.pushPose();
               poseStack.translate(0.56F, -0.52F, -0.72F);
               minecraft.getItemRenderer()
                  .renderStatic(
                     player,
                     stack,
                     ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                     false,
                     poseStack,
                     event.getMultiBufferSource(),
                     player.level(),
                     event.getPackedLight(),
                     OverlayTexture.NO_OVERLAY,
                     player.getId()
                  );
               poseStack.popPose();
            }
         }
      }
   }

   static {
      PackEngineRig.firstPersonSource(() -> stack);
   }
}
