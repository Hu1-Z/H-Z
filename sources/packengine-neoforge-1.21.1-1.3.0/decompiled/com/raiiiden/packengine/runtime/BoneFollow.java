package com.raiiiden.packengine.runtime;

import com.raiiiden.packengine.engine.anim.AnimationClip;
import com.raiiiden.packengine.engine.anim.LoopType;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoCube;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.engine.geo.GeoQuad;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class BoneFollow {
   private static final Vector3f CAMERA_ANCHOR = new Vector3f(0.0F, 0.01F, -0.06F);
   private static final Vector3f HAND_ANCHOR = new Vector3f(0.56F, -0.51F, -0.72F);
   private final GeoModel model;
   private final Map<String, AnimationClip> clips;
   private final int bone;
   private final int[] chain;
   private final Vector3f origin;

   public BoneFollow(GeoModel model, Map<String, AnimationClip> clips, int bone, Vector3f cameraPivot, float[] firstPersonOffset) {
      this.model = model;
      this.clips = clips;
      this.bone = bone;
      List<Integer> path = new ArrayList<>();

      for (int at = bone; at >= 0; at = model.bone(at).parent) {
         path.add(0, at);
      }

      this.chain = path.stream().mapToInt(Integer::intValue).toArray();
      this.origin = cameraPivot != null ? new Vector3f(CAMERA_ANCHOR).sub(cameraPivot) : new Vector3f(HAND_ANCHOR);
      if (firstPersonOffset != null) {
         this.origin.add(firstPersonOffset[0] / 16.0F, firstPersonOffset[1] / 16.0F, firstPersonOffset[2] / 16.0F);
      }
   }

   public boolean hasClip(String clip) {
      return clip != null && this.clips.containsKey(clip);
   }

   public boolean sample(String clip, double tick, Vector3f grip, Vector3f tip) {
      AnimationClip animation = clip == null ? null : this.clips.get(clip);
      if (animation != null && animation.length() > 0.0) {
         if (animation.loop() == LoopType.LOOP) {
            tick %= animation.length();
         } else {
            tick = Math.min(tick, animation.length());
         }
      }

      Matrix4f matrix = new Matrix4f();

      for (int index : this.chain) {
         apply(matrix, this.model.bone(index), animation, tick);
      }

      GeoBone weapon = this.model.bone(this.bone);
      matrix.transformPosition(weapon.pivotX / 16.0F, weapon.pivotY / 16.0F, weapon.pivotZ / 16.0F, grip);
      float[] best = new float[]{-1.0F};
      this.furthest(matrix, this.bone, animation, tick, grip, tip, best);
      if (best[0] < 0.0F) {
         return false;
      }

      grip.add(this.origin);
      tip.add(this.origin);
      return true;
   }

   private void furthest(Matrix4f matrix, int index, AnimationClip animation, double tick, Vector3f grip, Vector3f tip, float[] best) {
      GeoBone b = this.model.bone(index);
      Vector3f point = new Vector3f();

      for (GeoCube cube : b.cubes) {
         Matrix4f cubeMatrix = new Matrix4f(matrix)
            .translate(cube.pivotX / 16.0F, cube.pivotY / 16.0F, cube.pivotZ / 16.0F)
            .rotateZ(cube.rotZ)
            .rotateY(cube.rotY)
            .rotateX(cube.rotX)
            .translate(-cube.pivotX / 16.0F, -cube.pivotY / 16.0F, -cube.pivotZ / 16.0F);

         for (GeoQuad quad : cube.quads) {
            if (quad != null) {
               float[] p = quad.positions;

               for (int v = 0; v < 4; v++) {
                  cubeMatrix.transformPosition(p[v * 3], p[v * 3 + 1], p[v * 3 + 2], point);
                  float distance = point.distanceSquared(grip);
                  if (distance > best[0]) {
                     best[0] = distance;
                     tip.set(point);
                  }
               }
            }
         }
      }

      int i = 0;

      for (int n = b.childCount(); i < n; i++) {
         int child = b.child(i);
         Matrix4f childMatrix = new Matrix4f(matrix);
         apply(childMatrix, this.model.bone(child), animation, tick);
         this.furthest(childMatrix, child, animation, tick, grip, tip, best);
      }
   }

   private static void apply(Matrix4f matrix, GeoBone bone, AnimationClip animation, double tick) {
      double[] rot = new double[]{0.0, 0.0, 0.0};
      double[] pos = new double[]{0.0, 0.0, 0.0};
      double[] scale = new double[]{1.0, 1.0, 1.0};
      if (animation != null) {
         animation.sampleRotation(bone.name, tick, rot);
         animation.samplePosition(bone.name, tick, pos);
         animation.sampleScale(bone.name, tick, scale);
      }

      float rx = (float)rot[0] + bone.rotX;
      float ry = (float)rot[1] + bone.rotY;
      float rz = (float)rot[2] + bone.rotZ;
      matrix.translate((float)(-pos[0]) / 16.0F, (float)pos[1] / 16.0F, (float)pos[2] / 16.0F);
      matrix.translate(bone.pivotX / 16.0F, bone.pivotY / 16.0F, bone.pivotZ / 16.0F);
      if (rz != 0.0F) {
         matrix.rotateZ(rz);
      }

      if (ry != 0.0F) {
         matrix.rotateY(ry);
      }

      if (rx != 0.0F) {
         matrix.rotateX(rx);
      }

      matrix.scale((float)scale[0], (float)scale[1], (float)scale[2]);
      matrix.translate(-bone.pivotX / 16.0F, -bone.pivotY / 16.0F, -bone.pivotZ / 16.0F);
   }
}
