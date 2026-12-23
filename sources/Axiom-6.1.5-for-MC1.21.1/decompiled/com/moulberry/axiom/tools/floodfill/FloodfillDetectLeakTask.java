package com.moulberry.axiom.tools.floodfill;

import com.moulberry.axiom.AsyncChunkProvider;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.mask.MaskManager;
import com.moulberry.axiom.tools.magic_select.MagicSelectionTask;
import com.moulberry.axiom.utils.BlockHelper;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import org.jetbrains.annotations.Nullable;

public class FloodfillDetectLeakTask {
   private final PositionSet alreadyChecked = new PositionSet();
   private final LongArrayFIFOQueue toCheck = new LongArrayFIFOQueue();
   private final Long2ByteOpenHashMap parents = new Long2ByteOpenHashMap();
   public final PositionSet positionSet = new PositionSet();
   protected final MaskElement maskElement = MaskManager.getDestMask();
   protected final MaskContext maskContext;
   private final int propagationFlags;
   private final class_2338 origin;

   public FloodfillDetectLeakTask(class_1937 world, class_2338 position, int propagationFlags) {
      this.maskContext = new MaskContext(new AsyncChunkProvider(world));
      this.propagationFlags = propagationFlags;
      this.origin = position.method_10062();
      this.tryQueue(position.method_10263(), position.method_10264(), position.method_10260(), (byte)-1);
   }

   @Nullable
   public class_2338 run() {
      LongArrayFIFOQueue toCheck = this.toCheck;
      boolean checkUp = (this.propagationFlags & MagicSelectionTask.PROPAGATION_FLAG_UP) != 0;
      boolean checkDown = (this.propagationFlags & MagicSelectionTask.PROPAGATION_FLAG_DOWN) != 0;
      boolean checkHorizontal = (this.propagationFlags & MagicSelectionTask.PROPAGATION_FLAG_HORIZONTAL) != 0;
      boolean checkCorners = (this.propagationFlags & MagicSelectionTask.PROPAGATION_FLAG_CORNERS) != 0;
      class_2248 voidAir = class_2246.field_10243;

      while (!toCheck.isEmpty()) {
         long pos = toCheck.dequeueLong();
         int x = class_2338.method_10061(pos);
         int y = class_2338.method_10071(pos);
         int z = class_2338.method_10083(pos);
         this.maskContext.setPosition(x, y, z);
         class_2680 center = this.maskContext.getBlockState();
         if (center.method_26204() == voidAir) {
            return new class_2338(x, y, z);
         }

         if (checkDown) {
            this.tryQueue(x, y - 1, z, encodeDirection(0, -1, 0));
         }

         if (checkUp) {
            this.tryQueue(x, y + 1, z, encodeDirection(0, 1, 0));
         }

         if (checkHorizontal) {
            this.tryQueue(x - 1, y, z, encodeDirection(-1, 0, 0));
            this.tryQueue(x + 1, y, z, encodeDirection(1, 0, 0));
            this.tryQueue(x, y, z - 1, encodeDirection(0, 0, -1));
            this.tryQueue(x, y, z + 1, encodeDirection(0, 0, 1));
            if (checkCorners) {
               this.tryQueue(x - 1, y, z - 1, encodeDirection(-1, 0, -1));
               this.tryQueue(x - 1, y, z + 1, encodeDirection(-1, 0, 1));
               this.tryQueue(x + 1, y, z - 1, encodeDirection(1, 0, -1));
               this.tryQueue(x + 1, y, z + 1, encodeDirection(1, 0, 1));
               if (checkDown) {
                  this.tryQueue(x - 1, y - 1, z, encodeDirection(-1, -1, 0));
                  this.tryQueue(x + 1, y - 1, z, encodeDirection(1, -1, 0));
               }

               if (checkUp) {
                  this.tryQueue(x - 1, y + 1, z, encodeDirection(-1, 1, 0));
                  this.tryQueue(x + 1, y + 1, z, encodeDirection(1, 1, 0));
               }

               if (checkDown) {
                  this.tryQueue(x, y - 1, z - 1, encodeDirection(0, -1, -1));
                  this.tryQueue(x, y - 1, z + 1, encodeDirection(0, -1, 1));
               }

               if (checkUp) {
                  this.tryQueue(x, y + 1, z - 1, encodeDirection(0, 1, -1));
                  this.tryQueue(x, y + 1, z + 1, encodeDirection(0, 1, 1));
               }

               if (checkDown) {
                  this.tryQueue(x - 1, y - 1, z - 1, encodeDirection(-1, -1, -1));
                  this.tryQueue(x + 1, y - 1, z - 1, encodeDirection(1, -1, -1));
                  this.tryQueue(x - 1, y - 1, z + 1, encodeDirection(-1, -1, 1));
                  this.tryQueue(x + 1, y - 1, z + 1, encodeDirection(1, -1, 1));
               }

               if (checkUp) {
                  this.tryQueue(x - 1, y + 1, z - 1, encodeDirection(-1, 1, -1));
                  this.tryQueue(x + 1, y + 1, z - 1, encodeDirection(1, 1, -1));
                  this.tryQueue(x - 1, y + 1, z + 1, encodeDirection(-1, 1, 1));
                  this.tryQueue(x + 1, y + 1, z + 1, encodeDirection(1, 1, 1));
               }
            }
         }
      }

      return null;
   }

   @Nullable
   public LongList retracePath(class_2338 end) {
      LongList positions = new LongArrayList();
      PositionSet visited = new PositionSet();
      positions.add(end.method_10063());
      int x = end.method_10263();
      int y = end.method_10264();
      int z = end.method_10260();
      int originX = this.origin.method_10263();
      int originY = this.origin.method_10264();
      int originZ = this.origin.method_10260();

      while (x != originX || y != originY || z != originZ) {
         byte parent = this.parents.getOrDefault(class_2338.method_10064(x, y, z), (byte)-1);
         if (parent == -1) {
            return null;
         }

         x -= (parent & 3) - 1;
         y -= (parent >> 2 & 3) - 1;
         z -= (parent >> 4 & 3) - 1;
         positions.add(class_2338.method_10064(x, y, z));
         if (!visited.add(x, y, z)) {
            return null;
         }
      }

      return positions;
   }

   protected void tryQueue(int x1, int y1, int z1, byte direction) {
      if (this.alreadyChecked.add(x1, y1, z1)) {
         this.maskContext.setPosition(x1, y1, z1);
         class_2680 blockState = this.maskContext.getBlockState();
         if (!BlockHelper.hasCollision(blockState)) {
            if (!this.maskElement.test(this.maskContext)) {
               return;
            }

            this.toCheck.enqueue(class_2338.method_10064(x1, y1, z1));
            this.positionSet.add(x1, y1, z1);
            if (direction != -1) {
               this.parents.put(class_2338.method_10064(x1, y1, z1), direction);
            }
         }
      }
   }

   private static byte encodeDirection(int x, int y, int z) {
      return (byte)(x + 1 | y + 1 << 2 | z + 1 << 4);
   }
}
