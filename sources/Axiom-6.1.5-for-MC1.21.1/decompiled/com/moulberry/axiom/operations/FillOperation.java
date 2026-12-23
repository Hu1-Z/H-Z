package com.moulberry.axiom.operations;

import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.clipboard.SelectionBuffer;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.utils.IntWrapper;
import com.moulberry.axiom.utils.RegionHelper;
import com.moulberry.axiom.world_modification.BlockBuffer;
import java.text.NumberFormat;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;

public class FillOperation {
   public static int FILL_INSIDE = 1;
   public static int FILL_WALLS = 2;
   public static int FILL_CEILING = 4;
   public static int FILL_FLOOR = 8;
   public static int FILL_EXTERIOR = FILL_WALLS | FILL_CEILING | FILL_FLOOR;
   public static int FILL_ALL = FILL_INSIDE | FILL_EXTERIOR;

   public static void fill(class_2680 blockState) {
      fill(blockState, FILL_ALL);
   }

   public static void fill(class_2680 blockState, int fillFlags) {
      SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
      if (selectionBuffer instanceof SelectionBuffer.AABB aabb) {
         fillAABB(aabb, blockState, fillFlags);
      } else if (selectionBuffer instanceof SelectionBuffer.Set set) {
         fillSet(set, blockState, fillFlags);
      }
   }

   private static void fillAABB(SelectionBuffer.AABB aabb, class_2680 blockState, int fillFlags) {
      fillAABB(aabb.min(), aabb.max(), blockState, fillFlags, 0);
   }

   public static void fillAABB(class_2338 a, class_2338 b, class_2680 blockState, int fillFlags, int historyModifiers) {
      if ((fillFlags & FILL_ALL) != 0) {
         class_638 world = class_310.method_1551().field_1687;
         if (world != null) {
            BlockBuffer setOperation = new BlockBuffer();
            BlockBuffer previousBlocksForUndo = new BlockBuffer();
            int changeCount = 0;
            int minX = Math.min(a.method_10263(), b.method_10263());
            int minY = Math.min(a.method_10264(), b.method_10264());
            int minZ = Math.min(a.method_10260(), b.method_10260());
            int maxX = Math.max(a.method_10263(), b.method_10263());
            int maxY = Math.max(a.method_10264(), b.method_10264());
            int maxZ = Math.max(a.method_10260(), b.method_10260());
            class_2339 mutableBlockPos = new class_2339();
            if ((fillFlags & FILL_INSIDE) != 0) {
               if ((fillFlags & FILL_WALLS) == 0) {
                  minX++;
                  minZ++;
                  maxX--;
                  maxZ--;
               }

               if ((fillFlags & FILL_CEILING) == 0) {
                  maxY--;
               }

               if ((fillFlags & FILL_FLOOR) == 0) {
                  minY++;
               }

               for (int x = minX; x <= maxX; x++) {
                  for (int y = minY; y <= maxY; y++) {
                     for (int z = minZ; z <= maxZ; z++) {
                        class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, z));
                        if (block.method_26204() != class_2246.field_10243 && block != blockState) {
                           setOperation.set(x, y, z, blockState);
                           previousBlocksForUndo.set(x, y, z, block);
                           changeCount++;
                        }
                     }
                  }
               }
            } else {
               if ((fillFlags & FILL_WALLS) != 0) {
                  for (int y = minY; y <= maxY; y++) {
                     for (int x = minX; x <= maxX; x++) {
                        class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, minZ));
                        if (block.method_26204() != class_2246.field_10243) {
                           if (block != blockState) {
                              setOperation.set(x, y, minZ, blockState);
                              previousBlocksForUndo.set(x, y, minZ, block);
                              changeCount++;
                           }

                           block = world.method_8320(mutableBlockPos.method_10103(x, y, maxZ));
                           if (block.method_26204() != class_2246.field_10243 && block != blockState) {
                              setOperation.set(x, y, maxZ, blockState);
                              previousBlocksForUndo.set(x, y, maxZ, block);
                              changeCount++;
                           }
                        }
                     }

                     for (int z = minZ + 1; z <= maxZ - 1; z++) {
                        class_2680 block = world.method_8320(mutableBlockPos.method_10103(minX, y, z));
                        if (block.method_26204() != class_2246.field_10243) {
                           if (block != blockState) {
                              setOperation.set(minX, y, z, blockState);
                              previousBlocksForUndo.set(minX, y, z, block);
                              changeCount++;
                           }

                           block = world.method_8320(mutableBlockPos.method_10103(maxX, y, z));
                           if (block.method_26204() != class_2246.field_10243 && block != blockState) {
                              setOperation.set(maxX, y, z, blockState);
                              previousBlocksForUndo.set(maxX, y, z, block);
                              changeCount++;
                           }
                        }
                     }
                  }

                  minX++;
                  minZ++;
                  maxX--;
                  maxZ--;
               }

               boolean ceiling = (fillFlags & FILL_CEILING) != 0;
               boolean floor = (fillFlags & FILL_FLOOR) != 0;
               if (floor && ceiling) {
                  for (int x = minX; x <= maxX; x++) {
                     for (int z = minZ; z <= maxZ; z++) {
                        class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, minY, z));
                        if (block.method_26204() != class_2246.field_10243) {
                           if (block != blockState) {
                              setOperation.set(x, minY, z, blockState);
                              previousBlocksForUndo.set(x, minY, z, block);
                              changeCount++;
                           }

                           block = world.method_8320(mutableBlockPos.method_10103(x, maxY, z));
                           if (block.method_26204() != class_2246.field_10243 && block != blockState) {
                              setOperation.set(x, maxY, z, blockState);
                              previousBlocksForUndo.set(x, maxY, z, block);
                              changeCount++;
                           }
                        }
                     }
                  }
               } else if (floor) {
                  for (int x = minX; x <= maxX; x++) {
                     for (int z = minZ; z <= maxZ; z++) {
                        class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, minY, z));
                        if (block.method_26204() != class_2246.field_10243 && block != blockState) {
                           setOperation.set(x, minY, z, blockState);
                           previousBlocksForUndo.set(x, minY, z, block);
                           changeCount++;
                        }
                     }
                  }
               } else if (ceiling) {
                  for (int x = minX; x <= maxX; x++) {
                     for (int z = minZ; z <= maxZ; z++) {
                        class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, maxY, z));
                        if (block.method_26204() != class_2246.field_10243 && block != blockState) {
                           setOperation.set(x, maxY, z, blockState);
                           previousBlocksForUndo.set(x, maxY, z, block);
                           changeCount++;
                        }
                     }
                  }
               }
            }

            if (changeCount != 0) {
               class_2338 center = new class_2338((minX + maxX) / 2, (minY + maxY) / 2, (minZ + maxZ) / 2);
               String countString = NumberFormat.getInstance().format(changeCount);
               String blockName = AxiomI18n.get(blockState.method_26204().method_9539());
               String historyDescription = AxiomI18n.get("axiom.history_description.set_n_blocks_to", countString, blockName);
               RegionHelper.pushBlockBufferChange(setOperation, center, historyDescription, historyModifiers, null);
            }
         }
      }
   }

   private static void fillSet(SelectionBuffer.Set set, class_2680 blockState, int fillFlags) {
      fillSet(set.selectionRegion.unsafeGetPositionSet(), set.center(), blockState, fillFlags, 0);
   }

   public static void fillSet(PositionSet set, class_2338 center, class_2680 blockState, int fillFlags, int historyModifiers) {
      if ((fillFlags & FILL_ALL) != 0) {
         class_638 world = class_310.method_1551().field_1687;
         if (world != null) {
            BlockBuffer setOperation = new BlockBuffer();
            BlockBuffer previousBlocksForUndo = new BlockBuffer();
            IntWrapper changeCount = new IntWrapper();
            class_2339 mutableBlockPos = new class_2339();
            if ((fillFlags & FILL_ALL) == FILL_ALL) {
               set.forEach((x, y, z) -> {
                  class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, z));
                  if (block.method_26204() != class_2246.field_10243) {
                     if (block != blockState) {
                        setOperation.set(x, y, z, blockState);
                        previousBlocksForUndo.set(x, y, z, block);
                        changeCount.value++;
                     }
                  }
               });
            } else if ((fillFlags & FILL_INSIDE) != 0) {
               boolean ceiling = (fillFlags & FILL_CEILING) != 0;
               boolean floor = (fillFlags & FILL_FLOOR) != 0;
               boolean walls = (fillFlags & FILL_WALLS) != 0;
               if (!ceiling && !floor && !walls) {
                  set.forEach((x, y, z) -> {
                     if (set.contains(x, y + 1, z)) {
                        if (set.contains(x, y - 1, z)) {
                           if (set.contains(x + 1, y, z)) {
                              if (set.contains(x - 1, y, z)) {
                                 if (set.contains(x, y, z + 1)) {
                                    if (set.contains(x, y, z - 1)) {
                                       class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, z));
                                       if (block.method_26204() != class_2246.field_10243) {
                                          if (block != blockState) {
                                             setOperation.set(x, y, z, blockState);
                                             previousBlocksForUndo.set(x, y, z, block);
                                             changeCount.value++;
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  });
               } else {
                  set.forEach((x, y, z) -> {
                     if (ceiling || set.contains(x, y + 1, z)) {
                        if (floor || set.contains(x, y - 1, z)) {
                           if (!walls) {
                              if (!set.contains(x + 1, y, z)) {
                                 return;
                              }

                              if (!set.contains(x - 1, y, z)) {
                                 return;
                              }

                              if (!set.contains(x, y, z + 1)) {
                                 return;
                              }

                              if (!set.contains(x, y, z - 1)) {
                                 return;
                              }
                           }

                           class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, z));
                           if (block.method_26204() != class_2246.field_10243) {
                              if (block != blockState) {
                                 setOperation.set(x, y, z, blockState);
                                 previousBlocksForUndo.set(x, y, z, block);
                                 changeCount.value++;
                              }
                           }
                        }
                     }
                  });
               }
            } else {
               boolean ceiling = (fillFlags & FILL_CEILING) != 0;
               boolean floor = (fillFlags & FILL_FLOOR) != 0;
               boolean walls = (fillFlags & FILL_WALLS) != 0;
               if (ceiling && !floor && !walls) {
                  set.forEach((x, y, z) -> {
                     if (!set.contains(x, y + 1, z)) {
                        class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, z));
                        if (block.method_26204() != class_2246.field_10243) {
                           if (block != blockState) {
                              setOperation.set(x, y, z, blockState);
                              previousBlocksForUndo.set(x, y, z, block);
                              changeCount.value++;
                           }
                        }
                     }
                  });
               } else if (!ceiling && floor && !walls) {
                  set.forEach((x, y, z) -> {
                     if (!set.contains(x, y - 1, z)) {
                        class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, z));
                        if (block.method_26204() != class_2246.field_10243) {
                           if (block != blockState) {
                              setOperation.set(x, y, z, blockState);
                              previousBlocksForUndo.set(x, y, z, block);
                              changeCount.value++;
                           }
                        }
                     }
                  });
               } else if (!ceiling && !floor && walls) {
                  set.forEach((x, y, z) -> {
                     if (!set.contains(x + 1, y, z) || !set.contains(x - 1, y, z) || !set.contains(x, y, z + 1) || !set.contains(x, y, z - 1)) {
                        class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, z));
                        if (block.method_26204() != class_2246.field_10243) {
                           if (block != blockState) {
                              setOperation.set(x, y, z, blockState);
                              previousBlocksForUndo.set(x, y, z, block);
                              changeCount.value++;
                           }
                        }
                     }
                  });
               } else {
                  set.forEach(
                     (x, y, z) -> {
                        if (ceiling && !set.contains(x, y + 1, z)
                           || floor && !set.contains(x, y - 1, z)
                           || walls && (!set.contains(x + 1, y, z) || !set.contains(x - 1, y, z) || !set.contains(x, y, z + 1) || !set.contains(x, y, z - 1))) {
                           class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, z));
                           if (block.method_26204() == class_2246.field_10243) {
                              return;
                           }

                           if (block != blockState) {
                              setOperation.set(x, y, z, blockState);
                              previousBlocksForUndo.set(x, y, z, block);
                              changeCount.value++;
                           }
                        }
                     }
                  );
               }
            }

            if (changeCount.value != 0) {
               String countString = NumberFormat.getInstance().format(changeCount.value);
               String blockName = AxiomI18n.get(blockState.method_26204().method_9539());
               String historyDescription = AxiomI18n.get("axiom.history_description.set_n_blocks_to", countString, blockName);
               RegionHelper.pushBlockBufferChange(setOperation, center, historyDescription, historyModifiers, null);
            }
         }
      }
   }
}
