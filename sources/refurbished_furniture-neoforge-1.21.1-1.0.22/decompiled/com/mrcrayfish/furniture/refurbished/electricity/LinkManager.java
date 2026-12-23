package com.mrcrayfish.furniture.refurbished.electricity;

import com.mrcrayfish.furniture.refurbished.core.ModItems;
import com.mrcrayfish.furniture.refurbished.core.ModSounds;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageSyncLink;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class LinkManager {
   public static final double MAX_LINK_LENGTH = 512.0;
   private final Map<UUID, BlockPos> lastNodeMap = new HashMap<>();

   public static Optional<LinkManager> get(MinecraftServer server) {
      ServerLevel level = server.getLevel(Level.OVERWORLD);
      return level != null ? Optional.of(((LinkManager.Access)level).refurbishedFurniture$GetLinkManager()) : Optional.empty();
   }

   public void onNodeInteract(Level level, Player player, IElectricityNode node) {
      if (!node.isNodeConnectionLimitReached()) {
         if (!this.startLinking(node.getNodePosition(), level, player)) {
            BlockPos previousPos = this.lastNodeMap.get(player.getUUID());
            IElectricityNode lastNode = level.getBlockEntity(previousPos) instanceof IElectricityNode n ? n : null;
            if (lastNode != null && lastNode != node) {
               if (lastNode.isSourceNode() && node.isSourceNode()) {
                  return;
               }

               int linkLength = (int)(lastNode.getNodePosition().getCenter().distanceTo(node.getNodePosition().getCenter()) + 0.5);
               if (linkLength <= 512.0) {
                  this.lastNodeMap.remove(player.getUUID());
                  lastNode.connectToNode(node);
                  if (player.isCrouching() && this.startLinking(node.getNodePosition(), level, player)) {
                     Network.getPlay().sendToPlayer(() -> (ServerPlayer)player, new MessageSyncLink(node.getNodePosition()));
                     return;
                  }

                  level.playSound(null, node.getNodePosition(), (SoundEvent)ModSounds.ITEM_WRENCH_CONNECTED_LINK.get(), SoundSource.BLOCKS);
                  Network.getPlay().sendToPlayer(() -> (ServerPlayer)player, new MessageSyncLink(null));
               }
            }
         }
      }
   }

   private boolean startLinking(BlockPos pos, Level level, Player player) {
      if (!this.lastNodeMap.containsKey(player.getUUID())) {
         this.lastNodeMap.put(player.getUUID(), pos);
         level.playSound(null, pos, (SoundEvent)ModSounds.ITEM_WRENCH_SELECTED_NODE.get(), SoundSource.BLOCKS);
         Network.getPlay().sendToPlayer(() -> (ServerPlayer)player, new MessageSyncLink(pos));
         return true;
      } else {
         return false;
      }
   }

   public void onPlayerTick(Player player) {
      UUID id = player.getUUID();
      if (this.lastNodeMap.containsKey(id) && !player.getMainHandItem().is((Item)ModItems.WRENCH.get())) {
         this.lastNodeMap.remove(id);
         Network.getPlay().sendToPlayer(() -> (ServerPlayer)player, new MessageSyncLink(null));
      }
   }

   public void onPlayerLoggedOut(Player player) {
      this.lastNodeMap.remove(player.getUUID());
   }

   public interface Access {
      LinkManager refurbishedFurniture$GetLinkManager();
   }
}
