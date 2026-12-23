package com.tacz.guns.event;

import com.tacz.guns.api.item.IGun;
import com.tacz.guns.block.GunDisplayCaseBlock;
import com.tacz.guns.block.GunDisplayCaseSlotHelper;
import com.tacz.guns.block.entity.GunDisplayCaseBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock.Action;

@EventBusSubscriber
public class GunDisplayCaseInteractionEvent {
   @SubscribeEvent
   public static void onRightClickBlock(RightClickBlock event) {
      if (event.getHand() == InteractionHand.MAIN_HAND) {
         Player player = event.getEntity();
         if (player.isShiftKeyDown() && !(player.getMainHandItem().getItem() instanceof IGun)) {
            if (player.getOffhandItem().getItem() instanceof IGun) {
               Level level = event.getLevel();
               BlockPos pos = event.getPos();
               BlockState state = level.getBlockState(pos);
               if (state.getBlock() instanceof GunDisplayCaseBlock displayCaseBlock) {
                  event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
                  event.setCanceled(true);
                  displayCaseBlock.toggleLockFromInteraction(level, pos, state);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onLeftClickBlock(LeftClickBlock event) {
      if (event.getAction() == Action.START) {
         Level level = event.getLevel();
         BlockPos pos = event.getPos();
         BlockState state = level.getBlockState(pos);
         if (state.getBlock() instanceof GunDisplayCaseBlock && !(Boolean)state.getValue(GunDisplayCaseBlock.LOCKED)) {
            if (event.getEntity().pick(6.0, 0.0F, false) instanceof BlockHitResult hit && hit.getBlockPos().equals(pos)) {
               int slot = GunDisplayCaseSlotHelper.getSlot(state, pos, hit.getLocation());
               if (slot >= 0) {
                  if (level.getBlockEntity(pos) instanceof GunDisplayCaseBlockEntity displayCase && !displayCase.getItem(slot).isEmpty()) {
                     event.setCanceled(true);
                     Player player = event.getEntity();
                     boolean shouldDrop = !player.isCreative() || player.isShiftKeyDown();
                     if (!level.isClientSide() && (shouldDrop ? displayCase.dropItem(slot) : displayCase.removeItem(slot))) {
                        level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
                     }
                  }
               }
            }
         }
      }
   }
}
