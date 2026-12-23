package com.moulberry.axiom.block_maps;

import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.tools.Tool;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2350;
import net.minecraft.class_2482;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2760;
import net.minecraft.class_2771;
import net.minecraft.class_2778;
import net.minecraft.class_5793;
import net.minecraft.class_5794.class_5796;

public class HDVoxelMap {
   private static final Map<class_2248, HDVoxelMap.HDVoxelBaseBlocks> VOXEL_BASE_BLOCKS_MAP = new HashMap<>();
   private static final Map<class_2248, HDVoxelMap.HDVoxelBaseBlocks> VOXEL_BASE_BLOCKS_FULL_MAP = new HashMap<>();
   public static int[] validVoxel222 = new int[]{
      0, 255, 240, 15, 248, 244, 242, 241, 252, 250, 245, 243, 247, 251, 253, 254, 143, 79, 47, 31, 207, 175, 95, 63, 127, 191, 223, 239
   };

   private static void process(class_2248 full, class_2248 stair, class_2248 slab) {
      HDVoxelMap.HDVoxelBaseBlocks hdVoxelBaseBlocks = new HDVoxelMap.HDVoxelBaseBlocks(full, stair, slab);
      VOXEL_BASE_BLOCKS_FULL_MAP.put(full, hdVoxelBaseBlocks);
      VOXEL_BASE_BLOCKS_MAP.put(full, hdVoxelBaseBlocks);
      VOXEL_BASE_BLOCKS_MAP.put(stair, hdVoxelBaseBlocks);
      VOXEL_BASE_BLOCKS_MAP.put(slab, hdVoxelBaseBlocks);
   }

   public static HDVoxelMap.HDVoxelBaseBlocks getAssociatedBlocks(class_2248 block) {
      return VOXEL_BASE_BLOCKS_MAP.get(block);
   }

   public static HDVoxelMap.HDVoxelBaseBlocks getAssociatedBlocksForFull(class_2248 block) {
      return VOXEL_BASE_BLOCKS_FULL_MAP.get(block);
   }

   public static void downsizePathTool(ChunkedBlockRegion doubleSizeRegion, ChunkedBlockRegion into) {
      PositionSet tempSet = new PositionSet();
      doubleSizeRegion.forEachChunk((cx, cy, cz, blocksx) -> {
         class_2680[] minusX = doubleSizeRegion.getChunk(cx - 1, cy, cz);
         class_2680[] plusX = doubleSizeRegion.getChunk(cx + 1, cy, cz);
         class_2680[] minusY = doubleSizeRegion.getChunk(cx, cy - 1, cz);
         class_2680[] plusY = doubleSizeRegion.getChunk(cx, cy + 1, cz);
         class_2680[] minusZ = doubleSizeRegion.getChunk(cx, cy, cz - 1);
         class_2680[] plusZ = doubleSizeRegion.getChunk(cx, cy, cz + 1);

         for (int x = 0; x < 16; x += 2) {
            for (int y = 0; y < 16; y += 2) {
               for (int z = 0; z < 16; z += 2) {
                  int bits = 0;
                  if (blocksx[x + y * 16 + z * 16 * 16] != null) {
                     bits |= 128;
                  }

                  if (blocksx[x + y * 16 + (z + 1) * 16 * 16] != null) {
                     bits |= 64;
                  }

                  if (blocksx[x + 1 + y * 16 + z * 16 * 16] != null) {
                     bits |= 32;
                  }

                  if (blocksx[x + 1 + y * 16 + (z + 1) * 16 * 16] != null) {
                     bits |= 16;
                  }

                  if (blocksx[x + (y + 1) * 16 + z * 16 * 16] != null) {
                     bits |= 8;
                  }

                  if (blocksx[x + (y + 1) * 16 + (z + 1) * 16 * 16] != null) {
                     bits |= 4;
                  }

                  if (blocksx[x + 1 + (y + 1) * 16 + z * 16 * 16] != null) {
                     bits |= 2;
                  }

                  if (blocksx[x + 1 + (y + 1) * 16 + (z + 1) * 16 * 16] != null) {
                     bits |= 1;
                  }

                  if (bits != 0) {
                     int minError = Integer.MAX_VALUE;
                     int closestValid = 255;

                     for (int voxel : validVoxel222) {
                        int different = (bits ^ voxel) & 0xFF;
                        int error = Integer.bitCount(different) * 3;
                        if ((different & 128) != 0 && (voxel & 128) != 0) {
                           error += penalizeJagged(x, y, z, blocksx, minusX, plusX, minusY, plusY, minusZ, plusZ) * 2;
                        }

                        if ((different & 64) != 0 && (voxel & 64) != 0) {
                           error += penalizeJagged(x, y, z + 1, blocksx, minusX, plusX, minusY, plusY, minusZ, plusZ) * 2;
                        }

                        if ((different & 32) != 0 && (voxel & 32) != 0) {
                           error += penalizeJagged(x + 1, y, z, blocksx, minusX, plusX, minusY, plusY, minusZ, plusZ) * 2;
                        }

                        if ((different & 16) != 0 && (voxel & 16) != 0) {
                           error += penalizeJagged(x + 1, y, z + 1, blocksx, minusX, plusX, minusY, plusY, minusZ, plusZ) * 2;
                        }

                        if ((different & 8) != 0 && (voxel & 8) != 0) {
                           error += penalizeJagged(x, y + 1, z, blocksx, minusX, plusX, minusY, plusY, minusZ, plusZ) * 2;
                        }

                        if ((different & 4) != 0 && (voxel & 4) != 0) {
                           error += penalizeJagged(x, y + 1, z + 1, blocksx, minusX, plusX, minusY, plusY, minusZ, plusZ) * 2;
                        }

                        if ((different & 2) != 0 && (voxel & 2) != 0) {
                           error += penalizeJagged(x + 1, y + 1, z, blocksx, minusX, plusX, minusY, plusY, minusZ, plusZ) * 2;
                        }

                        if ((different & 1) != 0 && (voxel & 1) != 0) {
                           error += penalizeJagged(x + 1, y + 1, z + 1, blocksx, minusX, plusX, minusY, plusY, minusZ, plusZ) * 2;
                        }

                        error *= 16;
                        error += 8 - Integer.bitCount(voxel & 0xFF);
                        if (error < minError) {
                           minError = error;
                           closestValid = voxel;
                        }
                     }

                     if ((closestValid & 128) != 0) {
                        tempSet.add(cx * 16 + x, cy * 16 + y, cz * 16 + z);
                     }

                     if ((closestValid & 64) != 0) {
                        tempSet.add(cx * 16 + x, cy * 16 + y, cz * 16 + z + 1);
                     }

                     if ((closestValid & 32) != 0) {
                        tempSet.add(cx * 16 + x + 1, cy * 16 + y, cz * 16 + z);
                     }

                     if ((closestValid & 16) != 0) {
                        tempSet.add(cx * 16 + x + 1, cy * 16 + y, cz * 16 + z + 1);
                     }

                     if ((closestValid & 8) != 0) {
                        tempSet.add(cx * 16 + x, cy * 16 + y + 1, cz * 16 + z);
                     }

                     if ((closestValid & 4) != 0) {
                        tempSet.add(cx * 16 + x, cy * 16 + y + 1, cz * 16 + z + 1);
                     }

                     if ((closestValid & 2) != 0) {
                        tempSet.add(cx * 16 + x + 1, cy * 16 + y + 1, cz * 16 + z);
                     }

                     if ((closestValid & 1) != 0) {
                        tempSet.add(cx * 16 + x + 1, cy * 16 + y + 1, cz * 16 + z + 1);
                     }
                  }
               }
            }
         }
      });
      PositionSet tempSet2 = new PositionSet();
      tempSet.forEach((x, y, z) -> {
         tempSet2.add(x, y, z);
         if (tempSet.contains(x + 2, y, z)) {
            tempSet2.add(x + 1, y, z);
         }

         if (tempSet.contains(x, y + 2, z)) {
            tempSet2.add(x, y + 1, z);
         }

         if (tempSet.contains(x, y, z + 2)) {
            tempSet2.add(x, y, z + 1);
         }
      });
      class_2680 activeBlock = Tool.getActiveBlock();
      HDVoxelMap.HDVoxelBaseBlocks blocks = getAssociatedBlocks(activeBlock.method_26204());
      class_2680 full;
      class_2680 stair;
      class_2680 slab;
      if (blocks == null) {
         full = class_2246.field_10340.method_9564();
         stair = class_2246.field_10440.method_9564();
         slab = class_2246.field_10454.method_9564();
      } else {
         full = blocks.full().method_9564();
         stair = blocks.stair().method_9564();
         slab = blocks.slab().method_9564();
      }

      tempSet2.forEachChunk((cx, cy, cz, chunk) -> {
         for (int x = 0; x < 16; x += 2) {
            for (int y = 0; y < 16; y += 2) {
               for (int z = 0; z < 16; z += 2) {
                  int bits = 0;
                  if ((chunk[y + z * 16] & 1 << x) != 0) {
                     bits |= 128;
                  }

                  if ((chunk[y + (z + 1) * 16] & 1 << x) != 0) {
                     bits |= 64;
                  }

                  if ((chunk[y + z * 16] & 1 << x + 1) != 0) {
                     bits |= 32;
                  }

                  if ((chunk[y + (z + 1) * 16] & 1 << x + 1) != 0) {
                     bits |= 16;
                  }

                  if ((chunk[y + 1 + z * 16] & 1 << x) != 0) {
                     bits |= 8;
                  }

                  if ((chunk[y + 1 + (z + 1) * 16] & 1 << x) != 0) {
                     bits |= 4;
                  }

                  if ((chunk[y + 1 + z * 16] & 1 << x + 1) != 0) {
                     bits |= 2;
                  }

                  if ((chunk[y + 1 + (z + 1) * 16] & 1 << x + 1) != 0) {
                     bits |= 1;
                  }

                  if (bits != 0) {
                     class_2680 validBlock = createFromVoxel222(bits, full, stair, slab);
                     into.addBlockWithoutDirty(cx * 8 + x / 2, cy * 8 + y / 2, cz * 8 + z / 2, validBlock);
                  }
               }
            }
         }
      });
   }

   private static int penalizeJagged(
      int x,
      int y,
      int z,
      class_2680[] blocks,
      class_2680[] minusX,
      class_2680[] plusX,
      class_2680[] minusY,
      class_2680[] plusY,
      class_2680[] minusZ,
      class_2680[] plusZ
   ) {
      int jagged = 0;
      boolean plusEmpty = x == 15 ? plusX == null || plusX[0 + y * 16 + z * 16 * 16] == null : blocks[x + 1 + y * 16 + z * 16 * 16] == null;
      boolean minusEmpty = x == 0 ? minusX == null || minusX[15 + y * 16 + z * 16 * 16] == null : blocks[x - 1 + y * 16 + z * 16 * 16] == null;
      if (plusEmpty && minusEmpty) {
         jagged++;
      }

      plusEmpty = y == 15 ? plusY == null || plusY[x + 0 + z * 16 * 16] == null : blocks[x + (y + 1) * 16 + z * 16 * 16] == null;
      minusEmpty = y == 0 ? minusY == null || minusY[x + 240 + z * 16 * 16] == null : blocks[x + (y - 1) * 16 + z * 16 * 16] == null;
      if (plusEmpty && minusEmpty) {
         jagged++;
      }

      plusEmpty = z == 15 ? plusZ == null || plusZ[x + y * 16 + 0] == null : blocks[x + y * 16 + (z + 1) * 16 * 16] == null;
      minusEmpty = z == 0 ? minusZ == null || minusZ[x + y * 16 + 3840] == null : blocks[x + y * 16 + (z - 1) * 16 * 16] == null;
      if (plusEmpty && minusEmpty) {
         jagged++;
      }

      return jagged;
   }

   public static int createVoxel222ForStair(class_2680 blockState) {
      int opposite = switch ((class_2778)blockState.method_11654(class_2741.field_12503)) {
         case field_12710 -> 10;
         case field_12708 -> 8;
         case field_12709 -> 2;
         case field_12712 -> 14;
         case field_12713 -> 11;
         default -> throw new IncompatibleClassChangeError();
      };

      int rotate = switch ((class_2350)blockState.method_11654(class_2741.field_12481)) {
         case field_11043 -> 0;
         case field_11035 -> 2;
         case field_11039 -> 1;
         case field_11034 -> 3;
         default -> throw new IllegalStateException();
      };
      opposite = opposite & 3 | (opposite & 4) << 1 | (opposite & 8) >> 1;
      opposite <<= rotate;
      opposite = (opposite | (opposite & 240) >> 4) & 15;
      opposite = opposite & 3 | (opposite & 4) << 1 | (opposite & 8) >> 1;
      int voxel;
      if (blockState.method_11654(class_2741.field_12518) == class_2760.field_12617) {
         voxel = 240 | opposite;
      } else {
         voxel = 15 | opposite << 4;
      }

      return voxel;
   }

   public static class_2680 createFromVoxel222(int voxel, class_2680 full, class_2680 stair, class_2680 slab) {
      if (voxel == 0) {
         return class_2246.field_10124.method_9564();
      }

      if (voxel == 255) {
         return full;
      }

      if ((voxel & 240) == 240) {
         int upperCount = Integer.bitCount(voxel & 15);
         if (upperCount == 0) {
            return (class_2680)slab.method_11657(class_2482.field_11501, class_2771.field_12681);
         }

         if (upperCount == 1) {
            stair = (class_2680)stair.method_11657(class_2741.field_12518, class_2760.field_12617);
            stair = (class_2680)stair.method_11657(class_2741.field_12503, class_2778.field_12708);
            class_2350 stairFacing;
            if ((voxel & 1) != 0) {
               stairFacing = class_2350.field_11035;
            } else if ((voxel & 2) != 0) {
               stairFacing = class_2350.field_11034;
            } else if ((voxel & 4) != 0) {
               stairFacing = class_2350.field_11039;
            } else {
               stairFacing = class_2350.field_11043;
            }

            return (class_2680)stair.method_11657(class_2741.field_12481, stairFacing);
         }

         if (upperCount == 2) {
            stair = (class_2680)stair.method_11657(class_2741.field_12518, class_2760.field_12617);
            stair = (class_2680)stair.method_11657(class_2741.field_12503, class_2778.field_12710);
            class_2350 stairFacing = null;
            if ((voxel & 1) != 0) {
               if ((voxel & 2) != 0) {
                  stairFacing = class_2350.field_11034;
               } else if ((voxel & 4) != 0) {
                  stairFacing = class_2350.field_11035;
               }
            } else if ((voxel & 8) != 0) {
               if ((voxel & 2) != 0) {
                  stairFacing = class_2350.field_11043;
               } else if ((voxel & 4) != 0) {
                  stairFacing = class_2350.field_11039;
               }
            }

            if (stairFacing == null) {
               return null;
            }

            return (class_2680)stair.method_11657(class_2741.field_12481, stairFacing);
         }

         if (upperCount == 3) {
            stair = (class_2680)stair.method_11657(class_2741.field_12518, class_2760.field_12617);
            stair = (class_2680)stair.method_11657(class_2741.field_12503, class_2778.field_12712);
            class_2350 stairFacing;
            if ((voxel & 1) == 0) {
               stairFacing = class_2350.field_11043;
            } else if ((voxel & 2) == 0) {
               stairFacing = class_2350.field_11039;
            } else if ((voxel & 4) == 0) {
               stairFacing = class_2350.field_11034;
            } else {
               stairFacing = class_2350.field_11035;
            }

            return (class_2680)stair.method_11657(class_2741.field_12481, stairFacing);
         }
      } else if ((voxel & 15) == 15) {
         int lowerCount = Integer.bitCount(voxel & 240);
         if (lowerCount == 0) {
            return (class_2680)slab.method_11657(class_2482.field_11501, class_2771.field_12679);
         }

         if (lowerCount == 1) {
            stair = (class_2680)stair.method_11657(class_2741.field_12518, class_2760.field_12619);
            stair = (class_2680)stair.method_11657(class_2741.field_12503, class_2778.field_12708);
            class_2350 stairFacing;
            if ((voxel & 16) != 0) {
               stairFacing = class_2350.field_11035;
            } else if ((voxel & 32) != 0) {
               stairFacing = class_2350.field_11034;
            } else if ((voxel & 64) != 0) {
               stairFacing = class_2350.field_11039;
            } else {
               stairFacing = class_2350.field_11043;
            }

            return (class_2680)stair.method_11657(class_2741.field_12481, stairFacing);
         }

         if (lowerCount == 2) {
            stair = (class_2680)stair.method_11657(class_2741.field_12518, class_2760.field_12619);
            stair = (class_2680)stair.method_11657(class_2741.field_12503, class_2778.field_12710);
            class_2350 stairFacing = null;
            if ((voxel & 16) != 0) {
               if ((voxel & 32) != 0) {
                  stairFacing = class_2350.field_11034;
               } else if ((voxel & 64) != 0) {
                  stairFacing = class_2350.field_11035;
               }
            } else if ((voxel & 128) != 0) {
               if ((voxel & 32) != 0) {
                  stairFacing = class_2350.field_11043;
               } else if ((voxel & 64) != 0) {
                  stairFacing = class_2350.field_11039;
               }
            }

            if (stairFacing == null) {
               return null;
            }

            return (class_2680)stair.method_11657(class_2741.field_12481, stairFacing);
         }

         if (lowerCount == 3) {
            stair = (class_2680)stair.method_11657(class_2741.field_12518, class_2760.field_12619);
            stair = (class_2680)stair.method_11657(class_2741.field_12503, class_2778.field_12712);
            class_2350 stairFacing;
            if ((voxel & 16) == 0) {
               stairFacing = class_2350.field_11043;
            } else if ((voxel & 32) == 0) {
               stairFacing = class_2350.field_11039;
            } else if ((voxel & 64) == 0) {
               stairFacing = class_2350.field_11034;
            } else {
               stairFacing = class_2350.field_11035;
            }

            return (class_2680)stair.method_11657(class_2741.field_12481, stairFacing);
         }
      }

      return null;
   }

   static {
      class_5793.method_33467().forEach(blockFamily -> {
         class_2248 base = blockFamily.method_33469();
         class_2248 stairs = blockFamily.method_33470(class_5796.field_28540);
         class_2248 slab = blockFamily.method_33470(class_5796.field_28539);
         if (stairs != null && slab != null) {
            process(base, stairs, slab);
         }
      });
   }

   public record HDVoxelBaseBlocks(class_2248 full, class_2248 stair, class_2248 slab) {
   }
}
