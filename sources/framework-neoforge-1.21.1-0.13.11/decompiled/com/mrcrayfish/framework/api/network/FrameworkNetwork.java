package com.mrcrayfish.framework.api.network;

import java.util.function.Supplier;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

public interface FrameworkNetwork {
   Marker CONFIGURATION_MARKER = MarkerFactory.getMarker("FRAMEWORK_CONFIGURATION");

   void send(Connection var1, Object var2);

   void sendToPlayer(Supplier<ServerPlayer> var1, Object var2);

   void sendToTrackingEntity(Supplier<Entity> var1, Object var2);

   void sendToTrackingBlockEntity(Supplier<BlockEntity> var1, Object var2);

   void sendToTrackingLocation(Supplier<LevelLocation> var1, Object var2);

   void sendToTrackingChunk(Supplier<LevelChunk> var1, Object var2);

   void sendToNearbyPlayers(Supplier<LevelLocation> var1, Object var2);

   void sendToServer(Object var1);

   void sendToAll(Object var1);

   boolean isActive(Connection var1);
}
