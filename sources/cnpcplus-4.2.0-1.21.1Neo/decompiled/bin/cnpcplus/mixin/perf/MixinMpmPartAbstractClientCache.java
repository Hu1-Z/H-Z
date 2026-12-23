package bin.cnpcplus.mixin.perf;

import java.util.Map;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.client.parts.ModelPartWrapper;
import noppes.npcs.client.parts.MpmPartAbstractClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@OnlyIn(Dist.CLIENT)
@Mixin(value = MpmPartAbstractClient.class, remap = false)
public abstract class MixinMpmPartAbstractClientCache {
   @Shadow(remap = false)
   protected Map<String, ModelPartWrapper> defaultPose;
   @Unique
   private ModelPartWrapper cnpcplus$rightLeg;
   @Unique
   private ModelPartWrapper cnpcplus$leftLeg;
   @Unique
   private ModelPartWrapper cnpcplus$rightArm;
   @Unique
   private ModelPartWrapper cnpcplus$leftArm;
   @Unique
   private ModelPartWrapper cnpcplus$rightWing;
   @Unique
   private ModelPartWrapper cnpcplus$leftWing;
   @Unique
   private int cnpcplus$poseSize = -1;
   @Unique
   private int cnpcplus$resolvedMask;

   @Inject(method = "getPart", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$cachedLookup(String name, CallbackInfoReturnable<ModelPartWrapper> cir) {
      Map<String, ModelPartWrapper> pose = this.defaultPose;
      if (pose != null) {
         int size = pose.size();
         if (size != this.cnpcplus$poseSize) {
            this.cnpcplus$poseSize = size;
            this.cnpcplus$resolvedMask = 0;
            this.cnpcplus$rightLeg = null;
            this.cnpcplus$leftLeg = null;
            this.cnpcplus$rightArm = null;
            this.cnpcplus$leftArm = null;
            this.cnpcplus$rightWing = null;
            this.cnpcplus$leftWing = null;
         }

         int slot;
         if (name == "right_leg") {
            slot = 0;
         } else if (name == "left_leg") {
            slot = 1;
         } else if (name == "right_arm") {
            slot = 2;
         } else if (name == "left_arm") {
            slot = 3;
         } else if (name == "right_wing") {
            slot = 4;
         } else {
            if (name != "left_wing") {
               return;
            }

            slot = 5;
         }

         int bit = 1 << slot;
         if ((this.cnpcplus$resolvedMask & bit) != 0) {
            cir.setReturnValue(this.cnpcplus$slot(slot));
         } else {
            ModelPartWrapper resolved = pose.get(name);
            this.cnpcplus$store(slot, resolved);
            this.cnpcplus$resolvedMask |= bit;
            cir.setReturnValue(resolved);
         }
      }
   }

   @Unique
   private ModelPartWrapper cnpcplus$slot(int slot) {
      return switch (slot) {
         case 0 -> this.cnpcplus$rightLeg;
         case 1 -> this.cnpcplus$leftLeg;
         case 2 -> this.cnpcplus$rightArm;
         case 3 -> this.cnpcplus$leftArm;
         case 4 -> this.cnpcplus$rightWing;
         default -> this.cnpcplus$leftWing;
      };
   }

   @Unique
   private void cnpcplus$store(int slot, ModelPartWrapper value) {
      switch (slot) {
         case 0:
            this.cnpcplus$rightLeg = value;
            break;
         case 1:
            this.cnpcplus$leftLeg = value;
            break;
         case 2:
            this.cnpcplus$rightArm = value;
            break;
         case 3:
            this.cnpcplus$leftArm = value;
            break;
         case 4:
            this.cnpcplus$rightWing = value;
            break;
         default:
            this.cnpcplus$leftWing = value;
      }
   }
}
