package top.cnpcplus.drop.fx.runtime;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import top.cnpcplus.drop.fx.DropFxConfig;
import top.cnpcplus.drop.fx.ShapePreset;

public final class DropFxInstance {
   public final double cx;
   public final double cy;
   public final double cz;
   public final List<DropFxConfig> fxs;
   public final long startTick;
   public final int maxDuration;
   public final Entity anchor;

   public DropFxInstance(double cx, double cy, double cz, List<DropFxConfig> sourceFxs, long startTick) {
      this(cx, cy, cz, sourceFxs, startTick, null);
   }

   public DropFxInstance(double cx, double cy, double cz, List<DropFxConfig> sourceFxs, long startTick, Entity anchor) {
      this.cx = cx;
      this.cy = cy;
      this.cz = cz;
      this.anchor = anchor;
      List<DropFxConfig> snap = new ArrayList<>(sourceFxs.size());
      int maxDur = 0;

      for (DropFxConfig c : sourceFxs) {
         DropFxConfig cc = c.copy();

         for (ShapePreset p : cc.shapes) {
            p.withDefaults();
            maxDur = Math.max(maxDur, p.durationTicks);
         }

         snap.add(cc);
      }

      this.fxs = Collections.unmodifiableList(snap);
      this.startTick = startTick;
      this.maxDuration = Math.max(1, maxDur);
   }

   public Vec3 center() {
      return this.anchor == null ? new Vec3(this.cx, this.cy, this.cz) : this.anchor.position();
   }

   public long shapeAge(long age, ShapePreset shape) {
      return this.anchor == null ? age : age % Math.max(1, shape.durationTicks);
   }
}
