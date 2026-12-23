package com.github.rinorsi.cadeditor.common.logic;

import com.github.rinorsi.cadeditor.common.CommonUtil;
import com.github.rinorsi.cadeditor.common.ModTexts;
import com.github.rinorsi.cadeditor.common.network.BlockEditorPacket;
import com.github.rinorsi.cadeditor.common.network.BlockInventoryItemEditorPacket;
import com.github.rinorsi.cadeditor.common.network.EntityEditorPacket;
import com.github.rinorsi.cadeditor.common.network.EntityInventoryItemEditorPacket;
import com.github.rinorsi.cadeditor.common.network.MainHandItemEditorPacket;
import com.github.rinorsi.cadeditor.common.network.PlayerInventoryItemEditorPacket;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ServerEditorUpdateLogic {
   private static final Component VERIFICATION_FAILED = Component.literal("Update verification failed; inventory re-synced. Please check the item.");
   private static final Logger LOGGER = LogManager.getLogger();

   private ServerEditorUpdateLogic() {
   }

   public static void onMainHandItemEditorUpdate(ServerPlayer player, MainHandItemEditorPacket.Update response) {
      ItemStack normalizedStack = normalize(response.getItemStack());
      if (!PermissionLogic.hasPermission(player)) {
         CommonUtil.showItemUpdateFailure(player, normalizedStack, ModTexts.errorPermissionDenied(ModTexts.ITEM));
      } else {
         try {
            int hotbarIdx = player.getInventory().selected;
            player.getInventory().setItem(hotbarIdx, normalizedStack.copy());
            player.setItemInHand(InteractionHand.MAIN_HAND, normalizedStack.copy());
            player.getInventory().setChanged();
            if (player.containerMenu != null) {
               player.containerMenu.broadcastChanges();
            }

            syncMainHand(player);
            queueMainHandVerification(player, normalizedStack);
         } catch (Exception e) {
            LOGGER.error("Failed to apply main hand item update for {}", player.getGameProfile().getName(), e);
            CommonUtil.showItemUpdateFailure(player, normalizedStack, ModTexts.Messages.ERROR_GENERIC);
         }
      }
   }

   public static void onPlayerInventoryItemEditorUpdate(ServerPlayer player, PlayerInventoryItemEditorPacket.Update response) {
      ItemStack normalizedStack = normalize(response.getItemStack());
      if (!PermissionLogic.hasPermission(player)) {
         CommonUtil.showItemUpdateFailure(player, normalizedStack, ModTexts.errorPermissionDenied(ModTexts.ITEM));
      } else {
         try {
            player.getInventory().setItem(response.getSlot(), normalizedStack.copy());
            player.getInventory().setChanged();
            if (player.containerMenu != null) {
               player.containerMenu.broadcastChanges();
            }

            syncInventorySlot(player, response.getSlot());
            queueInventoryVerification(player, response.getSlot(), normalizedStack);
         } catch (Exception e) {
            LOGGER.error("Failed to apply inventory item update for {} (slot {})", player.getGameProfile().getName(), response.getSlot(), e);
            CommonUtil.showItemUpdateFailure(player, normalizedStack, ModTexts.Messages.ERROR_GENERIC);
         }
      }
   }

   public static void onBlockInventoryItemEditorUpdate(ServerPlayer player, BlockInventoryItemEditorPacket.Update response) {
      ItemStack normalizedStack = normalize(response.getItemStack());
      if (!PermissionLogic.hasPermission(player)) {
         CommonUtil.showItemUpdateFailure(player, normalizedStack, ModTexts.errorPermissionDenied(ModTexts.ITEM));
      } else {
         Level level = player.level();
         BlockPos pos = response.getBlockPos();
         BlockState state = level.getBlockState(pos);
         if (level.getBlockEntity(pos) instanceof Container container) {
            try {
               container.setItem(response.getSlot(), normalizedStack.copy());
               container.setChanged();
               level.sendBlockUpdated(pos, state, state, 2);
               CommonUtil.showItemUpdateSuccess(player, normalizedStack);
               if (player.containerMenu != null) {
                  player.containerMenu.broadcastChanges();
               }
            } catch (Exception e) {
               LOGGER.error("Failed to update block inventory at {} (slot {}) for {}", pos, response.getSlot(), player.getGameProfile().getName(), e);
               CommonUtil.showItemUpdateFailure(player, normalizedStack, ModTexts.Messages.ERROR_GENERIC);
            }
         } else {
            CommonUtil.showItemUpdateFailure(player, normalizedStack, Component.translatable("cadeditor.message.no_target_found", new Object[]{ModTexts.ITEM}));
         }
      }
   }

   public static void onEntityInventoryItemEditorUpdate(ServerPlayer player, EntityInventoryItemEditorPacket.Update response) {
      ItemStack normalizedStack = normalize(response.getItemStack());
      if (!PermissionLogic.hasPermission(player)) {
         CommonUtil.showItemUpdateFailure(player, normalizedStack, ModTexts.errorPermissionDenied(ModTexts.ITEM));
      } else {
         Level level = player.level();
         if (level.getEntity(response.getEntityId()) instanceof Container container) {
            try {
               container.setItem(response.getSlot(), normalizedStack.copy());
               container.setChanged();
               CommonUtil.showItemUpdateSuccess(player, normalizedStack);
               if (player.containerMenu != null) {
                  player.containerMenu.broadcastChanges();
               }
            } catch (Exception e) {
               LOGGER.error("Failed to update entity inventory for entity {} (slot {})", response.getEntityId(), response.getSlot(), e);
               CommonUtil.showItemUpdateFailure(player, normalizedStack, ModTexts.Messages.ERROR_GENERIC);
            }
         } else {
            CommonUtil.showItemUpdateFailure(player, normalizedStack, Component.translatable("cadeditor.message.no_target_found", new Object[]{ModTexts.ITEM}));
         }
      }
   }

   public static void onBlockEditorUpdate(ServerPlayer player, BlockEditorPacket.Update update) {
      if (!PermissionLogic.hasPermission(player)) {
         CommonUtil.showPermissionError(player, ModTexts.BLOCK);
      } else {
         Level level = player.level();
         BlockPos pos = update.getBlockPos();
         BlockState oldState = level.getBlockState(pos);

         try {
            level.setBlock(pos, update.getBlockState(), 3);
            BlockState currentState = level.getBlockState(pos);
            if (update.getTag() != null) {
               BlockEntity blockEntity = level.getBlockEntity(pos);
               if (blockEntity == null) {
                  CommonUtil.showTargetError(player, ModTexts.BLOCK);
                  return;
               }

               blockEntity.loadWithComponents(update.getTag(), player.registryAccess());
               blockEntity.setChanged();
            }

            level.sendBlockUpdated(pos, oldState, currentState, 2);
            CommonUtil.showUpdateSuccess(player, ModTexts.BLOCK);
         } catch (Exception e) {
            LOGGER.error("Failed to update block at {} for {}", pos, player.getGameProfile().getName(), e);
            CommonUtil.showMessage(player, ModTexts.Messages.ERROR_GENERIC);
         }
      }
   }

   public static void onEntityEditorUpdate(ServerPlayer player, EntityEditorPacket.Update update) {
      if (!PermissionLogic.hasPermission(player)) {
         CommonUtil.showPermissionError(player, ModTexts.ENTITY);
      } else {
         Level level = player.level();
         Entity entity = level.getEntity(update.getEntityId());
         if (entity != null) {
            try {
               CompoundTag appliedTag = update.getTag().copy();
               entity.load(appliedTag);
               if (entity.level() instanceof ServerLevel serverLevel) {
                  reloadPassengers(serverLevel, entity, appliedTag);
                  serverLevel.getChunkSource()
                     .broadcastAndSend(entity, new ClientboundSetEntityDataPacket(entity.getId(), entity.getEntityData().getNonDefaultValues()));
               }

               CommonUtil.showUpdateSuccess(player, ModTexts.ENTITY);
            } catch (Exception e) {
               LOGGER.error("Failed to update entity {} for {}", update.getEntityId(), player.getGameProfile().getName(), e);
               CommonUtil.showMessage(player, ModTexts.Messages.ERROR_GENERIC);
            }
         } else {
            CommonUtil.showTargetError(player, ModTexts.ENTITY);
         }
      }
   }

   private static void reloadPassengers(ServerLevel level, Entity entity, CompoundTag sourceTag) {
      clearExistingPassengers(entity);
      if (sourceTag.contains("Passengers", 9)) {
         for (Tag tag : sourceTag.getList("Passengers", 10)) {
            if (tag instanceof CompoundTag passengerTag) {
               spawnPassengerRecursive(level, entity, passengerTag);
            }
         }
      }
   }

   private static void clearExistingPassengers(Entity entity) {
      for (Entity passenger : List.copyOf(entity.getPassengers())) {
         passenger.stopRiding();
         if (!(passenger instanceof ServerPlayer)) {
            passenger.discard();
         }
      }

      entity.ejectPassengers();
   }

   private static void spawnPassengerRecursive(ServerLevel level, Entity vehicle, CompoundTag passengerData) {
      CompoundTag passengerTag = passengerData.copy();
      ListTag nested = passengerTag.contains("Passengers", 9) ? passengerTag.getList("Passengers", 10) : null;
      passengerTag.remove("Passengers");
      Entity passenger = (Entity)EntityType.create(passengerTag, level).orElse(null);
      if (passenger != null) {
         if (!passengerData.contains("Pos", 9)) {
            passenger.moveTo(vehicle.getX(), vehicle.getY(), vehicle.getZ(), passenger.getYRot(), passenger.getXRot());
         }

         level.addFreshEntity(passenger);
         if (!passenger.startRiding(vehicle, true)) {
            passenger.discard();
         } else {
            if (nested != null) {
               for (Tag nestedTag : nested) {
                  if (nestedTag instanceof CompoundTag nestedCompound) {
                     spawnPassengerRecursive(level, passenger, nestedCompound);
                  }
               }
            }
         }
      }
   }

   private static int toMenuSlotIndex(int invIndex) {
      return invIndex >= 0 && invIndex < 9 ? 36 + invIndex : invIndex;
   }

   private static void syncMainHand(ServerPlayer player) {
      AbstractContainerMenu menu = (AbstractContainerMenu)(player.containerMenu != null ? player.containerMenu : player.inventoryMenu);
      int stateId = menu.incrementStateId();
      int hotbarIdx = player.getInventory().selected;
      int menuSlot = 36 + hotbarIdx;
      player.connection.send(new ClientboundContainerSetSlotPacket(menu.containerId, stateId, menuSlot, player.getMainHandItem().copy()));
      player.connection.send(new ClientboundSetEquipmentPacket(player.getId(), List.of(Pair.of(EquipmentSlot.MAINHAND, player.getMainHandItem().copy()))));
   }

   private static void syncInventorySlot(ServerPlayer player, int invIndex) {
      AbstractContainerMenu menu = (AbstractContainerMenu)(player.containerMenu != null ? player.containerMenu : player.inventoryMenu);
      int stateId = menu.incrementStateId();
      int menuSlot = toMenuSlotIndex(invIndex);
      player.connection.send(new ClientboundContainerSetSlotPacket(menu.containerId, stateId, menuSlot, player.getInventory().getItem(invIndex).copy()));
   }

   private static void forceInventorySync(ServerPlayer player) {
      AbstractContainerMenu menu = (AbstractContainerMenu)(player.containerMenu != null ? player.containerMenu : player.inventoryMenu);
      int stateId = menu.incrementStateId();
      player.connection.send(new ClientboundContainerSetContentPacket(menu.containerId, stateId, menu.getItems(), menu.getCarried()));
      player.connection
         .send(
            new ClientboundSetEquipmentPacket(
               player.getId(),
               List.of(Pair.of(EquipmentSlot.MAINHAND, player.getMainHandItem().copy()), Pair.of(EquipmentSlot.OFFHAND, player.getOffhandItem().copy()))
            )
         );
   }

   private static void queueMainHandVerification(ServerPlayer player, ItemStack expected) {
      ItemStack expectedCopy = expected.copy();
      scheduleVerification(player, () -> {
         ItemStack current = player.getMainHandItem();
         if (areStacksEquivalent(current, expectedCopy)) {
            CommonUtil.showItemUpdateSuccess(player, expectedCopy);
         } else {
            logStackDiff("MainHand", current, expectedCopy, player);
            forceInventorySync(player);
            CommonUtil.showItemUpdateFailure(player, expectedCopy, VERIFICATION_FAILED);
         }
      });
   }

   private static void queueInventoryVerification(ServerPlayer player, int slot, ItemStack expected) {
      int size = player.getInventory().getContainerSize();
      if (slot >= 0 && slot < size) {
         ItemStack expectedCopy = expected.copy();
         scheduleVerification(player, () -> {
            ItemStack current = player.getInventory().getItem(slot);
            if (areStacksEquivalent(current, expectedCopy)) {
               CommonUtil.showItemUpdateSuccess(player, expectedCopy);
            } else {
               logStackDiff("InventorySlot", current, expectedCopy, player);
               forceInventorySync(player);
               CommonUtil.showItemUpdateFailure(player, expectedCopy, VERIFICATION_FAILED);
            }
         });
      } else {
         CommonUtil.showItemUpdateFailure(player, expected, Component.literal("Invalid slot: " + slot));
      }
   }

   private static void scheduleVerification(ServerPlayer player, Runnable action) {
      MinecraftServer server = player.serverLevel().getServer();
      server.execute(() -> server.execute(action));
   }

   private static void logStackDiff(String where, ItemStack actual, ItemStack expected, ServerPlayer player) {
      try {
         NbtOps ops = NbtOps.INSTANCE;
         Tag actualData = (Tag)ItemStack.CODEC.encodeStart(ops, actual).result().orElse(null);
         Tag expectedData = (Tag)ItemStack.CODEC.encodeStart(ops, expected).result().orElse(null);
         LOGGER.warn("[{}] stack mismatch for {}. Actual={}, Expected={}", where, player.getGameProfile().getName(), actualData, expectedData);
      } catch (Exception ex) {
         LOGGER.warn("Failed to diff stacks for {}", player.getGameProfile().getName(), ex);
      }
   }

   private static ItemStack normalize(ItemStack input) {
      if (input.isEmpty()) {
         return ItemStack.EMPTY;
      }

      NbtOps ops = NbtOps.INSTANCE;
      return ItemStack.CODEC.encodeStart(ops, input).result().flatMap(data -> ItemStack.CODEC.parse(ops, data).result()).orElse(input.copy());
   }

   private static boolean areStacksEquivalent(ItemStack a, ItemStack b) {
      if (a.isEmpty() && b.isEmpty()) {
         return true;
      } else {
         return !a.isEmpty() && !b.isEmpty() ? a.getCount() == b.getCount() && ItemStack.isSameItemSameComponents(a, b) : false;
      }
   }
}
