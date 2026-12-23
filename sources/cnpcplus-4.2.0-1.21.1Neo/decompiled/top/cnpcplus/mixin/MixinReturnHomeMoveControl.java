package top.cnpcplus.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.ai.ReturnHomeState;

@Mixin(value = MoveControl.class, remap = false)
public abstract class MixinReturnHomeMoveControl {
   @Shadow
   @Final
   protected Mob mob;

   @Shadow
   public abstract void setWantedPosition(double var1, double var3, double var5, double var7);

   @Inject(method = "tick", at = @At("HEAD"), require = 1)
   private void cnpcplus$walkFinalGap(CallbackInfo ci) {
      if (this.mob instanceof EntityNPCInterface npc) {
         Vec3 target = ReturnHomeState.finalApproach(npc);
         if (target != null) {
            npc.setXxa(0.0F);
            if (ReturnHomeState.arrived(npc, target)) {
               this.setWantedPosition(npc.getX(), npc.getY(), npc.getZ(), 0.0);
               npc.setDeltaMovement(0.0, npc.getDeltaMovement().y, 0.0);
            } else {
               double distance = Math.hypot(target.x - npc.getX(), target.z - npc.getZ());
               double speed = npc.getAttributeValue(Attributes.MOVEMENT_SPEED);
               double speedModifier = speed > 0.0 ? Math.min(1.0, distance * 0.6 / (speed * Math.max(1.0, npc.getSpeed()))) : 0.0;
               this.setWantedPosition(target.x, target.y, target.z, speedModifier);
            }
         }
      }
   }
}
