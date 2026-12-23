package com.raiiiden.fracturepoint.vision;

import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(modid = "fracturepoint")
public final class VisorToggle {
   private static final Map<UUID, VisorToggle.Pending> PENDING = new HashMap<>();

   private VisorToggle() {
   }

   public static void request(ServerPlayer player) {
      ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
      ArmorDefinition.Toggle toggle = Visor.toggle(helmet);
      if (toggle != null && !PENDING.containsKey(player.getUUID())) {
         boolean open = !Visor.isOpen(helmet);
         FPNetwork.sendVisorAnimation(player, open, toggle.toggleTick());
         if (toggle.toggleTick() == 0) {
            apply(player, new VisorToggle.Pending(helmet, open, 0));
         } else {
            PENDING.put(player.getUUID(), new VisorToggle.Pending(helmet, open, player.tickCount + toggle.toggleTick()));
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         VisorToggle.Pending pending = PENDING.get(player.getUUID());
         if (pending != null && player.tickCount >= pending.applyTick()) {
            PENDING.remove(player.getUUID());
            if (player.getItemBySlot(EquipmentSlot.HEAD) == pending.helmet()) {
               apply(player, pending);
            }
         }
      }
   }

   private static void apply(ServerPlayer player, VisorToggle.Pending pending) {
      ArmorDefinition.Toggle toggle = Visor.toggle(pending.helmet());
      if (toggle != null) {
         Visor.setOpen(pending.helmet(), pending.open());
         SoundEvent sound = (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(pending.open() ? toggle.openSound() : toggle.closeSound());
         if (sound != null) {
            player.level().playSound(null, player, sound, SoundSource.PLAYERS, 1.0F, 1.0F);
         }
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerLoggedOutEvent event) {
      PENDING.remove(event.getEntity().getUUID());
   }

   private record Pending(ItemStack helmet, boolean open, int applyTick) {
   }
}
