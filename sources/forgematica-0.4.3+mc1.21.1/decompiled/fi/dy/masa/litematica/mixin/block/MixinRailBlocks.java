package fi.dy.masa.litematica.mixin.block;

import fi.dy.masa.litematica.config.Configs;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.DetectorRailBlock;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.RailShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({RailBlock.class, DetectorRailBlock.class, PoweredRailBlock.class})
public abstract class MixinRailBlocks extends BaseRailBlock {
   protected MixinRailBlocks(boolean disableCorners, Properties builder) {
      super(disableCorners, builder);
   }

   @Inject(
      method = "rotate(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/Rotation;)Lnet/minecraft/world/level/block/state/BlockState;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void litematica_fixRailRotation(BlockState state, Rotation rot, CallbackInfoReturnable<BlockState> cir) {
      if (Configs.Generic.FIX_RAIL_ROTATION.getBooleanValue() && rot == Rotation.CLOCKWISE_180) {
         RailShape shape = null;
         if (this instanceof RailBlock) {
            shape = (RailShape)state.getValue(RailBlock.SHAPE);
         } else if (this instanceof DetectorRailBlock) {
            shape = (RailShape)state.getValue(DetectorRailBlock.SHAPE);
         } else if (this instanceof PoweredRailBlock) {
            shape = (RailShape)state.getValue(PoweredRailBlock.SHAPE);
         }

         if (shape == RailShape.EAST_WEST || shape == RailShape.NORTH_SOUTH) {
            cir.setReturnValue(state);
            cir.cancel();
         }
      }
   }
}
