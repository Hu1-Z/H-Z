package com.sk89q.worldedit.neoforge.internal;

import com.sk89q.worldedit.internal.block.BlockStateIdAccess;
import com.sk89q.worldedit.internal.wna.WorldNativeAccess;
import com.sk89q.worldedit.neoforge.NeoForgeAdapter;
import com.sk89q.worldedit.util.SideEffect;
import com.sk89q.worldedit.util.SideEffectSet;
import java.lang.ref.WeakReference;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.enginehub.linbus.tree.LinCompoundTag;

public class NeoForgeWorldNativeAccess implements WorldNativeAccess<LevelChunk, BlockState, BlockPos> {
   private static final int UPDATE = 1;
   private static final int NOTIFY = 2;
   private final WeakReference<ServerLevel> world;
   private SideEffectSet sideEffectSet;

   public NeoForgeWorldNativeAccess(WeakReference<ServerLevel> world) {
      this.world = world;
   }

   private ServerLevel getWorld() {
      return Objects.requireNonNull(this.world.get(), "The reference to the world was lost");
   }

   @Override
   public void setCurrentSideEffectSet(SideEffectSet sideEffectSet) {
      this.sideEffectSet = sideEffectSet;
   }

   public LevelChunk getChunk(int x, int z) {
      return this.getWorld().getChunk(x, z);
   }

   public BlockState toNative(com.sk89q.worldedit.world.block.BlockState state) {
      int stateId = BlockStateIdAccess.getBlockStateId(state);
      return BlockStateIdAccess.isValidInternalId(stateId) ? Block.stateById(stateId) : NeoForgeAdapter.adapt(state);
   }

   public BlockState getBlockState(LevelChunk chunk, BlockPos position) {
      return chunk.getBlockState(position);
   }

   @Nullable
   public BlockState setBlockState(LevelChunk chunk, BlockPos position, BlockState state) {
      return chunk instanceof ExtendedChunk
         ? ((ExtendedChunk)chunk).setBlockState(position, state, false, this.sideEffectSet.shouldApply(SideEffect.UPDATE))
         : chunk.setBlockState(position, state, false);
   }

   public BlockState getValidBlockForPosition(BlockState block, BlockPos position) {
      return Block.updateFromNeighbourShapes(block, this.getWorld(), position);
   }

   public BlockPos getPosition(int x, int y, int z) {
      return new BlockPos(x, y, z);
   }

   public void updateLightingForBlock(BlockPos position) {
      this.getWorld().getChunkSource().getLightEngine().checkBlock(position);
   }

   public boolean updateTileEntity(BlockPos position, LinCompoundTag tag) {
      CompoundTag nativeTag = NBTConverter.toNative(tag);
      Level level = this.getWorld();
      BlockEntity tileEntity = level.getChunkAt(position).getBlockEntity(position);
      if (tileEntity == null) {
         return false;
      }

      tileEntity.loadWithComponents(nativeTag, level.registryAccess());
      tileEntity.setChanged();
      return true;
   }

   public void notifyBlockUpdate(LevelChunk chunk, BlockPos position, BlockState oldState, BlockState newState) {
      if (chunk.getSections()[this.getWorld().getSectionIndex(position.getY())] != null) {
         this.getWorld().sendBlockUpdated(position, oldState, newState, 3);
      }
   }

   public boolean isChunkTicking(LevelChunk chunk) {
      return chunk.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING);
   }

   public void markBlockChanged(LevelChunk chunk, BlockPos position) {
      if (chunk.getSections()[this.getWorld().getSectionIndex(position.getY())] != null) {
         this.getWorld().getChunkSource().blockChanged(position);
      }
   }

   public void notifyNeighbors(BlockPos pos, BlockState oldState, BlockState newState) {
      ServerLevel world = this.getWorld();
      if (this.sideEffectSet.shouldApply(SideEffect.EVENTS)) {
         world.updateNeighborsAt(pos, oldState.getBlock());
      } else {
         Block block = oldState.getBlock();
         world.neighborChanged(pos.west(), block, pos);
         world.neighborChanged(pos.east(), block, pos);
         world.neighborChanged(pos.below(), block, pos);
         world.neighborChanged(pos.above(), block, pos);
         world.neighborChanged(pos.north(), block, pos);
         world.neighborChanged(pos.south(), block, pos);
      }

      if (newState.hasAnalogOutputSignal()) {
         world.updateNeighbourForOutputSignal(pos, newState.getBlock());
      }
   }

   public void updateBlock(BlockPos pos, BlockState oldState, BlockState newState) {
      ServerLevel world = this.getWorld();
      newState.onPlace(world, pos, oldState, false);
   }

   public void updateNeighbors(BlockPos pos, BlockState oldState, BlockState newState, int recursionLimit) {
      ServerLevel world = this.getWorld();
      oldState.updateIndirectNeighbourShapes(world, pos, 2, recursionLimit);
      newState.updateNeighbourShapes(world, pos, 2, recursionLimit);
      newState.updateIndirectNeighbourShapes(world, pos, 2, recursionLimit);
   }

   public void onBlockStateChange(BlockPos pos, BlockState oldState, BlockState newState) {
      this.getWorld().onBlockStateChange(pos, oldState, newState);
      newState.onBlockStateChange(this.getWorld(), pos, oldState);
   }
}
