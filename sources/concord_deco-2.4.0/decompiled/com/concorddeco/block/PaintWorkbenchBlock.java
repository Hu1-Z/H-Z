package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import com.concorddeco.menu.PaintWorkbenchMenu;
import com.concorddeco.platform.Interactions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public class PaintWorkbenchBlock extends DecoStructureBlock {
   public PaintWorkbenchBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
   }

   @Override
   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      if (player instanceof ServerPlayer serverPlayer) {
         Interactions.openMenu(
            serverPlayer,
            new SimpleMenuProvider(
               (containerId, inventory, menuPlayer) -> new PaintWorkbenchMenu(containerId, inventory, anchor),
               Component.translatable("container.concord_deco.paint_workbench")
            ),
            buffer -> buffer.writeBlockPos(anchor)
         );
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }
}
