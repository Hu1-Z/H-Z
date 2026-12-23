package com.moulberry.axiom.packets;

import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiomclientapi.funcinterfaces.TriIntConsumer;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2404;
import net.minecraft.class_2540;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3610;
import net.minecraft.class_5321;
import net.minecraft.class_7924;
import net.minecraft.class_2338.class_2339;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundTickBlocks implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:tick_blocks");
   private final class_5321<class_1937> world;
   private final PositionSet positionSet;
   private final class_2338 aabbMin;
   private final class_2338 aabbMax;

   public AxiomServerboundTickBlocks(class_5321<class_1937> world, PositionSet positionSet) {
      this.world = world;
      this.positionSet = positionSet.copy();
      this.aabbMin = null;
      this.aabbMax = null;
   }

   public AxiomServerboundTickBlocks(class_5321<class_1937> world, class_2338 min, class_2338 max) {
      this.world = world;
      this.positionSet = null;
      this.aabbMin = min;
      this.aabbMax = max;
   }

   public AxiomServerboundTickBlocks(class_2540 friendlyByteBuf) {
      this.world = friendlyByteBuf.method_44112(class_7924.field_41223);
      byte type = friendlyByteBuf.readByte();
      if (type == 0) {
         this.positionSet = PositionSet.read(friendlyByteBuf);
         this.aabbMin = null;
         this.aabbMax = null;
      } else {
         if (type != 1) {
            throw new RuntimeException("Unknown type: " + type);
         }

         this.positionSet = null;
         this.aabbMin = friendlyByteBuf.method_10811();
         this.aabbMax = friendlyByteBuf.method_10811();
      }
   }

   @Override
   public boolean useTunnel() {
      return true;
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_44116(this.world);
      if (this.positionSet != null) {
         friendlyByteBuf.method_52997(0);
         this.positionSet.write(friendlyByteBuf);
      } else {
         friendlyByteBuf.method_52997(1);
         friendlyByteBuf.method_10807(this.aabbMin);
         friendlyByteBuf.method_10807(this.aabbMax);
      }
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.BUILD_DANGEROUS_TICK)) {
         class_3218 level = player.method_51469();
         if (level.method_27983() == this.world) {
            int count;
            if (this.positionSet != null) {
               count = this.positionSet.count();
            } else {
               int sizeX = Math.abs(this.aabbMax.method_10263() - this.aabbMin.method_10263()) + 1;
               int sizeY = Math.abs(this.aabbMax.method_10264() - this.aabbMin.method_10264()) + 1;
               int sizeZ = Math.abs(this.aabbMax.method_10260() - this.aabbMin.method_10260()) + 1;
               count = sizeX * sizeY * sizeZ;
            }

            boolean showMessage = count > 1048576;
            if (showMessage) {
               class_2561 msg = class_2561.method_43470(player.method_5820() + " updated & ticked " + count + " blocks using Axiom. The server may lag...");
               server.method_3760().method_43514(msg, false);
               long estimatedTime = Math.max(1, count / 4194304);
               msg = class_2561.method_43470("Estimated Time (varies depending on server hardware): " + estimatedTime + "s");
               server.method_3760().method_43514(msg, false);
               class_2561 var39 = class_2561.method_43470("May take a lot longer if chunk generation/loading is necessary");
               server.method_3760().method_43514(var39, false);
               if (estimatedTime > 30L && !class_310.method_1551().method_1496()) {
                  class_2561 var40 = class_2561.method_43470("Estimated time is >30s, expect to be kicked from the server");
                  server.method_3760().method_43514(var40, false);
               }
            }

            long start = System.currentTimeMillis();
            AxiomServerboundTickBlocks.Updater consumer = new AxiomServerboundTickBlocks.Updater(level);
            if (this.positionSet != null) {
               this.positionSet.forEach(consumer);
            } else {
               int minX = Math.min(this.aabbMin.method_10263(), this.aabbMax.method_10263());
               int minY = Math.min(this.aabbMin.method_10264(), this.aabbMax.method_10264());
               int minZ = Math.min(this.aabbMin.method_10260(), this.aabbMax.method_10260());
               int maxX = Math.max(this.aabbMin.method_10263(), this.aabbMax.method_10263());
               int maxY = Math.max(this.aabbMin.method_10264(), this.aabbMax.method_10264());
               int maxZ = Math.max(this.aabbMin.method_10260(), this.aabbMax.method_10260());
               int minSX = minX >> 4;
               int minSY = minY >> 4;
               int minSZ = minZ >> 4;
               int maxSX = maxX >> 4;
               int maxSY = maxY >> 4;
               int maxSZ = maxZ >> 4;

               for (int sx = minSX; sx <= maxSX; sx++) {
                  for (int sz = minSZ; sz <= maxSZ; sz++) {
                     for (int sy = minSY; sy <= maxSY; sy++) {
                        int rx = sx << 4;
                        int ry = sy << 4;
                        int rz = sz << 4;
                        int fromX = Math.max(rx, minX);
                        int fromY = Math.max(ry, minY);
                        int fromZ = Math.max(rz, minZ);
                        int toX = Math.min(rx + 15, maxX);
                        int toY = Math.min(ry + 15, maxY);
                        int toZ = Math.min(rz + 15, maxZ);

                        for (int x = fromX; x <= toX; x++) {
                           for (int y = fromY; y <= toY; y++) {
                              for (int z = fromZ; z <= toZ; z++) {
                                 consumer.accept(x, y, z);
                              }
                           }
                        }
                     }
                  }
               }
            }

            long end = System.currentTimeMillis();
            if (showMessage) {
               long seconds = (end - start + 500L) / 1000L;
               class_2561 msg = class_2561.method_43470("Done updating & ticking blocks (took " + seconds + "s)");
               server.method_3760().method_43514(msg, false);
            }
         }
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundTickBlocks::new);
   }

   private static class Updater implements TriIntConsumer {
      private final class_2339 blockPos = new class_2339();
      private final class_3218 level;
      private int lastSectionX = Integer.MIN_VALUE;
      private int lastSectionY = Integer.MIN_VALUE;
      private int lastSectionZ = Integer.MIN_VALUE;
      private class_2818 chunk;
      private class_2826 section;

      public Updater(class_3218 level) {
         this.level = level;
      }

      public void accept(int bx, int by, int bz) {
         this.blockPos.method_10103(bx, by, bz);
         int x = bx & 15;
         int y = by & 15;
         int z = bz & 15;
         int cx = bx >> 4;
         int cy = by >> 4;
         int cz = bz >> 4;
         int sectionIndex = this.level.method_31603(cy);
         if (sectionIndex >= 0 && sectionIndex < this.level.method_32890()) {
            boolean chunkChanged = this.chunk == null || cx != this.lastSectionX || cz != this.lastSectionZ;
            if (chunkChanged) {
               this.lastSectionX = cx;
               this.lastSectionZ = cz;
               this.chunk = this.level.method_8497(cx, cz);
            }

            if (chunkChanged || cy != this.lastSectionY) {
               this.lastSectionY = cy;
               this.section = this.chunk.method_38259(sectionIndex);
            }

            class_2680 blockState = this.section.method_12254(x, y, z);
            if (!blockState.method_26215()) {
               class_3610 fluidState = blockState.method_26227();
               if (!fluidState.method_15769()) {
                  fluidState.method_15770(this.level, this.blockPos);
               }

               if (blockState.method_26204() instanceof class_2404) {
                  blockState.method_26192(this.level, this.blockPos, this.level.method_8409());
               } else {
                  class_2680 blockStateNew = class_2248.method_9510(blockState, this.level, this.blockPos);
                  if (blockStateNew != blockState) {
                     this.level.method_8652(this.blockPos, blockStateNew, 818);
                  }
               }
            }
         }
      }
   }
}
