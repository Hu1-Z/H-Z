package com.tacz.guns.network.message;

import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class ServerMessageLevelUp implements CustomPacketPayload {
   public static final Type<ServerMessageLevelUp> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "server_level_up"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageLevelUp> STREAM_CODEC = StreamCodec.composite(
      ItemStack.STREAM_CODEC, ServerMessageLevelUp::getGun, ByteBufCodecs.INT, ServerMessageLevelUp::getLevel, ServerMessageLevelUp::new
   );
   private final ItemStack gun;
   private final int level;

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public ServerMessageLevelUp(ItemStack gun, int level) {
      this.gun = gun;
      this.level = level;
   }

   public static void handle(ServerMessageLevelUp message, IPayloadContext context) {
      context.enqueueWork(() -> onLevelUp(message));
   }

   @OnlyIn(Dist.CLIENT)
   private static void onLevelUp(ServerMessageLevelUp message) {
      int level = message.getLevel();
      ItemStack gun = message.getGun();
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ;
      }
   }

   public ItemStack getGun() {
      return this.gun;
   }

   public int getLevel() {
      return this.level;
   }
}
