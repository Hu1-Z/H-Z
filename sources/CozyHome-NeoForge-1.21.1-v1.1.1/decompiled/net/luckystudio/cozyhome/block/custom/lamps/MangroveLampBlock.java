package net.luckystudio.cozyhome.block.custom.lamps;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MangroveLampBlock extends AbstractLampBlock {
   public static final MapCodec<MangroveLampBlock> CODEC = simpleCodec(MangroveLampBlock::new);
   public static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

   public MangroveLampBlock(Properties settings) {
      super(settings);
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      super.animateTick(state, world, pos, random);
      if ((Boolean)state.getValue(LIT)) {
         double x = pos.getX() + 0.5;
         double y = pos.getY() + 0.75;
         double z = pos.getZ() + 0.5;
         world.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.0, 0.0);
         world.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0.0, 0.0, 0.0);
      }
   }
}
