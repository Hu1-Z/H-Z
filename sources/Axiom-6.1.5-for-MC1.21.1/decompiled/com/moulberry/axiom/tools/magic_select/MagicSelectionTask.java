package com.moulberry.axiom.tools.magic_select;

import com.moulberry.axiom.AsyncChunkProvider;
import com.moulberry.axiom.block_maps.FamilyMap;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.utils.BlockHelper;
import com.moulberry.axiom.utils.IntWrapper;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;

public class MagicSelectionTask {
   public static int PROPAGATION_FLAG_UP = 1;
   public static int PROPAGATION_FLAG_DOWN = 2;
   public static int PROPAGATION_FLAG_HORIZONTAL = 4;
   public static int PROPAGATION_FLAG_CORNERS = 8;
   protected final PositionSet alreadyChecked = new PositionSet();
   protected final LongArrayFIFOQueue toCheck = new LongArrayFIFOQueue();
   public PositionSet positionSet;
   protected AsyncChunkProvider chunkProvider;
   private final int compareMode;
   private class_2248 originalBlock;
   protected class_2680 originalBlockState;
   private FamilyMap.AxiomBlockFamily originalBlockFamily;
   protected MaskContext maskContext;
   protected MaskElement maskElement;
   protected int propagationFlags = 0;
   public final IntWrapper fillCount = new IntWrapper();
   protected int until = 0;

   public MagicSelectionTask(PositionSet positionSet, class_1937 world, class_2338 position, int compareMode, MaskElement maskElement, int propagationFlags) {
      this.originalBlockState = world.method_8320(position);
      this.originalBlock = this.originalBlockState.method_26204();
      this.originalBlockFamily = FamilyMap.getFamilyFor(this.originalBlockState.method_26204());
      this.chunkProvider = new AsyncChunkProvider(world);
      this.positionSet = positionSet;
      this.compareMode = compareMode;
      this.propagationFlags = propagationFlags;
      if (this.compareMode != 2 || BlockHelper.hasCollision(this.originalBlockState)) {
         this.maskContext = new MaskContext(this.chunkProvider);
         this.maskElement = maskElement;
         this.maskContext.setPosition(position.method_10263(), position.method_10264(), position.method_10260());
         if (this.maskElement.test(this.maskContext)) {
            this.positionSet.add(position.method_10263(), position.method_10264(), position.method_10260());
            this.fillCount.value++;
            this.toCheck.enqueue(class_2338.method_10064(position.method_10263(), position.method_10264(), position.method_10260()));
            this.alreadyChecked.add(position.method_10263(), position.method_10264(), position.method_10260());
         }
      }
   }

   protected boolean matches(class_2680 blockState) {
      return switch (this.compareMode) {
         case 1 -> blockState == this.originalBlockState;
         case 2 -> BlockHelper.hasCollision(blockState);
         case 3 -> blockState.method_26204() == this.originalBlock
            ? true
            : (this.originalBlockFamily != null ? FamilyMap.getFamilyFor(blockState.method_26204()) == this.originalBlockFamily : false);
         case 4 -> !blockState.method_26215();
         default -> blockState.method_26204() == this.originalBlock;
      };
   }

   public void fill(int until) {
      if (until < 0) {
         throw new IllegalArgumentException();
      }

      this.until = until;
      IntWrapper count = this.fillCount;
      LongArrayFIFOQueue toCheck = this.toCheck;
      boolean checkUp = (this.propagationFlags & PROPAGATION_FLAG_UP) != 0;
      boolean checkDown = (this.propagationFlags & PROPAGATION_FLAG_DOWN) != 0;
      if ((this.propagationFlags & PROPAGATION_FLAG_HORIZONTAL) == 0) {
         if (checkUp || checkDown) {
            while (!toCheck.isEmpty() && count.value < until) {
               long pos = toCheck.dequeueLong();
               int x = class_2338.method_10061(pos);
               int y = class_2338.method_10071(pos);
               int z = class_2338.method_10083(pos);
               if (checkDown) {
                  this.tryQueueCautious(x, y - 1, z);
               }

               if (checkUp) {
                  this.tryQueueCautious(x, y + 1, z);
               }
            }
         }
      } else {
         boolean checkCorner = (this.propagationFlags & PROPAGATION_FLAG_CORNERS) != 0;

         while (!toCheck.isEmpty() && count.value < until - 27) {
            long pos = toCheck.dequeueLong();
            int x = class_2338.method_10061(pos);
            int y = class_2338.method_10071(pos);
            int z = class_2338.method_10083(pos);
            boolean hasMinusX = this.tryQueueContains(x - 1, y, z);
            boolean hasPlusX = this.tryQueueContains(x + 1, y, z);
            boolean hasMinusZ = this.tryQueueContains(x, y, z - 1);
            boolean hasPlusZ = this.tryQueueContains(x, y, z + 1);
            boolean hasMinusY = checkDown ? this.tryQueueContains(x, y - 1, z) : true;
            boolean hasPlusY = checkUp ? this.tryQueueContains(x, y + 1, z) : true;
            if (checkCorner && (!hasMinusX || !hasPlusX || !hasMinusZ || !hasPlusZ || !hasMinusY || !hasPlusY)) {
               if (!hasMinusX) {
                  if (!hasMinusZ && !this.tryQueueContains(x - 1, y, z - 1)) {
                     if (!hasMinusY) {
                        this.tryQueue(x - 1, y - 1, z - 1);
                     }

                     if (!hasPlusY) {
                        this.tryQueue(x - 1, y + 1, z - 1);
                     }
                  }

                  if (!hasPlusZ && !this.tryQueueContains(x - 1, y, z + 1)) {
                     if (!hasMinusY) {
                        this.tryQueue(x - 1, y - 1, z + 1);
                     }

                     if (!hasPlusY) {
                        this.tryQueue(x - 1, y + 1, z + 1);
                     }
                  }

                  if (!hasMinusY) {
                     this.tryQueue(x - 1, y - 1, z);
                  }

                  if (!hasPlusY) {
                     this.tryQueue(x - 1, y + 1, z);
                  }
               }

               if (!hasPlusX) {
                  if (!hasMinusZ && !this.tryQueueContains(x + 1, y, z - 1)) {
                     if (!hasMinusY) {
                        this.tryQueue(x + 1, y - 1, z - 1);
                     }

                     if (!hasPlusY) {
                        this.tryQueue(x + 1, y + 1, z - 1);
                     }
                  }

                  if (!hasPlusZ && !this.tryQueueContains(x + 1, y, z + 1)) {
                     if (!hasMinusY) {
                        this.tryQueue(x + 1, y - 1, z + 1);
                     }

                     if (!hasPlusY) {
                        this.tryQueue(x + 1, y + 1, z + 1);
                     }
                  }

                  if (!hasMinusY) {
                     this.tryQueue(x + 1, y - 1, z);
                  }

                  if (!hasPlusY) {
                     this.tryQueue(x + 1, y + 1, z);
                  }
               }

               if (!hasMinusZ) {
                  if (!hasMinusY) {
                     this.tryQueue(x, y - 1, z - 1);
                  }

                  if (!hasPlusY) {
                     this.tryQueue(x, y + 1, z - 1);
                  }
               }

               if (!hasPlusZ) {
                  if (!hasMinusY) {
                     this.tryQueue(x, y - 1, z + 1);
                  }

                  if (!hasPlusY) {
                     this.tryQueue(x, y + 1, z + 1);
                  }
               }
            }
         }

         while (!toCheck.isEmpty() && count.value < until) {
            long pos = toCheck.dequeueLong();
            int x = class_2338.method_10061(pos);
            int y = class_2338.method_10071(pos);
            int z = class_2338.method_10083(pos);
            this.tryQueueCautious(x - 1, y, z);
            this.tryQueueCautious(x + 1, y, z);
            this.tryQueueCautious(x, y, z - 1);
            this.tryQueueCautious(x, y, z + 1);
            if (checkDown) {
               this.tryQueueCautious(x, y - 1, z);
            }

            if (checkUp) {
               this.tryQueueCautious(x, y + 1, z);
            }

            if (checkCorner) {
               this.tryQueueCautious(x - 1, y, z - 1);
               this.tryQueueCautious(x - 1, y, z + 1);
               this.tryQueueCautious(x + 1, y, z - 1);
               this.tryQueueCautious(x + 1, y, z + 1);
               if (checkDown) {
                  this.tryQueueCautious(x - 1, y - 1, z);
                  this.tryQueueCautious(x + 1, y - 1, z);
               }

               if (checkUp) {
                  this.tryQueueCautious(x - 1, y + 1, z);
                  this.tryQueueCautious(x + 1, y + 1, z);
               }

               if (checkDown) {
                  this.tryQueueCautious(x, y - 1, z - 1);
                  this.tryQueueCautious(x, y - 1, z + 1);
               }

               if (checkUp) {
                  this.tryQueueCautious(x, y + 1, z - 1);
                  this.tryQueueCautious(x, y + 1, z + 1);
               }

               if (checkDown) {
                  this.tryQueueCautious(x - 1, y - 1, z - 1);
                  this.tryQueueCautious(x + 1, y - 1, z - 1);
                  this.tryQueueCautious(x - 1, y - 1, z + 1);
                  this.tryQueueCautious(x + 1, y - 1, z + 1);
               }

               if (checkUp) {
                  this.tryQueueCautious(x - 1, y + 1, z - 1);
                  this.tryQueueCautious(x + 1, y + 1, z - 1);
                  this.tryQueueCautious(x - 1, y + 1, z + 1);
                  this.tryQueueCautious(x + 1, y + 1, z + 1);
               }
            }
         }
      }
   }

   private void tryQueue(int x1, int y1, int z1) {
      if (this.alreadyChecked.add(x1, y1, z1)) {
         this.maskContext.setPosition(x1, y1, z1);
         if (this.matches(this.maskContext.getBlockState()) && this.maskElement.test(this.maskContext)) {
            this.toCheck.enqueue(class_2338.method_10064(x1, y1, z1));
            this.positionSet.add(x1, y1, z1);
            this.fillCount.value++;
         }
      }
   }

   private void tryQueueCautious(int x1, int y1, int z1) {
      if (this.fillCount.value < this.until) {
         this.tryQueue(x1, y1, z1);
      }
   }

   private boolean tryQueueContains(int x1, int y1, int z1) {
      if (this.alreadyChecked.add(x1, y1, z1)) {
         this.maskContext.setPosition(x1, y1, z1);
         if (this.matches(this.maskContext.getBlockState()) && this.maskElement.test(this.maskContext)) {
            this.toCheck.enqueue(class_2338.method_10064(x1, y1, z1));
            this.positionSet.add(x1, y1, z1);
            this.fillCount.value++;
            return true;
         } else {
            return false;
         }
      } else {
         return this.positionSet.contains(x1, y1, z1);
      }
   }
}
