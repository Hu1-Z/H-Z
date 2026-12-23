package com.mrh0.createaddition.energy.network;

import com.mojang.serialization.Codec;
import com.mrh0.createaddition.CreateAddition;
import com.mrh0.createaddition.compat.sable.SableUtil;
import com.mrh0.createaddition.energy.IWireNode;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainer.Strategy;
import org.jetbrains.annotations.Nullable;

final class WireGraphVerifier {
   private static final int MAX_READS_IN_FLIGHT = 16;
   private static final Codec<PalettedContainer<BlockState>> BLOCK_STATE_CODEC = PalettedContainer.codecRW(
      Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState()
   );
   private final WireGraph graph;
   private final ServerLevel level;
   private LongOpenHashSet queued = new LongOpenHashSet();
   private final Long2ObjectOpenHashMap<LongOpenHashSet> waitingForDisk = new Long2ObjectOpenHashMap();
   private final LongArrayFIFOQueue readQueue = new LongArrayFIFOQueue();
   private final LongOpenHashSet readsInFlight = new LongOpenHashSet();
   private final LongOpenHashSet unresolved = new LongOpenHashSet();

   WireGraphVerifier(WireGraph graph, ServerLevel level) {
      this.graph = graph;
      this.level = level;
   }

   void request(long pos) {
      if (!this.unresolved.contains(pos) && !this.graph.isVerified(pos)) {
         if (this.graph.isLoaded(pos)) {
            this.queued.add(pos);
         } else {
            this.readFromDisk(pos);
         }
      }
   }

   void tick() {
      if (!this.queued.isEmpty()) {
         LongOpenHashSet now = this.queued;
         this.queued = new LongOpenHashSet();
         LongIterator it = now.iterator();

         while (it.hasNext()) {
            this.checkLoaded(it.nextLong());
         }
      }

      this.startReads();
   }

   int pendingChunkReads() {
      return this.waitingForDisk.size();
   }

   void reset() {
      this.queued.clear();
      this.waitingForDisk.clear();
      this.readQueue.clear();
      this.unresolved.clear();
   }

   private void checkLoaded(long pos) {
      if (!this.graph.isVerified(pos)) {
         IWireNode node = this.graph.loadedNode(pos);
         if (node != null) {
            this.graph.sync(node);
         } else if (this.graph.isLoaded(pos)) {
            this.graph.markMissing(pos);
         } else {
            this.readFromDisk(pos);
         }
      }
   }

   private void readFromDisk(long pos) {
      if (CreateAddition.SABLE_ACTIVE && SableUtil.isInSubLevel(this.level, BlockPos.of(pos))) {
         this.unresolved.add(pos);
      } else {
         long chunk = ChunkPos.asLong(SectionPos.blockToSectionCoord(BlockPos.getX(pos)), SectionPos.blockToSectionCoord(BlockPos.getZ(pos)));
         LongOpenHashSet positions = (LongOpenHashSet)this.waitingForDisk.get(chunk);
         if (positions == null) {
            positions = new LongOpenHashSet();
            this.waitingForDisk.put(chunk, positions);
            if (!this.readsInFlight.contains(chunk)) {
               this.readQueue.enqueue(chunk);
            }
         }

         positions.add(pos);
      }
   }

   private void startReads() {
      while (this.readsInFlight.size() < 16 && !this.readQueue.isEmpty()) {
         long chunk = this.readQueue.dequeueLong();
         if (this.waitingForDisk.containsKey(chunk) && this.readsInFlight.add(chunk)) {
            this.level
               .getChunkSource()
               .chunkMap
               .read(new ChunkPos(chunk))
               .whenCompleteAsync((tag, error) -> this.onRead(chunk, (Optional<CompoundTag>)tag, error), this.level.getServer());
         }
      }
   }

   private void onRead(long chunk, @Nullable Optional<CompoundTag> tag, @Nullable Throwable error) {
      this.readsInFlight.remove(chunk);
      LongOpenHashSet positions = (LongOpenHashSet)this.waitingForDisk.remove(chunk);
      if (!this.graph.isClosed() && positions != null) {
         ChunkPos chunkPos = new ChunkPos(chunk);
         LongIterator it = positions.iterator();
         if (this.level.getChunkSource().getChunkNow(chunkPos.x, chunkPos.z) != null) {
            while (it.hasNext()) {
               this.request(it.nextLong());
            }
         } else if (error == null && tag != null && !tag.isEmpty()) {
            WireGraphVerifier.SavedChunk saved = new WireGraphVerifier.SavedChunk(tag.get());

            while (it.hasNext()) {
               this.resolve(it.nextLong(), saved);
            }
         } else {
            if (error != null) {
               CreateAddition.LOGGER.warn("Could not read chunk {} to check wire nodes", chunkPos, error);
            }

            this.unresolved.addAll(positions);
         }

         this.startReads();
      }
   }

   private void resolve(long pos, WireGraphVerifier.SavedChunk saved) {
      if (!this.graph.isVerified(pos)) {
         if (!saved.isReadable()) {
            this.unresolved.add(pos);
         } else {
            BlockPos blockPos = BlockPos.of(pos);
            CompoundTag blockEntity = saved.blockEntity(blockPos);
            WireNodeKind kind = blockEntity == null ? null : WireNodeKind.fromBlockEntityId(blockEntity.getString("id"));
            if (kind != null) {
               if (blockEntity.contains("contraption")) {
                  this.unresolved.add(pos);
               } else {
                  WireVertex vertex = WireVertex.fromBlockEntityTag(blockPos, kind, blockEntity);
                  vertex.powered = kind.isPowered(saved.blockState(blockPos));
                  this.graph.markPresent(vertex);
               }
            } else {
               if (blockEntity != null && blockEntity.contains("nodes")) {
                  this.unresolved.add(pos);
               } else {
                  this.graph.markMissing(pos);
               }
            }
         }
      }
   }

   private static final class SavedChunk {
      private final CompoundTag tag;
      @Nullable
      private Map<BlockPos, CompoundTag> blockEntities;

      SavedChunk(CompoundTag tag) {
         this.tag = tag;
      }

      boolean isReadable() {
         return !this.tag.contains("Level", 10);
      }

      @Nullable
      CompoundTag blockEntity(BlockPos pos) {
         if (this.blockEntities == null) {
            this.blockEntities = new HashMap<>();

            for (Tag t : this.tag.getList("block_entities", 10)) {
               CompoundTag blockEntity = (CompoundTag)t;
               this.blockEntities.put(BlockEntity.getPosFromTag(blockEntity), blockEntity);
            }
         }

         return this.blockEntities.get(pos);
      }

      @Nullable
      BlockState blockState(BlockPos pos) {
         int sectionY = SectionPos.blockToSectionCoord(pos.getY());

         for (Tag t : this.tag.getList("sections", 10)) {
            CompoundTag section = (CompoundTag)t;
            if (section.getByte("Y") == sectionY && section.contains("block_states", 10)) {
               return WireGraphVerifier.BLOCK_STATE_CODEC
                  .parse(NbtOps.INSTANCE, section.getCompound("block_states"))
                  .result()
                  .map(states -> (BlockState)states.get(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15))
                  .orElse(null);
            }
         }

         return null;
      }
   }
}
