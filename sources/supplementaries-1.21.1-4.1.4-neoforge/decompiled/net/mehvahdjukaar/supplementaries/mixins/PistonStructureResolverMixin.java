package net.mehvahdjukaar.supplementaries.mixins;

import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import java.util.Set;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.ICooperativePistons;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.PistonCooperationState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PistonStructureResolver.class)
public abstract class PistonStructureResolverMixin implements ICooperativePistons {
   @Unique
   private final PistonCooperationState supp$cooperationState = new PistonCooperationState();
   @Shadow
   @Final
   private List<BlockPos> toPush;
   @Shadow
   @Final
   private BlockPos pistonPos;

   @Override
   public void supp$setCooperators(Set<BlockPos> cooperators, Direction pistonDirection, boolean extending) {
      this.supp$cooperationState.setCooperators(cooperators, pistonDirection, extending);
   }

   @Override
   public PistonCooperationState supp$getCooperationState() {
      return this.supp$cooperationState;
   }

   @ModifyReturnValue(method = "resolve", at = @At("RETURN"))
   private boolean supp$checkCooperators(boolean original) {
      return this.supp$cooperationState.keepContributorsAndCheckPushLimit(original, this.pistonPos, this.toPush);
   }

   @WrapOperation(method = "addBlockLine", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;equals(Ljava/lang/Object;)Z"))
   private boolean supp$wrapPistonEqualsCheck(BlockPos candidate, Object pistonPosArg, Operation<Boolean> original) {
      return this.supp$cooperationState.isAnyMovingPiston((Boolean)original.call(new Object[]{candidate, pistonPosArg}), candidate);
   }

   @WrapOperation(
      method = "addBlockLine",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
      )
   )
   private BlockState supp$hideCooperatorHeads(Level level, BlockPos pos, Operation<BlockState> original) {
      return this.supp$cooperationState.hideCooperatorHeads((BlockState)original.call(new Object[]{level, pos}), pos);
   }

   @ModifyExpressionValue(method = "addBlockLine", at = @At("MIXINEXTRAS:EXPRESSION"), require = 2)
   @Expression("? > @(12)")
   private int supp$modifyTrailingLimit(int original) {
      return this.supp$cooperationState.getPushLimit();
   }

   @ModifyExpressionValue(method = "addBlockLine", at = @At("MIXINEXTRAS:EXPRESSION"), require = 1)
   @Expression("? >= @(12)")
   private int supp$modifyForwardLimit(int original) {
      return this.supp$cooperationState.getPushLimit();
   }
}
