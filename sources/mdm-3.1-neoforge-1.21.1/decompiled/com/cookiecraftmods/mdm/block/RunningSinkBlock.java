package com.cookiecraftmods.mdm.block;

import com.cookiecraftmods.mdm.placement.PrecisePlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public abstract class RunningSinkBlock extends HorizontalFurnitureBlock {
   public static final BooleanProperty RUNNING = BooleanProperty.create("running");
   private static final int DRIP_INTERVAL = 2;
   private final double[][] outlets;

   protected RunningSinkBlock(Properties properties, double outletX) {
      this(properties, new double[][]{{outletX, 16.84, 11.5}});
   }

   protected RunningSinkBlock(Properties properties, double[][] outlets) {
      super(properties);
      this.outlets = outlets;
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(RUNNING, false));
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{RUNNING});
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!level.isClientSide) {
         boolean running = !(Boolean)state.getValue(RUNNING);
         level.setBlock(pos, (BlockState)state.setValue(RUNNING, running), 3);
         if (running) {
            level.scheduleTick(pos, this, 2);
         }
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(RUNNING)) {
         Vec3 offset = PrecisePlacement.offset(level, pos);

         for (double[] source : this.outlets) {
            double[] outlet = WaterOutlets.rotate(source, (Direction)state.getValue(FACING));
            level.sendParticles(
               ParticleTypes.FALLING_WATER,
               pos.getX() + outlet[0] + offset.x,
               pos.getY() + outlet[1] + offset.y,
               pos.getZ() + outlet[2] + offset.z,
               1,
               0.0,
               0.0,
               0.0,
               0.0
            );
         }

         level.scheduleTick(pos, this, 2);
      }
   }

   public boolean isWaterOutlet(BlockState state, BlockPos pos, double x, double y, double z) {
      for (double[] source : this.outlets) {
         double[] outlet = WaterOutlets.rotate(source, (Direction)state.getValue(FACING));
         if (Math.abs(x - pos.getX() - outlet[0]) < 1.0E-6 && Math.abs(y - pos.getY() - outlet[1]) < 1.0E-6 && Math.abs(z - pos.getZ() - outlet[2]) < 1.0E-6) {
            return true;
         }
      }

      return false;
   }
}
