package dev.rilith.swinginglanterns.mixin;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.config.LanternOverrideConfig;
import dev.rilith.swinginglanterns.util.BlockStateFactsHolder;
import dev.rilith.swinginglanterns.util.LanternPlayerCollisionControl;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockStateBase.class)
public class AbstractBlockStateMixin implements BlockStateFactsHolder {
   @Unique
   private volatile long swinginglanterns$stateFactsPacked;
   @Unique
   private Object swinginglanterns$addonMemoKept;

   @Override
   public long swinginglanterns$stateFacts() {
      return this.swinginglanterns$stateFactsPacked;
   }

   @Override
   public void swinginglanterns$setStateFacts(long packed) {
      this.swinginglanterns$stateFactsPacked = packed;
   }

   @Override
   public Object swinginglanterns$addonMemo() {
      return this.swinginglanterns$addonMemoKept;
   }

   @Override
   public void swinginglanterns$setAddonMemo(Object memo) {
      this.swinginglanterns$addonMemoKept = memo;
   }

   @Inject(method = "hasBlockEntity", at = @At("HEAD"), cancellable = true)
   private void swinginglanterns$onlyHangingLanternHasBlockEntity(CallbackInfoReturnable<Boolean> cir) {
      BlockState state = (BlockState)this;
      LanternOverrideConfig overrides = SwingingLanterns.LANTERN_OVERRIDE_CONFIG;
      if (overrides != null && overrides.getDecision(state) == LanternOverrideConfig.Decision.FORCE_ENABLE && overrides.acceptsAsHanging(state)) {
         cir.setReturnValue(true);
      } else if (state.getBlock() instanceof LanternBlock) {
         cir.setReturnValue(state.hasProperty(LanternBlock.HANGING) && (Boolean)state.getValue(LanternBlock.HANGING));
      }
   }

   @Inject(
      method = "getCollisionShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void swinginglanterns$allowPlayerPassThroughLanternAssemblies(
      BlockGetter world, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir
   ) {
      BlockState state = (BlockState)this;
      if (LanternPlayerCollisionControl.shouldBypassPlayerCollision(state, world, pos, context)) {
         cir.setReturnValue(Shapes.empty());
      }
   }

   @Inject(
      method = "getCollisionShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/shape/VoxelShape;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void swinginglanterns$allowSubLevelPassThroughLanternAssemblies(BlockGetter world, BlockPos pos, CallbackInfoReturnable<VoxelShape> cir) {
      BlockState state = (BlockState)this;
      if (LanternPlayerCollisionControl.shouldBypassSubLevelCollision(state, world, pos)) {
         cir.setReturnValue(Shapes.empty());
      }
   }
}
