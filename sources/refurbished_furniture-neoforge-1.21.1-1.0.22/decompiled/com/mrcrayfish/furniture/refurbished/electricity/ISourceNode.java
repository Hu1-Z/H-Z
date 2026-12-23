package com.mrcrayfish.furniture.refurbished.electricity;

import com.mrcrayfish.furniture.refurbished.Config;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public interface ISourceNode extends IElectricityNode {
   AABB DEFAULT_NODE_BOX = new AABB(0.3125, 0.3125, 0.3125, 0.6875, 0.6875, 0.6875);

   void setNodeOverloaded(boolean var1);

   boolean isNodeOverloaded();

   default void onNodeOverloaded() {
   }

   default int getMaxPowerableNodes() {
      return (Integer)Config.SERVER.electricity.maximumNodesInNetwork.get();
   }

   @Override
   default boolean isSourceNode() {
      return true;
   }

   @Override
   default boolean canPowerTraverseNode() {
      return false;
   }

   @Override
   default AABB getNodeInteractBox() {
      return DEFAULT_NODE_BOX;
   }

   @Override
   default void setNodeReceivingPower(boolean state) {
   }

   @Override
   default boolean isNodeReceivingPower() {
      return false;
   }

   @Override
   default Set<BlockPos> getPowerSources() {
      return new HashSet<>(Collections.singleton(this.getNodePosition()));
   }

   @Override
   default boolean isNodeInPowerableNetwork(BlockPos source) {
      return true;
   }

   @Override
   default void readNodeNbt(CompoundTag tag) {
      IElectricityNode.super.readNodeNbt(tag);
      this.setNodeOverloaded(tag.getBoolean("Overloaded"));
   }

   @Override
   default void writeNodeNbt(CompoundTag tag) {
      IElectricityNode.super.writeNodeNbt(tag);
      tag.putBoolean("Overloaded", this.isNodeOverloaded());
   }

   @Override
   default void earlyNodeTick(Level level) {
      if (!level.isClientSide()) {
         if (this.isNodePowered() && !this.isNodeOverloaded()) {
            NodeSearchResult result = this.searchNodeNetwork(false);
            if (result.overloaded()) {
               this.setNodeOverloaded(true);
               this.onNodeOverloaded();
               return;
            }

            result.nodes().forEach(node -> node.setNodeReceivingPower(true));
         }
      } else {
         NodeSearchResult result = this.searchNodeNetwork(true);
         result.nodes().forEach(node -> node.getPowerSources().add(this.getNodePosition()));
      }
   }

   default NodeSearchResult searchNodeNetwork(boolean cancelAtLimit) {
      List<IElectricityNode> nodes = IElectricityNode.searchNodes(
         this, this.getMaxPowerableNodes(), cancelAtLimit, node -> !node.isSourceNode() && node.canPowerTraverseNode(), node -> !node.isSourceNode()
      );
      boolean overloaded = nodes.size() > this.getMaxPowerableNodes();
      return new NodeSearchResult(overloaded, nodes);
   }

   static AABB createPowerableZone(Level level, BlockPos pos) {
      double radius = ((Integer)Config.SERVER.electricity.powerableAreaRadius.get()).intValue();
      double minX = pos.getX() - radius;
      double minY = pos.getY() - radius;
      double minZ = pos.getZ() - radius;
      double maxX = pos.getX() + radius + 1.0;
      double maxY = pos.getY() + radius + 1.0;
      double maxZ = pos.getZ() + radius + 1.0;
      minY = Math.max(minY, level.getMinBuildHeight());
      maxY = Math.min(maxY, level.getMaxBuildHeight());
      return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
   }
}
