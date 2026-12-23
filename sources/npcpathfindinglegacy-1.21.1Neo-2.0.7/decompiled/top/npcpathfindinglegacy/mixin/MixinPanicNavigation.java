package top.npcpathfindinglegacy.mixin;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.ai.EntityAIPanic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.npcpathfindinglegacy.pathfinding.EnhancedPathNavigator;

@Mixin(value = EntityAIPanic.class, remap = false)
public abstract class MixinPanicNavigation {
   @Shadow
   private PathfinderMob entityCreature;
   @Shadow
   private double randPosX;
   @Shadow
   private double randPosY;
   @Shadow
   private double randPosZ;

   @Inject(method = "canUse", at = @At("HEAD"), cancellable = true, remap = false)
   private void npcpathfindinglegacy$fleeThreat(CallbackInfoReturnable<Boolean> cir) {
      if (this.entityCreature.getTarget() != null && this.entityCreature.getNavigation() instanceof EnhancedPathNavigator navigation && navigation.combatMode()
         )
       {
         Vec3 away = DefaultRandomPos.getPosAway(this.entityCreature, 10, 5, this.entityCreature.getTarget().position());
         if (away != null) {
            this.randPosX = away.x;
            this.randPosY = away.y;
            this.randPosZ = away.z;
            cir.setReturnValue(true);
         }
      }
   }

   @Inject(method = "canContinueToUse", at = @At("HEAD"), cancellable = true, remap = false)
   private void npcpathfindinglegacy$continueBurningEscape(CallbackInfoReturnable<Boolean> cir) {
      if (this.entityCreature.getNavigation() instanceof EnhancedPathNavigator navigation) {
         cir.setReturnValue((this.entityCreature.getTarget() != null || this.entityCreature.isOnFire()) && !navigation.isDone());
      }
   }
}
