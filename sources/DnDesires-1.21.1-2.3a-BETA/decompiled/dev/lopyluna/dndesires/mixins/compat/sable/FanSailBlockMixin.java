package dev.lopyluna.dndesires.mixins.compat.sable;

import com.simibubi.create.foundation.block.WrenchableDirectionalBlock;
import dev.lopyluna.dndesires.compat.sable.FanSailParticles;
import dev.lopyluna.dndesires.content.blocks.FanSailBlock;
import dev.ryanhcode.sable.api.block.BlockSubLevelCustomCenterOfMass;
import dev.ryanhcode.sable.api.block.BlockSubLevelLiftProvider;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3dc;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FanSailBlock.class)
public abstract class FanSailBlockMixin extends WrenchableDirectionalBlock implements BlockSubLevelLiftProvider, BlockSubLevelCustomCenterOfMass {
   public FanSailBlockMixin(Properties properties) {
      super(properties);
   }

   @NotNull
   public Direction sable$getNormal(BlockState state) {
      return ((Direction)state.getValue(BlockStateProperties.FACING)).getOpposite();
   }

   public Vector3dc getCenterOfMass(BlockGetter blockGetter, BlockState state) {
      return JOMLConversion.HALF;
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      FanSailParticles.track(level, pos, state);
   }
}
