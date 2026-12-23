package com.raiiiden.packengine.engine.anim;

import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoModel;
import java.util.Arrays;

public final class AnimInstance implements BonePose {
   public static final double BONE_RESET_TICKS = 5.0;
   private final AnimController controller;
   private GeoModel model;
   private float[] rot = new float[0];
   private float[] pos = new float[0];
   private float[] scale = new float[0];
   float[] initRot = new float[0];
   float[] snapRot = new float[0];
   float[] snapPos = new float[0];
   float[] snapScale = new float[0];
   private boolean[] rotInProgress = new boolean[0];
   private boolean[] posInProgress = new boolean[0];
   private boolean[] scaleInProgress = new boolean[0];
   private double[] lastResetRot = new double[0];
   private double[] lastResetPos = new double[0];
   private double[] lastResetScale = new double[0];
   double[] chRot = new double[0];
   double[] chPos = new double[0];
   double[] chScale = new double[0];
   boolean[] chHasRot = new boolean[0];
   boolean[] chHasPos = new boolean[0];
   boolean[] chHasScale = new boolean[0];
   private double firstTickTime = -1.0;
   private double lastUpdateTime;
   private double animTime;
   private boolean firstTick = true;

   public AnimInstance(AnimController controller) {
      this.controller = controller;
   }

   public AnimController controller() {
      return this.controller;
   }

   public GeoModel model() {
      return this.model;
   }

   public double animTime() {
      return this.animTime;
   }

   public void animate(GeoModel model, AnimController.ClipLibrary library, double nowTicks, double partialTick, boolean paused) {
      if (model != this.model) {
         this.bind(model);
      }

      if (this.firstTickTime == -1.0) {
         this.firstTickTime = nowTicks + partialTick;
      }

      double frameTime = nowTicks - this.firstTickTime;
      if (this.firstTick || frameTime != this.lastUpdateTime) {
         if (!paused) {
            this.lastUpdateTime = frameTime;
            this.animTime = frameTime;
         }

         this.tick(library, this.animTime);
      }
   }

   private void bind(GeoModel model) {
      this.model = model;
      int n = model.boneCount();
      int n3 = n * 3;
      this.rot = new float[n3];
      this.pos = new float[n3];
      this.scale = new float[n3];
      this.initRot = new float[n3];
      this.snapRot = new float[n3];
      this.snapPos = new float[n3];
      this.snapScale = new float[n3];
      this.rotInProgress = new boolean[n];
      this.posInProgress = new boolean[n];
      this.scaleInProgress = new boolean[n];
      this.lastResetRot = new double[n];
      this.lastResetPos = new double[n];
      this.lastResetScale = new double[n];
      this.chRot = new double[n3];
      this.chPos = new double[n3];
      this.chScale = new double[n3];
      this.chHasRot = new boolean[n];
      this.chHasPos = new boolean[n];
      this.chHasScale = new boolean[n];

      for (int i = 0; i < n; i++) {
         GeoBone bone = model.bone(i);
         int o = i * 3;
         this.initRot[o] = bone.rotX;
         this.initRot[o + 1] = bone.rotY;
         this.initRot[o + 2] = bone.rotZ;
      }

      System.arraycopy(this.initRot, 0, this.rot, 0, n3);
      System.arraycopy(this.initRot, 0, this.snapRot, 0, n3);
      Arrays.fill(this.scale, 1.0F);
      Arrays.fill(this.snapScale, 1.0F);
      Arrays.fill(this.rotInProgress, true);
      Arrays.fill(this.posInProgress, true);
      Arrays.fill(this.scaleInProgress, true);
      this.controller.forceAnimationReset();
   }

   private void tick(AnimController.ClipLibrary library, double time) {
      int n = this.model.boneCount();
      this.controller.isJustStarting = this.firstTick;
      this.controller.process(this, this.model, library, time);

      for (int b = 0; b < n; b++) {
         int o = b * 3;
         if (!this.chHasRot[b]) {
            if (this.rotInProgress[b]) {
               this.rotInProgress[b] = false;
               this.lastResetRot[b] = time;
            }

            double pct = Math.min((time - this.lastResetRot[b]) / 5.0, 1.0);
            float lastX = this.snapRot[o];
            float lastY = this.snapRot[o + 1];
            float lastZ = this.snapRot[o + 2];
            if (pct == 0.0) {
               if (lastX != this.initRot[o] && completedTurn(lastX)) {
                  lastX = this.initRot[o];
                  pct = 1.0;
               }

               if (lastY != this.initRot[o + 1] && completedTurn(lastY)) {
                  lastY = this.initRot[o + 1];
                  pct = 1.0;
               }

               if (lastZ != this.initRot[o + 2] && completedTurn(lastZ)) {
                  lastZ = this.initRot[o + 2];
                  pct = 1.0;
               }
            }

            this.rot[o] = (float)Easing.lerp(lastX, this.initRot[o], pct);
            this.rot[o + 1] = (float)Easing.lerp(lastY, this.initRot[o + 1], pct);
            this.rot[o + 2] = (float)Easing.lerp(lastZ, this.initRot[o + 2], pct);
            if (pct >= 1.0) {
               System.arraycopy(this.rot, o, this.snapRot, o, 3);
            }
         } else {
            for (int a = 0; a < 3; a++) {
               this.rot[o + a] = (float)this.chRot[o + a] + this.initRot[o + a];
               this.snapRot[o + a] = this.rot[o + a];
            }

            this.rotInProgress[b] = true;
         }

         if (this.chHasPos[b]) {
            for (int a = 0; a < 3; a++) {
               this.pos[o + a] = (float)this.chPos[o + a];
               this.snapPos[o + a] = this.pos[o + a];
            }

            this.posInProgress[b] = true;
         } else {
            if (this.posInProgress[b]) {
               this.posInProgress[b] = false;
               this.lastResetPos[b] = time;
            }

            double pct = Math.min((time - this.lastResetPos[b]) / 5.0, 1.0);

            for (int a = 0; a < 3; a++) {
               this.pos[o + a] = (float)Easing.lerp(this.snapPos[o + a], 0.0, pct);
            }

            if (pct >= 1.0) {
               System.arraycopy(this.pos, o, this.snapPos, o, 3);
            }
         }

         if (this.chHasScale[b]) {
            for (int a = 0; a < 3; a++) {
               this.scale[o + a] = (float)this.chScale[o + a];
               this.snapScale[o + a] = this.scale[o + a];
            }

            this.scaleInProgress[b] = true;
         } else {
            if (this.scaleInProgress[b]) {
               this.scaleInProgress[b] = false;
               this.lastResetScale[b] = time;
            }

            double pct = Math.min((time - this.lastResetScale[b]) / 5.0, 1.0);

            for (int a = 0; a < 3; a++) {
               this.scale[o + a] = (float)Easing.lerp(this.snapScale[o + a], 1.0, pct);
            }

            if (pct >= 1.0) {
               System.arraycopy(this.scale, o, this.snapScale, o, 3);
            }
         }
      }

      Arrays.fill(this.chHasRot, false);
      Arrays.fill(this.chHasPos, false);
      Arrays.fill(this.chHasScale, false);
      this.firstTick = false;
   }

   private static boolean completedTurn(float angle) {
      float rotations = Math.abs(angle / (float) (Math.PI * 2));
      float partial = 1.0F - (rotations - (int)rotations);
      return partial == 1.0F || partial < 0.026 * rotations;
   }

   @Override
   public float rotX(int bone) {
      return this.rot[bone * 3];
   }

   @Override
   public float rotY(int bone) {
      return this.rot[bone * 3 + 1];
   }

   @Override
   public float rotZ(int bone) {
      return this.rot[bone * 3 + 2];
   }

   @Override
   public float posX(int bone) {
      return this.pos[bone * 3];
   }

   @Override
   public float posY(int bone) {
      return this.pos[bone * 3 + 1];
   }

   @Override
   public float posZ(int bone) {
      return this.pos[bone * 3 + 2];
   }

   @Override
   public float scaleX(int bone) {
      return this.scale[bone * 3];
   }

   @Override
   public float scaleY(int bone) {
      return this.scale[bone * 3 + 1];
   }

   @Override
   public float scaleZ(int bone) {
      return this.scale[bone * 3 + 2];
   }

   public float animRotX(int bone) {
      return this.rot[bone * 3] - this.initRot[bone * 3];
   }

   public float animRotY(int bone) {
      return this.rot[bone * 3 + 1] - this.initRot[bone * 3 + 1];
   }

   public float animRotZ(int bone) {
      return this.rot[bone * 3 + 2] - this.initRot[bone * 3 + 2];
   }
}
