package com.tacz.guns.client.input;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.block.AmmoStorageBlock;
import com.tacz.guns.block.GunDisplayCaseBlock;
import com.tacz.guns.client.event.GunDisplayCaseClientInteractionEvent;
import com.tacz.guns.config.util.InteractKeyConfigRead;
import com.tacz.guns.network.message.ClientMessageAmmoStorageInteract;
import com.tacz.guns.util.InputExtraCheck;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.network.PacketDistributor;

@OnlyIn(Dist.CLIENT)
public class InteractKey {
   public static final KeyMapping INTERACT_KEY = new KeyMapping(
      "key.tacz.interact.desc", KeyConflictContext.IN_GAME, KeyModifier.NONE, Type.KEYSYM, 79, "key.category.tacz"
   );

   public static boolean onInteractControllerPress(boolean isPress) {
      return isPress && onInteractPress(true);
   }

   public static boolean onInteractPress() {
      return onInteractPress(false);
   }

   public static boolean sharesUseBinding(KeyMapping useKey) {
      return !useKey.isUnbound() && INTERACT_KEY.getKey().equals(useKey.getKey()) && INTERACT_KEY.getKeyModifier() == useKey.getKeyModifier();
   }

   private static boolean onInteractPress(boolean fromController) {
      if (!InputExtraCheck.isInGame()) {
         return false;
      } else {
         Minecraft mc = Minecraft.getInstance();
         LocalPlayer player = mc.player;
         if (player == null || player.isSpectator()) {
            return false;
         } else if (!IGun.mainHandHoldGun(player)) {
            return false;
         } else {
            HitResult hitResult = mc.hitResult;
            if (hitResult == null) {
               return false;
            } else {
               boolean vanillaHandlesUse = !fromController && sharesUseBinding(mc.options.keyUse);
               if (hitResult instanceof BlockHitResult blockHitResult) {
                  interactBlock(blockHitResult, player, mc, vanillaHandlesUse);
                  return true;
               } else if (hitResult instanceof EntityHitResult entityHitResult) {
                  interactEntity(entityHitResult, mc, vanillaHandlesUse);
                  return true;
               } else {
                  return false;
               }
            }
         }
      }
   }

   private static void interactBlock(BlockHitResult blockHitResult, LocalPlayer player, Minecraft mc, boolean vanillaHandlesUse) {
      BlockPos blockPos = blockHitResult.getBlockPos();
      BlockState block = player.level().getBlockState(blockPos);
      if (block.getBlock() instanceof GunDisplayCaseBlock) {
         GunDisplayCaseClientInteractionEvent.showHintForTarget(mc, true);
      }

      if (block.getBlock() instanceof AmmoStorageBlock) {
         PacketDistributor.sendToServer(new ClientMessageAmmoStorageInteract(blockPos), new CustomPacketPayload[0]);
      } else {
         if (!vanillaHandlesUse && InteractKeyConfigRead.canInteractBlock(block)) {
            mc.startUseItem();
         }
      }
   }

   private static void interactEntity(EntityHitResult entityHitResult, Minecraft mc, boolean vanillaHandlesUse) {
      Entity entity = entityHitResult.getEntity();
      if (!vanillaHandlesUse && InteractKeyConfigRead.canInteractEntity(entity)) {
         mc.startUseItem();
      }
   }
}
