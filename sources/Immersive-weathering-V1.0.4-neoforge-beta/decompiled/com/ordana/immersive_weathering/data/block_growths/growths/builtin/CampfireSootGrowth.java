package com.ordana.immersive_weathering.data.block_growths.growths.builtin;

import com.ordana.immersive_weathering.data.block_growths.TickSource;
import com.ordana.immersive_weathering.reg.ModBlocks;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class CampfireSootGrowth extends BuiltinBlockGrowth {
   public CampfireSootGrowth(String name, @Nullable HolderSet<Block> owners, List<TickSource> sources, float chance) {
      super(name, owners, sources, chance);
   }

   @Override
   public void tryGrowing(BlockPos pos, BlockState state, ServerLevel level, Supplier<Holder<Biome>> biome) {
      if (this.growthChance == 1.0F || level.random.nextFloat() < this.growthChance) {
         if (state.getBlock() instanceof CampfireBlock && (Boolean)state.getValue(CampfireBlock.LIT)) {
            RandomSource random = level.random;
            int smokeHeight = state.getValue(CampfireBlock.SIGNAL_FIRE) ? 23 : 8;
            FireSootGrowth.spawnSootAboveFire(level, pos, smokeHeight);
            BlockPos sootBlock = pos.above(random.nextInt(smokeHeight) + 1);
            int rand = random.nextInt(4);
            Direction sootDir = Direction.from2DDataValue(rand);
            BlockPos testPos = sootBlock.relative(sootDir);
            BlockState testBlock = level.getBlockState(testPos);
            if (Block.isFaceFull(testBlock.getCollisionShape(level, testPos), sootDir.getOpposite())) {
               BlockState currentState = level.getBlockState(sootBlock);
               if (currentState.is(ModBlocks.SOOT.get())) {
                  level.setBlock(sootBlock, (BlockState)currentState.setValue((Property)PipeBlock.PROPERTY_BY_DIRECTION.get(sootDir), true), 2);
               } else if (currentState.isAir()) {
                  level.setBlock(
                     sootBlock, (BlockState)ModBlocks.SOOT.get().defaultBlockState().setValue((Property)PipeBlock.PROPERTY_BY_DIRECTION.get(sootDir), true), 2
                  );
               }
            }
         }
      }
   }
}
