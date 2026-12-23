package com.raiiiden.packengine.engine.anim;

import com.raiiiden.packengine.engine.geo.GeoModel;

public final class AnimationClip {
   public static final String WAIT_NAME = "internal.wait";
   private static final BoneTrack[] NO_TRACKS = new BoneTrack[0];
   private final String name;
   private final double length;
   private final LoopType loop;
   private final BoneTrack[] tracks;
   private GeoModel boundModel;
   private int[] boundIndices;

   public AnimationClip(String name, double length, LoopType loop, BoneTrack[] tracks) {
      this.name = name;
      this.length = length;
      this.loop = loop;
      this.tracks = tracks;
   }

   public static AnimationClip waitFor(double ticks) {
      return new AnimationClip("internal.wait", ticks, LoopType.PLAY_ONCE, NO_TRACKS);
   }

   public String name() {
      return this.name;
   }

   public double length() {
      return this.length;
   }

   public LoopType loop() {
      return this.loop;
   }

   public BoneTrack[] tracks() {
      return this.tracks;
   }

   int[] boneIndices(GeoModel model) {
      int[] indices = this.boundIndices;
      if (this.boundModel == model && indices != null) {
         return indices;
      }

      indices = new int[this.tracks.length];

      for (int i = 0; i < this.tracks.length; i++) {
         indices[i] = model.boneIndex(this.tracks[i].bone());
      }

      this.boundIndices = indices;
      this.boundModel = model;
      return indices;
   }

   public boolean sampleRotation(String bone, double tick, double[] out) {
      for (BoneTrack track : this.tracks) {
         if (track.bone().equals(bone) && !track.rotation().isEmpty()) {
            track.rotation().sample(tick, out, 0, new double[1]);
            return true;
         }
      }

      return false;
   }

   public boolean samplePosition(String bone, double tick, double[] out) {
      for (BoneTrack track : this.tracks) {
         if (track.bone().equals(bone) && !track.position().isEmpty()) {
            track.position().sample(tick, out, 0, new double[1]);
            return true;
         }
      }

      return false;
   }

   public boolean sampleScale(String bone, double tick, double[] out) {
      for (BoneTrack track : this.tracks) {
         if (track.bone().equals(bone) && !track.scale().isEmpty()) {
            track.scale().sample(tick, out, 0, new double[1]);
            return true;
         }
      }

      return false;
   }
}
