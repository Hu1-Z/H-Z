package com.tacz.guns.network.message;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.block.entity.AmmoStorageBlockEntity;
import com.tacz.guns.util.AmmoStorageHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientMessageAmmoStorageInteract implements CustomPacketPayload {
   public static final Type<ClientMessageAmmoStorageInteract> TYPE = new Type(
      ResourceLocation.fromNamespaceAndPath("tacz", "client_message_ammo_storage_interact")
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientMessageAmmoStorageInteract> STREAM_CODEC = StreamCodec.of(
      (buf, message) -> encode(message, buf), ClientMessageAmmoStorageInteract::decode
   );
   private static final String LAST_PICKUP_TAG = "TacAmmoStorageLastPickup";
   private static final String LAST_ACCUMULATE_TAG = "TacAmmoStorageLastAccumulate";
   private static final String ACCUMULATE_AMMO_TAG = "TacAmmoStorageAccumulateAmmo";
   private static final String ACCUMULATE_COUNT_TAG = "TacAmmoStorageAccumulateCount";
   private static final long PICKUP_COOLDOWN_TICKS = 5L;
   private static final long ACCUMULATE_WINDOW_TICKS = 20L;
   private final BlockPos pos;

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public ClientMessageAmmoStorageInteract(BlockPos pos) {
      this.pos = pos;
   }

   public static void encode(ClientMessageAmmoStorageInteract message, RegistryFriendlyByteBuf buf) {
      buf.writeBlockPos(message.pos);
   }

   public static ClientMessageAmmoStorageInteract decode(RegistryFriendlyByteBuf buf) {
      return new ClientMessageAmmoStorageInteract(buf.readBlockPos());
   }

   public static void handle(ClientMessageAmmoStorageInteract message, IPayloadContext context) {
      if (context.flow().isServerbound()) {
         context.enqueueWork(
            () -> {
               ServerPlayer player = (ServerPlayer)context.player();
               if (player != null && !player.isSpectator()) {
                  long gameTime = player.level().getGameTime();
                  long lastPickup = player.getPersistentData().getLong("TacAmmoStorageLastPickup");
                  if (lastPickup <= 0L || gameTime - lastPickup >= 5L) {
                     if (!(player.distanceToSqr(message.pos.getX() + 0.5, message.pos.getY() + 0.5, message.pos.getZ() + 0.5) > 36.0)) {
                        ItemStack gunStack = player.getMainHandItem();
                        if (gunStack.getItem() instanceof IGun gun) {
                           ResourceLocation ammoId = TimelessAPI.getCommonGunIndex(gun.getGunId(gunStack))
                              .map(index -> index.getGunData().getAmmoId())
                              .orElse(null);
                           if (ammoId != null) {
                              if (player.level().getBlockEntity(message.pos) instanceof AmmoStorageBlockEntity storage) {
                                 int amount = AmmoStorageHelper.getStackSize(AmmoStorageHelper.createAmmoStack(ammoId, 1));
                                 ItemStack extracted = storage.extractAmmo(ammoId, amount, false);
                                 if (extracted.isEmpty()) {
                                    player.getPersistentData().putLong("TacAmmoStorageLastPickup", gameTime);
                                    player.displayClientMessage(Component.translatable("message.tacz.ammo_storage.no_gun_stock"), true);
                                 } else {
                                    player.getPersistentData().putLong("TacAmmoStorageLastPickup", gameTime);
                                    int count = extracted.getCount();
                                    if (!player.getInventory().add(extracted)) {
                                       player.drop(extracted, false);
                                    }

                                    int accumulatedCount = getAccumulatedCount(player, ammoId, count, gameTime);
                                    player.displayClientMessage(
                                       Component.translatable(
                                          "message.tacz.ammo_storage.picked",
                                          new Object[]{AmmoStorageHelper.createAmmoStack(ammoId, 1).getHoverName(), accumulatedCount}
                                       ),
                                       true
                                    );
                                    player.level()
                                       .playSound(
                                          null, player.blockPosition(), (SoundEvent)SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.8F, 1.0F
                                       );
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         );
      }
   }

   private static int getAccumulatedCount(ServerPlayer player, ResourceLocation ammoId, int count, long gameTime) {
      String ammoKey = ammoId.toString();
      long lastAccumulate = player.getPersistentData().getLong("TacAmmoStorageLastAccumulate");
      String lastAmmoKey = player.getPersistentData().getString("TacAmmoStorageAccumulateAmmo");
      int accumulated = count;
      if (lastAccumulate > 0L && gameTime - lastAccumulate <= 20L && ammoKey.equals(lastAmmoKey)) {
         accumulated += player.getPersistentData().getInt("TacAmmoStorageAccumulateCount");
      }

      player.getPersistentData().putLong("TacAmmoStorageLastAccumulate", gameTime);
      player.getPersistentData().putString("TacAmmoStorageAccumulateAmmo", ammoKey);
      player.getPersistentData().putInt("TacAmmoStorageAccumulateCount", accumulated);
      return accumulated;
   }
}
