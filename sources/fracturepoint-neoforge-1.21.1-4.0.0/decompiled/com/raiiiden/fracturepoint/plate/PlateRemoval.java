package com.raiiiden.fracturepoint.plate;

import com.raiiiden.fracturepoint.init.FPSounds;
import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.packengine.api.PackEngineApi;
import com.raiiiden.packengine.pack.definition.ExtraAnimation;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import com.raiiiden.packengine.runtime.PackEngineSounds;
import com.raiiiden.packengine.runtime.SoundGroup;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(modid = "fracturepoint")
public final class PlateRemoval {
   public static final String ANIMATION = "remove";
   private static final Map<UUID, PlateRemoval.Pending> PENDING = new HashMap<>();

   private PlateRemoval() {
   }

   public static void request(ServerPlayer player, PlateCarrier.Side side) {
      ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
      if (PlateCarrier.isCarrier(chest) && !PENDING.containsKey(player.getUUID())) {
         if (PackEngineApi.isBusy(player)) {
            player.displayClientMessage(Component.translatable("message.fracturepoint.plate.busy").withStyle(ChatFormatting.YELLOW), true);
         } else {
            PlateData plate = PlateCarrier.get(chest, side);
            if (plate == null) {
               player.displayClientMessage(
                  Component.translatable(side == PlateCarrier.Side.FRONT ? "message.fracturepoint.plate.no_front" : "message.fracturepoint.plate.no_back")
                     .withStyle(ChatFormatting.RED),
                  true
               );
            } else {
               ItemStack returned = PlateActions.stackFor(plate);
               ItemDefinition definition = PackEngineApi.definitionOf(returned);
               ExtraAnimation clip = definition == null ? null : definition.extraAnimation("remove");
               if (clip == null) {
                  finish(player, new PlateRemoval.Pending(side, chest, 0));
               } else {
                  PENDING.put(player.getUUID(), new PlateRemoval.Pending(side, chest, player.tickCount + clip.duration()));
                  FPNetwork.sendPhantom(player, returned, "remove", clip.duration());
                  ResourceLocation sound = definition.sound("remove");
                  if (sound != null) {
                     PackEngineSounds.play(player, sound, SoundGroup.ACTION);
                  } else {
                     player.level().playSound(null, player, (SoundEvent)FPSounds.PLATE_REMOVE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         PlateRemoval.Pending pending = PENDING.get(player.getUUID());
         if (pending != null) {
            if (player.getItemBySlot(EquipmentSlot.CHEST) != pending.chest()) {
               cancel(player);
            } else {
               if (player.tickCount >= pending.finishTick()) {
                  PENDING.remove(player.getUUID());
                  finish(player, pending);
               }
            }
         }
      }
   }

   private static void finish(ServerPlayer player, PlateRemoval.Pending pending) {
      PlateData plate = PlateCarrier.get(pending.chest(), pending.side());
      if (plate != null) {
         ItemStack returned = PlateActions.stackFor(plate);
         PlateCarrier.set(pending.chest(), pending.side(), null);
         if (!returned.isEmpty() && !player.getInventory().add(returned)) {
            player.drop(returned, false);
         }

         player.displayClientMessage(
            Component.translatable(
                  pending.side() == PlateCarrier.Side.FRONT ? "message.fracturepoint.plate.front_removed" : "message.fracturepoint.plate.back_removed"
               )
               .withStyle(ChatFormatting.GREEN),
            true
         );
      }
   }

   private static void cancel(ServerPlayer player) {
      if (PENDING.remove(player.getUUID()) != null) {
         PackEngineSounds.stop(player, new SoundGroup[]{SoundGroup.ACTION});
         FPNetwork.sendPhantom(player, ItemStack.EMPTY, "", 0);
      }
   }

   public static boolean isRemoving(ServerPlayer player) {
      return PENDING.containsKey(player.getUUID());
   }

   @SubscribeEvent
   public static void onLogout(PlayerLoggedOutEvent event) {
      PENDING.remove(event.getEntity().getUUID());
   }

   @SubscribeEvent
   public static void onClone(Clone event) {
      PENDING.remove(event.getOriginal().getUUID());
   }

   private record Pending(PlateCarrier.Side side, ItemStack chest, int finishTick) {
   }
}
