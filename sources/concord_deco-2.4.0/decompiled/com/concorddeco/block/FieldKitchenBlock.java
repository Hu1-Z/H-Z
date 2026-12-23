package com.concorddeco.block;

import com.concorddeco.block.entity.FieldKitchenBlockEntity;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.init.ModBlockEntities;
import com.concorddeco.platform.Interactions;
import com.concorddeco.shape.DecoShape;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class FieldKitchenBlock extends DecoStructureBlock {
   public static final BooleanProperty LIT = BooleanProperty.create("lit");
   public static final int LIGHT = 9;
   private static final double CHIMNEY_X = 16.94;
   private static final double CHIMNEY_Y = 32.0;
   private static final double CHIMNEY_Z = 11.56;

   public FieldKitchenBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
   }

   public static int light(BlockState state) {
      return state.getValue(LIT) ? 9 : 0;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{LIT});
   }

   @Override
   public BlockState stateFor(Direction facing, int cell) {
      return (BlockState)super.stateFor(facing, cell).setValue(LIT, false);
   }

   @Override
   protected BlockState otherCell(BlockState placed, BlockState cell) {
      return (BlockState)cell.setValue(LIT, (Boolean)placed.getValue(LIT));
   }

   public void setLit(Level level, BlockPos anchor, BlockState state, boolean lit) {
      Direction facing = (Direction)state.getValue(FACING);

      for (int i = 0; i < this.shape.cellCount(); i++) {
         BlockPos pos = this.cellPos(anchor, facing, i);
         BlockState cell = level.getBlockState(pos);
         if (cell.is(this) && this.cellOf(cell) == i && (Boolean)cell.getValue(LIT) != lit) {
            level.setBlock(pos, (BlockState)cell.setValue(LIT, lit), 3);
         }
      }
   }

   public static Vec3 chimneyTop(BlockPos anchor, Direction facing) {
      return DecoShape.point(16.94, 32.0, 11.56, facing).add(Vec3.atLowerCornerOf(anchor));
   }

   @Override
   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(anchor) instanceof FieldKitchenBlockEntity kitchen) {
         Interactions.openMenu(serverPlayer, kitchen, buffer -> buffer.writeBlockPos(anchor));
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return this.cellOf(state) == 0 ? new FieldKitchenBlockEntity(pos, state) : null;
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return !level.isClientSide && type == ModBlockEntities.FIELD_KITCHEN.get() ? FieldKitchenBlockEntity::serverTick : null;
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(LIT) && this.cellOf(state) == 0) {
         Vec3 top = chimneyTop(pos, (Direction)state.getValue(FACING));
         if (random.nextFloat() < 0.6F) {
            level.addAlwaysVisibleParticle(
               ParticleTypes.CAMPFIRE_COSY_SMOKE,
               true,
               top.x + (random.nextDouble() - 0.5) * 0.1,
               top.y,
               top.z + (random.nextDouble() - 0.5) * 0.1,
               0.0,
               0.06,
               0.0
            );
         }

         if (random.nextFloat() < 0.3F) {
            level.addParticle(ParticleTypes.SMOKE, top.x, top.y, top.z, 0.0, 0.05, 0.0);
         }
      }
   }
}
