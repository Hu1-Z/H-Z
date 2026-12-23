package com.tacz.guns.network.message.event;

import com.tacz.guns.api.event.common.GunFirePostEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ServerMessageGunFirePost implements CustomPacketPayload {
   public static final Type<ServerMessageGunFirePost> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "server_message_gun_fire_post"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageGunFirePost> STREAM_CODEC = StreamCodec.of(
      (buf, message) -> encode(message, buf), ServerMessageGunFirePost::decode
   );
   private final int shooterId;
   private final ItemStack gunItemStack;

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public ServerMessageGunFirePost(int shooterId, ItemStack gunItemStack) {
      this.shooterId = shooterId;
      this.gunItemStack = gunItemStack;
   }

   public static void encode(ServerMessageGunFirePost message, RegistryFriendlyByteBuf buf) {
      buf.writeVarInt(message.shooterId);
      ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, message.gunItemStack);
   }

   public static ServerMessageGunFirePost decode(RegistryFriendlyByteBuf buf) {
      int shooterId = buf.readVarInt();
      ItemStack gunItemStack = (ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
      return new ServerMessageGunFirePost(shooterId, gunItemStack);
   }

   public static void handle(ServerMessageGunFirePost message, IPayloadContext context) {
      if (context.flow().isClientbound()) {
         context.enqueueWork(() -> doClientEvent(message));
      }
   }

   @OnlyIn(Dist.CLIENT)
   private static void doClientEvent(ServerMessageGunFirePost message) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         if (level.getEntity(message.shooterId) instanceof LivingEntity shooter) {
            NeoForge.EVENT_BUS.post(new GunFirePostEvent(shooter, message.gunItemStack, LogicalSide.CLIENT));
         }
      }
   }
}
