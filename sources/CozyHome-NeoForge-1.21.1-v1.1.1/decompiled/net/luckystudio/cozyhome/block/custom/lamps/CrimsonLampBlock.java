package net.luckystudio.cozyhome.block.custom.lamps;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.util.enums.VerticalLinearConnectionBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CrimsonLampBlock extends AbstractLampBlock {
   public static final MapCodec<CrimsonLampBlock> CODEC = simpleCodec(CrimsonLampBlock::new);
   public static final VoxelShape TOP_PIECE = Block.box(2.0, 8.0, 2.0, 14.0, 14.0, 14.0);
   public static final VoxelShape POT = Block.box(4.0, 0.0, 4.0, 12.0, 6.0, 12.0);
   public static final VoxelShape SINGLE_SHAPE = Shapes.or(TOP_PIECE, new VoxelShape[]{Block.box(5.0, 6.0, 5.0, 11.0, 8.0, 11.0), POT});
   public static final VoxelShape TOP_SHAPE = Shapes.or(TOP_PIECE, Block.box(5.0, 0.0, 5.0, 11.0, 8.0, 11.0));
   public static final VoxelShape MIDDLE_SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 16.0, 11.0);
   public static final VoxelShape BOTTOM_SHAPE = Shapes.or(POT, Block.box(5.0, 2.0, 5.0, 11.0, 16.0, 11.0));

   public CrimsonLampBlock(Properties settings) {
      super(settings);
   }

   protected MapCodec<? extends CrimsonLampBlock> codec() {
      return CODEC;
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return switch ((VerticalLinearConnectionBlock)state.getValue(CONNECTION)) {
         case HEAD -> TOP_SHAPE;
         case MIDDLE -> MIDDLE_SHAPE;
         case TAIL -> BOTTOM_SHAPE;
         default -> SINGLE_SHAPE;
      };
   }

   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(LIT)) {
         int i = pos.getX();
         int j = pos.getY();
         int k = pos.getZ();
         double d = i + random.nextDouble();
         double e = j + 0.7;
         double f = k + random.nextDouble();
         world.addParticle(ParticleTypes.CRIMSON_SPORE, d, e, f, 0.0, 0.0, 0.0);
      }
   }
}
