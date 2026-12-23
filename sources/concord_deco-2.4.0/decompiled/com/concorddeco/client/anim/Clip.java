package com.concorddeco.client.anim;

import java.util.EnumMap;
import java.util.Map;

public final class Clip<C extends Enum<C>> {
   private final Map<C, Track> tracks;
   private final float duration;

   private Clip(Map<C, Track> tracks, float duration) {
      this.tracks = tracks;
      this.duration = duration;
   }

   public static <C extends Enum<C>> Clip.Builder<C> builder(Class<C> channels) {
      return new Clip.Builder<>(channels);
   }

   public float sample(C channel, float time) {
      Track track = this.tracks.get(channel);
      return track == null ? 0.0F : track.sample(time);
   }

   public float duration() {
      return this.duration;
   }

   public static final class Builder<C extends Enum<C>> {
      private final EnumMap<C, Track> tracks;

      private Builder(Class<C> channels) {
         this.tracks = new EnumMap<>(channels);
      }

      public Clip.Builder<C> channel(C channel, Track track) {
         this.tracks.put(channel, track);
         return this;
      }

      public Clip<C> build() {
         float duration = 0.0F;

         for (Track track : this.tracks.values()) {
            duration = Math.max(duration, track.duration());
         }

         return new Clip<>(new EnumMap<>(this.tracks), duration);
      }
   }
}
