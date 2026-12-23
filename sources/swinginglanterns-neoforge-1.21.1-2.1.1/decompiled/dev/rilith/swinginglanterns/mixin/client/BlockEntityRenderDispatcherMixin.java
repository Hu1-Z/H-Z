package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.addon.AddonDelegates;
import dev.rilith.swinginglanterns.client.compat.aurora.AuroraWallLanterns;
import dev.rilith.swinginglanterns.registry.SwingingLanternBlockEntityTypes;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
   @Inject(method = "get", at = @At("RETURN"), cancellable = true)
   private void swinginglanterns$drawForeignLantern(BlockEntity entity, CallbackInfoReturnable<BlockEntityRenderer> cir) {
      if (entity != null) {
         if (cir.getReturnValue() != null) {
            if (AuroraWallLanterns.takeoverInfo(entity) == null) {
               BlockEntityRenderer<?> addonDelegate = AddonDelegates.forBlockEntity(entity, (BlockEntityRenderer<?>)cir.getReturnValue());
               if (addonDelegate != null) {
                  cir.setReturnValue(addonDelegate);
               }
            } else {
               BlockEntityRenderer<?> lanternRenderer = this.ours();
               if (lanternRenderer != null && lanternRenderer != cir.getReturnValue()) {
                  cir.setReturnValue(lanternRenderer);
               }
            }
         } else if (LanternChainHelper.isSupportedHangingLantern(entity.getBlockState())) {
            BlockEntityRenderer<?> lanternRenderer = this.ours();
            if (lanternRenderer != null) {
               cir.setReturnValue(lanternRenderer);
            }
         }
      }
   }

   private BlockEntityRenderer<?> ours() {
      return ((BlockEntityRenderDispatcherAccessor)this).swinginglanterns$renderers().get(SwingingLanternBlockEntityTypes.LANTERN);
   }
}
