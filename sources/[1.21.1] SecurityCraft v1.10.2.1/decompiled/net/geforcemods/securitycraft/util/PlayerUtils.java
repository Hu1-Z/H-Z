package net.geforcemods.securitycraft.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.entity.camera.SecurityCamera;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class PlayerUtils {
   private PlayerUtils() {
   }

   public static <T extends Player> T getPlayerFromName(String name) {
      List<T> players = null;
      if (EffectiveSide.get() == LogicalSide.CLIENT) {
         players = Minecraft.getInstance().level.players();
      } else {
         players = ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayers();
      }

      if (players != null) {
         for (T player : players) {
            if (player.getName().getString().equals(name)) {
               return player;
            }
         }
      }

      return null;
   }

   public static boolean isPlayerOnline(String name) {
      if (EffectiveSide.get() == LogicalSide.CLIENT) {
         for (AbstractClientPlayer player : Minecraft.getInstance().level.players()) {
            if (player != null && player.getName().getString().equals(name)) {
               return true;
            }
         }

         return false;
      } else {
         return ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayerByName(name) != null;
      }
   }

   public static void sendMessageToPlayer(String playerName, MutableComponent prefix, MutableComponent text, ChatFormatting color) {
      Player player = getPlayerFromName(playerName);
      if (player != null) {
         sendMessageToPlayer(player, prefix, text, color, false);
      }
   }

   public static void sendMessageToPlayer(Player player, MutableComponent prefix, MutableComponent text, ChatFormatting color) {
      sendMessageToPlayer(player, prefix, text, color, false);
   }

   public static void sendMessageToPlayer(Player player, MutableComponent prefix, MutableComponent text, ChatFormatting color, boolean shouldSendFromClient) {
      if (player != null && player.level().isClientSide == shouldSendFromClient) {
         player.sendSystemMessage(
            Component.literal("[")
               .append(prefix.setStyle(Style.EMPTY.withColor(color)))
               .append(Component.literal("] "))
               .setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE))
               .append(text)
         );
      }
   }

   public static ItemStack getItemStackFromAnyHand(Player player, Item item) {
      Inventory inventory = player.getInventory();
      if (inventory.getSelected().is(item)) {
         return inventory.getSelected();
      } else {
         return ((ItemStack)inventory.offhand.get(0)).is(item) ? (ItemStack)inventory.offhand.get(0) : ItemStack.EMPTY;
      }
   }

   public static boolean isPlayerMountedOnCamera(LivingEntity entity) {
      if (entity instanceof Player player) {
         if (player.level().isClientSide) {
            return ClientHandler.isPlayerMountedOnCamera();
         } else {
            return player instanceof ServerPlayer serverPlayer ? serverPlayer.getCamera() instanceof SecurityCamera : false;
         }
      } else {
         return false;
      }
   }

   public static Component getOwnerComponent(Owner owner) {
      TeamUtils.TeamRepresentation teamRepresentation = TeamUtils.getTeamRepresentation(owner);
      return teamRepresentation != null
         ? Utils.localize(
               "messages.securitycraft:teamOwner", Component.literal(teamRepresentation.name()).withStyle(Style.EMPTY.withColor(teamRepresentation.color()))
            )
            .withStyle(ChatFormatting.GRAY)
         : Component.literal(owner.getName());
   }

   public static Owner getOwnerFromPlayerOrMask(Player player) {
      ItemStack headItem = player.getItemBySlot(EquipmentSlot.HEAD);
      return headItem.is(SCContent.INCOGNITO_MASK) ? new Owner(getNameFromMask(headItem), "ownerUUID") : new Owner(player);
   }

   public static String getNameFromPlayerOrMask(Player player) {
      ItemStack headItem = player.getItemBySlot(EquipmentSlot.HEAD);
      return headItem.is(SCContent.INCOGNITO_MASK) ? getNameFromMask(headItem) : player.getName().getString();
   }

   private static String getNameFromMask(ItemStack mask) {
      return mask.has(DataComponents.CUSTOM_NAME) ? mask.getHoverName().getString() : "owner";
   }

   public static Owner getSkullOwner(Player player) {
      ItemStack stack = player.getItemBySlot(EquipmentSlot.HEAD);
      if (stack.getItem() == Items.PLAYER_HEAD) {
         ResolvableProfile profile = (ResolvableProfile)stack.get(DataComponents.PROFILE);
         if (profile != null) {
            Optional<UUID> profileUUID = profile.id();
            String uuid = "ownerUUID";
            if (profileUUID.isPresent()) {
               uuid = profileUUID.get().toString();
            }

            return new Owner(profile.name().orElse("ownerName"), uuid);
         }
      }

      return null;
   }

   public static Collection<ServerPlayer> getPlayerListFromOwner(Owner owner) {
      ServerPlayer player = getPlayerFromName(owner.getName());
      return player != null ? Arrays.asList(player) : new ArrayList<>();
   }
}
