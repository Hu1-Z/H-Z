package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import com.concorddeco.menu.WorkbenchMenu;
import com.concorddeco.platform.Interactions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public class WorkbenchBlock extends DecoStructureBlock {
   public WorkbenchBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
   }

   @Override
   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      if (player instanceof ServerPlayer serverPlayer) {
         serverPlayer.awardStat(Stats.INTERACT_WITH_CRAFTING_TABLE);
         Interactions.openMenu(
            serverPlayer,
            new SimpleMenuProvider(
               (containerId, inventory, menuPlayer) -> new WorkbenchMenu(containerId, inventory, anchor),
               Component.translatable("container.concord_deco.workbench")
            ),
            buffer -> buffer.writeBlockPos(anchor)
         );
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }
}
