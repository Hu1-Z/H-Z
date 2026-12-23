package net.luckystudio.cozyhome.block.custom.lamps;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.util.enums.VerticalLinearConnectionBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class IronLampBlock extends AbstractLampBlock {
   public static final MapCodec<IronLampBlock> CODEC = simpleCodec(IronLampBlock::new);
   public static final VoxelShape SINGLE_SHAPE = Shapes.or(Block.box(5.0, 0.0, 5.0, 11.0, 14.0, 11.0), Block.box(3.0, 2.0, 3.0, 13.0, 12.0, 13.0));
   public static final VoxelShape MIDDLE_SHAPE = Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);
   public static final VoxelShape BOTTOM_SHAPE = Shapes.or(MIDDLE_SHAPE, Block.box(4.0, 0.0, 4.0, 12.0, 4.0, 12.0));

   public IronLampBlock(Properties settings) {
      super(settings);
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return switch ((VerticalLinearConnectionBlock)state.getValue(CONNECTION)) {
         case MIDDLE -> MIDDLE_SHAPE;
         case TAIL -> BOTTOM_SHAPE;
         default -> SINGLE_SHAPE;
      };
   }

   @Override
   protected int getDefaultDyeColor() {
      return -1005508;
   }
}
