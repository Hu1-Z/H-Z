package net.geforcemods.securitycraft.network.client;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.TrophySystemBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SetTrophySystemTarget(BlockPos pos, int targetID) implements CustomPacketPayload {
   public static final Type<SetTrophySystemTarget> TYPE = new Type(SecurityCraft.resLoc("set_trophy_system_target"));
   public static final StreamCodec<RegistryFriendlyByteBuf, SetTrophySystemTarget> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC, SetTrophySystemTarget::pos, ByteBufCodecs.VAR_INT, SetTrophySystemTarget::targetID, SetTrophySystemTarget::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public void handle(IPayloadContext ctx) {
      if (ctx.player().level().getBlockEntity(this.pos) instanceof TrophySystemBlockEntity be
         && Minecraft.getInstance().level.getEntity(this.targetID) instanceof Projectile projectile) {
         be.setTarget(projectile);
      }
   }
}
