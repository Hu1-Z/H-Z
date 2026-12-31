package dev.fieldmed;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(
   modid = "fieldmed"
)
public final class BackRifleSync {
   private static final Map<ServerPlayer, BackRifleSync.State> LAST = new WeakHashMap<>();
   public static Consumer<BackRifleSync.State> receiver = state -> {
   };

   private BackRifleSync() {
   }

   static BackRifleSync.State snapshot(ServerPlayer var0) {
      return BackRiflePolicy.snapshot(var0, true);
   }

   @SubscribeEvent
   public static void tick(Post event) {
      if (event.getEntity() instanceof ServerPlayer p && p.connection != null && p.connection.isAcceptingMessages() && p.tickCount % 5 == 0) {
         BackRifleSync.State state = snapshot(p);
         if (!state.same(LAST.get(p)) || p.tickCount % 100 == 0) {
            LAST.put(p, state);
            PacketDistributor.sendToPlayersTrackingEntity(p, state, new CustomPacketPayload[0]);
         }

         return;
      }
   }

   @SubscribeEvent
   public static void tracking(StartTracking event) {
      if (event.getEntity() instanceof ServerPlayer observer && event.getTarget() instanceof ServerPlayer target) {
         PacketDistributor.sendToPlayer(observer, snapshot(target), new CustomPacketPayload[0]);
      }
   }

   @SubscribeEvent
   public static void logout(PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer p) {
         LAST.remove(p);
      }
   }

   @EventBusSubscriber(
      modid = "fieldmed",
      bus = Bus.MOD
   )
   public static final class Registration {
      @SubscribeEvent
      public static void register(RegisterPayloadHandlersEvent event) {
         event.registrar("11-tactical")
            .playToClient(BackRifleSync.State.TYPE, BackRifleSync.State.CODEC, (state, context) -> BackRifleSync.receiver.accept(state));
      }
   }

   public static record State(String player, boolean managed, ItemStack first, ItemStack second) implements CustomPacketPayload {
      public static final Type<BackRifleSync.State> TYPE = new Type(FieldMedicine.id("back_rifles"));
      public static final StreamCodec<RegistryFriendlyByteBuf, BackRifleSync.State> CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8,
         BackRifleSync.State::player,
         ByteBufCodecs.BOOL,
         BackRifleSync.State::managed,
         ItemStack.OPTIONAL_STREAM_CODEC,
         BackRifleSync.State::first,
         ItemStack.OPTIONAL_STREAM_CODEC,
         BackRifleSync.State::second,
         BackRifleSync.State::new
      );

      public Type<BackRifleSync.State> type() {
         return TYPE;
      }

      boolean same(BackRifleSync.State other) {
         return other != null && this.managed == other.managed && ItemStack.matches(this.first, other.first) && ItemStack.matches(this.second, other.second);
      }
   }
}
