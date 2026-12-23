package com.railwayteam.railways.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.content.palettes.doors.PalettesSlidingDoorBlock;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorRenderer;
import java.util.Map;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SlidingDoorRenderer.class)
public class MixinSlidingDoorRenderer {
   @WrapOperation(
      method = "renderSafe(Lcom/simibubi/create/content/decoration/slidingDoor/SlidingDoorBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
      at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;")
   )
   private Object getPalettesPartials(Map instance, Object key, Operation<Object> original, @Local BlockState state) {
      return state.getBlock() instanceof PalettesSlidingDoorBlock block && block.isFoldingDoor()
         ? CRBlockPartials.FOLDING_DOORS.get(block.color).get((Boolean)state.getValue(PalettesSlidingDoorBlock.WINDOWED))
         : original.call(new Object[]{instance, key});
   }
}
