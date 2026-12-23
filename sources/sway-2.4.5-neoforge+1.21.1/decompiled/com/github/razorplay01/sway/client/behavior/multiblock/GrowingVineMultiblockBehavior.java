package com.github.razorplay01.sway.client.behavior.multiblock;

import com.github.razorplay01.sway.api.behavior.contributors.MultiBlockContributor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class GrowingVineMultiblockBehavior implements MultiBlockContributor {
   public static final GrowingVineMultiblockBehavior INSTANCE = new GrowingVineMultiblockBehavior();
   private static final Set<Block> GROWING_VINES = ConcurrentHashMap.newKeySet();

   public static void addBlock(Block block) {
      GROWING_VINES.add(block);
   }

   public static boolean isGrowingVine(BlockState state) {
      return GROWING_VINES.contains(state.getBlock());
   }

   @Override
   public boolean appliesTo(BlockState state) {
      return isGrowingVine(state);
   }

   @Override
   public BlockPos getAnchorPosition(BlockPos currentPos, BlockState state) {
      if (!isGrowingVine(state)) {
         return currentPos;
      }

      ClientLevel level = Minecraft.getInstance().level;
      if (level == null) {
         return currentPos;
      }

      BlockPos bottom = currentPos;

      while (isGrowingVine(level.getBlockState(bottom.below()))) {
         bottom = bottom.below();
      }

      return bottom;
   }

   @Override
   public Collection<BlockPos> getLinkedBlocks(BlockPos anchorPos, BlockState state, ClientLevel level) {
      if (!isGrowingVine(state)) {
         return List.of();
      }

      List<BlockPos> linked = new ArrayList<>();

      for (BlockPos current = anchorPos.above(); isGrowingVine(level.getBlockState(current)); current = current.above()) {
         linked.add(current);
      }

      return linked;
   }

   static {
      GROWING_VINES.add(Blocks.TWISTING_VINES);
      GROWING_VINES.add(Blocks.TWISTING_VINES_PLANT);
   }
}
