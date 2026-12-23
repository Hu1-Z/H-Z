package top.npcpathfindinglegacy.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import noppes.npcs.ai.EntityAIRangedAttack;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.entity.data.DataAI;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.npcpathfindinglegacy.pathfinding.EnhancedPathNavigator;
import top.npcpathfindinglegacy.tactics.TacticsRuntime;

@Mixin(value = EntityAIRangedAttack.class, remap = false)
public abstract class MixinRangedCombatNavigation {
   @Shadow
   @Final
   private EntityNPCInterface npc;
   @Shadow
   private LivingEntity attackTarget;

   @Inject(method = "tick", at = @At("HEAD"), remap = false)
   private void npcpathfindinglegacy$positionRangedNpc(CallbackInfo ci) {
      if (TacticsRuntime.passiveRanged(this.npc)) {
         if (TacticsRuntime.holdsPosition(this.npc)) {
            this.npc.getNavigation().stop();
         } else {
            this.npc.getNavigation().moveTo(this.attackTarget, 1.0);
         }
      } else if (!TacticsRuntime.active(this.npc)
         && this.npc.ais.onAttack == 0
         && this.attackTarget != null
         && this.attackTarget.isAlive()
         && this.npc.getNavigation() instanceof EnhancedPathNavigator navigation
         && navigation.combatMode()) {
         navigation.moveTo(this.attackTarget, 1.0);
      }
   }

   @Redirect(method = "tick", at = @At(value = "FIELD", target = "Lnoppes/npcs/entity/data/DataAI;directLOS:Z"), remap = false)
   private boolean npcpathfindinglegacy$skipNativeApproach(DataAI ai) {
      return !TacticsRuntime.passiveRanged(this.npc) && ai.directLOS;
   }

   @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;stop()V"), remap = false)
   private void npcpathfindinglegacy$preserveRangedPositioning(PathNavigation navigation) {
      if (!TacticsRuntime.active(this.npc)) {
         if (!(navigation instanceof EnhancedPathNavigator enhanced && enhanced.combatMode())) {
            navigation.stop();
         }
      }
   }

   @Redirect(
      method = "stop",
      at = @At(value = "INVOKE", target = "Lnoppes/npcs/entity/EntityNPCInterface;setTarget(Lnet/minecraft/world/entity/LivingEntity;)V"),
      remap = false
   )
   private void npcpathfindinglegacy$preserveHybridTarget(EntityNPCInterface entity, LivingEntity replacement) {
      LivingEntity current = entity.getTarget();
      if (replacement != null
         || !TacticsRuntime.active(entity) && !TacticsRuntime.noTactic(entity)
         || current == null
         || !current.isAlive()
         || entity.stats.ranged.getMeleeRange() <= 0
         || !entity.isInRange(current, entity.stats.ranged.getMeleeRange())) {
         entity.setTarget(replacement);
      }
   }

   @Redirect(method = "stop", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;stop()V"), remap = false)
   private void npcpathfindinglegacy$preserveHybridMovement(PathNavigation navigation) {
      if (!TacticsRuntime.active(this.npc)) {
         navigation.stop();
      }
   }
}
