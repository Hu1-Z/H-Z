package com.copycatsplus.copycats.neoforge.mixin.compat.doubleslabs;

import cjminecraft.doubleslabs.common.config.DSConfig.Common;
import com.copycatsplus.copycats.compat.Mods;
import com.copycatsplus.copycats.foundation.annotation.ModMixin;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@ModMixin(requiredMods = Mods.DOUBLE_SLABS)
@Mixin(Common.class)
@Pseudo
public class DSConfigCommonMixin {
   @Inject(method = "isBlacklistedHorizontalSlab(Lnet/minecraft/world/level/block/Block;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void copycats$alwaysBlacklistHorizontal(Block block, CallbackInfoReturnable<Boolean> cir) {
      if (block instanceof ICopycatBlock) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "isBlacklistedVerticalSlab(Lnet/minecraft/world/level/block/Block;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void copycats$alwaysBlacklistVertical(Block block, CallbackInfoReturnable<Boolean> cir) {
      if (block instanceof ICopycatBlock) {
         cir.setReturnValue(false);
      }
   }
}
