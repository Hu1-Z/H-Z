package fi.dy.masa.litematica.mixin.block;

import fi.dy.masa.litematica.config.Configs;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.StairsShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StairBlock.class)
public abstract class MixinStairsBlock extends Block {
   public MixinStairsBlock(Properties settings) {
      super(settings);
   }

   @Inject(
      method = "mirror(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/Mirror;)Lnet/minecraft/world/level/block/state/BlockState;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void litematica_fixStairsMirror(BlockState state, Mirror mirror, CallbackInfoReturnable<BlockState> cir) {
      if (Configs.Generic.FIX_STAIRS_MIRROR.getBooleanValue()) {
         Direction direction = (Direction)state.getValue(StairBlock.FACING);
         StairsShape stairShape = (StairsShape)state.getValue(StairBlock.SHAPE);
         if (direction.getAxis() == Axis.X && mirror == Mirror.FRONT_BACK) {
            cir.setReturnValue(switch (stairShape) {
               case INNER_LEFT -> (BlockState)state.rotate(Rotation.CLOCKWISE_180).setValue(StairBlock.SHAPE, StairsShape.INNER_RIGHT);
               case INNER_RIGHT -> (BlockState)state.rotate(Rotation.CLOCKWISE_180).setValue(StairBlock.SHAPE, StairsShape.INNER_LEFT);
               case OUTER_LEFT -> (BlockState)state.rotate(Rotation.CLOCKWISE_180).setValue(StairBlock.SHAPE, StairsShape.OUTER_RIGHT);
               case OUTER_RIGHT -> (BlockState)state.rotate(Rotation.CLOCKWISE_180).setValue(StairBlock.SHAPE, StairsShape.OUTER_LEFT);
               default -> state.rotate(Rotation.CLOCKWISE_180);
            });
            cir.cancel();
         } else if (direction.getAxis() == Axis.X && mirror == Mirror.LEFT_RIGHT || direction.getAxis() == Axis.Z && mirror == Mirror.FRONT_BACK) {
            cir.setReturnValue(switch (stairShape) {
               case INNER_LEFT -> (BlockState)state.setValue(StairBlock.SHAPE, StairsShape.INNER_RIGHT);
               case INNER_RIGHT -> (BlockState)state.setValue(StairBlock.SHAPE, StairsShape.INNER_LEFT);
               case OUTER_LEFT -> (BlockState)state.setValue(StairBlock.SHAPE, StairsShape.OUTER_RIGHT);
               case OUTER_RIGHT -> (BlockState)state.setValue(StairBlock.SHAPE, StairsShape.OUTER_LEFT);
               default -> state;
            });
            cir.cancel();
         }
      }
   }
}
