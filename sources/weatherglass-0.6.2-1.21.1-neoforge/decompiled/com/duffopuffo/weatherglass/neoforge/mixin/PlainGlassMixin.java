package com.duffopuffo.weatherglass.neoforge.mixin;

import com.duffopuffo.weatherglass.client.PlainGlass;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class PlainGlassMixin {
   @Unique
   private static BlockPos weatherglass$placing;
   @Unique
   private static boolean weatherglass$had;

   @Inject(method = "place", at = @At("HEAD"), require = 0)
   private void weatherglass$beforePlace(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
      weatherglass$placing = null;
      if (context.getLevel().isClientSide()) {
         BlockPos pos = context.getClickedPos().immutable();
         weatherglass$had = PlainGlass.placing(context.getItemInHand(), pos);
         weatherglass$placing = pos;
      }
   }

   @Inject(method = "place", at = @At("RETURN"), require = 0)
   private void weatherglass$afterPlace(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
      if (weatherglass$placing != null && context.getLevel().isClientSide() && !((InteractionResult)cir.getReturnValue()).consumesAction()) {
         PlainGlass.failed(weatherglass$placing, weatherglass$had);
      }

      weatherglass$placing = null;
   }
}
