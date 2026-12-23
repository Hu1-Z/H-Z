package dev.rilith.swinginglanterns.client.addon;

import dev.rilith.swinginglanterns.client.compat.fwa.FancyWorldAnimationsCompat;
import dev.rilith.swinginglanterns.registry.AddonRegistry;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class AddonDelegates {
   private static final Map<BlockEntityType<?>, AddonDelegateRenderer> DELEGATES = new ConcurrentHashMap<>();
   private static final Map<BlockEntityType<?>, AddonDelegateRenderer> OFF_SCREEN_DELEGATES = new ConcurrentHashMap<>();
   private static volatile int fancyWorldAnimationsClaimsHandedOver = -1;

   private AddonDelegates() {
   }

   public static BlockEntityRenderer<?> forBlockEntity(BlockEntity entity, BlockEntityRenderer<?> renderer) {
      if (renderer != null
         && !(renderer instanceof AddonDelegateRenderer)
         && AddonRegistry.hasTypes()
         && AddonBodies.claimedType(entity.getBlockState()) != null) {
         handOverFromFancyWorldAnimations();
         BlockEntityType<?> type = entity.getType();
         boolean offScreen = AddonBodies.mayHangFromChains(entity.getBlockState());
         Map<BlockEntityType<?>, AddonDelegateRenderer> delegates = offScreen ? OFF_SCREEN_DELEGATES : DELEGATES;
         AddonDelegateRenderer delegate = delegates.get(type);
         if (delegate == null || delegate.delegate() != renderer) {
            delegate = new AddonDelegateRenderer((BlockEntityRenderer<BlockEntity>)renderer, offScreen);
            delegates.put(type, delegate);
         }

         return delegate;
      } else {
         return null;
      }
   }

   private static void handOverFromFancyWorldAnimations() {
      int claims = AddonRegistry.fancyWorldAnimationsClaimCount();
      if (claims != fancyWorldAnimationsClaimsHandedOver) {
         fancyWorldAnimationsClaimsHandedOver = claims;
         FancyWorldAnimationsCompat.claimAddonBlocks();
      }
   }
}
