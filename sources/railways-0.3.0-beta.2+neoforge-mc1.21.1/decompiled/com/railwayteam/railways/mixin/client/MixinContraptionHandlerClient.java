package com.railwayteam.railways.mixin.client;

import com.railwayteam.railways.config.CRConfigs;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.ContraptionHandlerClient;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ContraptionHandlerClient.class, priority = 600)
public class MixinContraptionHandlerClient {
   @Inject(method = "handleSpecialInteractions", at = @At("HEAD"), cancellable = true)
   private static void shadowRealmShortcut(
      AbstractContraptionEntity contraptionEntity,
      Player player,
      BlockPos localPos,
      Direction side,
      InteractionHand interactionHand,
      CallbackInfoReturnable<Boolean> cir
   ) {
      if (player.isShiftKeyDown()) {
         if (contraptionEntity instanceof CarriageContraptionEntity entity) {
            ItemStack stack = player.getItemInHand(interactionHand);
            CompoundTag tag = ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
            boolean hasShadowHammer = tag != null && tag.getBoolean("ShadowHammer");
            boolean universalWrench = player.isCreative() && (Boolean)CRConfigs.client().universalShadowWrench.get();
            if (hasShadowHammer || universalWrench) {
               Minecraft mc = Minecraft.getInstance();
               mc.setScreen(new ChatScreen("/snr shadow_realm banish " + entity.trainId + " "));
               cir.setReturnValue(true);
            }
         }
      }
   }
}
