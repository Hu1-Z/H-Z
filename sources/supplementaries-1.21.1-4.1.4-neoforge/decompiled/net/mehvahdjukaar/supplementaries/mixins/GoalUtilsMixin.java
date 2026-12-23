package net.mehvahdjukaar.supplementaries.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.mehvahdjukaar.supplementaries.common.entities.controllers.BoatNodeEvaluator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GoalUtils.class)
public class GoalUtilsMixin {
   @WrapOperation(
      method = "hasMalus",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/pathfinder/WalkNodeEvaluator;getPathTypeStatic(Lnet/minecraft/world/entity/Mob;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/pathfinder/PathType;"
      )
   )
   private static PathType supp$fixNonInstanceCall_IDontCare(Mob mob, BlockPos pos, Operation<PathType> original) {
      NodeEvaluator evaluator = mob.getNavigation().getNodeEvaluator();
      return evaluator instanceof BoatNodeEvaluator ? evaluator.getPathType(mob, pos) : (PathType)original.call(new Object[]{mob, pos});
   }

   @WrapOperation(
      method = "hasMalus",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/PathfinderMob;getPathfindingMalus(Lnet/minecraft/world/level/pathfinder/PathType;)F")
   )
   private static float supp$giveContextToBoatEvaluator(PathfinderMob instance, PathType type, Operation<Float> original) {
      return instance.getNavigation().getNodeEvaluator() instanceof BoatNodeEvaluator be
         ? be.getPathfindingMalus(type, instance)
         : (Float)original.call(new Object[]{instance, type});
   }
}
