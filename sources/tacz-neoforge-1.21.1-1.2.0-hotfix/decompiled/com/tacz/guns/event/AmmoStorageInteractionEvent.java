package com.tacz.guns.event;

import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.block.AmmoStorageBlock;
import com.tacz.guns.block.entity.AmmoStorageBlockEntity;
import com.tacz.guns.util.AmmoStorageInteractionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;

@EventBusSubscriber
public class AmmoStorageInteractionEvent {
   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onRightClickBlock(RightClickBlock event) {
      Player player = event.getEntity();
      if (player.isShiftKeyDown() && event.getHand() == InteractionHand.MAIN_HAND) {
         ItemStack held = player.getItemInHand(event.getHand());
         if (held.getItem() instanceof IAmmoBox ammoBox) {
            Level var10 = event.getLevel();
            BlockPos pos = event.getPos();
            BlockState state = var10.getBlockState(pos);
            if (state.getBlock() instanceof AmmoStorageBlock) {
               if (var10.isClientSide()) {
                  event.setCancellationResult(InteractionResult.SUCCESS);
                  event.setCanceled(true);
               } else if (var10.getBlockEntity(pos) instanceof AmmoStorageBlockEntity storage) {
                  InteractionResult result = AmmoStorageInteractionHelper.unloadAmmoBox(storage, held, ammoBox, player);
                  event.setCancellationResult(result);
                  event.setCanceled(true);
               }
            }
         }
      }
   }
}
