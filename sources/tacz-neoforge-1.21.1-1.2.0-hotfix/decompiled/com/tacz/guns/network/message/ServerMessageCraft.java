package com.tacz.guns.network.message;

import com.tacz.guns.client.gui.GunSmithTableScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class ServerMessageCraft implements CustomPacketPayload {
   public static final Type<ServerMessageCraft> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "server_craft"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageCraft> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.INT, message -> message.menuId, ServerMessageCraft::new
   );
   private final int menuId;

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public ServerMessageCraft(int menuId) {
      this.menuId = menuId;
   }

   public static void handle(ServerMessageCraft message, IPayloadContext context) {
      context.enqueueWork(() -> updateScreen(message.menuId));
   }

   @OnlyIn(Dist.CLIENT)
   private static void updateScreen(int containerId) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null && player.containerMenu.containerId == containerId && Minecraft.getInstance().screen instanceof GunSmithTableScreen screen) {
         screen.updateIngredientCount();
      }
   }
}
