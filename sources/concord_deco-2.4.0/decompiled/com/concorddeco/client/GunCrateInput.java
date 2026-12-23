package com.concorddeco.client;

import com.concorddeco.block.WeaponBoxBlock;
import com.concorddeco.compat.GunMods;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre;
import net.neoforged.neoforge.common.NeoForge;

public final class GunCrateInput {
   private GunCrateInput() {
   }

   public static void register() {
      if (GunMods.anyLoaded()) {
         NeoForge.EVENT_BUS.register(GunCrateInput.class);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onMouseButton(Pre event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (event.getAction() == 1 && minecraft.options.keyUse.matchesMouse(event.getButton()) && useOnCrate(minecraft)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onInteraction(InteractionKeyMappingTriggered event) {
      if (event.isUseItem() && event.getHand() == InteractionHand.MAIN_HAND && useOnCrate(Minecraft.getInstance())) {
         event.setSwingHand(false);
         event.setCanceled(true);
      }
   }

   private static boolean useOnCrate(Minecraft minecraft) {
      LocalPlayer player = minecraft.player;
      if (minecraft.screen == null
         && player != null
         && !player.isSpectator()
         && minecraft.gameMode != null
         && minecraft.hitResult instanceof BlockHitResult hit
         && hit.getType() == Type.BLOCK
         && player.level().getBlockState(hit.getBlockPos()).getBlock() instanceof WeaponBoxBlock
         && GunMods.isGun(player.getMainHandItem())) {
         InteractionResult result = minecraft.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
         if (result.shouldSwing()) {
            player.swing(InteractionHand.MAIN_HAND);
         }

         return true;
      } else {
         return false;
      }
   }
}
