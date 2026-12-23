package frontline.combat.fcp.network;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class FCPNetwork {
   private static final String PROTOCOL = "1";
   private static final Map<Class<?>, Type<?>> TYPES = new HashMap<>();
   public static final FCPNetwork.Channel FCP_HANDLER = new FCPNetwork.Channel();

   public static FCPNetwork.Target player(ServerPlayer player) {
      return payload -> PacketDistributor.sendToPlayer(player, payload, new CustomPacketPayload[0]);
   }

   public static FCPNetwork.Target tracking(Entity entity) {
      return payload -> PacketDistributor.sendToPlayersTrackingEntity(entity, payload, new CustomPacketPayload[0]);
   }

   private FCPNetwork() {
   }

   private static <T> CustomPacketPayload wrap(T message) {
      Type<FCPNetwork.Envelope<T>> type = (Type<FCPNetwork.Envelope<T>>)TYPES.get(message.getClass());
      if (type == null) {
         throw new IllegalArgumentException("Unregistered FCP packet " + message.getClass().getName());
      } else {
         return new FCPNetwork.Envelope(type, message);
      }
   }

   private static <T> void message(
      PayloadRegistrar registrar,
      Class<T> clazz,
      BiConsumer<T, FriendlyByteBuf> encode,
      Function<FriendlyByteBuf, T> decode,
      BiConsumer<T, Supplier<NetworkEvent.Context>> handle
   ) {
      String path = clazz.getSimpleName().replaceAll("Packet$", "").replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
      Type<FCPNetwork.Envelope<T>> type = new Type(ResourceLocation.fromNamespaceAndPath("fcp", path));
      TYPES.put(clazz, type);
      StreamCodec<RegistryFriendlyByteBuf, FCPNetwork.Envelope<T>> codec = StreamCodec.of(
         (buf, envelope) -> encode.accept((T)envelope.message(), buf), buf -> new FCPNetwork.Envelope(type, decode.apply(buf))
      );
      registrar.playBidirectional(type, codec, (envelope, context) -> {
         NetworkEvent.Context wrapped = new NetworkEvent.Context(context);
         handle.accept((T)envelope.message(), () -> wrapped);
      });
   }

   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      message(registrar, OpenVehicleHoldPacket.class, OpenVehicleHoldPacket::encode, OpenVehicleHoldPacket::decode, OpenVehicleHoldPacket::handle);
      message(
         registrar,
         RequestFcpConfigStatePacket.class,
         RequestFcpConfigStatePacket::encode,
         RequestFcpConfigStatePacket::decode,
         RequestFcpConfigStatePacket::handle
      );
      message(registrar, SetMulticrewPacket.class, SetMulticrewPacket::encode, SetMulticrewPacket::decode, SetMulticrewPacket::handle);
      message(registrar, FcpConfigStatePacket.class, FcpConfigStatePacket::encode, FcpConfigStatePacket::decode, FcpConfigStatePacket::handle);
      message(registrar, SetWorldSettingPacket.class, SetWorldSettingPacket::encode, SetWorldSettingPacket::decode, SetWorldSettingPacket::handle);
      message(registrar, ReloadEmplacementPacket.class, ReloadEmplacementPacket::encode, ReloadEmplacementPacket::decode, ReloadEmplacementPacket::handle);
      message(registrar, StugnaRemoteStatePacket.class, StugnaRemoteStatePacket::encode, StugnaRemoteStatePacket::decode, StugnaRemoteStatePacket::handle);
      message(registrar, StugnaRemoteActionPacket.class, StugnaRemoteActionPacket::encode, StugnaRemoteActionPacket::decode, StugnaRemoteActionPacket::handle);
      message(registrar, StugnaAimPacket.class, StugnaAimPacket::encode, StugnaAimPacket::decode, StugnaAimPacket::handle);
      message(registrar, GunnerSmokePacket.class, GunnerSmokePacket::encode, GunnerSmokePacket::decode, GunnerSmokePacket::handle);
      message(registrar, EngineControlPacket.class, EngineControlPacket::encode, EngineControlPacket::decode, EngineControlPacket::handle);
      message(registrar, SquadFirePacket.class, SquadFirePacket::encode, SquadFirePacket::decode, SquadFirePacket::handle);
      message(registrar, HimarsTargetPacket.class, HimarsTargetPacket::encode, HimarsTargetPacket::decode, HimarsTargetPacket::handle);
      message(registrar, HimarsTvAimPacket.class, HimarsTvAimPacket::encode, HimarsTvAimPacket::decode, HimarsTvAimPacket::handle);
   }

   public static final class Channel {
      private Channel() {
      }

      public void sendToServer(Object message) {
         PacketDistributor.sendToServer(FCPNetwork.wrap(message), new CustomPacketPayload[0]);
      }

      public void send(FCPNetwork.Target target, Object message) {
         target.accept(FCPNetwork.wrap(message));
      }
   }

   private record Envelope<T>(Type<FCPNetwork.Envelope<T>> type, T message) implements CustomPacketPayload {
   }

   public interface Target extends Consumer<CustomPacketPayload> {
   }
}
