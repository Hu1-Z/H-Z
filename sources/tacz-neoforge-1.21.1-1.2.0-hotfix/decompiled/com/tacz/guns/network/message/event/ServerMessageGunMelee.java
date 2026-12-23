package com.tacz.guns.network.message.event;

import com.tacz.guns.api.event.common.GunMeleeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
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
import org.jetbrains.annotations.NotNull;

public class ServerMessageGunMelee implements CustomPacketPayload {
   public static final Type<ServerMessageGunMelee> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "server_gun_melee"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageGunMelee> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.INT, message -> message.shooterId, ItemStack.STREAM_CODEC, message -> message.gunItemStack, ServerMessageGunMelee::new
   );
   private final int shooterId;
   private final ItemStack gunItemStack;

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public ServerMessageGunMelee(int shooterId, ItemStack gunItemStack) {
      this.shooterId = shooterId;
      this.gunItemStack = gunItemStack;
   }

   public static void handle(ServerMessageGunMelee message, IPayloadContext context) {
      context.enqueueWork(() -> doClientEvent(message));
   }

   @OnlyIn(Dist.CLIENT)
   private static void doClientEvent(ServerMessageGunMelee message) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         if (level.getEntity(message.shooterId) instanceof LivingEntity shooter) {
            GunMeleeEvent gunMeleeEvent = new GunMeleeEvent(shooter, message.gunItemStack, LogicalSide.CLIENT);
            NeoForge.EVENT_BUS.post(gunMeleeEvent);
         }
      }
   }
}
