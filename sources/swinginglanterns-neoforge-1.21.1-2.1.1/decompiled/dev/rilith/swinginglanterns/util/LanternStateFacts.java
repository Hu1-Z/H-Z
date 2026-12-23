package dev.rilith.swinginglanterns.util;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.config.LanternOverrideConfig;
import dev.rilith.swinginglanterns.registry.AddonRegistry;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class LanternStateFacts {
   private static final int NOT_KEPT = 1073741824;

   private LanternStateFacts() {
   }

   public static int of(BlockState state) {
      if (state == null) {
         return 0;
      }

      long epoch = StateFacts.epoch();
      if (state instanceof BlockStateFactsHolder holder) {
         long packed = holder.swinginglanterns$stateFacts();
         if (StateFacts.isCurrent(packed, epoch)) {
            return StateFacts.facts(packed);
         }

         Block block = state.getBlock();
         boolean registered = BuiltInRegistries.BLOCK.getResourceKey(block).isPresent();
         int facts = workOut(state, block, registered);
         if (registered && (facts & 1073741824) == 0) {
            holder.swinginglanterns$setStateFacts(StateFacts.pack(epoch, facts));
         }

         return facts & -1073741825;
      } else {
         Block block = state.getBlock();
         return workOut(state, block, BuiltInRegistries.BLOCK.getResourceKey(block).isPresent()) & -1073741825;
      }
   }

   private static int workOut(BlockState state, Block block, boolean registered) {
      int facts = 0;
      if (state.hasProperty(BlockStateProperties.AXIS)) {
         facts |= 1;
         if (state.getValue(BlockStateProperties.AXIS) == Axis.Y) {
            facts |= 2;
         }

         if (LanternChainHelper.isInChainsTag(state)) {
            facts |= 8;
         }
      }

      if (block instanceof ChainBlock) {
         facts |= 4;
      }

      if (state.hasProperty(LanternBlock.HANGING) && (Boolean)state.getValue(LanternBlock.HANGING)) {
         facts |= 256;
      }

      facts |= AuroraLanternsBlocks.factBits(block);
      facts |= MacawsLightsBlocks.factBits(block);
      LanternOverrideConfig overrides = SwingingLanterns.LANTERN_OVERRIDE_CONFIG;
      if (overrides != null) {
         facts |= overrides.ruleFacts(state, block, registered);
      }

      if (registered && AddonRegistry.hasTypes()) {
         int body = AddonRegistry.terrainBody(state);
         if (body == 1) {
            facts |= 512;
         } else if (body == 2) {
            facts |= 1073741824;
         }
      }

      return facts;
   }
}
