package net.lionarius.skinrestorer.neoforge.platform;

import net.lionarius.skinrestorer.compat.skinshuffle.SkinShuffleHandshakePayload;
import net.lionarius.skinrestorer.platform.services.CompatibilityHelper;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;

public final class NeoForgeCompatibilityHelper implements CompatibilityHelper {
   @Override
   public void skinShuffle_sendHandshake(ServerPlayer player) {
      player.connection.getConnection().send(new ClientboundCustomPayloadPacket(SkinShuffleHandshakePayload.INSTANCE));
   }
}
