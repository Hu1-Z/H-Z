package dev.rilith.swinginglanterns.client.addon;

import com.google.common.collect.UnmodifiableIterator;
import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.api.SwingBody;
import dev.rilith.swinginglanterns.api.SwingingType;
import dev.rilith.swinginglanterns.client.util.LanternBodyProfile;
import dev.rilith.swinginglanterns.config.AddonSettings;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.registry.AddonRegistry;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class AddonBodies {
   private static final Set<String> FAILED = ConcurrentHashMap.newKeySet();
   private static final Map<Block, Boolean> BLOCKS_THAT_MAY_HANG = new ConcurrentHashMap<>();
   private static final Predicate<Object> REGISTERED_BLOCK = AddonBodies::isRegisteredBlock;

   private AddonBodies() {
   }

   public static boolean anyTypes() {
      return AddonRegistry.hasTypes();
   }

   public static SwingingType<?> activeType(BlockState state) {
      return state != null && AddonRegistry.hasTypes() ? switchedOnType(memo(state)) : null;
   }

   public static SwingingType<?> claimedType(BlockState state) {
      return state != null && AddonRegistry.hasTypes() ? memo(state).type() : null;
   }

   public static LanternBodyProfile profile(SwingingType<?> type, BlockState state) {
      AddonStateMemo memo = state == null ? null : memo(state);
      return memo != null && memo.answersFor(type) ? memo.profile() : AddonStateMemo.profileNow(type, AddonRegistry.bodyFor(type, state), false);
   }

   public static LanternBodyProfile hungProfile(SwingingType<?> type, BlockState state) {
      AddonStateMemo memo = state == null ? null : memo(state);
      if (memo != null && memo.answersFor(type)) {
         return memo.hungProfile();
      }

      SwingBody body = AddonRegistry.bodyFor(type, state);
      return body != null && body.hangsFromChains() ? AddonStateMemo.profileNow(type, body, true) : null;
   }

   public static boolean hangsFromChains(BlockState state) {
      if (state != null && AddonRegistry.hasTypes()) {
         AddonStateMemo memo = memo(state);
         SwingingType<?> type = switchedOnType(memo);
         if (type == null) {
            return false;
         }

         SwingBody body = bodyOf(memo, type, state);
         return body != null && body.hangsFromChains();
      } else {
         return false;
      }
   }

   public static boolean mayHangFromChains(BlockState state) {
      if (state != null && AddonRegistry.hasTypes()) {
         Block block = state.getBlock();
         Boolean known = BLOCKS_THAT_MAY_HANG.get(block);
         if (known == null) {
            known = anyStateHangs(block);
            BLOCKS_THAT_MAY_HANG.put(block, known);
         }

         return known;
      } else {
         return false;
      }
   }

   private static boolean anyStateHangs(Block block) {
      UnmodifiableIterator var1 = block.getStateDefinition().getPossibleStates().iterator();

      while (var1.hasNext()) {
         BlockState candidate = (BlockState)var1.next();
         SwingingType<?> type = AddonRegistry.typeFor(candidate);
         if (type != null) {
            SwingBody body = AddonRegistry.bodyFor(type, candidate);
            if (body != null && body.hangsFromChains()) {
               return true;
            }
         }
      }

      return false;
   }

   public static SwingingType<?> activeChainType(BlockState state) {
      if (state != null && AddonRegistry.hasChainTypes()) {
         SwingingType<?> type = chainMemo(state).chainType();
         return type != null && switchedOn(type) ? type : null;
      } else {
         return null;
      }
   }

   public static LanternBodyProfile chainProfile(SwingingType<?> type, BlockState state) {
      AddonStateMemo memo = state == null ? null : chainMemo(state);
      return memo != null && memo.answersForChain(type) ? memo.chainProfile() : AddonStateMemo.profileNow(type, AddonRegistry.chainBodyFor(type, state), false);
   }

   public static long enabledChainTypesSignature() {
      long signature = 0L;
      int bit = 0;

      for (SwingingType<?> type : AddonRegistry.chainTypes()) {
         if (bit < 63 && switchedOn(type)) {
            signature |= 1L << bit;
         }

         bit++;
      }

      return signature ^ (long)bit << 56;
   }

   private static AddonStateMemo memo(BlockState state) {
      return AddonStateMemo.of(state, false, REGISTERED_BLOCK);
   }

   private static AddonStateMemo chainMemo(BlockState state) {
      return AddonStateMemo.of(state, true, REGISTERED_BLOCK);
   }

   private static SwingingType<?> switchedOnType(AddonStateMemo memo) {
      SwingingType<?> type = memo.type();
      return type != null && switchedOn(type) ? type : null;
   }

   private static SwingBody bodyOf(AddonStateMemo memo, SwingingType<?> type, BlockState state) {
      return memo.answersFor(type) ? memo.body() : AddonRegistry.bodyFor(type, state);
   }

   private static boolean isRegisteredBlock(Object state) {
      return state instanceof BlockState blockState && BuiltInRegistries.BLOCK.getResourceKey(blockState.getBlock()).isPresent();
   }

   private static boolean switchedOn(SwingingType<?> type) {
      try {
         return type.enabled() && AddonSettings.enabled(type.id());
      } catch (RuntimeException | LinkageError failure) {
         if (FAILED.add(type.id())) {
            SwingingLanterns.LOGGER.error("Swinging type {} failed saying whether it is on; its blocks are left as they are", type.id(), failure);
         }

         return false;
      }
   }

   public static boolean isDriven(BlockState state) {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      return cfg != null && cfg.physicsEnabled ? activeType(state) != null : false;
   }

   public static boolean isDrivenIn(Level world, BlockState state) {
      if (world != null && isDriven(state)) {
         Minecraft client = Minecraft.getInstance();
         return client != null && world == client.level;
      } else {
         return false;
      }
   }
}
