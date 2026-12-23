package com.mrh0.createaddition.blocks.redstone_relay;

import com.mrh0.createaddition.blocks.connector.ConnectorType;
import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.energy.IWireNode;
import com.mrh0.createaddition.energy.LocalNode;
import com.mrh0.createaddition.energy.NodeRotation;
import com.mrh0.createaddition.energy.WireType;
import com.mrh0.createaddition.energy.network.EnergyNetwork;
import com.mrh0.createaddition.energy.network.WireGraph;
import com.mrh0.createaddition.energy.network.WireNodeKind;
import com.mrh0.createaddition.network.EnergyNetworkPacketPayload;
import com.mrh0.createaddition.network.IObserveBlockEntity;
import com.mrh0.createaddition.network.ObservePacketPayload;
import com.mrh0.createaddition.util.Util;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class RedstoneRelayBlockEntity extends SmartBlockEntity implements IWireNode, IHaveGoggleInformation, IObserveBlockEntity {
   private final Set<LocalNode> wireCache = new HashSet<>();
   private final LocalNode[] localNodes;
   private final IWireNode[] nodeCache;
   private EnergyNetwork networkIn;
   private EnergyNetwork networkOut;
   private boolean wasContraption = false;
   private boolean firstTick = true;
   public static Vec3 OFFSET_NORTH = new Vec3(0.0, -0.0625, -0.3125);
   public static Vec3 OFFSET_WEST = new Vec3(-0.3125, -0.0625, 0.0);
   public static Vec3 OFFSET_SOUTH = new Vec3(0.0, -0.0625, 0.3125);
   public static Vec3 OFFSET_EAST = new Vec3(0.3125, -0.0625, 0.0);
   public static Vec3 IN_VERTICAL_OFFSET_NORTH = new Vec3(0.3125, 0.0, -0.0625);
   public static Vec3 IN_VERTICAL_OFFSET_WEST = new Vec3(-0.0625, 0.0, -0.3125);
   public static Vec3 IN_VERTICAL_OFFSET_SOUTH = new Vec3(-0.3125, 0.0, 0.0625);
   public static Vec3 IN_VERTICAL_OFFSET_EAST = new Vec3(0.0625, 0.0, 0.3125);
   public static Vec3 OUT_VERTICAL_OFFSET_NORTH = new Vec3(-0.3125, 0.0, -0.0625);
   public static Vec3 OUT_VERTICAL_OFFSET_WEST = new Vec3(-0.0625, 0.0, 0.3125);
   public static Vec3 OUT_VERTICAL_OFFSET_SOUTH = new Vec3(0.3125, 0.0, 0.0625);
   public static Vec3 OUT_VERTICAL_OFFSET_EAST = new Vec3(0.0625, 0.0, -0.3125);
   public static final int NODE_COUNT = 8;

   public RedstoneRelayBlockEntity(BlockEntityType<?> tileEntityTypeIn, BlockPos pos, BlockState state) {
      super(tileEntityTypeIn, pos, state);
      this.localNodes = new LocalNode[this.getNodeCount()];
      this.nodeCache = new IWireNode[this.getNodeCount()];
   }

   public void addBehaviours(List<BlockEntityBehaviour> list) {
   }

   @Nullable
   @Override
   public IWireNode getWireNode(int index) {
      return IWireNode.getWireNodeFrom(index, this, this.localNodes, this.nodeCache, this.level);
   }

   @Nullable
   @Override
   public LocalNode getLocalNode(int index) {
      return this.localNodes[index];
   }

   @Override
   public void setNode(int index, int other, BlockPos pos, WireType type) {
      this.localNodes[index] = new LocalNode(this, index, other, type, pos);
      this.notifyUpdate();
      WireGraph.nodeChanged(this.level, this);
   }

   @Override
   public void removeNode(int index, boolean dropWire) {
      LocalNode old = this.localNodes[index];
      this.localNodes[index] = null;
      this.invalidateNodeCache();
      this.notifyUpdate();
      WireGraph.nodeChanged(this.level, this);
      if (dropWire && old != null) {
         this.wireCache.add(old);
      }
   }

   @Override
   public int getNodeCount() {
      return 8;
   }

   @Override
   public Vec3 getNodeOffset(int node) {
      boolean vertical = (Boolean)this.getBlockState().getValue(RedstoneRelayBlock.VERTICAL);
      Direction direction = (Direction)this.getBlockState().getValue(RedstoneRelayBlock.HORIZONTAL_FACING);
      if (node > 3) {
         return switch (direction) {
            case NORTH -> vertical ? OUT_VERTICAL_OFFSET_NORTH : OFFSET_NORTH;
            case WEST -> vertical ? OUT_VERTICAL_OFFSET_WEST : OFFSET_WEST;
            case SOUTH -> vertical ? OUT_VERTICAL_OFFSET_SOUTH : OFFSET_SOUTH;
            case EAST -> vertical ? OUT_VERTICAL_OFFSET_EAST : OFFSET_EAST;
            default -> OFFSET_NORTH;
         };
      } else {
         return switch (direction) {
            case NORTH -> vertical ? IN_VERTICAL_OFFSET_NORTH : OFFSET_SOUTH;
            case WEST -> vertical ? IN_VERTICAL_OFFSET_WEST : OFFSET_EAST;
            case SOUTH -> vertical ? IN_VERTICAL_OFFSET_SOUTH : OFFSET_NORTH;
            case EAST -> vertical ? IN_VERTICAL_OFFSET_EAST : OFFSET_WEST;
            default -> OFFSET_NORTH;
         };
      }
   }

   @Override
   public int getAvailableNode(Vec3 pos) {
      Direction dir = (Direction)this.level.getBlockState(this.worldPosition).getValue(RedstoneRelayBlock.HORIZONTAL_FACING);
      boolean vertical = (Boolean)this.level.getBlockState(this.worldPosition).getValue(RedstoneRelayBlock.VERTICAL);
      boolean upper = true;
      pos = pos.subtract(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ());
      if (vertical) {
         switch (dir) {
            case NORTH:
               upper = pos.x() < 0.5;
               break;
            case WEST:
               upper = pos.z() > 0.5;
               break;
            case SOUTH:
               upper = pos.x() > 0.5;
               break;
            case EAST:
               upper = pos.z() < 0.5;
         }
      } else {
         switch (dir) {
            case NORTH:
               upper = pos.z() < 0.5;
               break;
            case WEST:
               upper = pos.x() < 0.5;
               break;
            case SOUTH:
               upper = pos.z() > 0.5;
               break;
            case EAST:
               upper = pos.x() > 0.5;
         }
      }

      for (int i = upper ? 4 : 0; i < (upper ? 8 : 4); i++) {
         if (!this.hasConnection(i)) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public boolean isNodeInput(int node) {
      return node < 4;
   }

   @Override
   public boolean isNodeOutput(int node) {
      return !this.isNodeInput(node);
   }

   @Override
   public BlockPos getPos() {
      return this.getBlockPos();
   }

   @Override
   public EnergyNetwork getNetwork(int node) {
      return this.isNodeInput(node) ? this.networkIn : this.networkOut;
   }

   @Override
   public void setNetwork(int node, EnergyNetwork network) {
      if (this.isNodeInput(node)) {
         this.networkIn = network;
      }

      if (this.isNodeOutput(node)) {
         this.networkOut = network;
      }
   }

   protected void read(CompoundTag tag, Provider registries, boolean clientPacket) {
      super.read(tag, registries, clientPacket);
      if (!clientPacket && tag.contains("node0")) {
         this.convertOldNbt(tag);
         this.setChanged();
      }

      this.invalidateLocalNodes();
      this.invalidateNodeCache();
      ListTag nodes = tag.getList("nodes", 10);
      nodes.forEach(itag -> {
         LocalNode localNodex = new LocalNode(this, (CompoundTag)itag);
         this.localNodes[localNodex.getIndex()] = localNodex;
      });
      if (tag.contains("contraption") && !clientPacket) {
         this.wasContraption = tag.getBoolean("contraption");
         NodeRotation rotation = (NodeRotation)this.getBlockState().getValue(NodeRotation.ROTATION);
         if (rotation != NodeRotation.NONE) {
            this.level.setBlock(this.getBlockPos(), (BlockState)this.getBlockState().setValue(NodeRotation.ROTATION, NodeRotation.NONE), 0);
         }

         for (LocalNode localNode : this.localNodes) {
            if (localNode != null) {
               localNode.updateRelative(rotation);
            }
         }
      }

      if (!clientPacket) {
         WireGraph.nodeChanged(this.level, this);
      }
   }

   public void write(CompoundTag nbt, Provider registries, boolean clientPacket) {
      super.write(nbt, registries, clientPacket);
      ListTag nodes = new ListTag();

      for (int i = 0; i < this.getNodeCount(); i++) {
         LocalNode localNode = this.localNodes[i];
         if (localNode != null) {
            CompoundTag newTag = new CompoundTag();
            localNode.write(newTag);
            nodes.add(newTag);
         }
      }

      nbt.put("nodes", nodes);
   }

   private void validateNodes() {
      boolean changed = this.validateLocalNodes(this.localNodes);
      this.notifyUpdate();
      if (changed) {
         this.invalidateNodeCache();
         WireGraph.nodeChanged(this.level, this);
      }
   }

   public void tick() {
      super.tick();
      if (this.firstTick) {
         this.firstTick = false;
         if (this.wasContraption && !this.level.isClientSide()) {
            this.wasContraption = false;
            this.validateNodes();
         }
      }

      if (!this.wireCache.isEmpty() && !this.isRemoved()) {
         this.handleWireCache(this.level, this.wireCache);
      }

      if (!this.level.isClientSide()) {
         this.networkTick();
      }
   }

   private void networkTick() {
      this.awakeNetwork(this.level);
   }

   public int getThroughput() {
      return WireGraph.getBridgeThroughput(this.level, this.getBlockPos());
   }

   public int getDemand() {
      return WireGraph.getBridgeDemand(this.level, this.getBlockPos());
   }

   public void setBlockState(BlockState state) {
      super.setBlockState(state);
      WireGraph.nodeChanged(this.level, this);
   }

   public void onLoad() {
      super.onLoad();
      WireGraph.nodeLoaded(this.level, this);
   }

   public void invalidate() {
      super.invalidate();
      WireGraph.nodeUnloaded(this.level, this);
   }

   public void remove() {
      if (this.level != null) {
         if (!this.level.isClientSide()) {
            for (int i = 0; i < this.getNodeCount(); i++) {
               LocalNode localNode = this.getLocalNode(i);
               if (localNode != null) {
                  IWireNode otherNode = this.getWireNode(i);
                  if (otherNode == null) {
                     if (!localNode.isInvalid()) {
                        this.dropWire(this.level, localNode);
                     }
                  } else {
                     int ourNode = localNode.getOtherIndex();
                     LocalNode otherLocal = otherNode.getLocalNode(ourNode);
                     if (otherLocal != null && otherLocal.getPos().equals(this.getBlockPos())) {
                        if (localNode.isInvalid()) {
                           otherNode.removeNode(ourNode);
                        } else {
                           otherNode.removeNode(ourNode, true);
                        }
                     }
                  }
               }
            }

            this.invalidateNodeCache();
            WireGraph.nodeRemoved(this.level, this);
         }
      }
   }

   public void invalidateLocalNodes() {
      for (int i = 0; i < this.getNodeCount(); i++) {
         this.localNodes[i] = null;
      }
   }

   @Override
   public void invalidateNodeCache() {
      for (int i = 0; i < this.getNodeCount(); i++) {
         this.nodeCache[i] = null;
      }
   }

   @Override
   public WireNodeKind getWireNodeKind() {
      return WireNodeKind.RELAY;
   }

   @Override
   public ConnectorType getConnectorType() {
      return ConnectorType.Small;
   }

   @Override
   public void onObserved(ServerPlayer player, ObservePacketPayload pack) {
      if (this.isNetworkValid(pack.node())) {
         EnergyNetworkPacketPayload.send(this.worldPosition, this.getNetwork(pack.node()).getPulled(), this.getNetwork(pack.node()).getPushed(), player);
      }
   }

   public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      HitResult ray = Minecraft.getInstance().hitResult;
      if (ray == null) {
         return false;
      }

      int node = this.getAvailableNode(ray.getLocation());
      ObservePacketPayload.send(this.worldPosition, node);
      String spacing = " ";
      tooltip.add(Component.literal(spacing).append(Component.translatable("createaddition.tooltip.relay.info").withStyle(ChatFormatting.WHITE)));
      tooltip.add(Component.literal(spacing).append(Component.translatable("createaddition.tooltip.energy.selected").withStyle(ChatFormatting.GRAY)));
      tooltip.add(
         Component.literal(spacing)
            .append(Component.literal(" "))
            .append(
               Component.translatable(this.isNodeInput(node) ? "createaddition.tooltip.energy.push" : "createaddition.tooltip.energy.pull")
                  .withStyle(ChatFormatting.AQUA)
            )
      );
      tooltip.add(Component.literal(spacing).append(Component.translatable("createaddition.tooltip.energy.usage").withStyle(ChatFormatting.GRAY)));
      tooltip.add(
         Component.literal(spacing).append(" ").append(Util.format(EnergyNetworkPacketPayload.clientBuff)).append("⚡/t").withStyle(ChatFormatting.AQUA)
      );
      return true;
   }

   @Override
   public int getMaxWireLength() {
      return (Integer)CommonConfig.SMALL_CONNECTOR_MAX_LENGTH.get();
   }
}
