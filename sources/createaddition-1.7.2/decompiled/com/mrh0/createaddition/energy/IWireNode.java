package com.mrh0.createaddition.energy;

import com.mrh0.createaddition.CreateAddition;
import com.mrh0.createaddition.blocks.connector.ConnectorType;
import com.mrh0.createaddition.compat.sable.SableUtil;
import com.mrh0.createaddition.energy.network.EnergyNetwork;
import com.mrh0.createaddition.energy.network.WireGraph;
import com.mrh0.createaddition.energy.network.WireNodeKind;
import com.mrh0.createaddition.index.CAItems;
import com.mrh0.createaddition.item.WireSpool;
import com.mrh0.createaddition.util.Util;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IWireNode {
   @Nullable
   IWireNode getWireNode(int var1);

   @Nullable
   static IWireNode getWireNodeFrom(int index, IWireNode obj, LocalNode[] localNodes, IWireNode[] nodeCache, Level level) {
      if (!obj.hasConnection(index)) {
         return null;
      } else {
         IWireNode cached = nodeCache[index];
         if (cached instanceof BlockEntity be && !be.isRemoved() && be.getBlockPos().equals(localNodes[index].getPos())) {
            return cached;
         } else {
            nodeCache[index] = getWireNode(level, localNodes[index].getPos());
            return nodeCache[index];
         }
      }
   }

   @Nullable
   LocalNode getLocalNode(int var1);

   void setNode(int var1, int var2, BlockPos var3, WireType var4);

   void removeNode(int var1, boolean var2);

   default void removeNode(int index) {
      this.removeNode(index, false);
   }

   default void removeNode(LocalNode node, boolean dropWire) {
      this.removeNode(node.getIndex(), dropWire);
   }

   default void removeNode(@NotNull LocalNode node) {
      this.removeNode(node.getIndex());
   }

   default int getNodeCount() {
      return 1;
   }

   default int getAvailableNode(Vec3 pos) {
      return this.getAvailableNode();
   }

   default int getAvailableNode() {
      for (int i = 0; i < this.getNodeCount(); i++) {
         if (!this.hasConnection(i)) {
            return i;
         }
      }

      return -1;
   }

   @Nullable
   default BlockPos getNodePos(int index) {
      LocalNode node = this.getLocalNode(index);
      return node == null ? null : node.getPos();
   }

   @Nullable
   default WireType getNodeType(int index) {
      LocalNode node = this.getLocalNode(index);
      return node == null ? null : node.getType();
   }

   default int getOtherNodeIndex(int index) {
      LocalNode node = this.getLocalNode(index);
      return node == null ? -1 : node.getOtherIndex();
   }

   default boolean hasConnection(int index) {
      return this.getLocalNode(index) != null;
   }

   default boolean hasAnyConnection() {
      for (int i = 0; i < this.getNodeCount(); i++) {
         if (this.hasConnection(i)) {
            return true;
         }
      }

      return false;
   }

   default boolean hasConnectionTo(BlockPos pos) {
      if (pos == null) {
         return false;
      }

      for (int i = 0; i < this.getNodeCount(); i++) {
         LocalNode node = this.getLocalNode(i);
         if (node != null && node.getPos().equals(pos)) {
            return true;
         }
      }

      return false;
   }

   @Nullable
   default LocalNode getConnectionTo(BlockPos pos) {
      if (pos == null) {
         return null;
      }

      for (int i = 0; i < this.getNodeCount(); i++) {
         LocalNode node = this.getLocalNode(i);
         if (node != null && node.getPos().equals(pos)) {
            return node;
         }
      }

      return null;
   }

   default boolean isNodeInput(int index) {
      return true;
   }

   default boolean isNodeOutput(int node) {
      return true;
   }

   Vec3 getNodeOffset(int var1);

   BlockPos getPos();

   void invalidateNodeCache();

   void setNetwork(int var1, EnergyNetwork var2);

   EnergyNetwork getNetwork(int var1);

   default WireNodeKind getWireNodeKind() {
      return WireNodeKind.CONNECTOR;
   }

   default int getPort(int node) {
      return this.getWireNodeKind().portOf(node);
   }

   default boolean awakeNetwork(Level world) {
      boolean b = false;

      for (int i = 0; i < this.getNodeCount(); i++) {
         if (!this.isNetworkValid(i)) {
            EnergyNetwork network = WireGraph.getNetwork(world, this, this.getPort(i));
            if (network == null) {
               return b;
            }

            this.setNetwork(i, network);
            b = true;
         }
      }

      return b;
   }

   default boolean isNetworkValid(int node) {
      return this.getNetwork(node) == null ? false : this.getNetwork(node).isValid();
   }

   default boolean isNodeIndeciesConnected(int in, int other) {
      return this.getPort(in) == this.getPort(other);
   }

   default boolean validateLocalNodes(LocalNode[] localNodes) {
      boolean changed = false;

      for (int i = 0; i < this.getNodeCount(); i++) {
         if (localNodes[i] != null) {
            IWireNode otherNode = this.getWireNode(i);
            if (otherNode != null && !otherNode.hasConnectionTo(this.getPos())) {
               changed = true;
               localNodes[i] = null;
            }
         }
      }

      return changed;
   }

   default void convertOldNbt(CompoundTag nbt) {
      ListTag list = new ListTag();

      for (int i = 0; i < this.getNodeCount(); i++) {
         if (nbt.contains("node" + i)) {
            if (nbt.getInt("node" + i) == -1) {
               nbt.remove("node" + i);
               nbt.remove("type" + i);
            } else {
               int other = nbt.getInt("node" + i);
               WireType type = WireType.fromIndex(nbt.getInt("type" + i));
               BlockPos pos = new BlockPos(nbt.getInt("x" + i), nbt.getInt("y" + i), nbt.getInt("z" + i)).subtract(this.getPos());
               nbt.remove("node" + i);
               nbt.remove("type" + i);
               nbt.remove("x" + i);
               nbt.remove("y" + i);
               nbt.remove("z" + i);
               CompoundTag tag = new CompoundTag();
               tag.putInt("id", i);
               tag.putInt("other", other);
               tag.putInt("type", type.getIndex());
               tag.putInt("x", pos.getX());
               tag.putInt("y", pos.getY());
               tag.putInt("z", pos.getZ());
               list.add(tag);
            }
         }
      }

      nbt.put("nodes", list);
   }

   default void handleWireCache(Level level, Set<LocalNode> toDrop) {
      toDrop.forEach(node -> this.dropWire(level, node));
      toDrop.clear();
   }

   default void disconnectWires() {
      for (int i = 0; i < this.getNodeCount(); i++) {
         LocalNode node = this.getLocalNode(i);
         if (node != null) {
            node.invalid();
         }
      }
   }

   default void dropWire(Level world, LocalNode node) {
      WireType type = node.getType();
      ItemStack wire = type.getDrop();
      node.invalid();
      dropWire(world, this.getPos(), wire);
   }

   default void dropWires(Level world, boolean dropItems) {
      if (!dropItems) {
         this.disconnectWires();
      } else {
         NonNullList<ItemStack> wires = NonNullList.withSize(WireType.values().length, ItemStack.EMPTY);

         for (int i = 0; i < this.getNodeCount(); i++) {
            LocalNode node = this.getLocalNode(i);
            if (node != null) {
               WireType type = node.getType();
               int index = type.getIndex();
               if (((ItemStack)wires.get(index)).isEmpty()) {
                  wires.set(index, type.getDrop());
               } else {
                  ((ItemStack)wires.get(index)).grow(type.getDrop().getCount());
               }

               node.invalid();
            }
         }

         for (ItemStack stack : wires) {
            dropWire(world, this.getPos(), stack);
         }
      }
   }

   default void dropWires(Level world, Player player, boolean dropItems) {
      if (!dropItems) {
         this.disconnectWires();
      } else {
         NonNullList<ItemStack> wireSpools = NonNullList.withSize(WireType.values().length, ItemStack.EMPTY);
         NonNullList<ItemStack> wires = NonNullList.withSize(WireType.values().length, ItemStack.EMPTY);

         for (int i = 0; i < this.getNodeCount(); i++) {
            LocalNode node = this.getLocalNode(i);
            if (node != null) {
               WireType type = node.getType();
               int index = type.getIndex();
               ItemStack spools = Util.findStack(((WireSpool)CAItems.SPOOL.get()).asItem(), player.getInventory());
               if (spools.getCount() > 0) {
                  if (((ItemStack)wireSpools.get(index)).isEmpty()) {
                     wireSpools.set(index, type.getSourceDrop());
                  } else {
                     ((ItemStack)wireSpools.get(index)).grow(type.getSourceDrop().getCount());
                  }

                  spools.shrink(1);
               } else if (((ItemStack)wires.get(index)).isEmpty()) {
                  wires.set(index, type.getDrop());
               } else {
                  ((ItemStack)wires.get(index)).grow(type.getDrop().getCount());
               }

               node.invalid();
            }
         }

         for (ItemStack stack : wireSpools) {
            if (!stack.isEmpty()) {
               dropWire(world, this.getPos(), player.getInventory().add(stack) ? ItemStack.EMPTY : stack);
            }
         }

         for (ItemStack stack : wires) {
            if (!stack.isEmpty()) {
               dropWire(world, this.getPos(), player.getInventory().add(stack) ? ItemStack.EMPTY : stack);
            }
         }
      }
   }

   ConnectorType getConnectorType();

   @Nullable
   static BlockPos readNodeBlockPos(CompoundTag nbt, int index, BlockPos origin) {
      CompoundTag node = getNbtNode(nbt, index);
      return node == null ? null : origin.offset(node.getInt("x"), node.getInt("y"), node.getInt("z"));
   }

   static WireType readNodeWireType(CompoundTag nbt, int index) {
      CompoundTag node = getNbtNode(nbt, index);
      return node == null ? null : WireType.fromIndex(node.getInt("type"));
   }

   static int readNodeOtherIndex(CompoundTag nbt, int index) {
      CompoundTag node = getNbtNode(nbt, index);
      return node == null ? -1 : node.getInt("other");
   }

   @Nullable
   static CompoundTag getNbtNode(CompoundTag nbt, int index) {
      if (!nbt.contains("nodes")) {
         return null;
      }

      for (Tag t : nbt.getList("nodes", 10)) {
         CompoundTag node = (CompoundTag)t;
         if (node.getInt("id") == index) {
            return node;
         }
      }

      return null;
   }

   int getMaxWireLength();

   static WireConnectResult connect(Level world, BlockPos pos1, int node1, BlockPos pos2, int node2, WireType type) {
      IWireNode wn1 = getWireNode(world, pos1);
      IWireNode wn2 = getWireNode(world, pos2);
      if (wn1 == null || wn2 == null || wn1 == wn2) {
         return WireConnectResult.INVALID;
      }

      if (node1 >= 0 && node2 >= 0) {
         int maxLength = Math.min(wn1.getMaxWireLength(), wn2.getMaxWireLength());
         if (CreateAddition.SABLE_ACTIVE) {
            double distSq = SableUtil.localNodeDistSq(world, wn1.getPos(), wn1.getNodeOffset(node1), wn2.getPos(), wn2.getNodeOffset(node2));
            if (distSq > (double)maxLength * maxLength) {
               return WireConnectResult.LONG;
            }
         } else if (pos1.distSqr(pos2) > maxLength * maxLength) {
            return WireConnectResult.LONG;
         }

         if (wn1.hasConnectionTo(pos2)) {
            return WireConnectResult.EXISTS;
         } else if (wn1.getConnectorType() != ConnectorType.Large
            || wn2.getConnectorType() != ConnectorType.Large
            || type != WireType.COPPER && type != WireType.FESTIVE) {
            wn1.setNode(node1, node2, wn2.getPos(), type);
            wn2.setNode(node2, node1, wn1.getPos(), type);
            return WireConnectResult.getLink(wn2.isNodeInput(node2), wn2.isNodeOutput(node2));
         } else {
            return WireConnectResult.REQUIRES_HIGH_CURRENT;
         }
      } else {
         return WireConnectResult.COUNT;
      }
   }

   static WireConnectResult disconnect(Level world, BlockPos pos1, BlockPos pos2) {
      IWireNode wn1 = getWireNode(world, pos1);
      IWireNode wn2 = getWireNode(world, pos2);
      if (wn1 == null || wn2 == null || wn1 == wn2) {
         return WireConnectResult.INVALID;
      } else if (!wn1.hasConnectionTo(pos2)) {
         return WireConnectResult.NO_CONNECTION;
      } else {
         LocalNode ln1 = wn1.getConnectionTo(pos2);
         LocalNode ln2 = wn2.getConnectionTo(pos1);
         if (ln1 != null && ln2 != null) {
            wn1.removeNode(ln1);
            wn2.removeNode(ln2);
            return WireConnectResult.REMOVED;
         } else {
            return WireConnectResult.NO_CONNECTION;
         }
      }
   }

   @Nullable
   static WireType getTypeOfConnection(Level level, BlockPos pos1, BlockPos pos2) {
      IWireNode wn = getWireNode(level, pos1);
      if (wn == null) {
         return null;
      }

      LocalNode ln = wn.getConnectionTo(pos2);
      return ln == null ? null : ln.getType();
   }

   @Nullable
   static IWireNode getWireNode(@Nullable Level level, @Nullable BlockPos pos) {
      if (level == null || pos == null) {
         return null;
      } else if (level instanceof ServerLevel serverLevel) {
         return WireGraph.findLoadedNode(serverLevel, pos);
      } else {
         BlockEntity te = level.getBlockEntity(pos);
         return te instanceof IWireNode node && !te.isRemoved() ? node : null;
      }
   }

   static void dropWire(Level world, BlockPos pos, ItemStack stack) {
      Containers.dropContents(world, pos, NonNullList.of(ItemStack.EMPTY, new ItemStack[]{stack}));
   }
}
