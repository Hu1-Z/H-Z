package com.moulberry.axiom.operations.smooth;

import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.clipboard.SelectionBuffer;
import com.moulberry.axiom.collections.Position2dToIntMap;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.utils.BlockHelper;
import com.moulberry.axiom.utils.RegionHelper;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.text.NumberFormat;
import java.util.Arrays;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_310;
import net.minecraft.class_2338.class_2339;

public class SmoothSnow {
   public static void smoothSnow() {
      SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
      if (selectionBuffer instanceof SelectionBuffer.AABB aabb) {
         smoothSnow(aabb);
      } else if (selectionBuffer instanceof SelectionBuffer.Set set) {
         smoothSnow(set);
      }
   }

   private static void smoothSnow(SelectionBuffer.AABB aabb) {
      class_1937 level = class_310.method_1551().field_1687;
      if (level != null) {
         int minX = aabb.min().method_10263();
         int minY = aabb.min().method_10264();
         int minZ = aabb.min().method_10260();
         int maxX = aabb.max().method_10263();
         int maxY = aabb.max().method_10264();
         int maxZ = aabb.max().method_10260();
         class_2339 mutableBlockPos = new class_2339();
         Position2dToIntMap heightmap = new Position2dToIntMap(Integer.MIN_VALUE);
         ChunkedBlockRegion blockRegion = new ChunkedBlockRegion();

         for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
               for (int z = minZ; z <= maxZ; z++) {
                  class_2680 blockState = level.method_8320(mutableBlockPos.method_10103(x, y, z));
                  if (blockState.method_26204() == class_2246.field_10477) {
                     blockRegion.addBlock(x, y, z, class_2246.field_10124.method_9564());
                     class_2680 below = level.method_8320(mutableBlockPos.method_10103(x, y - 1, z));
                     if (below.method_28498(class_2741.field_12512)) {
                        blockRegion.addBlock(x, y - 1, z, (class_2680)below.method_11657(class_2741.field_12512, false));
                     }
                  } else if (BlockHelper.hasCollision(blockState)) {
                     if (y == maxY) {
                        heightmap.put(x, z, Integer.MAX_VALUE);
                     } else {
                        heightmap.max(x, z, y);
                     }
                  }
               }
            }
         }

         doSmoothSnow(heightmap, minX, maxX, minZ, maxZ, blockRegion);
      }
   }

   private static void smoothSnow(SelectionBuffer.Set set) {
      class_1937 level = class_310.method_1551().field_1687;
      if (level != null) {
         class_2339 mutableBlockPos = new class_2339();
         Position2dToIntMap heightmap = new Position2dToIntMap(Integer.MIN_VALUE);
         ChunkedBlockRegion blockRegion = new ChunkedBlockRegion();
         set.forEach((xx, y, zx) -> {
            class_2680 blockState = level.method_8320(mutableBlockPos.method_10103(xx, y, zx));
            if (blockState.method_26204() == class_2246.field_10477) {
               blockRegion.addBlock(xx, y, zx, class_2246.field_10124.method_9564());
               class_2680 below = level.method_8320(mutableBlockPos.method_10103(xx, y - 1, zx));
               if (below.method_28498(class_2741.field_12512)) {
                  blockRegion.addBlock(xx, y - 1, zx, (class_2680)below.method_11657(class_2741.field_12512, false));
               }

               if (BlockHelper.hasCollision(below) && below.method_26204() != class_2246.field_10477) {
                  heightmap.max(xx, zx, y - 1);
               }
            } else if (BlockHelper.hasCollision(blockState)) {
               heightmap.max(xx, zx, y);
            } else {
               class_2680 below = level.method_8320(mutableBlockPos.method_10103(xx, y - 1, zx));
               if (BlockHelper.hasCollision(below) && below.method_26204() != class_2246.field_10477) {
                  heightmap.max(xx, zx, y - 1);
               }
            }
         });
         int minX = Integer.MAX_VALUE;
         int minZ = Integer.MAX_VALUE;
         int maxX = Integer.MIN_VALUE;
         int maxZ = Integer.MIN_VALUE;
         ObjectIterator var9 = heightmap.unsafeGetMap().long2ObjectEntrySet().iterator();

         while (var9.hasNext()) {
            Entry<int[]> entry = (Entry<int[]>)var9.next();
            int cx = class_1923.method_8325(entry.getLongKey()) * 16;
            int cz = class_1923.method_8332(entry.getLongKey()) * 16;
            int index = 0;

            for (int z = 0; z < 16; z++) {
               for (int x = 0; x < 16; x++) {
                  int v = ((int[])entry.getValue())[index];
                  if (v != Integer.MIN_VALUE) {
                     if (!set.contains(cx + x, v + 1, cz + z)) {
                        ((int[])entry.getValue())[index] = Integer.MAX_VALUE;
                     } else {
                        if (cx + x < minX) {
                           minX = cx + x;
                        }

                        if (cz + z < minZ) {
                           minZ = cz + z;
                        }

                        if (cx + x > maxX) {
                           maxX = cx + x;
                        }

                        if (cz + z > maxZ) {
                           maxZ = cz + z;
                        }
                     }
                  }

                  index++;
               }
            }
         }

         if (maxX >= minX && maxZ >= minZ) {
            doSmoothSnow(heightmap, minX, maxX, minZ, maxZ, blockRegion);
         }
      }
   }

   private static void doSmoothSnow(Position2dToIntMap heightmap, int minX, int maxX, int minZ, int maxZ, ChunkedBlockRegion blockRegion) {
      class_2339 mutableBlockPos = new class_2339();
      class_1937 level = class_310.method_1551().field_1687;
      int sizeX = maxX - minX + 1;
      int sizeZ = maxZ - minZ + 1;
      int[] distancesUpper = new int[(sizeX + 2) * (sizeZ + 2)];
      Arrays.fill(distancesUpper, Integer.MAX_VALUE);
      int[] distancesLower = new int[(sizeX + 2) * (sizeZ + 2)];
      Arrays.fill(distancesLower, Integer.MAX_VALUE);
      int xIndexOffset = sizeZ + 2;
      int zIndexOffset = 1;

      for (int x = 0; x < sizeX; x++) {
         for (int z = 0; z < sizeZ; z++) {
            int index = (x + 1) * xIndexOffset + (z + 1) * zIndexOffset;
            int height = heightmap.get(minX + x, minZ + z);
            int heightNeighborPX = heightmap.get(minX + x + 1, minZ + z);
            int heightNeighborPZ = heightmap.get(minX + x, minZ + z + 1);
            int heightNeighborNX = heightmap.get(minX + x - 1, minZ + z);
            int heightNeighborNZ = heightmap.get(minX + x, minZ + z - 1);
            int minNeighborHeight = Math.min(heightNeighborPX, Math.min(heightNeighborPZ, Math.min(heightNeighborNX, heightNeighborNZ)));
            boolean hasUpperNeighbor = false;
            if (heightNeighborPX > height && BlockHelper.hasCollision(level.method_8320(mutableBlockPos.method_10103(minX + x + 1, height + 1, minZ + z)))) {
               hasUpperNeighbor = true;
            } else if (heightNeighborPZ > height
               && BlockHelper.hasCollision(level.method_8320(mutableBlockPos.method_10103(minX + x, height + 1, minZ + z + 1)))) {
               hasUpperNeighbor = true;
            } else if (heightNeighborNX > height
               && BlockHelper.hasCollision(level.method_8320(mutableBlockPos.method_10103(minX + x - 1, height + 1, minZ + z)))) {
               hasUpperNeighbor = true;
            } else if (heightNeighborNZ > height
               && BlockHelper.hasCollision(level.method_8320(mutableBlockPos.method_10103(minX + x, height + 1, minZ + z - 1)))) {
               hasUpperNeighbor = true;
            }

            if (hasUpperNeighbor) {
               distancesUpper[index] = 1;
            } else {
               int least = Integer.MAX_VALUE;
               if (heightNeighborNX == height) {
                  int neighbor = distancesUpper[index - xIndexOffset];
                  if (neighbor != Integer.MAX_VALUE && neighbor + 1 < least) {
                     least = neighbor + 1;
                  }
               }

               if (heightNeighborNZ == height) {
                  int neighbor = distancesUpper[index - zIndexOffset];
                  if (neighbor != Integer.MAX_VALUE && neighbor + 1 < least) {
                     least = neighbor + 1;
                  }
               }

               distancesUpper[index] = least;
            }

            if (minNeighborHeight < height) {
               distancesLower[index] = 1;
            } else {
               int least = Integer.MAX_VALUE;
               if (heightNeighborNX == height) {
                  int neighbor = distancesLower[index - xIndexOffset];
                  if (neighbor != Integer.MAX_VALUE && neighbor + 1 < least) {
                     least = neighbor + 1;
                  }
               }

               if (heightNeighborNZ == height) {
                  int neighbor = distancesLower[index - zIndexOffset];
                  if (neighbor != Integer.MAX_VALUE && neighbor + 1 < least) {
                     least = neighbor + 1;
                  }
               }

               distancesLower[index] = least;
            }
         }
      }

      for (int x = sizeX - 1; x >= 0; x--) {
         for (int z = sizeZ - 1; z >= 0; z--) {
            int index = (x + 1) * xIndexOffset + (z + 1) * zIndexOffset;
            int height = heightmap.get(minX + x, minZ + z);
            int heightNeighborPX = heightmap.get(minX + x + 1, minZ + z);
            int heightNeighborPZ = heightmap.get(minX + x, minZ + z + 1);
            int least = distancesUpper[index];
            if (heightNeighborPX == height) {
               int neighborX = distancesUpper[index + xIndexOffset];
               if (neighborX != Integer.MAX_VALUE && neighborX + 1 < least) {
                  least = neighborX + 1;
               }
            }

            if (heightNeighborPZ == height) {
               int neighborZ = distancesUpper[index + zIndexOffset];
               if (neighborZ != Integer.MAX_VALUE && neighborZ + 1 < least) {
                  least = neighborZ + 1;
               }
            }

            distancesUpper[index] = least;
            least = distancesLower[index];
            if (heightNeighborPX == height) {
               int neighborX = distancesLower[index + xIndexOffset];
               if (neighborX != Integer.MAX_VALUE && neighborX + 1 < least) {
                  least = neighborX + 1;
               }
            }

            if (heightNeighborPZ == height) {
               int neighborZ = distancesLower[index + zIndexOffset];
               if (neighborZ != Integer.MAX_VALUE && neighborZ + 1 < least) {
                  least = neighborZ + 1;
               }
            }

            distancesLower[index] = least;
         }
      }

      for (int x = 0; x < sizeX; x++) {
         for (int z = 0; z < sizeZ; z++) {
            int index = (x + 1) * xIndexOffset + (z + 1) * zIndexOffset;
            int height = heightmap.get(minX + x, minZ + z);
            int heightNeighborNX = heightmap.get(minX + x - 1, minZ + z);
            int heightNeighborNZ = heightmap.get(minX + x, minZ + z - 1);
            int least = distancesUpper[index];
            if (heightNeighborNX == height) {
               int neighborX = distancesUpper[index - xIndexOffset];
               if (neighborX != Integer.MAX_VALUE && neighborX + 1 < least) {
                  least = neighborX + 1;
               }
            }

            if (heightNeighborNZ == height) {
               int neighborZ = distancesUpper[index - zIndexOffset];
               if (neighborZ != Integer.MAX_VALUE && neighborZ + 1 < least) {
                  least = neighborZ + 1;
               }
            }

            distancesUpper[index] = least;
            least = distancesLower[index];
            if (heightNeighborNX == height) {
               int neighborX = distancesLower[index - xIndexOffset];
               if (neighborX != Integer.MAX_VALUE && neighborX + 1 < least) {
                  least = neighborX + 1;
               }
            }

            if (heightNeighborNZ == height) {
               int neighborZ = distancesLower[index - zIndexOffset];
               if (neighborZ != Integer.MAX_VALUE && neighborZ + 1 < least) {
                  least = neighborZ + 1;
               }
            }

            distancesLower[index] = least;
         }
      }

      for (int x = sizeX - 1; x >= 0; x--) {
         for (int z = sizeZ - 1; z >= 0; z--) {
            int index = (x + 1) * xIndexOffset + (z + 1) * zIndexOffset;
            int height = heightmap.get(minX + x, minZ + z);
            int heightNeighborPX = heightmap.get(minX + x + 1, minZ + z);
            int heightNeighborPZ = heightmap.get(minX + x, minZ + z + 1);
            int least = distancesUpper[index];
            if (heightNeighborPX == height) {
               int neighborX = distancesUpper[index + xIndexOffset];
               if (neighborX != Integer.MAX_VALUE && neighborX + 1 < least) {
                  least = neighborX + 1;
               }
            }

            if (heightNeighborPZ == height) {
               int neighborZ = distancesUpper[index + zIndexOffset];
               if (neighborZ != Integer.MAX_VALUE && neighborZ + 1 < least) {
                  least = neighborZ + 1;
               }
            }

            distancesUpper[index] = least;
            least = distancesLower[index];
            if (heightNeighborPX == height) {
               int neighborX = distancesLower[index + xIndexOffset];
               if (neighborX != Integer.MAX_VALUE && neighborX + 1 < least) {
                  least = neighborX + 1;
               }
            }

            if (heightNeighborPZ == height) {
               int neighborZ = distancesLower[index + zIndexOffset];
               if (neighborZ != Integer.MAX_VALUE && neighborZ + 1 < least) {
                  least = neighborZ + 1;
               }
            }

            distancesLower[index] = least;
         }
      }

      int[][] distanceLookup = new int[][]{
         {4}, {2, 6}, {1, 3, 6}, {1, 3, 5, 7}, {1, 3, 4, 5, 7}, {1, 2, 4, 5, 6, 7}, {1, 2, 3, 4, 5, 6, 7}, {1, 2, 3, 4, 4, 5, 6, 7}
      };
      Position2dToIntMap snowHeight = new Position2dToIntMap(Integer.MIN_VALUE);

      for (int x = minX; x <= maxX; x++) {
         for (int z = minZ; z <= maxZ; z++) {
            int y = heightmap.get(x, z);
            if (y != Integer.MIN_VALUE && y != Integer.MAX_VALUE) {
               y++;
               int index = (x - minX + 1) * xIndexOffset + (z - minZ + 1) * zIndexOffset;
               int upperDistance = distancesUpper[index];
               int lowerDistance = distancesLower[index];
               if (upperDistance == Integer.MAX_VALUE) {
                  if (lowerDistance != Integer.MAX_VALUE) {
                     snowHeight.put(x, z, Math.min(8, lowerDistance));
                  }
               } else if (lowerDistance == Integer.MAX_VALUE) {
                  snowHeight.put(x, z, 9 - Math.min(8, upperDistance));
               } else {
                  float layers1;
                  if (lowerDistance + upperDistance >= 8) {
                     layers1 = (float)(lowerDistance - 1) / (lowerDistance + upperDistance - 2) * 7.0F + 1.0F;
                  } else {
                     layers1 = distanceLookup[lowerDistance + upperDistance - 2][lowerDistance - 1];
                  }

                  int layers = Math.round(layers1);
                  if (layers < 1) {
                     layers = 1;
                  }

                  if (layers > 8) {
                     layers = 8;
                  }

                  snowHeight.put(x, z, layers);
               }
            }
         }
      }

      for (int x = minX; x <= maxX; x++) {
         int minHalfZ = Integer.MIN_VALUE;
         int minHalfZPosY = Integer.MIN_VALUE;
         int leftSnowHeight = 0;
         int leftY = Integer.MIN_VALUE;
         int currLeftSnowHeight = 0;
         int currLeftY = Integer.MIN_VALUE;

         for (int z = minZ; z <= maxZ; z++) {
            int y = heightmap.get(x, z);
            if (y != Integer.MIN_VALUE && y != Integer.MAX_VALUE) {
               if (minHalfZ != Integer.MIN_VALUE && minHalfZPosY != ++y) {
                  int adjustment = 0;
                  if (currLeftY < minHalfZPosY && y < minHalfZPosY) {
                     adjustment = 1;
                  } else if (currLeftY > minHalfZPosY && y > minHalfZPosY) {
                     adjustment = -1;
                  }

                  for (int z2 = minHalfZ; z2 < z; z2++) {
                     int leftOffset = currLeftY == minHalfZPosY ? 1 : 0;
                     float amount = (float)(z2 - minHalfZ + leftOffset) / (z - 1 - minHalfZ + leftOffset);
                     int layers;
                     if (amount < 0.5) {
                        amount *= 2.0F;
                        if (currLeftY < minHalfZPosY) {
                           layers = Math.round(4.0F * amount + 2.0F * (1.0F - amount));
                        } else if (currLeftY > minHalfZPosY) {
                           layers = Math.round(4.0F * amount + 6.0F * (1.0F - amount));
                        } else {
                           layers = Math.round(4.0F * amount + currLeftSnowHeight * (1.0F - amount));
                        }
                     } else if (amount > 0.5) {
                        amount = 2.0F - amount * 2.0F;
                        if (y < minHalfZPosY) {
                           layers = Math.round(4.0F * amount + 2.0F * (1.0F - amount));
                        } else {
                           layers = Math.round(4.0F * amount + 6.0F * (1.0F - amount));
                        }
                     } else {
                        layers = 4;
                     }

                     snowHeight.put(x, z2, layers + adjustment);
                  }

                  minHalfZ = Integer.MIN_VALUE;
               }

               int index = (x - minX + 1) * xIndexOffset + (z - minZ + 1) * zIndexOffset;
               int upperDistance = distancesUpper[index];
               int lowerDistance = distancesLower[index];
               int minusX = heightmap.get(x - 1, z) + 1;
               int plusX = heightmap.get(x + 1, z) + 1;
               if (upperDistance + lowerDistance <= 2 && minusX != y && plusX != y && minusX < y != plusX < y) {
                  if (minHalfZ == Integer.MIN_VALUE) {
                     minHalfZ = z;
                     minHalfZPosY = y;
                     currLeftSnowHeight = leftSnowHeight;
                     currLeftY = leftY;
                  }
               } else if (minHalfZ != Integer.MIN_VALUE) {
                  int currRightSnowHeight = snowHeight.get(x, z);

                  for (int z2 = minHalfZ; z2 < z; z2++) {
                     int leftOffset = currLeftY == minHalfZPosY ? 1 : 0;
                     float amount = (float)(z2 - minHalfZ + leftOffset) / (z - 1 - minHalfZ + leftOffset + 1);
                     int layers;
                     if (amount < 0.5) {
                        amount *= 2.0F;
                        if (currLeftY < minHalfZPosY) {
                           layers = Math.round(4.0F * amount + 2.0F * (1.0F - amount));
                        } else if (currLeftY > minHalfZPosY) {
                           layers = Math.round(4.0F * amount + 6.0F * (1.0F - amount));
                        } else {
                           layers = Math.round(4.0F * amount + currLeftSnowHeight * (1.0F - amount));
                        }
                     } else if (amount > 0.5) {
                        amount = 2.0F - amount * 2.0F;
                        layers = Math.round(4.0F * amount + currRightSnowHeight * (1.0F - amount));
                     } else {
                        layers = 4;
                     }

                     snowHeight.put(x, z2, layers);
                  }

                  minHalfZ = Integer.MIN_VALUE;
               }

               leftSnowHeight = snowHeight.get(x, z);
               leftY = y;
            }
         }
      }

      for (int z = minZ; z <= maxZ; z++) {
         int minHalfX = Integer.MIN_VALUE;
         int minHalfXPosY = Integer.MIN_VALUE;
         int leftSnowHeight = 0;
         int leftY = Integer.MIN_VALUE;
         int currLeftSnowHeight = 0;
         int currLeftY = Integer.MIN_VALUE;

         for (int x = minX; x <= maxX; x++) {
            int y = heightmap.get(x, z);
            if (y != Integer.MIN_VALUE && y != Integer.MAX_VALUE) {
               if (minHalfX != Integer.MIN_VALUE && minHalfXPosY != ++y) {
                  int adjustment = 0;
                  if (currLeftY < minHalfXPosY && y < minHalfXPosY) {
                     adjustment = 1;
                  } else if (currLeftY > minHalfXPosY && y > minHalfXPosY) {
                     adjustment = -1;
                  }

                  if (x - minHalfX >= 2) {
                     for (int x2 = minHalfX; x2 < x; x2++) {
                        int leftOffset = currLeftY == minHalfXPosY ? 1 : 0;
                        float amount = (float)(x2 - minHalfX + leftOffset) / (x - 1 - minHalfX + leftOffset);
                        int layers;
                        if (amount < 0.5) {
                           amount *= 2.0F;
                           if (currLeftY < minHalfXPosY) {
                              layers = Math.round(4.0F * amount + 2.0F * (1.0F - amount));
                           } else if (currLeftY > minHalfXPosY) {
                              layers = Math.round(4.0F * amount + 6.0F * (1.0F - amount));
                           } else {
                              layers = Math.round(4.0F * amount + currLeftSnowHeight * (1.0F - amount));
                           }
                        } else if (amount > 0.5) {
                           amount = 2.0F - amount * 2.0F;
                           if (y < minHalfXPosY) {
                              layers = Math.round(4.0F * amount + 2.0F * (1.0F - amount));
                           } else {
                              layers = Math.round(4.0F * amount + 6.0F * (1.0F - amount));
                           }
                        } else {
                           layers = 4;
                        }

                        snowHeight.put(x2, z, layers + adjustment);
                     }
                  }

                  minHalfX = Integer.MIN_VALUE;
               }

               int index = (x - minX + 1) * xIndexOffset + (z - minZ + 1) * zIndexOffset;
               int upperDistance = distancesUpper[index];
               int lowerDistance = distancesLower[index];
               int minusZ = heightmap.get(x, z - 1) + 1;
               int plusZ = heightmap.get(x, z + 1) + 1;
               if (upperDistance + lowerDistance <= 2 && minusZ != y && plusZ != y && minusZ < y != plusZ < y) {
                  if (minHalfX == Integer.MIN_VALUE) {
                     minHalfX = x;
                     minHalfXPosY = y;
                     currLeftSnowHeight = leftSnowHeight;
                     currLeftY = leftY;
                  }
               } else if (minHalfX != Integer.MIN_VALUE) {
                  if (x - minHalfX >= 2) {
                     int currRightSnowHeight = snowHeight.get(x, z);

                     for (int x2 = minHalfX; x2 < x; x2++) {
                        int leftOffset = currLeftY == minHalfXPosY ? 1 : 0;
                        float amount = (float)(x2 - minHalfX + leftOffset) / (x - 1 - minHalfX + leftOffset + 1);
                        int layers;
                        if (amount < 0.5) {
                           amount *= 2.0F;
                           if (currLeftY < minHalfXPosY) {
                              layers = Math.round(4.0F * amount + 2.0F * (1.0F - amount));
                           } else if (currLeftY > minHalfXPosY) {
                              layers = Math.round(4.0F * amount + 6.0F * (1.0F - amount));
                           } else {
                              layers = Math.round(4.0F * amount + currLeftSnowHeight * (1.0F - amount));
                           }
                        } else if (amount > 0.5) {
                           amount = 2.0F - amount * 2.0F;
                           layers = Math.round(4.0F * amount + currRightSnowHeight * (1.0F - amount));
                        } else {
                           layers = 4;
                        }

                        snowHeight.put(x2, z, layers);
                     }
                  }

                  minHalfX = Integer.MIN_VALUE;
               }

               leftSnowHeight = snowHeight.get(x, z);
               leftY = y;
            }
         }
      }

      for (int x = minX; x <= maxX; x++) {
         for (int z = minZ; z <= maxZ; z++) {
            int y = heightmap.get(x, z);
            if (y != Integer.MIN_VALUE && y != Integer.MAX_VALUE) {
               class_2680 replacingBlock = level.method_8320(mutableBlockPos.method_10103(x, ++y, z));
               if (replacingBlock.method_26215() || replacingBlock.method_26204() == class_2246.field_10477) {
                  int snowHeightValue = snowHeight.get(x, z);
                  if (snowHeightValue >= 1 && snowHeightValue <= 8) {
                     blockRegion.addBlock(x, y, z, (class_2680)class_2246.field_10477.method_9564().method_11657(class_2741.field_12536, snowHeightValue));
                     class_2680 below = level.method_8320(mutableBlockPos.method_10103(x, y - 1, z));
                     if (below.method_28498(class_2741.field_12512)) {
                        blockRegion.addBlock(x, y - 1, z, (class_2680)below.method_11657(class_2741.field_12512, true));
                     }
                  }
               }
            }
         }
      }

      String blockCountString = NumberFormat.getNumberInstance().format(blockRegion.count());
      RegionHelper.pushBlockRegionChange(blockRegion, "Smooth Snow (" + blockCountString + " blocks)");
   }
}
