package com.moulberry.axiom.tools.floodfill;

import com.moulberry.axiom.AsyncChunkProvider;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.mask.MaskManager;
import com.moulberry.axiom.tools.magic_select.MagicSelectionTask;
import com.moulberry.axiom.utils.BlockHelper;
import com.moulberry.axiom.utils.IntWrapper;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2680;

public class FloodfillTask {
   protected final PositionSet alreadyChecked = new PositionSet();
   protected final LongArrayFIFOQueue toCheck = new LongArrayFIFOQueue();
   protected final MaskElement maskElement;
   protected final MaskContext maskContext;
   public final PositionSet positionSet;
   private final int propagationFlags;
   public final IntWrapper fillCount = new IntWrapper();
   protected int until = 0;

   public FloodfillTask(PositionSet positionSet, class_1937 world, class_2338 position, int propagationFlags) {
      this.positionSet = positionSet;
      this.maskElement = MaskManager.getDestMask();
      this.maskContext = new MaskContext(new AsyncChunkProvider(world));
      this.propagationFlags = propagationFlags;
      this.tryQueue(position.method_10263(), position.method_10264(), position.method_10260());
   }

   public void fill(int until) {
      if (until < 0) {
         throw new IllegalArgumentException();
      }

      this.until = until;
      IntWrapper count = this.fillCount;
      LongArrayFIFOQueue toCheck = this.toCheck;
      boolean checkUp = (this.propagationFlags & MagicSelectionTask.PROPAGATION_FLAG_UP) != 0;
      boolean checkDown = (this.propagationFlags & MagicSelectionTask.PROPAGATION_FLAG_DOWN) != 0;
      boolean checkHorizontal = (this.propagationFlags & MagicSelectionTask.PROPAGATION_FLAG_HORIZONTAL) != 0;
      boolean checkCorners = (this.propagationFlags & MagicSelectionTask.PROPAGATION_FLAG_CORNERS) != 0;

      while (!toCheck.isEmpty() && count.value < until - 27) {
         long pos = toCheck.dequeueLong();
         int x = class_2338.method_10061(pos);
         int y = class_2338.method_10071(pos);
         int z = class_2338.method_10083(pos);
         if (checkDown) {
            this.tryQueue(x, y - 1, z);
         }

         if (checkUp) {
            this.tryQueue(x, y + 1, z);
         }

         if (checkHorizontal) {
            this.tryQueue(x - 1, y, z);
            this.tryQueue(x + 1, y, z);
            this.tryQueue(x, y, z - 1);
            this.tryQueue(x, y, z + 1);
            if (checkCorners) {
               this.tryQueue(x - 1, y, z - 1);
               this.tryQueue(x - 1, y, z + 1);
               this.tryQueue(x + 1, y, z - 1);
               this.tryQueue(x + 1, y, z + 1);
               if (checkDown) {
                  this.tryQueue(x - 1, y - 1, z);
                  this.tryQueue(x + 1, y - 1, z);
               }

               if (checkUp) {
                  this.tryQueue(x - 1, y + 1, z);
                  this.tryQueue(x + 1, y + 1, z);
               }

               if (checkDown) {
                  this.tryQueue(x, y - 1, z - 1);
                  this.tryQueue(x, y - 1, z + 1);
               }

               if (checkUp) {
                  this.tryQueue(x, y + 1, z - 1);
                  this.tryQueue(x, y + 1, z + 1);
               }

               if (checkDown) {
                  this.tryQueue(x - 1, y - 1, z - 1);
                  this.tryQueue(x + 1, y - 1, z - 1);
                  this.tryQueue(x - 1, y - 1, z + 1);
                  this.tryQueue(x + 1, y - 1, z + 1);
               }

               if (checkUp) {
                  this.tryQueue(x - 1, y + 1, z - 1);
                  this.tryQueue(x + 1, y + 1, z - 1);
                  this.tryQueue(x - 1, y + 1, z + 1);
                  this.tryQueue(x + 1, y + 1, z + 1);
               }
            }
         }
      }

      while (!toCheck.isEmpty() && count.value < until) {
         long pos = toCheck.dequeueLong();
         int x = class_2338.method_10061(pos);
         int y = class_2338.method_10071(pos);
         int z = class_2338.method_10083(pos);
         if (checkDown) {
            this.tryQueue(x, y - 1, z);
            if (count.value >= until) {
               break;
            }
         }

         if (checkUp) {
            this.tryQueue(x, y + 1, z);
            if (count.value >= until) {
               break;
            }
         }

         if (checkHorizontal) {
            this.tryQueue(x - 1, y, z);
            if (count.value >= until) {
               break;
            }

            this.tryQueue(x + 1, y, z);
            if (count.value >= until) {
               break;
            }

            this.tryQueue(x, y, z - 1);
            if (count.value >= until) {
               break;
            }

            this.tryQueue(x, y, z + 1);
            if (count.value >= until) {
               break;
            }

            if (checkCorners) {
               this.tryQueue(x - 1, y, z - 1);
               if (count.value >= until) {
                  break;
               }

               this.tryQueue(x - 1, y, z + 1);
               if (count.value >= until) {
                  break;
               }

               this.tryQueue(x + 1, y, z - 1);
               if (count.value >= until) {
                  break;
               }

               this.tryQueue(x + 1, y, z + 1);
               if (count.value >= until) {
                  break;
               }

               if (checkDown) {
                  this.tryQueue(x - 1, y - 1, z);
                  if (count.value >= until) {
                     break;
                  }

                  this.tryQueue(x + 1, y - 1, z);
                  if (count.value >= until) {
                     break;
                  }
               }

               if (checkUp) {
                  this.tryQueue(x - 1, y + 1, z);
                  if (count.value >= until) {
                     break;
                  }

                  this.tryQueue(x + 1, y + 1, z);
                  if (count.value >= until) {
                     break;
                  }
               }

               if (checkDown) {
                  this.tryQueue(x, y - 1, z - 1);
                  if (count.value >= until) {
                     break;
                  }

                  this.tryQueue(x, y - 1, z + 1);
                  if (count.value >= until) {
                     break;
                  }
               }

               if (checkUp) {
                  this.tryQueue(x, y + 1, z - 1);
                  if (count.value >= until) {
                     break;
                  }

                  this.tryQueue(x, y + 1, z + 1);
                  if (count.value >= until) {
                     break;
                  }
               }

               if (checkDown) {
                  this.tryQueue(x - 1, y - 1, z - 1);
                  if (count.value >= until) {
                     break;
                  }

                  this.tryQueue(x + 1, y - 1, z - 1);
                  if (count.value >= until) {
                     break;
                  }

                  this.tryQueue(x - 1, y - 1, z + 1);
                  if (count.value >= until) {
                     break;
                  }

                  this.tryQueue(x + 1, y - 1, z + 1);
                  if (count.value >= until) {
                     break;
                  }
               }

               if (checkUp) {
                  this.tryQueue(x - 1, y + 1, z - 1);
                  if (count.value >= until) {
                     break;
                  }

                  this.tryQueue(x + 1, y + 1, z - 1);
                  if (count.value >= until) {
                     break;
                  }

                  this.tryQueue(x - 1, y + 1, z + 1);
                  if (count.value >= until) {
                     break;
                  }

                  this.tryQueue(x + 1, y + 1, z + 1);
                  if (count.value >= until) {
                     break;
                  }
               }
            }
         }
      }
   }

   protected void tryQueue(int x1, int y1, int z1) {
      if (this.alreadyChecked.add(x1, y1, z1)) {
         this.maskContext.setPosition(x1, y1, z1);
         class_2680 blockState = this.maskContext.getBlockState();
         if (blockState.method_26204() == class_2246.field_10243) {
            return;
         }

         if (!BlockHelper.hasCollision(blockState)) {
            if (!this.maskElement.test(this.maskContext)) {
               return;
            }

            this.toCheck.enqueue(class_2338.method_10064(x1, y1, z1));
            this.positionSet.add(x1, y1, z1);
            this.fillCount.value++;
         }
      }
   }
}
