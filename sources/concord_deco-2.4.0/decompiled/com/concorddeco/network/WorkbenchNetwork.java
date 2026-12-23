package com.concorddeco.network;

import com.concorddeco.client.WorkbenchScreen;
import com.concorddeco.menu.WorkbenchMenu;
import com.concorddeco.platform.Channel;
import com.concorddeco.util.WorkbenchCrafting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class WorkbenchNetwork {
   private static final String PROTOCOL = "2";
   private static final Channel CHANNEL = Channel.create("main", "2");

   private WorkbenchNetwork() {
   }

   public static void register() {
      CHANNEL.toServer(
         WorkbenchNetwork.CraftRequest.class,
         WorkbenchNetwork.CraftRequest::encode,
         WorkbenchNetwork.CraftRequest::decode,
         WorkbenchNetwork.CraftRequest::handle
      );
      CHANNEL.toClient(
         WorkbenchNetwork.CraftResponse.class,
         WorkbenchNetwork.CraftResponse::encode,
         WorkbenchNetwork.CraftResponse::decode,
         WorkbenchNetwork.CraftResponse::handle
      );
   }

   public static void craft(ResourceLocation recipeId, int times) {
      CHANNEL.sendToServer(new WorkbenchNetwork.CraftRequest(recipeId, times));
   }

   private static void respond(ServerPlayer player, Component status) {
      CHANNEL.sendToPlayer(player, new WorkbenchNetwork.CraftResponse(status));
   }

   private record CraftRequest(ResourceLocation recipeId, int times) {
      private static void encode(WorkbenchNetwork.CraftRequest message, FriendlyByteBuf buffer) {
         buffer.writeResourceLocation(message.recipeId);
         buffer.writeVarInt(message.times);
      }

      private static WorkbenchNetwork.CraftRequest decode(FriendlyByteBuf buffer) {
         return new WorkbenchNetwork.CraftRequest(buffer.readResourceLocation(), buffer.readVarInt());
      }

      private static void handle(WorkbenchNetwork.CraftRequest message, ServerPlayer player) {
         if (player != null && player.containerMenu instanceof WorkbenchMenu menu && menu.stillValid(player)) {
            Component status = WorkbenchCrafting.craft(player, message.recipeId, message.times);
            WorkbenchNetwork.respond(player, status);
         }
      }
   }

   private record CraftResponse(Component status) {
      private static void encode(WorkbenchNetwork.CraftResponse message, FriendlyByteBuf buffer) {
         Channel.writeComponent(buffer, message.status);
      }

      private static WorkbenchNetwork.CraftResponse decode(FriendlyByteBuf buffer) {
         return new WorkbenchNetwork.CraftResponse(Channel.readComponent(buffer));
      }

      private static void handle(WorkbenchNetwork.CraftResponse message, ServerPlayer sender) {
         WorkbenchScreen.handleCraftResponse(message.status);
      }
   }
}
