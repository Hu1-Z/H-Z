package com.moulberry.axiom.operations;

import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.clipboard.SelectionBuffer;
import com.moulberry.axiom.custom_blocks.CustomBlock;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.utils.IntWrapper;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_2246;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;

public class AnalyzeBlocksOperation {
   public static AnalyzeBlocksOperation.Information analyze(boolean filterBlockEntities) {
      SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
      if (selectionBuffer instanceof SelectionBuffer.AABB aabb) {
         return analyze(aabb, filterBlockEntities);
      } else {
         return selectionBuffer instanceof SelectionBuffer.Set set ? analyze(set, filterBlockEntities) : null;
      }
   }

   private static AnalyzeBlocksOperation.Information analyze(SelectionBuffer.AABB aabb, boolean filterBlockEntities) {
      class_638 world = class_310.method_1551().field_1687;
      if (world == null) {
         return null;
      }

      int minX = aabb.min().method_10263();
      int minY = aabb.min().method_10264();
      int minZ = aabb.min().method_10260();
      int maxX = aabb.max().method_10263();
      int maxY = aabb.max().method_10264();
      int maxZ = aabb.max().method_10260();
      minY = Math.max(world.method_31607(), minY);
      maxY = Math.min(world.method_31600() - 1, maxY);
      Map<CustomBlock, IntWrapper> map = new HashMap<>();
      class_2339 mutableBlockPos = new class_2339();

      for (int x = minX; x <= maxX; x++) {
         for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
               class_2680 blockState = world.method_8320(mutableBlockPos.method_10103(x, y, z));
               if (blockState.method_26204() != class_2246.field_10243 && (!filterBlockEntities || blockState.method_31709())) {
                  CustomBlockState customBlockState = ServerCustomBlocks.getCustomStateFor(blockState);
                  if (customBlockState != null) {
                     map.computeIfAbsent(customBlockState.getCustomBlock(), k -> new IntWrapper()).value++;
                  } else {
                     map.computeIfAbsent((CustomBlock)blockState.method_26204(), k -> new IntWrapper()).value++;
                  }
               }
            }
         }
      }

      return new AnalyzeBlocksOperation.Information(map);
   }

   private static AnalyzeBlocksOperation.Information analyze(SelectionBuffer.Set set, boolean filterBlockEntities) {
      class_638 world = class_310.method_1551().field_1687;
      if (world == null) {
         return null;
      }

      Map<CustomBlock, IntWrapper> map = new HashMap<>();
      class_2339 mutableBlockPos = new class_2339();
      set.selectionRegion.forEach((x, y, z) -> {
         class_2680 blockState = world.method_8320(mutableBlockPos.method_10103(x, y, z));
         if (blockState.method_26204() != class_2246.field_10243) {
            if (!filterBlockEntities || blockState.method_31709()) {
               CustomBlockState customBlockState = ServerCustomBlocks.getCustomStateFor(blockState);
               if (customBlockState != null) {
                  map.computeIfAbsent(customBlockState.getCustomBlock(), k -> new IntWrapper()).value++;
               } else {
                  map.computeIfAbsent((CustomBlock)blockState.method_26204(), k -> new IntWrapper()).value++;
               }
            }
         }
      });
      return new AnalyzeBlocksOperation.Information(map);
   }

   public record Information(List<AnalyzeBlocksOperation.InformationEntry> list, int total) {
      public Information(Map<CustomBlock, IntWrapper> map) {
         this(sort(map));
      }

      public Information(List<AnalyzeBlocksOperation.InformationEntry> list) {
         this(list, count(list));
      }

      private static int count(List<AnalyzeBlocksOperation.InformationEntry> list) {
         int count = 0;

         for (AnalyzeBlocksOperation.InformationEntry informationEntry : list) {
            count += informationEntry.count();
         }

         return count;
      }

      private static List<AnalyzeBlocksOperation.InformationEntry> sort(Map<CustomBlock, IntWrapper> map) {
         List<AnalyzeBlocksOperation.InformationEntry> list = new ArrayList<>();

         for (Entry<CustomBlock, IntWrapper> entry : map.entrySet()) {
            list.add(new AnalyzeBlocksOperation.InformationEntry(entry.getKey(), entry.getValue().value));
         }

         list.sort(Comparator.comparingInt(k -> -k.count));
         return list;
      }
   }

   public record InformationEntry(CustomBlock block, int count) {
   }
}
