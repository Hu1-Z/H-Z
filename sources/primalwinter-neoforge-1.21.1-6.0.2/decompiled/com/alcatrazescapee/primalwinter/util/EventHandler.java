package com.alcatrazescapee.primalwinter.util;

import com.alcatrazescapee.primalwinter.blocks.PrimalWinterBlocks;
import com.alcatrazescapee.primalwinter.platform.XPlatform;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.GameRules.BooleanValue;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.slf4j.Logger;

public final class EventHandler {
   private static final Logger LOGGER = LogUtils.getLogger();

   public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
      boolean enable = XPlatform.INSTANCE.config().enableWeatherCommand.getAsBoolean();
      LOGGER.info("Vanilla /weather enabled = {}", enable);
      if (!enable) {
         dispatcher.getRoot().getChildren().removeIf(node -> node.getName().equals("weather"));
         dispatcher.register(
            (LiteralArgumentBuilder)Commands.literal("weather")
               .executes(
                  source -> {
                     ((CommandSourceStack)source.getSource())
                        .sendSuccess(
                           () -> Component.literal("Not even a command can overcome this storm... (This command is disabled by Primal Winter)"), false
                        );
                     return 0;
                  }
               )
         );
      }
   }

   public static void placeExtraSnow(ServerLevel level, ChunkAccess chunk) {
      if (XPlatform.INSTANCE.config().isWinterDimension(level.dimension())
         && XPlatform.INSTANCE.config().enableSnowAccumulationDuringWeather.getAsBoolean()
         && level.random.nextInt(16) == 0) {
         int blockX = chunk.getPos().getMinBlockX();
         int blockZ = chunk.getPos().getMinBlockZ();
         BlockPos pos = level.getHeightmapPos(Types.MOTION_BLOCKING, level.getBlockRandomPos(blockX, 0, blockZ, 15));
         BlockState state = level.getBlockState(pos);
         if (level.getBrightness(LightLayer.BLOCK, pos) < 10 && state.getBlock() == Blocks.SNOW) {
            int layers = (Integer)state.getValue(BlockStateProperties.LAYERS);
            if (layers < 5) {
               level.setBlockAndUpdate(pos, (BlockState)state.setValue(BlockStateProperties.LAYERS, 1 + layers));
            }

            BlockPos belowPos = pos.below();
            BlockState belowState = level.getBlockState(belowPos);
            Block replacementBlock = PrimalWinterBlocks.SNOWY_TERRAIN_BLOCKS.getOrDefault(belowState.getBlock(), () -> null).get();
            if (replacementBlock != null) {
               level.setBlockAndUpdate(belowPos, replacementBlock.defaultBlockState());
            }
         }
      }
   }

   public static void setLevelToThunder(LevelAccessor maybeLevel) {
      if (maybeLevel instanceof ServerLevel level && XPlatform.INSTANCE.config().isWinterDimension(level.dimension())) {
         NewWorldSavedData.onlyForNewWorlds(level, () -> {
            LOGGER.info("Modifying weather for world {}", level.dimension().location());
            level.setWeatherParameters(0, Integer.MAX_VALUE, true, true);
            ((BooleanValue)level.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE)).set(false, level.getServer());
         });
      }
   }

   public static void onPlayerJoinWorld(ServerPlayer player) {
      XPlatform.INSTANCE.config().syncTo(player);
   }
}
