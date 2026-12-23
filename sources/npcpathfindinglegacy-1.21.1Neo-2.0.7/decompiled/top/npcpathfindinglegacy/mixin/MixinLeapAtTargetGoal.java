package top.npcpathfindinglegacy.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.npcpathfindinglegacy.pathfinding.EnhancedPathNavigator;
import top.npcpathfindinglegacy.tactics.TacticsRuntime;

@Mixin(LeapAtTargetGoal.class)
public abstract class MixinLeapAtTargetGoal {
   @Shadow
   @Final
   private Mob mob;

   @Inject(method = {"canUse", "canContinueToUse"}, at = @At("HEAD"), cancellable = true)
   private void npcpathfindinglegacy$preventWallLeap(CallbackInfoReturnable<Boolean> cir) {
      if (this.mob instanceof EntityNPCInterface npc
         && (this.mob.getNavigation() instanceof EnhancedPathNavigator || TacticsRuntime.active(npc) || TacticsRuntime.passiveRanged(npc))) {
         cir.setReturnValue(false);
      }
   }
}
