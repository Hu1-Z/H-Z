package com.concorddeco.client.handheld;

import com.concorddeco.client.anim.Clip;
import com.concorddeco.client.anim.Ease;
import com.concorddeco.client.anim.Track;

public final class HandheldMoves {
   private static final float WOUND = 2.5F;
   private static final float CONTACT = 4.0F;
   public static final Clip<HandheldMoves.Part> CHOP = Clip.builder(HandheldMoves.Part.class)
      .channel(
         HandheldMoves.Part.ARM_PITCH,
         Track.from(0.0F).to(2.5F, -1.6F, Ease.OUT_QUAD).to(6.5F, 0.1F, recoil(2.5F, 6.5F)).hold(7.5F).to(13.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.ARM_YAW, Track.from(0.0F).to(2.5F, -0.3F, Ease.OUT_QUAD).to(4.0F, -0.1F, Ease.IN_CUBIC).to(13.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.BODY_YAW,
         Track.from(0.0F).to(2.5F, 0.3F, Ease.OUT_QUAD).to(4.5F, -0.2F, Ease.IN_OUT_CUBIC).to(13.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.ITEM_PITCH,
         Track.from(0.0F).to(2.5F, -41.0F, Ease.OUT_QUAD).to(6.5F, -129.0F, recoil(2.5F, 6.5F)).hold(7.5F).to(13.0F, 0.0F, Ease.outBack(1.2F)).build()
      )
      .channel(
         HandheldMoves.Part.HAND_X,
         Track.from(0.0F).to(2.5F, -0.02F, Ease.OUT_QUAD).to(6.5F, -0.26F, recoil(2.5F, 6.5F)).to(13.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.HAND_Y,
         Track.from(0.0F).to(2.5F, 0.08F, Ease.OUT_QUAD).to(6.5F, -0.24F, recoil(2.5F, 6.5F)).to(13.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.HAND_Z,
         Track.from(0.0F).to(2.5F, 0.06F, Ease.OUT_QUAD).to(6.5F, -0.12F, recoil(2.5F, 6.5F)).to(13.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.HAND_PITCH,
         Track.from(0.0F).to(2.5F, 30.0F, Ease.OUT_QUAD).to(6.5F, -45.0F, recoil(2.5F, 6.5F)).hold(7.5F).to(13.0F, 0.0F, Ease.outBack(1.2F)).build()
      )
      .channel(
         HandheldMoves.Part.HAND_ROLL,
         Track.from(0.0F).to(2.5F, -8.0F, Ease.OUT_QUAD).to(6.5F, 62.0F, recoil(2.5F, 6.5F)).hold(7.5F).to(13.0F, 0.0F, Ease.outBack(1.2F)).build()
      )
      .build();
   public static final Clip<HandheldMoves.Part> SWEEP = Clip.builder(HandheldMoves.Part.class)
      .channel(
         HandheldMoves.Part.ARM_PITCH,
         Track.from(0.0F)
            .to(2.5F, -0.4F, Ease.OUT_QUAD)
            .to(4.0F, -0.65F, Ease.IN_QUAD)
            .to(7.0F, -0.4F, Ease.OUT_CUBIC)
            .to(13.0F, 0.0F, Ease.IN_OUT_SINE)
            .build()
      )
      .channel(
         HandheldMoves.Part.ARM_YAW,
         Track.from(0.0F).to(2.5F, 0.85F, Ease.OUT_QUAD).to(7.0F, -0.75F, recoil(2.5F, 7.0F)).to(13.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.BODY_YAW,
         Track.from(0.0F).to(2.5F, 0.4F, Ease.OUT_QUAD).to(5.0F, -0.45F, Ease.IN_OUT_CUBIC).to(13.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.ITEM_PITCH,
         Track.from(0.0F).to(2.5F, -56.0F, Ease.OUT_QUAD).to(4.0F, -71.0F, Ease.IN_QUAD).to(13.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.ITEM_ROLL,
         Track.from(0.0F).to(2.5F, -25.0F, Ease.OUT_QUAD).to(7.0F, 30.0F, recoil(2.5F, 7.0F)).to(13.0F, 0.0F, Ease.outBack(1.4F)).build()
      )
      .channel(
         HandheldMoves.Part.HAND_X,
         Track.from(0.0F).to(2.5F, 0.04F, Ease.OUT_QUAD).to(7.0F, -0.5F, recoil(2.5F, 7.0F)).to(13.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.HAND_Y, Track.from(0.0F).to(2.5F, 0.08F, Ease.OUT_QUAD).to(4.0F, 0.02F, Ease.IN_QUAD).to(13.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.HAND_Z, Track.from(0.0F).to(2.5F, 0.04F, Ease.OUT_QUAD).to(4.0F, -0.18F, Ease.IN_QUAD).to(13.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.HAND_YAW,
         Track.from(0.0F).to(2.5F, 18.0F, Ease.OUT_QUAD).to(7.0F, -40.0F, recoil(2.5F, 7.0F)).to(13.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.HAND_ROLL,
         Track.from(0.0F).to(2.5F, -8.0F, Ease.OUT_QUAD).to(7.0F, 50.0F, recoil(2.5F, 7.0F)).to(13.0F, 0.0F, Ease.outBack(1.4F)).build()
      )
      .build();
   public static final Clip<HandheldMoves.Part> SLAM = Clip.builder(HandheldMoves.Part.class)
      .channel(
         HandheldMoves.Part.ARM_PITCH,
         Track.from(0.0F)
            .to(3.0F, -1.95F, Ease.OUT_CUBIC)
            .to(4.5F, 0.15F, Ease.IN_EXPO)
            .to(9.0F, 0.15F, Ease.settle(2.5F, 4.0F))
            .hold(10.0F)
            .to(16.0F, 0.0F, Ease.IN_OUT_SINE)
            .build()
      )
      .channel(
         HandheldMoves.Part.OTHER_ARM_PITCH,
         Track.from(0.0F).to(3.0F, -2.6F, Ease.OUT_CUBIC).to(4.5F, -1.1F, Ease.IN_EXPO).hold(10.0F).to(16.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.ITEM_PITCH,
         Track.from(0.0F)
            .to(3.0F, -27.0F, Ease.OUT_CUBIC)
            .to(4.5F, -133.0F, Ease.IN_EXPO)
            .to(9.0F, -119.0F, Ease.settle(3.0F, 3.0F))
            .hold(10.0F)
            .to(16.0F, 0.0F, Ease.outBack(1.0F))
            .build()
      )
      .channel(HandheldMoves.Part.HAND_X, Track.from(0.0F).to(3.0F, -0.2F, Ease.OUT_CUBIC).to(16.0F, 0.0F, Ease.IN_OUT_SINE).build())
      .channel(
         HandheldMoves.Part.HAND_Y,
         Track.from(0.0F)
            .to(3.0F, 0.3F, Ease.OUT_CUBIC)
            .to(4.5F, -0.32F, Ease.IN_EXPO)
            .to(9.0F, -0.28F, Ease.settle(3.0F, 3.0F))
            .hold(10.0F)
            .to(16.0F, 0.0F, Ease.IN_OUT_SINE)
            .build()
      )
      .channel(
         HandheldMoves.Part.HAND_Z,
         Track.from(0.0F).to(3.0F, 0.12F, Ease.OUT_CUBIC).to(4.5F, -0.3F, Ease.IN_EXPO).hold(10.0F).to(16.0F, 0.0F, Ease.IN_OUT_SINE).build()
      )
      .channel(
         HandheldMoves.Part.HAND_PITCH,
         Track.from(0.0F)
            .to(3.0F, 45.0F, Ease.OUT_CUBIC)
            .to(4.5F, -100.0F, Ease.IN_EXPO)
            .to(9.0F, -88.0F, Ease.settle(3.0F, 3.0F))
            .hold(10.0F)
            .to(16.0F, 0.0F, Ease.outBack(1.0F))
            .build()
      )
      .build();
   public static final Clip<HandheldMoves.Part> WAVE = Clip.builder(HandheldMoves.Part.class)
      .channel(HandheldMoves.Part.ARM_PITCH, Track.from(0.0F).to(3.0F, -1.3F, Ease.OUT_BACK).to(12.0F, 0.0F, Ease.IN_OUT_SINE).build())
      .channel(
         HandheldMoves.Part.ARM_YAW,
         Track.from(0.0F).to(2.0F, 0.35F, Ease.OUT_QUAD).to(5.0F, -0.35F, Ease.IN_OUT_SINE).to(12.0F, 0.0F, Ease.OUT_ELASTIC).build()
      )
      .channel(HandheldMoves.Part.HAND_Y, Track.from(0.0F).to(3.0F, 0.12F, Ease.OUT_BACK).to(12.0F, 0.0F, Ease.IN_OUT_SINE).build())
      .channel(
         HandheldMoves.Part.HAND_X,
         Track.from(0.0F).to(2.0F, 0.06F, Ease.OUT_QUAD).to(5.0F, -0.08F, Ease.IN_OUT_SINE).to(12.0F, 0.0F, Ease.OUT_ELASTIC).build()
      )
      .channel(
         HandheldMoves.Part.HAND_ROLL,
         Track.from(0.0F).to(2.0F, 14.0F, Ease.OUT_QUAD).to(5.0F, -14.0F, Ease.IN_OUT_SINE).to(12.0F, 0.0F, Ease.OUT_ELASTIC).build()
      )
      .build();

   private static Ease recoil(float start, float end) {
      return Ease.impact((4.0F - start) / (end - start), 2, 0.22F);
   }

   private HandheldMoves() {
   }

   public enum Part {
      ARM_PITCH(false),
      ARM_YAW(true),
      ARM_ROLL(true),
      OTHER_ARM_PITCH(false),
      BODY_YAW(true),
      ITEM_PITCH(false),
      ITEM_ROLL(true),
      HAND_X(true),
      HAND_Y(false),
      HAND_Z(false),
      HAND_PITCH(false),
      HAND_YAW(true),
      HAND_ROLL(true);

      private final boolean mirrored;

      Part(boolean mirrored) {
         this.mirrored = mirrored;
      }

      public boolean mirrored() {
         return this.mirrored;
      }
   }
}
