package com.sk89q.worldedit.neoforge.mixin;

import com.sk89q.worldedit.neoforge.internal.ExtendedChunk;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(LevelChunk.class)
public abstract class MixinLevelChunkSetBlockHook extends ChunkAccess implements ExtendedChunk {
   private boolean shouldUpdate = true;

   public MixinLevelChunkSetBlockHook(
      ChunkPos chunkPos,
      UpgradeData upgradeData,
      LevelHeightAccessor levelHeightAccessor,
      Registry<Biome> registry,
      long l,
      @Nullable LevelChunkSection[] levelChunkSections,
      @Nullable BlendingData blendingData
   ) {
      super(chunkPos, upgradeData, levelHeightAccessor, registry, l, levelChunkSections, blendingData);
   }

   @javax.annotation.Nullable
   @Override
   public BlockState setBlockState(BlockPos pos, BlockState state, boolean moved, boolean update) {
      this.shouldUpdate = update;

      try {
         return this.setBlockState(pos, state, moved);
      } finally {
         this.shouldUpdate = true;
      }
   }

   @Redirect(
      method = "setBlockState",
      slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z")),
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/state/BlockState;onPlace(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)V"
      )
   )
   public void setBlockStateHook(BlockState target, Level world, BlockPos pos, BlockState old, boolean move) {
      MinecraftServer server = world.getServer();
      boolean localShouldUpdate;
      if (server != null && Thread.currentThread() == server.getRunningThread()) {
         localShouldUpdate = this.shouldUpdate;
      } else {
         localShouldUpdate = true;
      }

      if (localShouldUpdate) {
         target.onPlace(world, pos, old, move);
      }
   }
}
