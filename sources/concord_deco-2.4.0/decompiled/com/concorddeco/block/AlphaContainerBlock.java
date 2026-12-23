package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public class AlphaContainerBlock extends DecoStructureBlock {
   public AlphaContainerBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
   }

   @Override
   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      if (!level.isClientSide) {
         level.playSound(null, anchor, SoundEvents.ENDER_CHEST_OPEN, SoundSource.BLOCKS, 0.5F, 0.9F);
         player.openMenu(
            new SimpleMenuProvider(
               (id, inventory, opener) -> ChestMenu.threeRows(id, inventory, opener.getEnderChestInventory()),
               Component.translatable("container.concord_deco.alpha_container")
            )
         );
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }
}
