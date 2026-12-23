package software.bernie.geckolib.animation.keyframe.event.data;

import java.util.Objects;

public class SoundKeyframeData extends KeyFrameData {
   private final String sound;

   public SoundKeyframeData(Double startTick, String sound) {
      super(startTick);
      this.sound = sound;
   }

   public String getSound() {
      return this.sound;
   }

   @Override
   public boolean equals(Object obj) {
      return super.equals(obj) && obj instanceof SoundKeyframeData other && this.sound.equals(other.sound);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.getStartTick(), this.sound);
   }
}
