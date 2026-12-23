package top.cnpcplus.craftingview;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import top.cnpcplus.craftingview.client.RecipeDeltaReceiver;
import top.cnpcplus.smithing.SmithingMenuAccess;

public record RecipeDeltaPacket(ResourceLocation id, RecipeHolder<?> recipe) implements CustomPacketPayload {
   public static final Type<RecipeDeltaPacket> TYPE = new Type(ResourceLocation.parse("cnpcplus:recipe_delta"));
   public static final StreamCodec<RegistryFriendlyByteBuf, RecipeDeltaPacket> STREAM_CODEC = StreamCodec.of((buf, p) -> {
      buf.writeResourceLocation(p.id);
      buf.writeBoolean(p.recipe != null);
      if (p.recipe != null) {
         Recipe.STREAM_CODEC.encode(buf, p.recipe.value());
      }
   }, buf -> {
      ResourceLocation id = buf.readResourceLocation();
      return new RecipeDeltaPacket(id, buf.readBoolean() ? new RecipeHolder(id, (Recipe)Recipe.STREAM_CODEC.decode(buf)) : null);
   });

   public Type<RecipeDeltaPacket> type() {
      return TYPE;
   }

   public static void broadcast(MinecraftServer server, ResourceLocation id, RecipeHolder<?> recipe) {
      for (ServerPlayer player : server.getPlayerList().getPlayers()) {
         if (NetworkRegistry.hasChannel(player.connection, TYPE.id())) {
            PacketDistributor.sendToPlayer(player, new RecipeDeltaPacket(id, recipe), new CustomPacketPayload[0]);
         }

         if (player.containerMenu instanceof SmithingMenuAccess menu) {
            menu.cnpcplus$refreshRecipes();
            player.containerMenu.broadcastChanges();
         }
      }
   }

   public static void handle(RecipeDeltaPacket p, IPayloadContext context) {
      context.enqueueWork(() -> RecipeDeltaReceiver.accept(p));
   }
}
