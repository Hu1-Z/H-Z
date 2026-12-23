package com.mrh0.createaddition.compat.sable;

import com.mrh0.createaddition.blocks.connector.base.AbstractConnectorBlock;
import com.mrh0.createaddition.energy.IWireNode;
import com.mrh0.createaddition.energy.LocalNode;
import dev.ryanhcode.sable.companion.ClientSubLevelAccess;
import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import dev.ryanhcode.sable.sublevel.SubLevel;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunk.EntityCreationType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class SableUtil {
   private static void severConnection(IWireNode node, LocalNode local, IWireNode other, int otherIdx) {
      LocalNode otherLocal = other.getConnectionTo(node.getPos());
      node.removeNode(local, true);
      if (otherLocal != null) {
         other.removeNode(otherLocal, false);
      } else if (other.hasConnection(otherIdx)) {
         other.removeNode(otherIdx, false);
      }
   }

   public static void breakWires(Level level, IWireNode node) {
      breakWires(level, node, Map.of(), true);
   }

   public static void breakWires(Level level, IWireNode node, Map<BlockPos, IWireNode> cache, boolean searchSubLevels) {
      List<SableUtil.WireBreak> toBreak = null;

      for (int i = 0; i < node.getNodeCount(); i++) {
         LocalNode local = node.getLocalNode(i);
         if (local != null) {
            int otherIdx = local.getOtherIndex();
            if (otherIdx >= 0) {
               IWireNode other = getLoadedWireNode(level, local.getPos(), cache);
               if (other == null && searchSubLevels) {
                  other = lookupWireNode(level, local.getPos());
               }

               if (other != null) {
                  int maxLen = Math.min(node.getMaxWireLength(), other.getMaxWireLength());
                  double distSq = localNodeDistSq(level, node.getPos(), node.getNodeOffset(i), other.getPos(), other.getNodeOffset(otherIdx));
                  if (distSq > (double)maxLen * maxLen) {
                     if (toBreak == null) {
                        toBreak = new ArrayList<>();
                     }

                     toBreak.add(new SableUtil.WireBreak(i, other, otherIdx));
                  }
               }
            }
         }
      }

      if (toBreak != null) {
         for (SableUtil.WireBreak wb : toBreak) {
            LocalNode local = node.getLocalNode(wb.localIdx());
            if (local != null) {
               severConnection(node, local, wb.other(), wb.otherIdx());
               AbstractConnectorBlock.playWireBreakSound(level, node.getPos());
               AbstractConnectorBlock.playWireBreakSound(level, wb.other().getPos());
            }
         }
      }
   }

   @Nullable
   public static IWireNode lookupWireNode(Level level, BlockPos pos) {
      SubLevelAccess access = SableCompanion.INSTANCE.getContaining(level, pos);
      return (IWireNode)SableCompanion.INSTANCE.runIncludingSubLevels(level, Vec3.atCenterOf(pos), true, access, (context, bp) -> {
         if (context instanceof SubLevel sl) {
            return sl.getPlot().getEmbeddedLevelAccessor().getBlockEntity(bp) instanceof IWireNode wn ? wn : null;
         } else {
            return IWireNode.getWireNode(level, bp);
         }
      });
   }

   @Nullable
   private static IWireNode getLoadedWireNode(Level level, BlockPos pos, Map<BlockPos, IWireNode> cache) {
      IWireNode cached = cache.get(pos);
      if (cached != null) {
         return cached;
      }

      if (level instanceof ServerLevel svl && svl.isLoaded(pos)) {
         LevelChunk chunk = svl.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
         if (chunk == null) {
            return null;
         }

         BlockEntity be = chunk.getBlockEntity(pos, EntityCreationType.CHECK);
         return be instanceof IWireNode wn && !be.isRemoved() ? wn : null;
      } else {
         return null;
      }
   }

   public static double localNodeDistSq(Level level, BlockPos pos1, Vec3 off1, BlockPos pos2, Vec3 off2) {
      Position p2 = SableCompanion.INSTANCE.projectOutOfSubLevel(level, Vec3.atCenterOf(pos2).add(off2));
      Position p1 = SableCompanion.INSTANCE.projectOutOfSubLevel(level, Vec3.atCenterOf(pos1).add(off1));
      return SableCompanion.INSTANCE.distanceSquaredWithSubLevels(level, p1, p2);
   }

   public static boolean isInSubLevel(Level level, BlockPos pos) {
      return SableCompanion.INSTANCE.getContaining(level, pos) != null;
   }

   public static Vec3 localDown(Level level, BlockPos pos, float partialTick) {
      if (SableCompanion.INSTANCE.getContaining(level, pos) instanceof ClientSubLevelAccess csa) {
         Vec3 anchor = Vec3.atCenterOf(pos);
         Vec3 worldAnchor = csa.renderPose(partialTick).transformPosition(anchor);
         return csa.renderPose(partialTick).transformPositionInverse(worldAnchor.add(0.0, -1.0, 0.0)).subtract(anchor).normalize();
      } else {
         return new Vec3(0.0, -1.0, 0.0);
      }
   }

   public static Vec3 nodeWireOffsetRelativeTo(Level level, BlockPos pos, BlockPos remotePos, Vec3 remoteOffset, float partialTick) {
      return transformRelativeTo(level, pos, Vec3.atCenterOf(remotePos).add(remoteOffset), partialTick);
   }

   public static Vec3 transformRelativeTo(Level level, BlockPos pos, Vec3 vec, float partialTick) {
      SubLevelAccess originAccess = SableCompanion.INSTANCE.getContaining(level, pos);
      Vec3 worldVec = SableCompanion.INSTANCE.getContaining(level, vec) instanceof ClientSubLevelAccess csa
         ? csa.renderPose(partialTick).transformPosition(vec)
         : vec;
      return originAccess instanceof ClientSubLevelAccess csa ? csa.renderPose(partialTick).transformPositionInverse(worldVec) : worldVec;
   }

   private record WireBreak(int localIdx, IWireNode other, int otherIdx) {
   }
}
