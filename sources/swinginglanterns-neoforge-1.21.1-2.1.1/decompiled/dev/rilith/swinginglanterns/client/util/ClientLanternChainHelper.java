package dev.rilith.swinginglanterns.client.util;

import dev.rilith.swinginglanterns.client.addon.AddonBodies;
import dev.rilith.swinginglanterns.mixin.client.ChunkRendererRegionAccessor;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import dev.rilith.swinginglanterns.util.LanternStateFacts;
import dev.rilith.swinginglanterns.util.StateFacts;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class ClientLanternChainHelper {
   private static final ThreadLocal<Boolean> CHAIN_LOOKUP_ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);

   private ClientLanternChainHelper() {
   }

   public static boolean shouldHideChain(BlockGetter view, BlockPos pos, BlockState state) {
      return shouldHideChain(view, pos, state, view);
   }

   public static boolean shouldHideChain(BlockGetter view, int x, int y, int z, BlockState state) {
      if (!LanternChainHelper.isChainAnimationEnabled() || !LanternChainHelper.isVerticalChain(state)) {
         return false;
      } else {
         return ClientLanternChainCache.shouldHide(BlockPos.asLong(x, y, z))
            ? true
            : view != null && isChainConnectedToLanternSafe(view, new BlockPos(x, y, z));
      }
   }

   public static boolean shouldHideChain(BlockGetter view, BlockPos pos, BlockState state, BlockGetter lookupView) {
      if (!LanternChainHelper.isChainAnimationEnabled()) {
         return false;
      }

      if (!LanternChainHelper.isVerticalChain(state)) {
         return false;
      }

      if (pos == null) {
         return false;
      }

      if (ClientLanternChainCache.shouldHide(pos)) {
         return true;
      }

      if (view != null && lookupView != null) {
         BlockGetter resolvedLookup = lookupView;
         if (lookupView instanceof RenderChunkRegion region) {
            resolvedLookup = ((ChunkRendererRegionAccessor)region).swinginglanterns$getWorld();
         }

         return isChainConnectedToLanternSafe(resolvedLookup, pos);
      } else {
         return false;
      }
   }

   public static BlockState hiddenChainTerrainState(BlockState chain) {
      return chain.getFluidState().createLegacyBlock();
   }

   public static BlockState freeChainTerrainState(int x, int y, int z, BlockState state) {
      int facts = LanternStateFacts.of(state);
      if ((facts & 2048) != 0 && WallLanternPositions.contains(x, y, z)) {
         return Blocks.MOVING_PISTON.defaultBlockState();
      } else if ((facts & 512) != 0 && ClientLanternChainCache.isHungBody(x, y, z) && AddonBodies.hangsFromChains(state)) {
         return Blocks.MOVING_PISTON.defaultBlockState();
      } else if (!StateFacts.isVerticalChain(facts)) {
         return null;
      } else {
         int role = FreeChainColumns.role(x, y, z);
         if (role == 0) {
            return null;
         } else {
            return role == 2 ? Blocks.MOVING_PISTON.defaultBlockState() : hiddenChainTerrainState(state);
         }
      }
   }

   public static boolean mayChangeInTerrain(BlockState state) {
      if (state == null) {
         return false;
      }

      int facts = LanternStateFacts.of(state);
      return (facts & 2560) != 0 || StateFacts.isVerticalChain(facts);
   }

   public static boolean shouldHideChainCached(BlockPos pos, BlockState state) {
      if (!LanternChainHelper.isChainAnimationEnabled()) {
         return false;
      } else if (!LanternChainHelper.isVerticalChain(state)) {
         return false;
      } else {
         return pos == null ? false : ClientLanternChainCache.shouldHide(pos);
      }
   }

   private static boolean isChainConnectedToLanternSafe(BlockGetter view, BlockPos pos) {
      if (Boolean.TRUE.equals(CHAIN_LOOKUP_ACTIVE.get())) {
         return false;
      }

      CHAIN_LOOKUP_ACTIVE.set(Boolean.TRUE);

      try {
         return LanternChainHelper.isChainConnectedToLantern(view, pos);
      } finally {
         CHAIN_LOOKUP_ACTIVE.set(Boolean.FALSE);
      }
   }
}
