package software.bernie.geckolib.animation.keyframe.event.data;

import java.util.Objects;

public class CustomInstructionKeyframeData extends KeyFrameData {
   private final String instructions;

   public CustomInstructionKeyframeData(double startTick, String instructions) {
      super(startTick);
      this.instructions = instructions;
   }

   public String getInstructions() {
      return this.instructions;
   }

   @Override
   public boolean equals(Object obj) {
      return super.equals(obj) && obj instanceof CustomInstructionKeyframeData other && this.instructions.equals(other.instructions);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.getStartTick(), this.instructions);
   }
}
