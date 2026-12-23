package com.moulberry.axiom.tools.ruler;

import com.moulberry.axiom.collections.Position2dSet;
import com.moulberry.axiom.funcinterfaces.BiIntConsumer;
import com.moulberry.axiom.gizmo.Gizmo;
import com.moulberry.axiom.render.Shapes;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3726;
import net.minecraft.class_4588;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;

public record RulerCircle(Gizmo center, class_2382 offset, class_2351 axis) {
   private static final Int2IntMap blockCountCache = new Int2IntOpenHashMap();

   public RulerCircle(class_2338 center, class_2338 edge, class_2351 axis) {
      this(new Gizmo(center), edge.method_10059(center), axis);
   }

   public int radius() {
      int dx = this.offset.method_10263();
      int dy = this.offset.method_10264();
      int dz = this.offset.method_10260();
      return (int)(Math.sqrt(dx * dx + dy * dy + dz * dz) + 0.35F);
   }

   public int blockCount() {
      int r = this.radius();
      if (blockCountCache.containsKey(r)) {
         return blockCountCache.get(r);
      }

      Position2dSet set = new Position2dSet();
      forEachBlock(r, set::add);
      int count = set.count();
      blockCountCache.put(r, count);
      return count;
   }

   public void drawLineFromCenterToEdge(class_4588 vertexConsumer, class_243 origin) {
      class_243 from = this.center().getTargetVec();
      class_243 to = from.method_1031(this.offset().method_10263(), this.offset().method_10264(), this.offset().method_10260());
      Shapes.line(vertexConsumer, 1.0F, 1.0F, 1.0F, from.method_1020(origin), to.method_1020(origin));
   }

   public void drawCircle(class_4588 builder, class_638 level, int colour, class_243 origin) {
      class_2338 centerPos = this.center().getTargetPosition();
      drawBlockOutline(builder, level, centerPos, colour, origin);
      class_2339 point = new class_2339();
      forEachBlock(this.radius(), (x, y) -> {
         switch (this.axis()) {
            case field_11048:
               point.method_10103(centerPos.method_10263(), centerPos.method_10264() + x, centerPos.method_10260() + y);
               break;
            case field_11052:
               point.method_10103(centerPos.method_10263() + x, centerPos.method_10264(), centerPos.method_10260() + y);
               break;
            case field_11051:
               point.method_10103(centerPos.method_10263() + x, centerPos.method_10264() + y, centerPos.method_10260());
         }

         drawBlockOutline(builder, level, point, colour, origin);
      });
   }

   private static void drawBlockOutline(class_4588 builder, class_638 level, class_2338 point, int colour, class_243 origin) {
      class_2680 blockState = level.method_8320(point);
      class_265 voxelShape = blockState.method_26172(level, point, class_3726.method_16194());
      Shapes.blockOutline(
         builder,
         voxelShape,
         colour,
         point.method_10263() - origin.field_1352,
         point.method_10264() - origin.field_1351,
         point.method_10260() - origin.field_1350
      );
   }

   private static void forEachBlock(int r, BiIntConsumer consumer) {
      int t1 = r / 16;
      int x = r;
      int y = 0;

      while (x >= y) {
         consumer.accept(x, y);
         consumer.accept(-x, y);
         consumer.accept(x, -y);
         consumer.accept(-x, -y);
         consumer.accept(y, x);
         consumer.accept(-y, x);
         consumer.accept(y, -x);
         consumer.accept(-y, -x);
         t1 += ++y;
         int t2 = t1 - x;
         if (t2 >= 0) {
            t1 = t2;
            x--;
         }
      }
   }
}
