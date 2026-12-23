package com.mrcrayfish.furniture.refurbished.network.message;

import com.mrcrayfish.framework.api.network.MessageContext;
import com.mrcrayfish.furniture.refurbished.network.play.ClientPlayHandler;
import com.mrcrayfish.furniture.refurbished.network.play.ServerPlayHandler;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;

public final class MessageWorkbench {
   public record ItemCounts(Map<Integer, Integer> counts) {
      public static final StreamCodec<RegistryFriendlyByteBuf, MessageWorkbench.ItemCounts> STREAM_CODEC = StreamCodec.of((buf, message) -> {
         buf.writeVarInt(message.counts.size());

         for (Entry<Integer, Integer> entry : message.counts.entrySet()) {
            buf.writeInt(entry.getKey());
            buf.writeInt(entry.getValue());
         }
      }, buf -> {
         Map<Integer, Integer> counts = new Int2IntOpenHashMap();
         int size = buf.readVarInt();

         while (size-- > 0) {
            int itemId = buf.readInt();
            int count = buf.readInt();
            counts.put(itemId, count);
         }

         return new MessageWorkbench.ItemCounts(counts);
      });

      public static void handle(MessageWorkbench.ItemCounts message, MessageContext context) {
         context.execute(() -> ClientPlayHandler.handleMessageWorkbenchItemCounts(message));
         context.setHandled(true);
      }
   }

   public record SearchNeighbours() {
      public static final StreamCodec<RegistryFriendlyByteBuf, MessageWorkbench.SearchNeighbours> STREAM_CODEC = StreamCodec.unit(
         new MessageWorkbench.SearchNeighbours()
      );

      public static void handle(MessageWorkbench.SearchNeighbours message, MessageContext context) {
         context.execute(() -> ServerPlayHandler.handleMessageWorkbenchSearchNeighbours(message, (Player)context.getPlayer().orElse(null)));
         context.setHandled(true);
      }
   }

   public record SelectRecipe(int index) {
      public static final StreamCodec<RegistryFriendlyByteBuf, MessageWorkbench.SelectRecipe> STREAM_CODEC = StreamCodec.of(
         (buf, message) -> buf.writeVarInt(message.index), buf -> new MessageWorkbench.SelectRecipe(buf.readVarInt())
      );

      public static void handle(MessageWorkbench.SelectRecipe message, MessageContext context) {
         context.execute(() -> ServerPlayHandler.handleMessageWorkbenchSelectRecipe(message, (Player)context.getPlayer().orElse(null)));
         context.setHandled(true);
      }
   }
}
