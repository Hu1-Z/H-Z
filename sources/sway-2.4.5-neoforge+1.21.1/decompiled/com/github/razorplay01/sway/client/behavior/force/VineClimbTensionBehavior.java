package com.github.razorplay01.sway.client.behavior.force;

import com.github.razorplay01.sway.api.behavior.context.ForceAccumulator;
import com.github.razorplay01.sway.api.behavior.context.SwayBehaviorContext;
import com.github.razorplay01.sway.api.behavior.contributors.ForceContributor;
import com.github.razorplay01.sway.client.behavior.multiblock.GrowingVineMultiblockBehavior;
import com.github.razorplay01.sway.client.behavior.multiblock.HangingVineMultiblockBehavior;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

public class VineClimbTensionBehavior implements ForceContributor {
   public static final VineClimbTensionBehavior INSTANCE = new VineClimbTensionBehavior();

   @Override
   public boolean appliesTo(BlockState state) {
      return HangingVineMultiblockBehavior.isHangingVine(state) || GrowingVineMultiblockBehavior.isGrowingVine(state);
   }

   @Override
   public void contributeForce(BlockPos pos, BlockState state, Entity entity, SwayBehaviorContext ctx, ForceAccumulator accumulator) {
      if (this.appliesTo(state)) {
         if (entity instanceof Player player) {
            boolean isClimbing = player.onClimbable() && player.getDeltaMovement().y > 0.01;
            if (isClimbing) {
               ClientLevel level = Minecraft.getInstance().level;
               if (level != null) {
                  boolean hanging = HangingVineMultiblockBehavior.isHangingVine(state);
                  BlockPos anchor = pos;
                  if (hanging) {
                     while (HangingVineMultiblockBehavior.isHangingVine(level.getBlockState(anchor.above()))) {
                        anchor = anchor.above();
                     }
                  } else {
                     while (GrowingVineMultiblockBehavior.isGrowingVine(level.getBlockState(anchor.below()))) {
                        anchor = anchor.below();
                     }
                  }

                  int totalLength = 0;
                  BlockPos current = anchor;
                  if (hanging) {
                     while (HangingVineMultiblockBehavior.isHangingVine(level.getBlockState(current))) {
                        totalLength++;
                        current = current.below();
                     }
                  } else {
                     while (GrowingVineMultiblockBehavior.isGrowingVine(level.getBlockState(current))) {
                        totalLength++;
                        current = current.above();
                     }
                  }

                  int segmentIndex = Math.abs(pos.getY() - anchor.getY());
                  float progress = totalLength > 0 ? (float)segmentIndex / totalLength : 0.0F;
                  float tensionFactor = progress * progress;
                  accumulator.multiplyScale(0.15F + 0.85F * tensionFactor);
               }
            }
         }
      }
   }

   @Override
   public float clampMaxIntensity(float proposedIntensity, SwayBehaviorContext ctx) {
      return ctx.triggeringEntity() instanceof Player player && player.onClimbable() && player.getDeltaMovement().y > 0.01
         ? Math.min(proposedIntensity, 0.6F)
         : proposedIntensity;
   }
}
