package com.railwayteam.railways.util;

import com.google.common.collect.ImmutableMap;
import com.railwayteam.railways.util.neoforge.BlockStateUtilsImpl;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class BlockStateUtils {
   private static final Map<Block, DyeColor> WOOL_MAP = ImmutableMap.builder()
      .putAll(
         ImmutableMap.of(
            Blocks.RED_WOOL,
            DyeColor.RED,
            Blocks.ORANGE_WOOL,
            DyeColor.ORANGE,
            Blocks.YELLOW_WOOL,
            DyeColor.YELLOW,
            Blocks.LIME_WOOL,
            DyeColor.LIME,
            Blocks.GREEN_WOOL,
            DyeColor.GREEN,
            Blocks.LIGHT_BLUE_WOOL,
            DyeColor.LIGHT_BLUE,
            Blocks.CYAN_WOOL,
            DyeColor.CYAN,
            Blocks.BLUE_WOOL,
            DyeColor.BLUE
         )
      )
      .putAll(
         ImmutableMap.of(
            Blocks.PURPLE_WOOL,
            DyeColor.PURPLE,
            Blocks.MAGENTA_WOOL,
            DyeColor.MAGENTA,
            Blocks.PINK_WOOL,
            DyeColor.PINK,
            Blocks.BROWN_WOOL,
            DyeColor.BROWN,
            Blocks.BLACK_WOOL,
            DyeColor.BLACK,
            Blocks.GRAY_WOOL,
            DyeColor.GRAY,
            Blocks.LIGHT_GRAY_WOOL,
            DyeColor.LIGHT_GRAY,
            Blocks.WHITE_WOOL,
            DyeColor.WHITE
         )
      )
      .build();
   private static final Map<DyeColor, Block> WOOL_MAP_REVERSE = new HashMap<>();

   public static BlockState trackWith(TrackBlock block, BlockState state) {
      return (BlockState)((BlockState)((BlockState)block.defaultBlockState().setValue(TrackBlock.SHAPE, (TrackShape)state.getValue(TrackBlock.SHAPE)))
            .setValue(TrackBlock.HAS_BE, (Boolean)state.getValue(TrackBlock.HAS_BE)))
         .setValue(ProperWaterloggedBlock.WATERLOGGED, (Boolean)state.getValue(ProperWaterloggedBlock.WATERLOGGED));
   }

   public static SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
      return BlockStateUtilsImpl.getSoundType(state, level, pos, entity);
   }

   public static DyeColor getWoolColor(Block block) {
      return WOOL_MAP.getOrDefault(block, DyeColor.WHITE);
   }

   public static Block getWoolBlock(DyeColor color) {
      return WOOL_MAP_REVERSE.getOrDefault(color, Blocks.WHITE_WOOL);
   }

   public static BlockState blockWithProperties(Block blockSource, BlockState propertySource) {
      return blockWithProperties(blockSource.defaultBlockState(), propertySource);
   }

   public static BlockState blockWithProperties(BlockState blockSource, BlockState propertySource) {
      for (Property property : propertySource.getProperties()) {
         if (blockSource.hasProperty(property)) {
            blockSource = (BlockState)blockSource.setValue(property, propertySource.getValue(property));
         }
      }

      return blockSource;
   }

   static {
      for (Entry<Block, DyeColor> entry : WOOL_MAP.entrySet()) {
         WOOL_MAP_REVERSE.put(entry.getValue(), entry.getKey());
      }
   }
}
