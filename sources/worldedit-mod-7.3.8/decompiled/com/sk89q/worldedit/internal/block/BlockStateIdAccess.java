package com.sk89q.worldedit.internal.block;

import com.google.common.base.Preconditions;
import com.sk89q.worldedit.world.block.BlockState;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.BitSet;
import javax.annotation.Nullable;

public final class BlockStateIdAccess {
   private static final int INVALID_ID = -1;
   private static final int EXPECTED_BLOCK_COUNT = 32768;
   private static final Int2ObjectOpenHashMap<BlockState> TO_STATE = new Int2ObjectOpenHashMap(32768);
   private static BlockStateIdAccess.BlockStateInternalId blockStateInternalId;
   private static final BitSet usedIds = new BitSet();

   public static void setBlockStateInternalId(BlockStateIdAccess.BlockStateInternalId blockStateInternalId) {
      BlockStateIdAccess.blockStateInternalId = blockStateInternalId;
   }

   public static int invalidId() {
      return -1;
   }

   public static boolean isValidInternalId(int internalId) {
      return internalId != -1;
   }

   public static int getBlockStateId(BlockState holder) {
      return blockStateInternalId.getInternalId(holder);
   }

   @Nullable
   public static BlockState getBlockStateById(int id) {
      return (BlockState)TO_STATE.get(id);
   }

   private static int provideUnusedWorldEditId() {
      return usedIds.nextClearBit(0);
   }

   public static void register(BlockState blockState, int id) {
      int i = isValidInternalId(id) ? id : provideUnusedWorldEditId();
      BlockState existing = getBlockStateById(id);
      Preconditions.checkState(
         existing == null || existing == blockState, "BlockState %s is using the same block ID (%s) as BlockState %s", blockState, i, existing
      );
      blockStateInternalId.setInternalId(blockState, i);
      TO_STATE.put(i, blockState);
      usedIds.set(i);
   }

   public static void clear() {
      ObjectIterator var0 = TO_STATE.values().iterator();

      while (var0.hasNext()) {
         BlockState value = (BlockState)var0.next();
         blockStateInternalId.setInternalId(value, invalidId());
      }

      TO_STATE.clear();
      usedIds.clear();
   }

   private BlockStateIdAccess() {
   }

   static {
      TO_STATE.defaultReturnValue(null);
   }

   public interface BlockStateInternalId {
      int getInternalId(BlockState blockState);

      void setInternalId(BlockState blockState, int internalId);
   }
}
