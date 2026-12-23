package com.railwayteam.railways.mixin.client;

import com.railwayteam.railways.content.conductor.ConductorCapItem;
import com.railwayteam.railways.registry.CRBlockPartials;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemModelShaper.class, remap = false)
public abstract class MixinItemModelShaper {
   @Inject(
      method = "getItemModel(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/resources/model/BakedModel;",
      at = @At("HEAD"),
      cancellable = true,
      remap = true
   )
   private void addCustomConductorCapModels(ItemStack stack, CallbackInfoReturnable<BakedModel> cir) {
      if (stack.getItem() instanceof ConductorCapItem) {
         PartialModel customModel = CRBlockPartials.getCustomConductorCapForName(stack.getHoverName().getString());
         if (customModel != null) {
            cir.setReturnValue(customModel.get());
         }
      }
   }
}
