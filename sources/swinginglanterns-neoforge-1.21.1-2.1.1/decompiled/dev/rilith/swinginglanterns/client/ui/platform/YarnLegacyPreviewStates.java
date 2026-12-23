package dev.rilith.swinginglanterns.client.ui.platform;

import dev.rilith.swinginglanterns.client.ui.preview.PreviewBlock;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.Property;

public final class YarnLegacyPreviewStates {
   private static volatile Map<PreviewBlock, Object> states;
   private static volatile EnumMap<PreviewBlock, BlockState> byBlock;

   private YarnLegacyPreviewStates() {
   }

   public static Map<PreviewBlock, Object> states() {
      Map<PreviewBlock, Object> built = states;
      if (built == null) {
         build();
         built = states;
      }

      return built;
   }

   public static BlockState state(PreviewBlock block) {
      if (block == null) {
         return null;
      }

      EnumMap<PreviewBlock, BlockState> built = byBlock;
      if (built == null) {
         build();
         built = byBlock;
      }

      return built.get(block);
   }

   private static synchronized void build() {
      if (states == null) {
         EnumMap<PreviewBlock, BlockState> map = new EnumMap<>(PreviewBlock.class);
         map.put(PreviewBlock.BEAM, Blocks.SPRUCE_PLANKS.defaultBlockState());
         map.put(PreviewBlock.CHAIN_LINK, with(Blocks.CHAIN, RotatedPillarBlock.AXIS, Axis.Y));
         map.put(PreviewBlock.LANTERN, with(Blocks.LANTERN, LanternBlock.HANGING, true));
         BlockState bell = with(Blocks.BELL, BellBlock.ATTACHMENT, BellAttachType.CEILING);
         map.put(PreviewBlock.BELL_FRAME, bell);
         map.put(PreviewBlock.BELL_BODY, bell);
         BlockState sign = with(Blocks.OAK_HANGING_SIGN, CeilingHangingSignBlock.ATTACHED, false);
         map.put(PreviewBlock.SIGN_BOARD, sign);
         map.put(PreviewBlock.SIGN_BER, sign);
         byBlock = map;
         states = Collections.unmodifiableMap(new EnumMap<>(map));
      }
   }

   private static <T extends Comparable<T>> BlockState with(Block block, Property<T> property, T value) {
      BlockState state = block.defaultBlockState();
      return state.hasProperty(property) ? (BlockState)state.setValue(property, value) : state;
   }
}
