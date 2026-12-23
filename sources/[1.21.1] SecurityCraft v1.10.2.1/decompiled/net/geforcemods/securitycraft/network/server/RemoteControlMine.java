package net.geforcemods.securitycraft.network.server;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.api.IExplosive;
import net.geforcemods.securitycraft.api.IOwnable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.apache.logging.log4j.util.TriConsumer;

public record RemoteControlMine(BlockPos pos, RemoteControlMine.Action action) implements CustomPacketPayload {
   public static final Type<RemoteControlMine> TYPE = new Type(SecurityCraft.resLoc("remote_control_mine"));
   public static final StreamCodec<RegistryFriendlyByteBuf, RemoteControlMine> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC,
      RemoteControlMine::pos,
      NeoForgeStreamCodecs.enumCodec(RemoteControlMine.Action.class),
      RemoteControlMine::action,
      RemoteControlMine::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public void handle(IPayloadContext ctx) {
      Player player = ctx.player();
      Level level = player.level();
      BlockState state = level.getBlockState(this.pos);
      if (!player.isSpectator()
         && state.getBlock() instanceof IExplosive explosive
         && level.getBlockEntity(this.pos) instanceof IOwnable be
         && be.isOwnedBy(player)) {
         this.action.act(explosive, level, this.pos);
      }
   }

   public enum Action {
      ACTIVATE(IExplosive::activateMine),
      DEFUSE(IExplosive::defuseMine),
      DETONATE(IExplosive::explode);

      private final TriConsumer<IExplosive, Level, BlockPos> action;

      Action(TriConsumer<IExplosive, Level, BlockPos> action) {
         this.action = action;
      }

      public void act(IExplosive explosive, Level level, BlockPos pos) {
         this.action.accept(explosive, level, pos);
      }
   }
}
