package dev.rilith.swinginglanterns.util;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import dev.rilith.swinginglanterns.client.util.FreeChainColumns;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.config.LanternOverrideConfig;
import dev.rilith.swinginglanterns.registry.SwingingLanternBlockEntityTypes;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class LanternChainHelper {
   public static final int MAX_CHAIN_SEGMENTS = 32;
   private static final Map<Block, Boolean> BUILT_IN_LANTERN_CACHE = new ConcurrentHashMap<>();
   private static final TagKey<Block> CHAINS_TAG = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("minecraft", "chains"));
   private static final TagKey<Block> LANTERNS_TAG = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("minecraft", "lanterns"));

   private LanternChainHelper() {
   }

   public static boolean isVerticalChain(BlockState state) {
      return state != null && StateFacts.isVerticalChain(LanternStateFacts.of(state));
   }

   public static boolean isChain(BlockState state) {
      return state != null && StateFacts.isChain(LanternStateFacts.of(state));
   }

   static boolean isInChainsTag(BlockState state) {
      return LanternOverrideConfig.isInTag(state, CHAINS_TAG);
   }

   public static BlockState asVerticalChain(BlockState state) {
      return isChain(state) && state.hasProperty(BlockStateProperties.AXIS) ? (BlockState)state.setValue(BlockStateProperties.AXIS, Axis.Y) : state;
   }

   public static boolean isBuiltInLantern(Block block) {
      return block == null
         ? false
         : BUILT_IN_LANTERN_CACHE.computeIfAbsent(block, b -> BuiltInLanternIds.isLantern(BuiltInRegistries.BLOCK.getKey(b).toString()));
   }

   public static boolean mayOwnBlockEntity(BlockState state) {
      if (state == null) {
         return false;
      }

      Block block = state.getBlock();
      return block instanceof LanternBlock || !(block instanceof EntityBlock);
   }

   public static boolean isHangingLantern(BlockState state) {
      return state != null && isHangingLantern(state, LanternStateFacts.of(state));
   }

   private static boolean isHangingLantern(BlockState state, int facts) {
      return (facts & 256) != 0
         && (state.getBlock() instanceof LanternBlock || LanternOverrideConfig.isInTag(state, LANTERNS_TAG) || isBuiltInLantern(state.getBlock()));
   }

   public static boolean shouldHideStaticLanternEntirely(BlockState state) {
      LanternOverrideConfig overrides = SwingingLanterns.LANTERN_OVERRIDE_CONFIG;
      return overrides != null && overrides.staticLanternMode == LanternOverrideConfig.StaticLanternMode.INVISIBLE && isSupportedHangingLantern(state);
   }

   public static boolean isSupportedHangingLantern(BlockState state) {
      if (state == null) {
         return false;
      }

      int facts = LanternStateFacts.of(state);
      LanternOverrideConfig overrides = SwingingLanterns.LANTERN_OVERRIDE_CONFIG;
      int rule = StateFacts.lanternTypeRule(facts, overrides != null);
      if (rule == 1) {
         return false;
      }

      Block block = state.getBlock();
      if ((facts & 1024) != 0 && block instanceof EntityBlock && !(block instanceof LanternBlock)) {
         AuroraLanternsBlocks.Kind aurora = AuroraLanternsBlocks.kind(block);
         if (aurora == AuroraLanternsBlocks.Kind.CEILING_CHANDELIER) {
            return AuroraLanternsBlocks.isChandelierTakeoverEnabled();
         }

         if (aurora != AuroraLanternsBlocks.Kind.NONE) {
            return false;
         }
      }

      if (rule == 2) {
         return overrides != null && overrides.acceptsAsHanging(state);
      }

      if (!isHangingLantern(state, facts)) {
         return false;
      }

      BlockEntityType<SwingingLanternBlockEntity> lantern = SwingingLanternBlockEntityTypes.LANTERN;
      return lantern != null && lantern.isValid(state);
   }

   public static int countChainAbove(BlockGetter world, BlockPos lanternPos) {
      return countChainAbove(world, lanternPos, 32);
   }

   public static int countChainAbove(BlockGetter world, BlockPos lanternPos, int maxSegments) {
      return countChainAbove(world, lanternPos, maxSegments, false);
   }

   public static int countChainAbove(BlockGetter world, BlockPos lanternPos, int maxSegments, boolean allowRotatedChainStates) {
      return countChainAbove(world, lanternPos, maxSegments, allowRotatedChainStates, null);
   }

   public static int countChainAbove(BlockGetter world, BlockPos lanternPos, int maxSegments, boolean allowRotatedChainStates, BlockState[] read) {
      if (world != null && maxSegments > 0) {
         MutableBlockPos cursor = lanternPos.mutable();
         int count = 0;

         for (int i = 0; i < maxSegments; i++) {
            cursor.move(Direction.UP);
            BlockState state = world.getBlockState(cursor);
            if (read != null) {
               read[i + 1] = state;
            }

            if (allowRotatedChainStates ? !isChain(state) : !isVerticalChain(state)) {
               break;
            }

            count++;
         }

         return count;
      } else {
         return 0;
      }
   }

   public static boolean isChainConnectedToLantern(BlockGetter world, BlockPos chainPos) {
      return isChainConnectedToLantern(world, chainPos, 32);
   }

   public static boolean isChainConnectedToLantern(BlockGetter world, BlockPos chainPos, int maxSegments) {
      if (world == null || maxSegments <= 0) {
         return false;
      } else {
         return !isVerticalChain(world.getBlockState(chainPos)) ? false : walkDownToLantern(world, chainPos, maxSegments);
      }
   }

   public static boolean isChainBelowConnectedToLantern(BlockGetter world, BlockPos chainPos) {
      return world != null && walkDownToLantern(world, chainPos, 32);
   }

   public static boolean isChainBelowConnectedToPassThroughLantern(BlockGetter world, BlockPos chainPos, boolean clientSide) {
      if (world == null) {
         return false;
      }

      BlockState below = findStateBelowChain(world, chainPos, 32);
      return isPassThroughLantern(below, clientSide) || isCeilingHangingSign(below);
   }

   public static boolean isPassThroughLantern(BlockState state, boolean clientSide) {
      if (state == null) {
         return false;
      } else {
         Block block = state.getBlock();
         if (block instanceof EntityBlock && !(block instanceof LanternBlock) && AuroraLanternsBlocks.isCeilingChandelier(block)) {
            LanternOverrideConfig overrides = SwingingLanterns.LANTERN_OVERRIDE_CONFIG;
            return (overrides == null || overrides.getDecision(state) != LanternOverrideConfig.Decision.FORCE_DISABLE)
               && LanternPassThroughExemptions.mayPassCeilingChandelier(clientSide);
         } else {
            return isSupportedHangingLantern(state) && !LanternPassThroughExemptions.isExempt(block);
         }
      }
   }

   public static boolean isFreeHangingChain(BlockGetter world, BlockPos pos) {
      if (world != null && pos != null) {
         MutableBlockPos cursor = pos.mutable();
         int below = 0;

         while (isVerticalChain(world.getBlockState(cursor.move(Direction.DOWN)))) {
            if (++below > 32) {
               return false;
            }
         }

         final int x = pos.getX();
         final int z = pos.getZ();
         final MutableBlockPos probe = new MutableBlockPos();
         int links = FreeChainColumns.linksAbove(new FreeChainColumns.View() {
            @Override
            public boolean isUprightChain(int y) {
               return LanternChainHelper.isVerticalChain(world.getBlockState(probe.set(x, y, z)));
            }

            @Override
            public boolean isAir(int y) {
               return world.getBlockState(probe.set(x, y, z)).isAir();
            }
         }, pos.getY() - below);
         return links >= below;
      } else {
         return false;
      }
   }

   private static boolean isCeilingHangingSign(BlockState state) {
      return state != null && state.getBlock() instanceof CeilingHangingSignBlock;
   }

   private static boolean walkDownToLantern(BlockGetter world, BlockPos chainPos, int maxSegments) {
      BlockState below = findStateBelowChain(world, chainPos, maxSegments);
      return below != null && isSupportedHangingLantern(below);
   }

   private static BlockState findStateBelowChain(BlockGetter world, BlockPos chainPos, int maxSegments) {
      MutableBlockPos cursor = chainPos.mutable();

      for (int i = 0; i < maxSegments; i++) {
         cursor.move(Direction.DOWN);
         BlockState state = world.getBlockState(cursor);
         if (!isVerticalChain(state)) {
            return state;
         }
      }

      return null;
   }

   public static boolean isChainSwingEnabled() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      return cfg == null || cfg.windSwingChains;
   }

   public static boolean isChainAnimationEnabled() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      return isChainSwingEnabled() || cfg == null || cfg.physicsEnabled;
   }
}
