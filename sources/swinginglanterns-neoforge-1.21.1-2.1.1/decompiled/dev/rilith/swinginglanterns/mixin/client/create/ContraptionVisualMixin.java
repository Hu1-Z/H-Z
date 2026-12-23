package dev.rilith.swinginglanterns.mixin.client.create;

import dev.rilith.swinginglanterns.client.util.CreateCompatClientHelper;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(
   targets = {"com.simibubi.create.content.contraptions.render.ContraptionVisual", "com.zurrtum.create.client.content.contraptions.render.ContraptionVisual"},
   remap = false
)
public class ContraptionVisualMixin {
   @Redirect(
      method = "setupStructure",
      at = @At(value = "INVOKE", target = "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;"),
      remap = false,
      require = 0
   )
   private Object swinginglanterns$hideStaticLanternBlocksInFlywheel(Function<?, ?> lookup, Object pos) {
      Function<Object, Object> rawLookup = (Function<Object, Object>)lookup;
      Object state = rawLookup.apply(pos);
      if (pos instanceof BlockPos blockPos && state instanceof BlockState blockState) {
         Function<BlockPos, BlockState> typedLookup = (Function<BlockPos, BlockState>)lookup;
         return CreateCompatClientHelper.filterStaticCreateBlockState(typedLookup, blockPos, blockState);
      } else {
         return state;
      }
   }
}
