package com.ordana.immersive_weathering.blocks.cracked;

import com.ordana.immersive_weathering.util.Weatherable;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CrackableWallBlock extends CrackedWallBlock {
   public CrackableWallBlock(Crackable.CrackLevel crackLevel, Supplier<Item> brickItem, Properties settings) {
      super(crackLevel, brickItem, settings);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(WEATHERABLE, Weatherable.WeatheringState.FALSE));
   }

   public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
      return super.getShape((BlockState)state.setValue(WEATHERABLE, Weatherable.WeatheringState.FALSE), getter, pos, context);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
      return super.getCollisionShape((BlockState)state.setValue(WEATHERABLE, Weatherable.WeatheringState.FALSE), getter, pos, context);
   }

   @Override
   public boolean isWeathering(BlockState state) {
      return state.hasProperty(WEATHERABLE) && ((Weatherable.WeatheringState)state.getValue(WEATHERABLE)).isWeathering();
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> stateBuilder) {
      super.createBlockStateDefinition(stateBuilder);
      stateBuilder.add(new Property[]{WEATHERABLE});
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos neighbor, boolean isMoving) {
      this.updateWeatheredStateOnNeighborChanged(state, level, pos);
   }

   public BlockState getStateForPlacement(BlockPlaceContext placeContext) {
      BlockState state = super.getStateForPlacement(placeContext);
      return this.getWeatheredStateForPlacement(state, placeContext.getClickedPos(), placeContext.getLevel());
   }

   public void randomTick(BlockState state, ServerLevel serverLevel, BlockPos pos, RandomSource random) {
      this.tryWeather(state, serverLevel, pos, random);
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      level.updateNeighborsAt(pos, this);
   }
}
