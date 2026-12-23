package top.cnpcplus.mixin;

import noppes.npcs.controllers.data.MarkData.Mark;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import top.cnpcplus.marks.MarkRotation;

@Mixin(value = Mark.class, remap = false)
public abstract class MixinMarkRotation implements MarkRotation {
   @Unique
   private boolean cnpcplus$horizontal;
   @Unique
   private boolean cnpcplus$vertical;

   @Override
   public boolean cnpcplus$horizontal() {
      return this.cnpcplus$horizontal;
   }

   @Override
   public boolean cnpcplus$vertical() {
      return this.cnpcplus$vertical;
   }

   @Override
   public void cnpcplus$rotation(boolean horizontal, boolean vertical) {
      this.cnpcplus$horizontal = horizontal;
      this.cnpcplus$vertical = vertical;
   }
}
