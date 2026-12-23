package com.mrh0.createaddition.energy.network;

import com.mrh0.createaddition.energy.IWireNode;
import com.mrh0.createaddition.energy.LocalNode;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import org.jetbrains.annotations.Nullable;

public class WireGraph extends SavedData {
   private static final String DATA_NAME = "createaddition_wires";
   private static final int DATA_VERSION = 1;
   private static final Map<ServerLevel, WireGraph> GRAPHS = new WeakHashMap<>();
   private final ServerLevel level;
   private final WireGraphVerifier verifier;
   private final Long2ObjectOpenHashMap<WireVertex> vertices = new Long2ObjectOpenHashMap();
   private final Long2ObjectOpenHashMap<LongOpenHashSet> inbound = new Long2ObjectOpenHashMap();
   private final Long2ObjectOpenHashMap<LongOpenHashSet> watched = new Long2ObjectOpenHashMap();
   private final Long2ObjectOpenHashMap<IWireNode> loadedNodes = new Long2ObjectOpenHashMap();
   private final LongOpenHashSet bridges = new LongOpenHashSet();
   private final LongOpenHashSet missing = new LongOpenHashSet();
   private final Map<PortKey, EnergyNetwork> networkByPort = new HashMap<>();
   private final Set<EnergyNetwork> networks = new LinkedHashSet<>();
   private final Set<PortKey> dirtyPorts = new HashSet<>();
   private final Set<WireGraph.WireEnd> danglingCandidates = new LinkedHashSet<>();
   private boolean closed;

   private WireGraph(ServerLevel level) {
      this.level = level;
      this.verifier = new WireGraphVerifier(this, level);
   }

   @Nullable
   public static WireGraph get(@Nullable Level level) {
      if (level instanceof ServerLevel serverLevel) {
         WireGraph graph = GRAPHS.get(serverLevel);
         if (graph != null) {
            return graph;
         }

         if (serverLevel.getServer().getLevel(serverLevel.dimension()) != serverLevel) {
            return null;
         }

         graph = (WireGraph)serverLevel.getDataStorage()
            .computeIfAbsent(new Factory(() -> new WireGraph(serverLevel), (tag, registries) -> load(serverLevel, tag)), "createaddition_wires");
         GRAPHS.put(serverLevel, graph);
         return graph;
      } else {
         return null;
      }
   }

   public static void tick(Level level) {
      WireGraph graph = get(level);
      if (graph != null) {
         graph.tick();
      }
   }

   public static void nodeLoaded(@Nullable Level level, IWireNode node) {
      WireGraph graph = get(level);
      if (graph != null) {
         graph.onNodeLoaded(node);
      }
   }

   public static void nodeUnloaded(@Nullable Level level, IWireNode node) {
      if (level instanceof ServerLevel serverLevel) {
         WireGraph graph = GRAPHS.get(serverLevel);
         if (graph != null) {
            graph.forgetLoaded(node);
         }
      }
   }

   public static void nodeChanged(@Nullable Level level, IWireNode node) {
      WireGraph graph = get(level);
      if (graph != null) {
         graph.sync(node);
      }
   }

   public static void nodeRemoved(@Nullable Level level, IWireNode node) {
      WireGraph graph = get(level);
      if (graph != null) {
         graph.forgetLoaded(node);
         graph.markMissing(node.getPos().asLong());
      }
   }

   public static void chunkLoaded(ServerLevel level, LevelChunk chunk) {
      WireGraph graph = get(level);
      if (graph != null) {
         graph.onChunkLoaded(chunk);
      }
   }

   public static void levelUnloaded(ServerLevel level) {
      WireGraph graph = GRAPHS.remove(level);
      if (graph != null) {
         graph.closed = true;
      }
   }

   @Nullable
   public static EnergyNetwork getNetwork(@Nullable Level level, IWireNode node, int port) {
      WireGraph graph = get(level);
      return graph == null ? null : graph.networkOf(node, port);
   }

   public static int getBridgeThroughput(@Nullable Level level, BlockPos pos) {
      WireVertex bridge = getVertex(level, pos);
      return bridge == null ? 0 : bridge.throughput;
   }

   public static int getBridgeDemand(@Nullable Level level, BlockPos pos) {
      WireVertex bridge = getVertex(level, pos);
      return bridge == null ? 0 : bridge.demand;
   }

   @Nullable
   private static WireVertex getVertex(@Nullable Level level, BlockPos pos) {
      WireGraph graph = get(level);
      return graph == null ? null : (WireVertex)graph.vertices.get(pos.asLong());
   }

   @Nullable
   public static IWireNode findLoadedNode(ServerLevel level, BlockPos pos) {
      WireGraph graph = get(level);
      return graph != null ? graph.loadedNode(pos.asLong()) : loadedNodeInChunk(level, pos);
   }

   private void onNodeLoaded(IWireNode node) {
      this.loadedNodes.put(node.getPos().asLong(), node);
      this.sync(node);
   }

   private void forgetLoaded(IWireNode node) {
      long pos = node.getPos().asLong();
      if (this.loadedNodes.get(pos) == node) {
         this.loadedNodes.remove(pos);
      }
   }

   void sync(IWireNode node) {
      BlockState state = node instanceof BlockEntity be ? be.getBlockState() : null;
      this.markPresent(WireVertex.of(node, state));
   }

   void markPresent(WireVertex fresh) {
      fresh.verified = true;
      this.missing.remove(fresh.pos);
      WireVertex old = (WireVertex)this.vertices.get(fresh.pos);
      if (old != null && old.sameWiring(fresh)) {
         old.verified = true;
         if (old.powered != fresh.powered) {
            old.powered = fresh.powered;
            this.setDirty();
         }
      } else {
         this.replaceVertex(fresh.pos, old, fresh);
      }

      this.recheckInbound(fresh.pos);
   }

   void markMissing(long pos) {
      this.missing.add(pos);
      WireVertex old = (WireVertex)this.vertices.get(pos);
      if (old != null) {
         this.replaceVertex(pos, old, null);
      }

      this.recheckInbound(pos);
   }

   private void onChunkLoaded(LevelChunk chunk) {
      LongOpenHashSet expected = (LongOpenHashSet)this.watched.get(chunk.getPos().toLong());
      if (expected != null) {
         Map<BlockPos, BlockEntity> blockEntities = chunk.getBlockEntities();

         for (long pos : expected.toLongArray()) {
            BlockPos blockPos = BlockPos.of(pos);
            BlockEntity be = blockEntities.get(blockPos);
            if (!(be instanceof IWireNode) || be.isRemoved()) {
               CompoundTag pending = chunk.getBlockEntityNbt(blockPos);
               if (pending == null || WireNodeKind.fromBlockEntityId(pending.getString("id")) == null) {
                  this.markMissing(pos);
               }
            }
         }
      }
   }

   private void replaceVertex(long pos, @Nullable WireVertex old, @Nullable WireVertex fresh) {
      List<WireSlot> cut = new ArrayList<>();
      if (old != null) {
         ObjectIterator var6 = old.slots.values().iterator();

         while (var6.hasNext()) {
            WireSlot slot = (WireSlot)var6.next();
            this.removeInbound(slot.otherPos(), pos);
            this.markPartnerDirty(slot);
            if (fresh == null || !slot.equals(fresh.slots.get(slot.index()))) {
               cut.add(slot);
            }
         }

         this.markPortsDirty(old);
         this.vertices.remove(pos);
         this.bridges.remove(pos);
      }

      if (fresh != null) {
         if (old != null) {
            fresh.demand = old.demand;
            fresh.throughput = old.throughput;
         }

         this.vertices.put(pos, fresh);
         if (fresh.kind.isBridge()) {
            this.bridges.add(pos);
         }

         ObjectIterator var9 = fresh.slots.values().iterator();

         while (var9.hasNext()) {
            WireSlot slot = (WireSlot)var9.next();
            this.addInbound(slot.otherPos(), pos);
            this.markPartnerDirty(slot);
         }

         this.markPortsDirty(fresh);
         var9 = fresh.slots.values().iterator();

         while (var9.hasNext()) {
            WireSlot slot = (WireSlot)var9.next();
            this.checkWireEnd(fresh, slot);
         }
      }

      for (WireSlot slot : cut) {
         WireVertex partner = (WireVertex)this.vertices.get(slot.otherPos());
         if (partner != null && partner.pointsTo(slot.otherIndex(), pos, slot.index())) {
            this.checkWireEnd(partner, (WireSlot)partner.slots.get(slot.otherIndex()));
         }
      }

      this.updateWatch(pos);
      this.setDirty();
   }

   private void checkWireEnd(WireVertex vertex, WireSlot slot) {
      WireVertex partner = (WireVertex)this.vertices.get(slot.otherPos());
      if (partner == null || !partner.pointsTo(slot.otherIndex(), vertex.pos, slot.index())) {
         if (this.isDangling(vertex, slot)) {
            this.danglingCandidates.add(new WireGraph.WireEnd(vertex.pos, slot));
         } else {
            this.verifier.request(slot.otherPos());
         }
      }
   }

   private boolean isDangling(WireVertex vertex, WireSlot slot) {
      WireVertex partner = (WireVertex)this.vertices.get(slot.otherPos());
      return partner == null ? this.missing.contains(slot.otherPos()) : partner.verified && !partner.pointsTo(slot.otherIndex(), vertex.pos, slot.index());
   }

   private void recheckInbound(long pos) {
      LongOpenHashSet sources = (LongOpenHashSet)this.inbound.get(pos);
      if (sources != null) {
         for (long source : sources.toLongArray()) {
            WireVertex vertex = (WireVertex)this.vertices.get(source);
            if (vertex != null) {
               ObjectIterator var10 = vertex.slots.values().iterator();

               while (var10.hasNext()) {
                  WireSlot slot = (WireSlot)var10.next();
                  if (slot.otherPos() == pos) {
                     this.checkWireEnd(vertex, slot);
                  }
               }
            }
         }
      }
   }

   private void pruneDanglingWires() {
      if (!this.danglingCandidates.isEmpty()) {
         List<WireGraph.WireEnd> candidates = new ArrayList<>(this.danglingCandidates);
         this.danglingCandidates.clear();

         for (WireGraph.WireEnd end : candidates) {
            WireVertex vertex = (WireVertex)this.vertices.get(end.pos());
            WireSlot slot = end.slot();
            if (vertex != null && slot.equals(vertex.slots.get(slot.index())) && this.isDangling(vertex, slot)) {
               IWireNode node = this.loadedNode(end.pos());
               if (node != null) {
                  LocalNode local = node.getLocalNode(slot.index());
                  if (local != null && local.getPos().asLong() == slot.otherPos() && local.getOtherIndex() == slot.otherIndex()) {
                     node.removeNode(slot.index());
                  } else {
                     this.sync(node);
                  }
               } else {
                  vertex.slots.remove(slot.index());
                  vertex.verified = false;
                  this.removeInbound(slot.otherPos(), vertex.pos);
                  this.dirtyPorts.add(vertex.port(vertex.kind.portOf(slot.index())));
                  this.setDirty();
               }
            }
         }
      }
   }

   private EnergyNetwork networkOf(IWireNode node, int port) {
      long pos = node.getPos().asLong();
      if (!this.vertices.containsKey(pos)) {
         this.onNodeLoaded(node);
      }

      PortKey key = new PortKey(pos, port);
      EnergyNetwork network = this.networkByPort.get(key);
      if (network == null || !network.isValid() || this.dirtyPorts.contains(key)) {
         this.rebuildNetworks();
         network = this.networkByPort.get(key);
      }

      if (network == null) {
         network = new EnergyNetwork();
         network.invalidate();
      }

      return network;
   }

   private void rebuildNetworks() {
      if (!this.dirtyPorts.isEmpty()) {
         Set<PortKey> seeds = new HashSet<>(this.dirtyPorts);
         this.dirtyPorts.clear();
         Set<EnergyNetwork> previous = Collections.newSetFromMap(new IdentityHashMap<>());

         for (PortKey port : seeds) {
            EnergyNetwork network = this.networkByPort.get(port);
            if (network != null) {
               previous.add(network);
            }
         }

         for (EnergyNetwork network : previous) {
            seeds.addAll(network.members);
         }

         Set<PortKey> visited = new HashSet<>();
         List<Set<PortKey>> components = new ArrayList<>();

         for (PortKey seed : seeds) {
            if (!visited.contains(seed) && this.exists(seed)) {
               components.add(this.walk(seed, visited));
            }
         }

         for (Set<PortKey> component : components) {
            for (PortKey port : component) {
               EnergyNetwork network = this.networkByPort.get(port);
               if (network != null) {
                  previous.add(network);
               }
            }
         }

         for (PortKey port : seeds) {
            if (!visited.contains(port)) {
               this.networkByPort.remove(port);
            }
         }

         Set<EnergyNetwork> unchanged = Collections.newSetFromMap(new IdentityHashMap<>());

         for (Set<PortKey> component : components) {
            EnergyNetwork current = this.networkByPort.get(component.iterator().next());
            if (current != null && current.members.equals(component)) {
               unchanged.add(current);
            } else {
               EnergyNetwork network = new EnergyNetwork();
               network.members = component;

               for (PortKey port : component) {
                  this.networkByPort.put(port, network);
               }

               this.networks.add(network);
            }
         }

         for (EnergyNetwork old : previous) {
            if (!unchanged.contains(old)) {
               if (old.hasStoredEnergy()) {
                  EnergyNetwork heir = this.largestShare(old.members);
                  if (heir != null && heir != old) {
                     heir.absorb(old);
                  }
               }

               old.invalidate();
               this.networks.remove(old);
            }
         }
      }
   }

   private boolean exists(PortKey port) {
      WireVertex vertex = (WireVertex)this.vertices.get(port.pos());
      return vertex != null && port.port() >= 0 && port.port() < vertex.kind.portCount();
   }

   private Set<PortKey> walk(PortKey start, Set<PortKey> visited) {
      Set<PortKey> component = new HashSet<>();
      ArrayDeque<PortKey> queue = new ArrayDeque<>();
      visited.add(start);
      queue.add(start);

      while (!queue.isEmpty()) {
         PortKey port = queue.poll();
         component.add(port);
         WireVertex vertex = (WireVertex)this.vertices.get(port.pos());
         ObjectIterator var7 = vertex.slots.values().iterator();

         while (var7.hasNext()) {
            WireSlot slot = (WireSlot)var7.next();
            if (vertex.kind.portOf(slot.index()) == port.port()) {
               WireVertex other = (WireVertex)this.vertices.get(slot.otherPos());
               if (other != null && other.pointsTo(slot.otherIndex(), vertex.pos, slot.index())) {
                  PortKey next = other.port(other.kind.portOf(slot.otherIndex()));
                  if (visited.add(next)) {
                     queue.add(next);
                  }
               }
            }
         }
      }

      return component;
   }

   @Nullable
   private EnergyNetwork largestShare(Set<PortKey> ports) {
      Map<EnergyNetwork, Integer> shares = new IdentityHashMap<>();
      EnergyNetwork best = null;
      int bestShare = 0;

      for (PortKey port : ports) {
         EnergyNetwork network = this.networkByPort.get(port);
         if (network != null) {
            int share = shares.merge(network, 1, Integer::sum);
            if (share > bestShare) {
               best = network;
               bestShare = share;
            }
         }
      }

      return best;
   }

   private void tick() {
      if (!this.closed) {
         this.verifier.tick();
         this.pruneDanglingWires();
         this.rebuildNetworks();
         int id = 0;
         boolean stored = false;

         for (EnergyNetwork network : this.networks) {
            network.tick(id++);
            stored |= network.hasStoredEnergy();
         }

         this.tickBridges();
         if (stored) {
            this.setDirty();
         }
      }
   }

   private void tickBridges() {
      LongIterator it = this.bridges.iterator();

      while (it.hasNext()) {
         WireVertex bridge = (WireVertex)this.vertices.get(it.nextLong());
         if (bridge != null) {
            bridge.throughput = 0;
            if (bridge.powered) {
               EnergyNetwork in = this.networkByPort.get(bridge.port(0));
               EnergyNetwork out = this.networkByPort.get(bridge.port(1));
               if (in != null && out != null) {
                  bridge.throughput = out.push(in.pull(bridge.demand));
                  bridge.demand = in.demand(out.getDemand());
               }
            }
         }
      }
   }

   boolean isClosed() {
      return this.closed;
   }

   boolean isVerified(long pos) {
      WireVertex vertex = (WireVertex)this.vertices.get(pos);
      return vertex != null && vertex.verified || this.missing.contains(pos);
   }

   boolean isLoaded(long pos) {
      return this.loadedNodes.containsKey(pos)
         || this.level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(BlockPos.getX(pos)), SectionPos.blockToSectionCoord(BlockPos.getZ(pos)))
            != null;
   }

   @Nullable
   IWireNode loadedNode(long pos) {
      IWireNode node = (IWireNode)this.loadedNodes.get(pos);
      return node instanceof BlockEntity be && !be.isRemoved() ? node : loadedNodeInChunk(this.level, BlockPos.of(pos));
   }

   @Nullable
   private static IWireNode loadedNodeInChunk(ServerLevel level, BlockPos pos) {
      LevelChunk chunk = level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
      if (chunk == null) {
         return null;
      }

      BlockEntity be = chunk.getBlockEntity(pos);
      return be instanceof IWireNode node && !be.isRemoved() ? node : null;
   }

   private void markPortsDirty(WireVertex vertex) {
      for (int port = 0; port < vertex.kind.portCount(); port++) {
         this.dirtyPorts.add(vertex.port(port));
      }
   }

   private void markPartnerDirty(WireSlot slot) {
      WireVertex partner = (WireVertex)this.vertices.get(slot.otherPos());
      if (partner != null) {
         this.dirtyPorts.add(partner.port(partner.kind.portOf(slot.otherIndex())));
      }
   }

   private void addInbound(long target, long source) {
      positionsAt(this.inbound, target).add(source);
      this.updateWatch(target);
   }

   private void removeInbound(long target, long source) {
      LongOpenHashSet sources = (LongOpenHashSet)this.inbound.get(target);
      if (sources != null) {
         sources.remove(source);
         if (sources.isEmpty()) {
            this.inbound.remove(target);
         }

         this.updateWatch(target);
      }
   }

   private void updateWatch(long pos) {
      long chunk = ChunkPos.asLong(SectionPos.blockToSectionCoord(BlockPos.getX(pos)), SectionPos.blockToSectionCoord(BlockPos.getZ(pos)));
      if (!this.vertices.containsKey(pos) && !this.inbound.containsKey(pos)) {
         LongOpenHashSet positions = (LongOpenHashSet)this.watched.get(chunk);
         if (positions != null && positions.remove(pos) && positions.isEmpty()) {
            this.watched.remove(chunk);
         }
      } else {
         positionsAt(this.watched, chunk).add(pos);
      }
   }

   private static LongOpenHashSet positionsAt(Long2ObjectOpenHashMap<LongOpenHashSet> map, long key) {
      LongOpenHashSet positions = (LongOpenHashSet)map.get(key);
      if (positions == null) {
         positions = new LongOpenHashSet();
         map.put(key, positions);
      }

      return positions;
   }

   public Component describe() {
      int verified = 0;
      ObjectIterator var2 = this.vertices.values().iterator();

      while (var2.hasNext()) {
         WireVertex vertex = (WireVertex)var2.next();
         if (vertex.verified) {
            verified++;
         }
      }

      return Component.literal(
         this.vertices.size()
            + " wire nodes ("
            + this.loadedNodes.size()
            + " loaded, "
            + verified
            + " checked against the world), "
            + this.networks.size()
            + " networks, "
            + this.verifier.pendingChunkReads()
            + " chunks waiting to be read from disk"
      );
   }

   public int verifyAll() {
      int count = 0;
      ObjectIterator var2 = this.vertices.values().iterator();

      while (var2.hasNext()) {
         WireVertex vertex = (WireVertex)var2.next();
         if (!vertex.verified) {
            this.verifier.request(vertex.pos);
            count++;
         }
      }

      return count;
   }

   public void rebuild() {
      ListTag buffers = this.writeBuffers();
      List<IWireNode> loaded = new ArrayList<>(this.loadedNodes.values());

      for (EnergyNetwork network : this.networks) {
         network.invalidate();
      }

      this.vertices.clear();
      this.inbound.clear();
      this.watched.clear();
      this.loadedNodes.clear();
      this.bridges.clear();
      this.missing.clear();
      this.networkByPort.clear();
      this.networks.clear();
      this.dirtyPorts.clear();
      this.danglingCandidates.clear();
      this.verifier.reset();

      for (IWireNode node : loaded) {
         if (node instanceof BlockEntity be && !be.isRemoved()) {
            this.onNodeLoaded(node);
         }
      }

      this.rebuildNetworks();
      this.restoreBuffers(buffers);
      this.setDirty();
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      tag.putInt("Version", 1);
      ListTag list = new ListTag();
      ObjectIterator var4 = this.vertices.values().iterator();

      while (var4.hasNext()) {
         WireVertex vertex = (WireVertex)var4.next();
         list.add(vertex.write());
      }

      tag.put("Vertices", list);
      tag.put("Buffers", this.writeBuffers());
      return tag;
   }

   private static WireGraph load(ServerLevel level, CompoundTag tag) {
      WireGraph graph = new WireGraph(level);

      for (Tag t : tag.getList("Vertices", 10)) {
         WireVertex vertex = WireVertex.read((CompoundTag)t);
         if (vertex != null) {
            graph.addSavedVertex(vertex);
         }
      }

      graph.rebuildNetworks();
      graph.restoreBuffers(tag.getList("Buffers", 10));
      ObjectIterator var7 = graph.vertices.values().iterator();

      while (var7.hasNext()) {
         WireVertex vertex = (WireVertex)var7.next();
         ObjectIterator var9 = vertex.slots.values().iterator();

         while (var9.hasNext()) {
            WireSlot slot = (WireSlot)var9.next();
            if (!graph.vertices.containsKey(slot.otherPos())) {
               graph.verifier.request(slot.otherPos());
            }
         }
      }

      return graph;
   }

   private void addSavedVertex(WireVertex vertex) {
      this.vertices.put(vertex.pos, vertex);
      if (vertex.kind.isBridge()) {
         this.bridges.add(vertex.pos);
      }

      ObjectIterator var2 = vertex.slots.values().iterator();

      while (var2.hasNext()) {
         WireSlot slot = (WireSlot)var2.next();
         this.addInbound(slot.otherPos(), vertex.pos);
      }

      this.updateWatch(vertex.pos);
      this.markPortsDirty(vertex);
   }

   private ListTag writeBuffers() {
      ListTag buffers = new ListTag();

      for (EnergyNetwork network : this.networks) {
         if (network.hasStoredEnergy() && !network.members.isEmpty()) {
            PortKey anchor = network.members.iterator().next();
            CompoundTag buffer = new CompoundTag();
            buffer.putLong("Pos", anchor.pos());
            buffer.putInt("Port", anchor.port());
            buffer.putInt("In", network.getStoredIn());
            buffer.putInt("Out", network.getStoredOut());
            buffers.add(buffer);
         }
      }

      return buffers;
   }

   private void restoreBuffers(ListTag buffers) {
      for (Tag t : buffers) {
         CompoundTag buffer = (CompoundTag)t;
         EnergyNetwork network = this.networkByPort.get(new PortKey(buffer.getLong("Pos"), buffer.getInt("Port")));
         if (network != null) {
            network.restore(buffer.getInt("In"), buffer.getInt("Out"));
         }
      }
   }

   private record WireEnd(long pos, WireSlot slot) {
   }
}
