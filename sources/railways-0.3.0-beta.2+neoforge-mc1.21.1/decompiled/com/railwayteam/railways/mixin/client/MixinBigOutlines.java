package com.railwayteam.railways.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.railwayteam.railways.content.custom_tracks.generic_crossing.GenericCrossingBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.block.BigOutlines;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BigOutlines.class)
public class MixinBigOutlines {
   @ModifyExpressionValue(
      method = "lambda$pick$0",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getBlock()Lnet/minecraft/world/level/block/Block;", ordinal = 0)
   )
   private static Block genericCrossingsAreCustom(Block original) {
      return original instanceof GenericCrossingBlock ? (Block)AllBlocks.TRACK.get() : original;
   }
}
