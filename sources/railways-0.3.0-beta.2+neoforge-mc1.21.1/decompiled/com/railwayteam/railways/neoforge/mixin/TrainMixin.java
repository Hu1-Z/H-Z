package com.railwayteam.railways.neoforge.mixin;

import com.railwayteam.railways.registry.CRTags;
import com.simibubi.create.content.trains.entity.Train;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Train.class)
public class TrainMixin {
   @ModifyArg(
      method = "burnFuel",
      at = @At(
         value = "INVOKE",
         target = "Lnet/neoforged/neoforge/common/NeoForgeHooks;getBurnTime(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/crafting/RecipeType;)I"
      ),
      remap = false,
      require = 0
   )
   private ItemStack railways$disableFuelConsumptionBasedOnTag(ItemStack stack) {
      return stack.is(CRTags.AllItemTags.NOT_TRAIN_FUEL.tag) ? Items.AIR.getDefaultInstance() : stack;
   }
}
