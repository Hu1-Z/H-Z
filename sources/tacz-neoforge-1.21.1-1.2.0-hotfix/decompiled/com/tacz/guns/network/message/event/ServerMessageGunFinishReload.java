package com.tacz.guns.network.message.event;

import com.tacz.guns.api.event.common.GunFinishReloadEvent;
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

public class ServerMessageGunFinishReload implements CustomPacketPayload {
   public static final Type<ServerMessageGunFinishReload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "server_message_gun_finish_reload"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageGunFinishReload> STREAM_CODEC = StreamCodec.of(
      (buf, message) -> encode(message, buf), ServerMessageGunFinishReload::decode
   );
   private final int shooterId;
   private final ItemStack gunItemStack;

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public ServerMessageGunFinishReload(int shooterId, ItemStack gunItemStack) {
      this.shooterId = shooterId;
      this.gunItemStack = gunItemStack;
   }

   public static void encode(ServerMessageGunFinishReload message, RegistryFriendlyByteBuf buf) {
      buf.writeVarInt(message.shooterId);
      ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, message.gunItemStack);
   }

   public static ServerMessageGunFinishReload decode(RegistryFriendlyByteBuf buf) {
      int shooterId = buf.readVarInt();
      ItemStack gunItemStack = (ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
      return new ServerMessageGunFinishReload(shooterId, gunItemStack);
   }

   public static void handle(ServerMessageGunFinishReload message, IPayloadContext context) {
      if (context.flow().isClientbound()) {
         context.enqueueWork(() -> doClientEvent(message));
      }
   }

   @OnlyIn(Dist.CLIENT)
   private static void doClientEvent(ServerMessageGunFinishReload message) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         if (level.getEntity(message.shooterId) instanceof LivingEntity shooter) {
            NeoForge.EVENT_BUS.post(new GunFinishReloadEvent(shooter, message.gunItemStack, LogicalSide.CLIENT));
         }
      }
   }
}
