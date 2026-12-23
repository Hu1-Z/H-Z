package com.mrcrayfish.furniture.refurbished.electricity;

import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.util.BlockEntityHelper;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

public interface IElectricityNode {
   BlockPos getNodePosition();

   Level getNodeLevel();

   BlockEntity getNodeOwner();

   AABB getNodeInteractBox();

   boolean isSourceNode();

   boolean isNodePowered();

   void setNodePowered(boolean var1);

   Set<Connection> getNodeConnections();

   void setNodeReceivingPower(boolean var1);

   Set<BlockPos> getPowerSources();

   default boolean isNodeInPowerableNetwork() {
      return !this.getPowerSources().isEmpty();
   }

   default boolean isNodeInPowerableNetwork(BlockPos source) {
      return this.getPowerSources().contains(source);
   }

   boolean isNodeReceivingPower();

   default boolean isNodeValid() {
      return !this.getNodeOwner().isRemoved();
   }

   default void onNodeDestroyed() {
      this.removeAllNodeConnections();
   }

   default void onNodeConnectedTo(IElectricityNode other) {
   }

   default boolean canPowerTraverseNode() {
      return true;
   }

   default Set<Connection> updateAndGetNodeConnections() {
      this.updateNodeConnections();
      return this.getNodeConnections();
   }

   default void syncDataToTrackingClients() {
      BlockEntity entity = this.getNodeOwner();
      BlockEntityHelper.sendCustomUpdate(entity, BlockEntity::getUpdateTag);
   }

   default void readNodeNbt(CompoundTag tag) {
      if (tag.contains("Connections", 12)) {
         BlockPos offset = BlockPos.ZERO;
         if (tag.contains("NodePos", 4)) {
            BlockPos current = this.getNodePosition();
            BlockPos previous = BlockPos.of(tag.getLong("NodePos"));
            if (!current.equals(previous)) {
               offset = current.subtract(previous);
            }
         }

         BlockPos pos = this.getNodePosition();
         Set<Connection> connections = this.getNodeConnections();
         connections.clear();
         long[] nodes = tag.getLongArray("Connections");

         for (long node : nodes) {
            connections.add(Connection.of(pos, BlockPos.of(node).offset(offset)));
         }
      }
   }

   default void writeNodeNbt(CompoundTag tag) {
      Set<Connection> connections = this.getNodeConnections();
      tag.putLongArray("Connections", connections.stream().map(Connection::getPosB).map(BlockPos::asLong).toList());
      tag.putLong("NodePos", this.getNodePosition().asLong());
   }

   default void saveNodeNbtToItem(ItemStack stack, Provider provider) {
      BlockEntity entity = this.getNodeOwner();
      CompoundTag tag = entity.saveWithoutMetadata(provider);
      tag.remove("Connections");
      tag.remove("NodePos");
      tag.remove("Powered");
      tag.remove("Overloaded");
      BlockItem.setBlockEntityData(stack, entity.getType(), tag);
   }

   default void removeNodeConnection(Connection connection) {
      if (this.getNodeConnections().remove(connection)) {
         this.syncDataToTrackingClients();
         this.getNodeOwner().setChanged();
      }
   }

   default void removeAllNodeConnections() {
      Set<Connection> connections = this.getNodeConnections();
      connections.forEach(c -> {
         IElectricityNode node = c.getOtherNode(this);
         if (node != null && node.isNodeValid()) {
            node.removeNodeConnection(c);
            node.syncDataToTrackingClients();
         }
      });
      connections.clear();
      this.getNodeOwner().setChanged();
   }

   default void updateNodeConnections() {
      Level level = this.getNodeLevel();
      this.getNodeConnections().removeIf(c -> {
         if (!c.isConnected(level)) {
            IElectricityNode node = c.getOtherNode(this);
            if (node != null) {
               node.removeNodeConnection(c);
            }

            return true;
         } else {
            return false;
         }
      });
   }

   default int getNodeMaximumConnections() {
      return (Integer)Config.SERVER.electricity.maximumLinksPerElectricityNode.get();
   }

   default boolean isNodeConnectionLimitReached() {
      return this.getNodeConnections().size() >= this.getNodeMaximumConnections();
   }

   default boolean connectToNode(IElectricityNode other) {
      BlockPos pos = this.getNodePosition();
      Set<Connection> connections = this.getNodeConnections();
      if (connections.add(Connection.of(pos, other.getNodePosition()))) {
         other.connectToNode(this);
         this.onNodeConnectedTo(other);
         this.syncDataToTrackingClients();
         this.getNodeOwner().setChanged();
         return true;
      } else {
         return false;
      }
   }

   default boolean isConnectedToNode(IElectricityNode node) {
      Set<Connection> connections = this.getNodeConnections();
      return connections.contains(Connection.of(this.getNodePosition(), node.getNodePosition()));
   }

   default AABB getPositionedNodeInteractBox() {
      return this.getNodeInteractBox().move(this.getNodePosition());
   }

   default void registerElectricityNodeTicker(Level level) {
      ElectricityTicker.get(level).addElectricityNode(this);
   }

   default void earlyNodeTick(Level level) {
   }

   static List<IElectricityNode> searchNodes(IElectricityNode start) {
      return searchNodes(start, (Integer)Config.SERVER.electricity.maximumNodesInNetwork.get(), false, node -> true, node -> true);
   }

   static List<IElectricityNode> searchNodes(
      IElectricityNode start, int searchLimit, boolean cancelAtLimit, Predicate<IElectricityNode> searchPredicate, Predicate<IElectricityNode> matchPredicate
   ) {
      AABB box = ISourceNode.createPowerableZone(start.getNodeLevel(), start.getNodePosition());
      Set<IElectricityNode> found = new HashSet<>(List.of(start));
      Queue<IElectricityNode> queue = new ArrayDeque<>(searchLimit);
      queue.add(start);

      while (!queue.isEmpty()) {
         IElectricityNode node = queue.poll();

         for (Connection connection : node.getNodeConnections()) {
            IElectricityNode other = connection.getNodeB(node.getNodeLevel());
            if (other != null && !found.contains(other)) {
               BlockPos pos = other.getNodePosition();
               if (box.contains(pos.getX(), pos.getY(), pos.getZ())) {
                  found.add(other);
                  if (cancelAtLimit && found.size() >= searchLimit) {
                     return found.stream().filter(matchPredicate).collect(Collectors.toList());
                  }

                  if (searchPredicate.test(other)) {
                     queue.add(other);
                  }
               }
            }
         }
      }

      return found.stream().filter(matchPredicate).collect(Collectors.toList());
   }
}
