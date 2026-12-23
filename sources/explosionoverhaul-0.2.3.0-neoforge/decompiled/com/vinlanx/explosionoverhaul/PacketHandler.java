package com.vinlanx.explosionoverhaul;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.function.Supplier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class PacketHandler {
   private static final String PROTOCOL_VERSION = "1";
   public static final PacketHandler INSTANCE = new PacketHandler();

   public static void register() {
   }

   @SubscribeEvent
   public static void registerPayloads(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      register(registrar, CameraShakePacket.TYPE, CameraShakePacket.STREAM_CODEC);
      register(registrar, ExplosionVisualsPacket.TYPE, ExplosionVisualsPacket.STREAM_CODEC);
      register(registrar, SpawnCustomGlowPacket.TYPE, SpawnCustomGlowPacket.STREAM_CODEC);
      register(registrar, PlayTrackedSoundPacket.TYPE, PlayTrackedSoundPacket.STREAM_CODEC);
      register(registrar, SuppressExplosionSoundPacket.TYPE, SuppressExplosionSoundPacket.STREAM_CODEC);
      register(registrar, StartConcussionPacket.TYPE, StartConcussionPacket.STREAM_CODEC);
      register(registrar, SpawnShockwavePacket.TYPE, SpawnShockwavePacket.STREAM_CODEC);
      register(registrar, SpawnDustCloudPacket.TYPE, SpawnDustCloudPacket.STREAM_CODEC);
      register(registrar, SpawnMistCloudPacket.TYPE, SpawnMistCloudPacket.STREAM_CODEC);
      register(registrar, SpawnAmbientCaveDustPacket.TYPE, SpawnAmbientCaveDustPacket.STREAM_CODEC);
      register(registrar, SpawnLineSparksPacket.TYPE, SpawnLineSparksPacket.STREAM_CODEC);
      register(registrar, FlashEffectPacket.TYPE, FlashEffectPacket.STREAM_CODEC);
      register(registrar, LowPassTestPacket.TYPE, LowPassTestPacket.STREAM_CODEC);
      register(registrar, BlurTestPacket.TYPE, BlurTestPacket.STREAM_CODEC);
      register(registrar, CameraShakeConcussionPacket.TYPE, CameraShakeConcussionPacket.STREAM_CODEC);
      register(registrar, OpenALTogglePacket.TYPE, OpenALTogglePacket.STREAM_CODEC);
      register(registrar, ScanProgressPacket.TYPE, ScanProgressPacket.STREAM_CODEC);
      register(registrar, ScanPromptPacket.TYPE, ScanPromptPacket.STREAM_CODEC);
      register(registrar, ScanControlPacket.TYPE, ScanControlPacket.STREAM_CODEC);
      register(registrar, ScanInfoPacket.TYPE, ScanInfoPacket.STREAM_CODEC);
      register(registrar, ScanLoadPromptPacket.TYPE, ScanLoadPromptPacket.STREAM_CODEC);
      register(registrar, ScanLoadControlPacket.TYPE, ScanLoadControlPacket.STREAM_CODEC);
   }

   private static <T extends CustomPacketPayload> void register(PayloadRegistrar registrar, Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
      registrar.playBidirectional(type, codec, new DirectionalPayloadHandler(PacketHandler::dispatchPayload, PacketHandler::dispatchPayload));
   }

   private static <T extends CustomPacketPayload> void dispatchPayload(T payload, IPayloadContext context) {
      Supplier<NetworkEvent.Context> oldContext = () -> new NetworkEvent.Context(context);

      try {
         Method staticHandle = payload.getClass().getMethod("handle", payload.getClass(), Supplier.class);
         staticHandle.invoke(null, payload, oldContext);
      } catch (NoSuchMethodException var6) {
         try {
            Method instanceHandle = payload.getClass().getMethod("handle", Supplier.class);
            instanceHandle.invoke(payload, oldContext);
         } catch (NoSuchMethodException e) {
            ExplosionOverhaul.LOGGER.warn("Packet {} has no compatible handle method", payload.getClass().getName());
         } catch (IllegalAccessException | InvocationTargetException e) {
            ExplosionOverhaul.LOGGER.warn("Failed to handle packet {}", payload.getClass().getName(), e);
         }
      } catch (IllegalAccessException | InvocationTargetException e) {
         ExplosionOverhaul.LOGGER.warn("Failed to handle packet {}", payload.getClass().getName(), e);
      }
   }

   public void send(PacketHandler.PacketTarget target, CustomPacketPayload payload) {
      if (target instanceof PacketHandler.PlayerTarget playerTarget) {
         if (playerTarget.player != null) {
            PacketDistributor.sendToPlayer(playerTarget.player, payload, new CustomPacketPayload[0]);
         }
      } else if (target instanceof PacketHandler.AllTarget) {
         PacketDistributor.sendToAllPlayers(payload, new CustomPacketPayload[0]);
      } else if (target instanceof PacketHandler.NearTarget nearTarget) {
         sendNear(nearTarget.targetPoint, payload);
      }
   }

   public void sendToServer(CustomPacketPayload payload) {
      PacketDistributor.sendToServer(payload, new CustomPacketPayload[0]);
   }

   public static PacketHandler.PacketTarget player(ServerPlayer player) {
      return new PacketHandler.PlayerTarget(player);
   }

   public static PacketHandler.PacketTarget all() {
      return PacketHandler.AllTarget.INSTANCE;
   }

   public static PacketHandler.PacketTarget near(PacketHandler.TargetPoint targetPoint) {
      return new PacketHandler.NearTarget(targetPoint);
   }

   private static void sendNear(PacketHandler.TargetPoint targetPoint, CustomPacketPayload payload) {
      MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
      if (server != null) {
         ServerLevel level = server.getLevel(targetPoint.dimension());
         if (level != null) {
            double maxDistanceSqr = targetPoint.range() * targetPoint.range();

            for (ServerPlayer player : level.players()) {
               if (player.distanceToSqr(targetPoint.x(), targetPoint.y(), targetPoint.z()) <= maxDistanceSqr) {
                  PacketDistributor.sendToPlayer(player, payload, new CustomPacketPayload[0]);
               }
            }
         }
      }
   }

   private enum AllTarget implements PacketHandler.PacketTarget {
      INSTANCE;
   }

   private record NearTarget(PacketHandler.TargetPoint targetPoint) implements PacketHandler.PacketTarget {
   }

   public sealed interface PacketTarget permits PacketHandler.PlayerTarget, PacketHandler.AllTarget, PacketHandler.NearTarget {
   }

   private record PlayerTarget(ServerPlayer player) implements PacketHandler.PacketTarget {
   }

   public record TargetPoint(double x, double y, double z, double range, ResourceKey<Level> dimension) {
   }
}
