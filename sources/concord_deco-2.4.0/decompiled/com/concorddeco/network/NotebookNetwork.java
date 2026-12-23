package com.concorddeco.network;

import com.concorddeco.item.ArtilleryNotebookItem;
import com.concorddeco.platform.Channel;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public final class NotebookNetwork {
   private static final String PROTOCOL = "1";
   private static final Channel CHANNEL = Channel.create("notebook", "1");
   private static final int MAX_COORDINATE = 30000000;

   private NotebookNetwork() {
   }

   public static void register() {
      CHANNEL.toServer(NotebookNetwork.Write.class, NotebookNetwork.Write::encode, NotebookNetwork.Write::decode, NotebookNetwork.Write::handle);
   }

   public static void write(InteractionHand hand, Optional<BlockPos> target) {
      CHANNEL.sendToServer(new NotebookNetwork.Write(hand, target));
   }

   private record Write(InteractionHand hand, Optional<BlockPos> target) {
      private static void encode(NotebookNetwork.Write message, FriendlyByteBuf buffer) {
         buffer.writeEnum(message.hand);
         buffer.writeOptional(message.target, (out, pos) -> out.writeBlockPos(pos));
      }

      private static NotebookNetwork.Write decode(FriendlyByteBuf buffer) {
         return new NotebookNetwork.Write((InteractionHand)buffer.readEnum(InteractionHand.class), buffer.readOptional(in -> in.readBlockPos()));
      }

      private static void handle(NotebookNetwork.Write message, ServerPlayer player) {
         if (player != null) {
            ItemStack stack = player.getItemInHand(message.hand);
            if (stack.getItem() instanceof ArtilleryNotebookItem) {
               BlockPos target = message.target
                  .<BlockPos>map(
                     pos -> new BlockPos(
                        Mth.clamp(pos.getX(), -30000000, 30000000),
                        Mth.clamp(pos.getY(), player.level().getMinBuildHeight() - 64, player.level().getMaxBuildHeight() + 64),
                        Mth.clamp(pos.getZ(), -30000000, 30000000)
                     )
                  )
                  .orElse(null);
               ArtilleryNotebookItem.setTarget(stack, target);
               player.level().playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
         }
      }
   }
}
