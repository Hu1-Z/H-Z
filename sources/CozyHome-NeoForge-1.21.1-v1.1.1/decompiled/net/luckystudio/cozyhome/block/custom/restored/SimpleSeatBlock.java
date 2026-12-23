package net.luckystudio.cozyhome.block.custom.restored;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SimpleSeatBlock extends SimpleHorizontalBlock implements SeatBlock {
   public static final MapCodec<SimpleSeatBlock> CODEC = simpleCodec(settings -> new SimpleSeatBlock(0.5F, settings));
   public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
   private static final VoxelShape STUMP_SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 8.0, 14.0);
   private final float seatHeight;

   public SimpleSeatBlock(float seatHeight, Properties settings) {
      super(settings);
      this.seatHeight = seatHeight;
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(FACING, Direction.NORTH)).setValue(TRIGGERED, false)
      );
   }

   @Override
   protected MapCodec<? extends Block> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{TRIGGERED});
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return STUMP_SHAPE;
   }

   protected VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return STUMP_SHAPE;
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      return SeatBlock.sitDown(state, world, pos, player);
   }

   @Override
   public float getSeatRotation(BlockState state, Level world, BlockPos pos) {
      return ((Direction)state.getValue(FACING)).toYRot();
   }

   @Override
   public float getSeatHeight(BlockState state) {
      return this.seatHeight;
   }
}
