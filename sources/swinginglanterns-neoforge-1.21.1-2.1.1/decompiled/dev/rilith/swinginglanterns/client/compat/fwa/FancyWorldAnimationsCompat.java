package dev.rilith.swinginglanterns.client.compat.fwa;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.registry.AddonRegistry;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class FancyWorldAnimationsCompat {
   private static final String DISABLER = "fr.madu59.fwa.api.animations.AnimationDisabler";
   private static boolean attempted;
   private static volatile Set<Block> handedOver = Set.of();
   private static final Set<String> addonClaimsHandedOver = new HashSet<>();
   private static boolean disablerLookedUp;
   private static Method disablerMethod;

   private FancyWorldAnimationsCompat() {
   }

   public static synchronized void claimLanterns() {
      if (!attempted) {
         attempted = true;

         Method disableForBlock;
         try {
            Class<?> disabler = Class.forName("fr.madu59.fwa.api.animations.AnimationDisabler", false, FancyWorldAnimationsCompat.class.getClassLoader());
            disableForBlock = disabler.getMethod("disableForBlock", ResourceLocation.class);
         } catch (ClassNotFoundException absent) {
            return;
         } catch (ReflectiveOperationException | LinkageError mismatch) {
            SwingingLanterns.LOGGER
               .warn(
                  "Fancy World Animations is installed but its AnimationDisabler API was not found as expected ({}); it may take over the lanterns this mod swings",
                  mismatch.toString()
               );
            return;
         }

         Set<Block> claimed = Collections.newSetFromMap(new IdentityHashMap<>());

         try {
            for (Block block : BuiltInRegistries.BLOCK) {
               if (isSwungHere(block)) {
                  try {
                     disableForBlock.invoke(null, BuiltInRegistries.BLOCK.getKey(block));
                     claimed.add(block);
                  } catch (ReflectiveOperationException | RuntimeException failure) {
                     SwingingLanterns.LOGGER
                        .warn(
                           "Could not hand {} over from Fancy World Animations ({}); it may take over the lanterns this mod swings",
                           BuiltInRegistries.BLOCK.getKey(block),
                           failure.toString()
                        );
                     return;
                  }
               }
            }

            SwingingLanterns.LOGGER
               .info("Fancy World Animations detected: its lantern animation is turned off for the {} lanterns this mod swings", claimed.size());
         } finally {
            handedOver = Collections.unmodifiableSet(claimed);
         }
      }
   }

   public static synchronized void claimAddonBlocks() {
      Set<String> wanted = AddonRegistry.fancyWorldAnimationsClaims();
      if (!addonClaimsHandedOver.containsAll(wanted)) {
         Method disableForBlock = disabler();

         for (String id : wanted) {
            if (addonClaimsHandedOver.add(id) && disableForBlock != null) {
               ResourceLocation parsed = ResourceLocation.tryParse(id);
               if (parsed == null) {
                  SwingingLanterns.LOGGER.warn("An add-on asked to hand '{}' over from Fancy World Animations, which is no block id", id);
               } else {
                  try {
                     disableForBlock.invoke(null, parsed);
                     SwingingLanterns.LOGGER
                        .info("Fancy World Animations detected: its animation is turned off for {}, which an add-on of this mod swings", id);
                  } catch (ReflectiveOperationException | RuntimeException failure) {
                     SwingingLanterns.LOGGER.warn("Could not hand {} over from Fancy World Animations ({}); both may move it", id, failure.toString());
                  }
               }
            }
         }
      }
   }

   public static synchronized void claimHangingChains() {
      Method disableForBlock = disabler();
      if (disableForBlock != null && AddonRegistry.hasChainTypes()) {
         Set<Block> chains = Collections.newSetFromMap(new IdentityHashMap<>());

         for (Block block : BuiltInRegistries.BLOCK) {
            BlockState state = block.defaultBlockState();
            if (state.hasProperty(BlockStateProperties.AXIS)) {
               state = (BlockState)state.setValue(BlockStateProperties.AXIS, Axis.Y);
            }

            if (LanternChainHelper.isVerticalChain(state) && AddonRegistry.chainTypeFor(state) != null) {
               try {
                  disableForBlock.invoke(null, BuiltInRegistries.BLOCK.getKey(block));
                  chains.add(block);
               } catch (ReflectiveOperationException | RuntimeException failure) {
                  SwingingLanterns.LOGGER
                     .warn(
                        "Could not hand {} over from Fancy World Animations ({}); both may swing it", BuiltInRegistries.BLOCK.getKey(block), failure.toString()
                     );
               }
            }
         }

         SwingingLanterns.LOGGER
            .info("Fancy World Animations detected: the {} chain blocks an add-on of this mod swings are handed over from it", chains.size());
      }
   }

   private static Method disabler() {
      if (!disablerLookedUp) {
         disablerLookedUp = true;

         try {
            Class<?> disabler = Class.forName("fr.madu59.fwa.api.animations.AnimationDisabler", false, FancyWorldAnimationsCompat.class.getClassLoader());
            disablerMethod = disabler.getMethod("disableForBlock", ResourceLocation.class);
         } catch (ClassNotFoundException absent) {
            disablerMethod = null;
         } catch (ReflectiveOperationException | LinkageError mismatch) {
            disablerMethod = null;
         }
      }

      return disablerMethod;
   }

   public static boolean isHandedOver(BlockState state) {
      return handedOver.contains(state.getBlock()) && LanternChainHelper.isSupportedHangingLantern(state);
   }

   private static boolean isSwungHere(Block block) {
      BlockState state = block.defaultBlockState();
      if (state.hasProperty(BlockStateProperties.HANGING)) {
         state = (BlockState)state.setValue(BlockStateProperties.HANGING, true);
      }

      return LanternChainHelper.isSupportedHangingLantern(state);
   }
}
