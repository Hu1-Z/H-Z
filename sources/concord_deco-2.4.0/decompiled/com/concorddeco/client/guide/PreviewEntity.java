package com.concorddeco.client.guide;

import com.concorddeco.block.entity.AnimatedBlockEntity;
import com.concorddeco.init.DecoBlock;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.cache.object.GeoBone;

final class PreviewEntity extends AnimatedBlockEntity {
   private static final String HEAD = "head";
   float headTurn = Float.NaN;

   PreviewEntity(DecoBlock definition, BlockState state) {
      super(definition, BlockPos.ZERO, state);
   }

   @Override
   public void poseBones(Function<String, GeoBone> bones, float partialTick) {
      super.poseBones(bones, partialTick);
      GeoBone head = bones.apply("head");
      if (head != null && !Float.isNaN(this.headTurn)) {
         head.setRotY(this.headTurn * (float) (Math.PI / 180.0));
      }
   }
}
