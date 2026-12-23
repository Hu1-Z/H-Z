package com.goodbird.cnpcgeckoaddon.data;

import net.minecraft.nbt.CompoundTag;

public class CustomModelData {
   private String model = "cnpcgeckoaddon:geo/geo_npc.geo.json";
   private String animFile = "cnpcgeckoaddon:animations/geo_npc.animation.json";
   private String idleAnim = "idle";
   private String walkAnim = "walk";
   private String attackAnim = "";
   private String hurtAnim = "";
   private String headBoneName = "head";
   private int transitionLengthTicks = 10;
   private float width = 0.7F;
   private float height = 2.0F;
   private boolean hurtTintEnabled = false;

   public CompoundTag writeToNBT(CompoundTag nbttagcompound) {
      nbttagcompound.putString("Model", this.model);
      nbttagcompound.putString("AnimFile", this.animFile);
      nbttagcompound.putString("IdleAnim", this.idleAnim);
      nbttagcompound.putString("WalkAnim", this.walkAnim);
      nbttagcompound.putString("AttackAnim", this.attackAnim);
      nbttagcompound.putString("HurtAnim", this.hurtAnim);
      nbttagcompound.putString("HeadBoneName", this.headBoneName);
      nbttagcompound.putInt("TransitionLengthTicks", this.transitionLengthTicks);
      nbttagcompound.putFloat("Width", this.width);
      nbttagcompound.putFloat("Height", this.height);
      nbttagcompound.putBoolean("HurtTintEnabled", this.hurtTintEnabled);
      return nbttagcompound;
   }

   public void readFromNBT(CompoundTag nbttagcompound) {
      if (nbttagcompound.contains("Model")) {
         this.model = nbttagcompound.getString("Model");
         this.animFile = nbttagcompound.getString("AnimFile");
         this.idleAnim = nbttagcompound.getString("IdleAnim");
         this.walkAnim = nbttagcompound.getString("WalkAnim");
         this.hurtAnim = nbttagcompound.getString("HurtAnim");
         this.attackAnim = nbttagcompound.getString("AttackAnim");
         this.headBoneName = nbttagcompound.getString("HeadBoneName");
         if (nbttagcompound.contains("HeadBoneName")) {
            this.headBoneName = nbttagcompound.getString("HeadBoneName");
         }

         if (nbttagcompound.contains("Width")) {
            this.width = nbttagcompound.getFloat("Width");
         }

         if (nbttagcompound.contains("Height")) {
            this.height = nbttagcompound.getFloat("Height");
         }

         if (nbttagcompound.contains("TransitionLengthTicks")) {
            this.transitionLengthTicks = nbttagcompound.getInt("TransitionLengthTicks");
         }

         if (nbttagcompound.contains("HurtTintEnabled")) {
            this.hurtTintEnabled = nbttagcompound.getBoolean("HurtTintEnabled");
         }
      }
   }

   public String getModel() {
      return this.model;
   }

   public void setModel(String model) {
      this.model = model;
   }

   public String getAnimFile() {
      return this.animFile;
   }

   public void setAnimFile(String animFile) {
      this.animFile = animFile;
   }

   public String getIdleAnim() {
      return this.idleAnim;
   }

   public void setIdleAnim(String idleAnim) {
      this.idleAnim = idleAnim;
   }

   public String getWalkAnim() {
      return this.walkAnim;
   }

   public void setWalkAnim(String walkAnim) {
      this.walkAnim = walkAnim;
   }

   public String getAttackAnim() {
      return this.attackAnim;
   }

   public void setAttackAnim(String attackAnim) {
      this.attackAnim = attackAnim;
   }

   public String getHurtAnim() {
      return this.hurtAnim;
   }

   public void setHurtAnim(String hurtAnim) {
      this.hurtAnim = hurtAnim;
   }

   public String getHeadBoneName() {
      return this.headBoneName;
   }

   public void setHeadBoneName(String headBoneName) {
      this.headBoneName = headBoneName;
   }

   public int getTransitionLengthTicks() {
      return this.transitionLengthTicks;
   }

   public void setTransitionLengthTicks(int transitionLengthTicks) {
      this.transitionLengthTicks = transitionLengthTicks;
   }

   public float getWidth() {
      return this.width;
   }

   public void setWidth(float width) {
      this.width = width;
   }

   public float getHeight() {
      return this.height;
   }

   public void setHeight(float height) {
      this.height = height;
   }

   public boolean isHurtTintEnabled() {
      return this.hurtTintEnabled;
   }

   public void setHurtTintEnabled(boolean value) {
      this.hurtTintEnabled = value;
   }
}
