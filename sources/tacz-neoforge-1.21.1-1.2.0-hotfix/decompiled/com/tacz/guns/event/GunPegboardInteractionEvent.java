package com.tacz.guns.event;

import com.tacz.guns.block.GunPegboardBlock;
import com.tacz.guns.block.GunPegboardSlotHelper;
import com.tacz.guns.block.entity.GunPegboardBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock.Action;

@EventBusSubscriber
public class GunPegboardInteractionEvent {
   @SubscribeEvent
   public static void onLeftClickBlock(LeftClickBlock event) {
      if (!event.getEntity().getMainHandItem().is(Items.DEBUG_STICK)) {
         if (event.getAction() == Action.START) {
            Level level = event.getLevel();
            BlockPos pos = event.getPos();
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof GunPegboardBlock) {
               if (event.getEntity().pick(6.0, 0.0F, false) instanceof BlockHitResult hit && hit.getBlockPos().equals(pos)) {
                  int slot = GunPegboardSlotHelper.getSlot(state, pos, hit.getLocation());
                  if (slot >= 0) {
                     if (level.getBlockEntity(pos) instanceof GunPegboardBlockEntity pegboard && !pegboard.getItem(slot).isEmpty()) {
                        event.setCanceled(true);
                        Player player = event.getEntity();
                        boolean shouldDrop = !player.isCreative() || player.isShiftKeyDown();
                        if (!level.isClientSide() && (shouldDrop ? pegboard.dropItem(slot) : pegboard.removeItem(slot))) {
                           level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
