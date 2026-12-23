package com.mrh0.createaddition.blocks.connector.base;

import com.mrh0.createaddition.CreateAddition;
import com.mrh0.createaddition.compat.sable.ISableRender;
import com.mrh0.createaddition.compat.sable.SableUtil;
import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.debug.IDebugDrawer;
import com.mrh0.createaddition.energy.IEnergyProvider;
import com.mrh0.createaddition.energy.IWireNode;
import com.mrh0.createaddition.energy.LocalNode;
import com.mrh0.createaddition.energy.NodeRotation;
import com.mrh0.createaddition.energy.WireType;
import com.mrh0.createaddition.energy.network.EnergyNetwork;
import com.mrh0.createaddition.energy.network.WireGraph;
import com.mrh0.createaddition.index.CALang;
import com.mrh0.createaddition.network.EnergyNetworkPacketPayload;
import com.mrh0.createaddition.network.IObserveBlockEntity;
import com.mrh0.createaddition.network.ObservePacketPayload;
import com.mrh0.createaddition.util.Util;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractConnectorBlockEntity
   extends SmartBlockEntity
   implements IWireNode,
   IObserveBlockEntity,
   IHaveGoggleInformation,
   IDebugDrawer,
   IEnergyProvider,
   ISableRender {
   private final Set<LocalNode> wireCache = new HashSet<>();
   private final LocalNode[] localNodes;
   private final IWireNode[] nodeCache;
   private EnergyNetwork network;
   private boolean wasContraption = false;
   private boolean firstTick = true;
   public AbstractConnectorBlockEntity.InterfaceEnergyHandler internal = new AbstractConnectorBlockEntity.InterfaceEnergyHandler();
   protected BlockCapabilityCache<IEnergyStorage, Direction> external;
   private int sableDistanceCheckTicker;

   public AbstractConnectorBlockEntity(BlockEntityType<?> blockEntityTypeIn, BlockPos pos, BlockState state) {
      super(blockEntityTypeIn, pos, state);
      this.localNodes = new LocalNode[this.getNodeCount()];
      this.nodeCache = new IWireNode[this.getNodeCount()];
   }

   @Nullable
   @Override
   public IEnergyStorage getEnergyStorage(@Nullable Direction direction) {
      return !this.isEnergyInput(direction) && !this.isEnergyOutput(direction) ? null : this.internal;
   }

   public abstract int getMaxIn();

   public abstract int getMaxOut();

   public int getCapacity() {
      return Math.min(this.getMaxIn(), this.getMaxOut());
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
      this.nodeCache[index] = null;
      this.invalidateNodeCache();
      this.notifyUpdate();
      WireGraph.nodeChanged(this.level, this);
      if (dropWire && old != null) {
         this.wireCache.add(old);
      }
   }

   @Override
   public BlockPos getPos() {
      return this.getBlockPos();
   }

   @Override
   public void setNetwork(int node, EnergyNetwork network) {
      this.network = network;
   }

   @Override
   public EnergyNetwork getNetwork(int node) {
      return this.network;
   }

   public boolean isEnergyInput(Direction side) {
      return this.getBlockState().getValue(AbstractConnectorBlock.FACING) == side;
   }

   public boolean isEnergyOutput(Direction side) {
      return this.getBlockState().getValue(AbstractConnectorBlock.FACING) == side;
   }

   public void read(CompoundTag nbt, Provider registries, boolean clientPacket) {
      super.read(nbt, registries, clientPacket);
      if (!clientPacket && nbt.contains("node0")) {
         this.convertOldNbt(nbt);
         this.setChanged();
      }

      this.invalidateLocalNodes();
      this.invalidateNodeCache();
      ListTag nodes = nbt.getList("nodes", 10);
      nodes.forEach(tag -> {
         LocalNode localNodex = new LocalNode(this, (CompoundTag)tag);
         this.localNodes[localNodex.getIndex()] = localNodex;
      });
      if (nbt.contains("contraption") && !clientPacket) {
         this.wasContraption = nbt.getBoolean("contraption");
         NodeRotation rotation = (NodeRotation)this.getBlockState().getValue(NodeRotation.ROTATION);
         if (this.level == null) {
            return;
         }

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
            CompoundTag tag = new CompoundTag();
            localNode.write(tag);
            nodes.add(tag);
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

   public void firstTick() {
      this.firstTick = false;
      if (this.level != null) {
         if (this.wasContraption && !this.level.isClientSide()) {
            this.wasContraption = false;
            this.validateNodes();
         }
      }
   }

   protected void specialTick() {
   }

   public void tick() {
      if (this.firstTick) {
         this.firstTick();
      }

      if (this.level != null) {
         if (this.level.isLoaded(this.getBlockPos())) {
            if (!this.wireCache.isEmpty() && !this.isRemoved()) {
               this.handleWireCache(this.level, this.wireCache);
            }

            if (!this.level.isClientSide()) {
               this.awakeNetwork(this.level);
            }

            this.specialTick();
            if (this.getMode() != ConnectorMode.None) {
               super.tick();
               if (this.level != null) {
                  if (!this.level.isClientSide()) {
                     this.networkTick(this.network);
                     if (CreateAddition.SABLE_ACTIVE && !SableUtil.isInSubLevel(this.level, this.getBlockPos())) {
                        this.sableDistanceCheckTicker++;
                        if (this.sableDistanceCheckTicker >= 10) {
                           this.sableDistanceCheckTicker = 0;
                           SableUtil.breakWires(this.level, this);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void networkTick(EnergyNetwork network) {
      ConnectorMode mode = this.getMode();
      if (this.level != null) {
         if (!this.level.isClientSide()) {
            if (network != null) {
               if (this.external == null) {
                  this.updateExternalEnergyStorage();
                  if (this.external == null) {
                     return;
                  }
               }

               IEnergyStorage otherStorage = (IEnergyStorage)this.external.getCapability();
               if (otherStorage != null) {
                  if (mode == ConnectorMode.Push) {
                     int pulled = network.pull(network.demand(otherStorage.receiveEnergy(this.getMaxOut(), true)));
                     otherStorage.receiveEnergy(pulled, false);
                  }

                  if (mode == ConnectorMode.Pull) {
                     int toPush = otherStorage.extractEnergy(network.push(this.getMaxIn(), true), false);
                     network.push(toPush);
                  }
               }
            }
         }
      }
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

   public ConnectorMode getMode() {
      return (ConnectorMode)this.getBlockState().getValue(AbstractConnectorBlock.MODE);
   }

   @Override
   public void onObserved(ServerPlayer player, ObservePacketPayload pack) {
      if (this.isNetworkValid(0)) {
         EnergyNetworkPacketPayload.send(this.worldPosition, this.getNetwork(0).getPulled(), this.getNetwork(0).getPushed(), player);
      }
   }

   public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      ObservePacketPayload.send(this.worldPosition, 0);
      CALang.builder().add(Component.translatable("createaddition.tooltip.connector.info").withStyle(ChatFormatting.WHITE)).forGoggles(tooltip);
      CALang.builder().add(Component.translatable("createaddition.tooltip.energy.mode").withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
      CALang.builder()
         .add(
            Component.literal(" ")
               .append(((ConnectorMode)this.getBlockState().getValue(AbstractConnectorBlock.MODE)).getTooltip().withStyle(ChatFormatting.AQUA))
         )
         .forGoggles(tooltip);
      CALang.builder().add(Component.translatable("createaddition.tooltip.energy.usage").withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
      CALang.builder()
         .add(Component.literal(" ").append(Util.format(EnergyNetworkPacketPayload.clientBuff)).append("⚡/t").withStyle(ChatFormatting.AQUA))
         .forGoggles(tooltip);
      return super.addToGoggleTooltip(tooltip, isPlayerSneaking);
   }

   public boolean ignoreCapSide() {
      return ((ConnectorMode)this.getBlockState().getValue(AbstractConnectorBlock.MODE)).isActive();
   }

   public void updateExternalEnergyStorage() {
      if (this.level != null) {
         if (this.level instanceof ServerLevel) {
            if (this.level.isLoaded(this.getBlockPos())) {
               Direction side = (Direction)this.getBlockState().getValue(AbstractConnectorBlock.FACING);
               this.external = BlockCapabilityCache.create(
                  EnergyStorage.BLOCK, (ServerLevel)this.level, this.getPos().relative(side), side.getOpposite(), () -> !this.isRemoved(), () -> {}
               );
            }
         }
      }
   }

   @Override
   public void drawDebug() {
      if (this.level != null) {
         for (int i = 0; i < this.getNodeCount(); i++) {
            LocalNode localNode = this.localNodes[i];
            if (localNode != null) {
               BlockPos pos = localNode.getPos();
               BlockState state = this.level.getBlockState(pos);
               VoxelShape shape = state.getBlockSupportShape(this.level, pos);
               int color;
               if (i == 0) {
                  color = 16711680;
               } else if (i == 1) {
                  color = 65280;
               } else if (i == 2) {
                  color = 255;
               } else {
                  color = 16777215;
               }

               if (!(this.level.getBlockEntity(pos) instanceof IWireNode)) {
                  shape = Shapes.block();
                  color = 16711935;
               }

               Outliner.getInstance().chaseAABB("ca_nodes_" + i, shape.bounds().move(pos)).lineWidth(0.0625F).colored(color);
            }
         }

         BlockPos pos = this.worldPosition.relative((Direction)this.getBlockState().getValue(AbstractConnectorBlock.FACING));
         IEnergyStorage cap = (IEnergyStorage)this.level
            .getCapability(EnergyStorage.BLOCK, pos, ((Direction)this.getBlockState().getValue(AbstractConnectorBlock.FACING)).getOpposite());
         if (cap != null) {
            VoxelShape shape = this.level.getBlockState(pos).getBlockSupportShape(this.level, pos);
            Outliner.getInstance().chaseAABB("ca_output", shape.bounds().move(pos)).lineWidth(0.0625F).colored(5987327);
         }
      }
   }

   private class InterfaceEnergyHandler implements IEnergyStorage {
      public InterfaceEnergyHandler() {
      }

      public int receiveEnergy(int maxReceive, boolean simulate) {
         if (!(Boolean)CommonConfig.CONNECTOR_ALLOW_PASSIVE_IO.get()) {
            return 0;
         }

         if (AbstractConnectorBlockEntity.this.getMode() != ConnectorMode.Pull) {
            return 0;
         }

         if (AbstractConnectorBlockEntity.this.network == null) {
            return 0;
         }

         maxReceive = Math.min(maxReceive, AbstractConnectorBlockEntity.this.getMaxIn());
         return AbstractConnectorBlockEntity.this.network.push(maxReceive, simulate);
      }

      public int extractEnergy(int maxExtract, boolean simulate) {
         if (!(Boolean)CommonConfig.CONNECTOR_ALLOW_PASSIVE_IO.get()) {
            return 0;
         }

         if (AbstractConnectorBlockEntity.this.getMode() != ConnectorMode.Push) {
            return 0;
         }

         if (AbstractConnectorBlockEntity.this.network == null) {
            return 0;
         }

         maxExtract = Math.min(maxExtract, AbstractConnectorBlockEntity.this.getMaxOut());
         return AbstractConnectorBlockEntity.this.network.pull(maxExtract, simulate);
      }

      public int getEnergyStored() {
         return AbstractConnectorBlockEntity.this.network == null
            ? 0
            : Math.min(AbstractConnectorBlockEntity.this.getCapacity(), AbstractConnectorBlockEntity.this.network.getBuff());
      }

      public int getMaxEnergyStored() {
         return AbstractConnectorBlockEntity.this.getCapacity();
      }

      public boolean canExtract() {
         return true;
      }

      public boolean canReceive() {
         return true;
      }
   }
}
