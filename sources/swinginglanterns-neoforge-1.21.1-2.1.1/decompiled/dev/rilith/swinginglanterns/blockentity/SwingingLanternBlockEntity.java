package dev.rilith.swinginglanterns.blockentity;

import dev.rilith.swinginglanterns.client.util.LanternPhaseOffset;
import dev.rilith.swinginglanterns.registry.SwingingLanternBlockEntityTypes;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SwingingLanternBlockEntity extends BlockEntity {
   private final float phaseOffset;
   private static final long CHAIN_COUNT_TTL_TICKS = 10L;
   private int cachedChainCount = -1;
   private long cachedChainCountTime = Long.MIN_VALUE;

   public SwingingLanternBlockEntity(BlockPos pos, BlockState state) {
      super(SwingingLanternBlockEntityTypes.LANTERN, pos, state);
      this.phaseOffset = computePhaseOffset(pos);
   }

   public int getRenderChainCount() {
      if (this.getLevel() == null) {
         return Math.max(0, this.cachedChainCount);
      }

      long now = this.getLevel().getGameTime();
      if (this.cachedChainCount >= 0 && now - this.cachedChainCountTime < 10L && now >= this.cachedChainCountTime) {
         return this.cachedChainCount;
      }

      this.cachedChainCount = LanternChainHelper.countChainAbove(this.getLevel(), this.getBlockPos());
      this.cachedChainCountTime = now;
      return this.cachedChainCount;
   }

   public void setRenderChainCount(int chainCount, long worldTime) {
      this.cachedChainCount = Math.max(0, chainCount);
      this.cachedChainCountTime = worldTime;
   }

   public boolean isHanging() {
      BlockState state = this.getBlockState();
      return state.getOptionalValue(LanternBlock.HANGING).orElse(false);
   }

   public float getPhaseOffset() {
      return this.phaseOffset;
   }

   private static float computePhaseOffset(BlockPos pos) {
      return LanternPhaseOffset.forPosition(pos.getX(), pos.getY(), pos.getZ());
   }
}
