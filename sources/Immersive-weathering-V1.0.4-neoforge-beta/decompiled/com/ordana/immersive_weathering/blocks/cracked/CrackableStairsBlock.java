package com.ordana.immersive_weathering.blocks.cracked;

import com.ordana.immersive_weathering.util.Weatherable;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;

public class CrackableStairsBlock extends CrackedStairsBlock {
   public CrackableStairsBlock(Crackable.CrackLevel crackLevel, Supplier<Block> baseBlockState, Supplier<Item> brickItem, Properties settings) {
      super(crackLevel, baseBlockState, brickItem, settings);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(WEATHERABLE, Weatherable.WeatheringState.FALSE));
   }

   @Override
   public boolean isRandomlyTicking(BlockState state) {
      return this.isWeathering(state);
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
