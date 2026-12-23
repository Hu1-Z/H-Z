package com.raiiiden.packengine.engine.anim;

import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoModel;

public final class MutableBonePose implements BonePose {
   private float[] rot = new float[0];
   private float[] pos = new float[0];
   private float[] scale = new float[0];

   public MutableBonePose reset(GeoModel model, BonePose source) {
      int n = model.boneCount();
      if (this.rot.length < n * 3) {
         this.rot = new float[n * 3];
         this.pos = new float[n * 3];
         this.scale = new float[n * 3];
      }

      for (int i = 0; i < n; i++) {
         int o = i * 3;
         if (source == null) {
            GeoBone bone = model.bone(i);
            this.rot[o] = bone.rotX;
            this.rot[o + 1] = bone.rotY;
            this.rot[o + 2] = bone.rotZ;
            this.pos[o] = this.pos[o + 1] = this.pos[o + 2] = 0.0F;
            this.scale[o] = this.scale[o + 1] = this.scale[o + 2] = 1.0F;
         } else {
            this.rot[o] = source.rotX(i);
            this.rot[o + 1] = source.rotY(i);
            this.rot[o + 2] = source.rotZ(i);
            this.pos[o] = source.posX(i);
            this.pos[o + 1] = source.posY(i);
            this.pos[o + 2] = source.posZ(i);
            this.scale[o] = source.scaleX(i);
            this.scale[o + 1] = source.scaleY(i);
            this.scale[o + 2] = source.scaleZ(i);
         }
      }

      return this;
   }

   public void setRotation(int bone, float x, float y, float z) {
      this.rot[bone * 3] = x;
      this.rot[bone * 3 + 1] = y;
      this.rot[bone * 3 + 2] = z;
   }

   public void setPosition(int bone, float x, float y, float z) {
      this.pos[bone * 3] = x;
      this.pos[bone * 3 + 1] = y;
      this.pos[bone * 3 + 2] = z;
   }

   public void setScale(int bone, float x, float y, float z) {
      this.scale[bone * 3] = x;
      this.scale[bone * 3 + 1] = y;
      this.scale[bone * 3 + 2] = z;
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
}
