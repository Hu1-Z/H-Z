package dev.rilith.swinginglanterns.client.ui.preview;

import dev.rilith.swinginglanterns.client.ui.anim.Spring;
import dev.rilith.swinginglanterns.client.ui.core.UiSound;
import dev.rilith.swinginglanterns.client.util.LanternBodyProfile;

public final class PreviewBody {
   static final float PRESENCE_OMEGA = 18.4F;
   private final PreviewBody.Kind kind;
   private final int slot;
   private final int dynamicsIndex;
   private final float phaseOffset;
   final PreviewWind.Sway sway = new PreviewWind.Sway();
   final Spring presence = Spring.critical(18.4F).epsilon(0.002F);
   LanternBodyProfile profile;
   int links;
   String typeId;
   String modId;
   boolean demo;
   Object customState;
   boolean wanted = true;
   float pivotX;
   float pivotY;
   float pivotZ;
   final float[] segments = new float[48];
   int segmentCount;
   float centreX;
   float centreY;
   float centreZ;
   float screenX;
   float screenY;
   float screenRadius;
   float screenDepth;
   float twistRadians;
   float lift;
   boolean shown;
   final float[] screenPath = new float[18];
   int screenPathPoints;
   float screenPathRadius;
   float outlineLeft;
   float outlineTop;
   float outlineRight;
   float outlineBottom;

   PreviewBody(PreviewBody.Kind kind, int slot, int dynamicsIndex, float phaseOffset) {
      this.kind = kind;
      this.slot = slot;
      this.dynamicsIndex = dynamicsIndex;
      this.phaseOffset = phaseOffset;
   }

   public PreviewBody.Kind kind() {
      return this.kind;
   }

   public int slot() {
      return this.slot;
   }

   int dynamicsIndex() {
      return this.dynamicsIndex;
   }

   public float phaseOffset() {
      return this.phaseOffset;
   }

   public LanternBodyProfile profile() {
      return this.profile;
   }

   public int links() {
      return this.links;
   }

   public String typeId() {
      return this.typeId;
   }

   public String modId() {
      return this.modId;
   }

   public boolean demo() {
      return this.demo;
   }

   public float presence() {
      return this.presence.value();
   }

   public boolean wanted() {
      return this.wanted;
   }

   public PreviewWind.Sway sway() {
      return this.sway;
   }

   public float screenX() {
      return this.screenX;
   }

   public float screenY() {
      return this.screenY;
   }

   public float screenRadius() {
      return this.screenRadius;
   }

   public float outlineLeft() {
      return this.outlineLeft;
   }

   public float outlineTop() {
      return this.outlineTop;
   }

   public float outlineRight() {
      return this.outlineRight;
   }

   public float outlineBottom() {
      return this.outlineBottom;
   }

   public boolean shown() {
      return this.shown;
   }

   public float screenDepth() {
      return this.screenDepth;
   }

   public float centreX() {
      return this.centreX;
   }

   public float centreY() {
      return this.centreY;
   }

   public float centreZ() {
      return this.centreZ;
   }

   public float pivotX() {
      return this.pivotX;
   }

   public float pivotY() {
      return this.pivotY;
   }

   public float pivotZ() {
      return this.pivotZ;
   }

   public float twistRadians() {
      return this.twistRadians;
   }

   public float lift() {
      return this.lift;
   }

   public boolean pushable() {
      return this.wanted && this.shown && this.presence.value() > 0.95F;
   }

   public enum Kind {
      LANTERN(UiSound.PUSH_LANTERN),
      BELL(UiSound.PUSH_BELL),
      SIGN(UiSound.PUSH_SIGN),
      CHAIN(UiSound.PUSH_CHAIN),
      CUSTOM(UiSound.PUSH_LANTERN);

      private final UiSound pushSound;

      Kind(UiSound pushSound) {
         this.pushSound = pushSound;
      }

      public UiSound pushSound() {
         return this.pushSound;
      }
   }
}
