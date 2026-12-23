package com.tacz.guns.network.message.event;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class ServerMessageGunHurt implements CustomPacketPayload {
   public static final Type<ServerMessageGunHurt> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "server_gun_hurt"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageGunHurt> STREAM_CODEC = StreamCodec.of(
      ServerMessageGunHurt::encode, ServerMessageGunHurt::decode
   );
   private final int bulletId;
   private final int hurtEntityId;
   private final int attackerId;
   private final ResourceLocation gunId;
   private final ResourceLocation gunDisplayId;
   private final float amount;
   private final boolean isHeadShot;
   private final float headshotMultiplier;

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public ServerMessageGunHurt(
      int bulletId,
      int hurtEntityId,
      int attackerId,
      ResourceLocation gunId,
      ResourceLocation gunDisplayId,
      float amount,
      boolean isHeadShot,
      float headshotMultiplier
   ) {
      this.bulletId = bulletId;
      this.hurtEntityId = hurtEntityId;
      this.attackerId = attackerId;
      this.gunId = gunId;
      this.gunDisplayId = gunDisplayId;
      this.amount = amount;
      this.isHeadShot = isHeadShot;
      this.headshotMultiplier = headshotMultiplier;
   }

   public static void encode(RegistryFriendlyByteBuf buf, ServerMessageGunHurt message) {
      buf.writeInt(message.bulletId);
      buf.writeInt(message.hurtEntityId);
      buf.writeInt(message.attackerId);
      buf.writeResourceLocation(message.gunId);
      buf.writeResourceLocation(message.gunDisplayId);
      buf.writeFloat(message.amount);
      buf.writeBoolean(message.isHeadShot);
      buf.writeFloat(message.headshotMultiplier);
   }

   public static ServerMessageGunHurt decode(RegistryFriendlyByteBuf buf) {
      int bulletId = buf.readInt();
      int hurtEntityId = buf.readInt();
      int attackerId = buf.readInt();
      ResourceLocation gunId = buf.readResourceLocation();
      ResourceLocation gunDisplayId = buf.readResourceLocation();
      float amount = buf.readFloat();
      boolean isHeadShot = buf.readBoolean();
      float headshotMultiplier = buf.readFloat();
      return new ServerMessageGunHurt(bulletId, hurtEntityId, attackerId, gunId, gunDisplayId, amount, isHeadShot, headshotMultiplier);
   }

   public static void handle(ServerMessageGunHurt message, IPayloadContext context) {
      context.enqueueWork(() -> onHurt(message));
   }

   @OnlyIn(Dist.CLIENT)
   private static void onHurt(ServerMessageGunHurt message) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         Entity bullet = level.getEntity(message.bulletId);
         Entity hurtEntity = level.getEntity(message.hurtEntityId);
         LivingEntity attacker = level.getEntity(message.attackerId) instanceof LivingEntity livingEntity ? livingEntity : null;
         NeoForge.EVENT_BUS
            .post(
               new EntityHurtByGunEvent.Post(
                  bullet,
                  hurtEntity,
                  attacker,
                  message.gunId,
                  message.gunDisplayId,
                  message.amount,
                  null,
                  message.isHeadShot,
                  message.headshotMultiplier,
                  LogicalSide.CLIENT
               )
            );
      }
   }
}
