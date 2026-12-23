package com.raiiiden.packengine.network;

import com.raiiiden.packengine.platform.Platform;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;

public final class PackEngineNetwork {
   public static final String PROTOCOL_VERSION = "4";
   public static final List<PackEngineNetwork.Message<?>> MESSAGES = List.of(
      new PackEngineNetwork.Message<>(
         PlayItemSoundPacket.class, "play_item_sound", PlayItemSoundPacket::encode, PlayItemSoundPacket::decode, PlayItemSoundPacket::handle
      ),
      new PackEngineNetwork.Message<>(
         StopItemSoundPacket.class, "stop_item_sound", StopItemSoundPacket::encode, StopItemSoundPacket::decode, StopItemSoundPacket::handle
      ),
      new PackEngineNetwork.Message<>(AnimationPacket.class, "animation", AnimationPacket::encode, AnimationPacket::decode, AnimationPacket::handle),
      new PackEngineNetwork.Message<>(HitboxPacket.class, "hitbox", HitboxPacket::encode, HitboxPacket::decode, HitboxPacket::handle)
   );

   private PackEngineNetwork() {
   }

   public static void sendToTrackingAndSelf(Entity entity, Object message) {
      Platform.get().sendToTrackingAndSelf(entity, message);
   }

   public static void sendToTracking(Entity entity, Object message) {
      Platform.get().sendToTracking(entity, message);
   }

   public record Message<T>(Class<T> type, String name, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, Consumer<T> handler) {
   }
}
