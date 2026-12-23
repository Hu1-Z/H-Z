package dev.rilith.swinginglanterns.mixin;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.config.LanternOverrideConfig;
import dev.rilith.swinginglanterns.registry.AddonRegistry;
import dev.rilith.swinginglanterns.registry.SwingingLanternBlockEntityTypes;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import dev.rilith.swinginglanterns.util.LanternStateFacts;
import dev.rilith.swinginglanterns.util.StateFacts;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityType.class)
public class BlockEntityTypeMixin {
   @Inject(method = "supports", at = @At("HEAD"), cancellable = true)
   private void swinginglanterns$allowLanternBlocks(BlockState state, CallbackInfoReturnable<Boolean> cir) {
      if (this == SwingingLanternBlockEntityTypes.LANTERN) {
         int facts = LanternStateFacts.of(state);
         LanternOverrideConfig overrides = SwingingLanterns.LANTERN_OVERRIDE_CONFIG;
         int rule = StateFacts.lanternTypeRule(facts, overrides != null);
         if (rule == 1) {
            cir.setReturnValue(false);
         } else if ((facts & 2048) != 0) {
            cir.setReturnValue(true);
         } else if (rule == 2) {
            cir.setReturnValue(overrides != null && overrides.acceptsAsHanging(state));
         } else {
            boolean lanternClass = (facts & 256) != 0 && (state.getBlock() instanceof LanternBlock || LanternChainHelper.isBuiltInLantern(state.getBlock()));
            if (StateFacts.lanternTypeAccepts(facts, lanternClass, AddonRegistry.hasChainTypes())) {
               cir.setReturnValue(true);
            }
         }
      }
   }
}
