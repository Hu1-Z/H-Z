package com.concorddeco.platform;

import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class Interactions {
   private Interactions() {
   }

   public static void openMenu(ServerPlayer player, MenuProvider menu, Consumer<FriendlyByteBuf> extra) {
      player.openMenu(menu, extra::accept);
   }

   public static InteractionResult use(BlockState state, Level level, Player player, InteractionHand hand, BlockHitResult hit) {
      ItemInteractionResult result = state.useItemOn(player.getItemInHand(hand), level, player, hand, hit);
      return result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION && hand == InteractionHand.MAIN_HAND
         ? state.useWithoutItem(level, player, hit)
         : result.result();
   }

   public static ItemInteractionResult item(InteractionResult result) {
      return switch (result) {
         case SUCCESS, SUCCESS_NO_ITEM_USED -> ItemInteractionResult.SUCCESS;
         case CONSUME -> ItemInteractionResult.CONSUME;
         case CONSUME_PARTIAL -> ItemInteractionResult.CONSUME_PARTIAL;
         case FAIL -> ItemInteractionResult.FAIL;
         case PASS -> ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
         default -> throw new MatchException(null, null);
      };
   }
}
