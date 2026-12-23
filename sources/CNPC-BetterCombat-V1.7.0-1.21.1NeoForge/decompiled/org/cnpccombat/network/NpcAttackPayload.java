package org.cnpccombat.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.cnpccombat.CnpcCombat;
import org.cnpccombat.client.ClientPayloadHandler;

public record NpcAttackPayload(int entityId, String animationId, boolean offHand, boolean twoHanded, float length, float animationUpswing, float damageUpswing)
   implements CustomPacketPayload {
   public static final Type<NpcAttackPayload> TYPE = new Type(CnpcCombat.id("npc_attack"));
   public static final StreamCodec<RegistryFriendlyByteBuf, NpcAttackPayload> STREAM_CODEC = StreamCodec.ofMember(
      NpcAttackPayload::write, NpcAttackPayload::decode
   );

   private static NpcAttackPayload decode(RegistryFriendlyByteBuf buffer) {
      return new NpcAttackPayload(
         buffer.readVarInt(), buffer.readUtf(256), buffer.readBoolean(), buffer.readBoolean(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat()
      );
   }

   private void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeVarInt(this.entityId);
      buffer.writeUtf(this.animationId, 256);
      buffer.writeBoolean(this.offHand);
      buffer.writeBoolean(this.twoHanded);
      buffer.writeFloat(this.length);
      buffer.writeFloat(this.animationUpswing);
      buffer.writeFloat(this.damageUpswing);
   }

   public static void handle(NpcAttackPayload payload, IPayloadContext context) {
      context.enqueueWork(() -> ClientPayloadHandler.handleNpcAttack(payload));
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
