package org.admany.quantified.core.common.opencl.task;

import org.admany.quantified.core.common.opencl.core.OpenCLContext;
import org.admany.quantified.core.common.opencl.core.OpenCLTask;

public final class TerrainScanTask extends OpenCLTask<Integer> {
   private final int[] blockData;

   public TerrainScanTask(String modId, String name, long taskKey, int[] blockData, int targetBlockId) {
      super(new TerrainScanTask.Builder(modId, name, taskKey, blockData, targetBlockId));
      this.blockData = (int[])blockData.clone();
   }

   @Override
   public long estimatedVramBytes() {
      return this.blockData.length * 4L * 2L;
   }

   @Override
   public int estimatedComputeUnits() {
      return Math.max(1, this.blockData.length / 1000);
   }

   public Integer executeOnGPU(OpenCLContext context) {
      try {
         return this.cpuFallback().get();
      } catch (Exception e) {
         return this.cpuFallback().get();
      }
   }

   private static int scanBlocksCPU(int[] blockData, int targetBlockId) {
      int count = 0;

      for (int blockId : blockData) {
         if (blockId == targetBlockId) {
            count++;
         }
      }

      return count;
   }

   public static TerrainScanTask.Builder scanForBlock(String modId, String name, long taskKey, int[] blockData, int targetBlockId) {
      return new TerrainScanTask.Builder(modId, name, taskKey, blockData, targetBlockId);
   }

   public static final class Builder extends OpenCLTask.Builder<Integer> {
      private final int[] blockData;
      private final int targetBlockId;

      public Builder(String modId, String name, long taskKey, int[] blockData, int targetBlockId) {
         super(modId, name, taskKey, () -> TerrainScanTask.scanBlocksCPU(blockData, targetBlockId));
         this.blockData = blockData;
         this.targetBlockId = targetBlockId;
      }

      public TerrainScanTask build() {
         return new TerrainScanTask(this.modId, this.name, this.taskKey, this.blockData, this.targetBlockId);
      }
   }
}
