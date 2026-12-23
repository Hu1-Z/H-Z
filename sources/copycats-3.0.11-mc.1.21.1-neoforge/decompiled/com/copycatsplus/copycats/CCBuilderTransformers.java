package com.copycatsplus.copycats;

import com.copycatsplus.copycats.neoforge.CCBuilderTransformersImpl;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import net.minecraft.world.level.block.Block;

public class CCBuilderTransformers {
   @ExpectPlatform
   @Transformed
   public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> copycat() {
      return CCBuilderTransformersImpl.copycat();
   }

   @ExpectPlatform
   @Transformed
   public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> multiCopycat() {
      return CCBuilderTransformersImpl.multiCopycat();
   }
}
