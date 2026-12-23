package com.ordana.immersive_weathering.data.block_growths.growths.builtin;

import com.ordana.immersive_weathering.blocks.IcicleBlock;
import com.ordana.immersive_weathering.data.block_growths.TickSource;
import com.ordana.immersive_weathering.mixins.accessors.IceInvoker;
import com.ordana.immersive_weathering.reg.ModBlocks;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import org.jetbrains.annotations.Nullable;

public class IceGrowth extends BuiltinBlockGrowth {
   public IceGrowth(String name, @Nullable HolderSet<Block> owners, List<TickSource> sources, float chance) {
      super(name, owners, sources, chance);
   }

   @Override
   public void tryGrowing(BlockPos pos, BlockState state, ServerLevel level, Supplier<Holder<Biome>> b) {
      if (this.growthChance == 1.0F || level.random.nextFloat() < this.growthChance) {
         RandomSource random = level.random;
         if (random.nextFloat() < 0.003F) {
            BlockPos icePos = pos.below();
            if (level.getBlockState(icePos).is(Blocks.AIR)) {
               Biome biome = (Biome)b.get().value();
               if (biome.coldEnoughToSnow(pos)
                  && (level.getFluidState(pos.above()).is(FluidTags.WATER) || level.isDay() && !level.isRaining() && !level.isThundering())) {
                  level.setBlockAndUpdate(
                     icePos,
                     (BlockState)((BlockState)ModBlocks.ICICLE.get().defaultBlockState().setValue(BlockStateProperties.VERTICAL_DIRECTION, Direction.DOWN))
                        .setValue(IcicleBlock.THICKNESS, DripstoneThickness.TIP)
                  );
               }
            }
         }

         if (state.getBlock() instanceof IceInvoker ice && level.dimensionType().ultraWarm()) {
            level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.3F, 2.9F + (random.nextFloat() - random.nextFloat()) * 0.6F);
            float i = pos.getX() + 0.5F;
            float j = pos.getY() + 0.5F;
            float k = pos.getZ() + 0.5F;
            level.sendParticles(ParticleTypes.LARGE_SMOKE, i, j, k, 12, 0.2, 0.2, 0.2, 0.0);
            ice.invokeMelt(state, level, pos);
         }
      }
   }
}
