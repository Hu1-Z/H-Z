package dev.fieldmed;

import java.util.function.Consumer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.joml.Vector3f;

public final class HealthNetwork {
   public static Consumer<CompoundTag> clientReceiver = var0 -> {
   };

   private HealthNetwork() {
   }

   static void register(RegisterPayloadHandlersEvent var0) {
      PayloadRegistrar var1 = var0.registrar("11-tactical");
      var1.playToServer(HealthNetwork.KitAction.TYPE, HealthNetwork.KitAction.CODEC, (var0x, var1x) -> {
         Player var3;
         if ((var3 = var1x.player()) instanceof ServerPlayer) {
            ServerPlayer var2 = (ServerPlayer)var3;
            Kit.request(var2, var0x.tag());
         }
      });
      var1.playToServer(HealthNetwork.Configure.TYPE, HealthNetwork.Configure.CODEC, (var0x, var1x) -> {
         Player var3;
         if ((var3 = var1x.player()) instanceof ServerPlayer) {
            ServerPlayer var2 = (ServerPlayer)var3;
            ThermalRules.handle(var2, var0x.request());
         }
      });
      var1.playToClient(HealthNetwork.Update.TYPE, HealthNetwork.Update.CODEC, (var0x, var1x) -> clientReceiver.accept(var0x.tag()));
      var1.playToServer(HealthNetwork.Unlock.TYPE, HealthNetwork.Unlock.CODEC, (var0x, var1x) -> {
         Player var3;
         if ((var3 = var1x.player()) instanceof ServerPlayer) {
            ServerPlayer var2 = (ServerPlayer)var3;
            if (var2.isAlive()) {
               if (var0x.code() == 1420) {
                  FieldMedicine.state(var2).expanded = true;
                  sync(var2, true);
               } else {
                  CompoundTag var4 = new CompoundTag();
                  var4.putBoolean("wrongPassword", true);
                  PacketDistributor.sendToPlayer(var2, new HealthNetwork.Update(var4), new CustomPacketPayload[0]);
               }

               return;
            }
         }
      });
      var1.playToServer(HealthNetwork.Select.TYPE, HealthNetwork.Select.CODEC, (var0x, var1x) -> {
         Player var3;
         if ((var3 = var1x.player()) instanceof ServerPlayer) {
            ServerPlayer var2 = (ServerPlayer)var3;
            if (var2.isAlive()) {
               HealthState var4 = FieldMedicine.state(var2);
               BodyPart var5 = BodyPart.byId(var0x.part());
               if (var0x.part() == -6) {
                  if (var2.isCreative()) HealthEffects.creativeHeal(var2,var4);
                  return;
               }
               if (var0x.part() == -5) {
                  FieldMedicine.frost(var2);
                  return;
               }

               if (var0x.part() == -3) {
                  HealingScene.start(var2);
                  return;
               }

               if (var0x.part() == -4) {
                  if (!var4.expanded) {
                     return;
                  }

                  var4.temperature.toggle(var2);
               } else if (var0x.part() == -2) {
                  if (!var4.expanded) {
                     return;
                  }

                  var4.expanded = false;
                  BodyPart var6 = BodyPart.byId(var4.selected);
                  if (var6 != null && !var4.visible(var6)) {
                     var4.selected = -1;
                  }
               } else {
                  if (var0x.part() != -1 && (var5 == null || !var4.visible(var5))) {
                     return;
                  }

                  var4.selected = var0x.part();
               }

               sync(var2, false);
               return;
            }
         }
      });
   }

   static void sync(ServerPlayer var0, boolean var1) {
      if (var0.connection != null && var0.connection.isAcceptingMessages()) {
         HealthState var2 = FieldMedicine.state(var0);
         CompoundTag var3 = var2.snapshot();
         var3.putBoolean("kit", Kit.active(var0));
         if (var2.expanded) {
            var3.putBoolean("thermalAdmin", ThermalRules.admin(var0));
         }

         if (var1 || !var3.equals(var2.lastSent)) {
            var2.lastSent = var3;
            PacketDistributor.sendToPlayer(var0, new HealthNetwork.Update(var3), new CustomPacketPayload[0]);
         }
      }
   }

   static void healing(ServerPlayer var0, int var1) {
      CompoundTag var2 = new CompoundTag();
      var2.putInt("healingScene", var1);
      if (var0.connection.isAcceptingMessages()) {
         PacketDistributor.sendToPlayer(var0, new HealthNetwork.Update(var2), new CustomPacketPayload[0]);
      }
   }

   static void sceneOutcome(ServerPlayer var0) {
      CompoundTag var1 = new CompoundTag();
      var1.putBoolean("sceneGirl", var0.getRandom().nextBoolean());
      PacketDistributor.sendToPlayer(var0, new HealthNetwork.Update(var1), new CustomPacketPayload[0]);
   }

   static void veinWarning(ServerPlayer var0) {
      CompoundTag var1 = new CompoundTag();
      var1.putBoolean("veinWarning", true);
      PacketDistributor.sendToPlayer(var0, new HealthNetwork.Update(var1), new CustomPacketPayload[0]);
   }

   static void stopConcussion(ServerPlayer var0) {
      CompoundTag var1 = new CompoundTag();
      var1.putBoolean("stopConcussion", true);
      PacketDistributor.sendToPlayer(var0, new HealthNetwork.Update(var1), new CustomPacketPayload[0]);
   }

   static void chestSound(ServerPlayer var0) {
      CompoundTag var1 = new CompoundTag();
      var1.putBoolean("chestSound", true);
      PacketDistributor.sendToPlayer(var0, new HealthNetwork.Update(var1), new CustomPacketPayload[0]);
   }

   static void toeFlash(ServerPlayer var0) {
      CompoundTag var1 = new CompoundTag();
      var1.putBoolean("toeFlash", true);
      PacketDistributor.sendToPlayer(var0, new HealthNetwork.Update(var1), new CustomPacketPayload[0]);
   }

   static void drip(ServerPlayer var0, int var1) {
      ServerLevel var2 = var0.serverLevel();
      RandomSource var3 = var0.getRandom();
      Vec3 var4 = var0.position().add((var3.nextDouble() - 0.5) * 0.48, 0.0, (var3.nextDouble() - 0.5) * 0.48);
      var2.sendParticles(new DustParticleOptions(new Vector3f(0.61F, 0.02F, 0.035F), 0.85F), var4.x, var4.y + 0.22, var4.z, 3 + var1, 0.18, 0.1, 0.18, 0.01);
      BlockHitResult var5 = var2.clip(new ClipContext(var4.add(0.0, 0.3, 0.0), var4.add(0.0, -6.0, 0.0), Block.COLLIDER, Fluid.NONE, var0));
      if (var5.getType() == Type.BLOCK) {
         Vec3 var6 = var5.getLocation();
         CompoundTag var7 = new CompoundTag();
         var7.putBoolean("drip", true);
         var7.putDouble("x", var6.x);
         var7.putDouble("y", var6.y);
         var7.putDouble("z", var6.z);
         var7.putInt("intensity", var1);
         PacketDistributor.sendToPlayersNear(var2, null, var6.x, var6.y, var6.z, 48.0, new HealthNetwork.Update(var7), new CustomPacketPayload[0]);
      }
   }

   public static record Configure(CompoundTag request) implements CustomPacketPayload {
      static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<HealthNetwork.Configure> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(
         FieldMedicine.id("temperature")
      );
      static final StreamCodec<RegistryFriendlyByteBuf, HealthNetwork.Configure> CODEC = StreamCodec.composite(
         ByteBufCodecs.COMPOUND_TAG, HealthNetwork.Configure::request, HealthNetwork.Configure::new
      );

      public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<HealthNetwork.Configure> type() {
         return TYPE;
      }
   }

   public static record KitAction(CompoundTag tag) implements CustomPacketPayload {
      static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<HealthNetwork.KitAction> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(
         FieldMedicine.id("kit")
      );
      static final StreamCodec<RegistryFriendlyByteBuf, HealthNetwork.KitAction> CODEC = StreamCodec.composite(
         ByteBufCodecs.COMPOUND_TAG, HealthNetwork.KitAction::tag, HealthNetwork.KitAction::new
      );

      public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<HealthNetwork.KitAction> type() {
         return TYPE;
      }
   }

   public static record Select(int part) implements CustomPacketPayload {
      static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<HealthNetwork.Select> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(
         FieldMedicine.id("select")
      );
      static final StreamCodec<RegistryFriendlyByteBuf, HealthNetwork.Select> CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, HealthNetwork.Select::part, HealthNetwork.Select::new
      );

      public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<HealthNetwork.Select> type() {
         return TYPE;
      }
   }

   public static record Unlock(int code) implements CustomPacketPayload {
      static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<HealthNetwork.Unlock> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(
         FieldMedicine.id("unlock")
      );
      static final StreamCodec<RegistryFriendlyByteBuf, HealthNetwork.Unlock> CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, HealthNetwork.Unlock::code, HealthNetwork.Unlock::new
      );

      public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<HealthNetwork.Unlock> type() {
         return TYPE;
      }
   }

   public static record Update(CompoundTag tag) implements CustomPacketPayload {
      static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<HealthNetwork.Update> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(
         FieldMedicine.id("update")
      );
      static final StreamCodec<RegistryFriendlyByteBuf, HealthNetwork.Update> CODEC = StreamCodec.composite(
         ByteBufCodecs.COMPOUND_TAG, HealthNetwork.Update::tag, HealthNetwork.Update::new
      );

      public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<HealthNetwork.Update> type() {
         return TYPE;
      }
   }
}
