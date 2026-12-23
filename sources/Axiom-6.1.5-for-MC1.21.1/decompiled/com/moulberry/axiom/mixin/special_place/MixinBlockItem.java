package com.moulberry.axiom.mixin.special_place;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.axiom.capabilities.Capability;
import com.moulberry.axiom.capabilities.SpecialPlace;
import com.moulberry.axiom.custom_blocks.CustomBlock;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.utils.ChatUtils;
import com.moulberry.axiom.utils.ItemStackDataHelper;
import net.minecraft.class_1747;
import net.minecraft.class_1750;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2960;
import net.minecraft.class_3610;
import net.minecraft.class_3612;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(class_1747.class)
public abstract class MixinBlockItem {
   @Shadow
   protected abstract boolean method_7709(class_1750 var1, class_2680 var2);

   @Shadow
   public abstract class_2248 method_7711();

   @WrapOperation(
      method = "method_7712",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1747;method_16356(Lnet/minecraft/class_1750;)Lnet/minecraft/class_1750;")
   )
   public class_1750 place$updatePlacementContext(class_1747 instance, class_1750 blockPlaceContext, Operation<class_1750> original) {
      if (!SpecialPlace.isSpecialPlacing(blockPlaceContext.method_8045())) {
         return (class_1750)original.call(new Object[]{instance, blockPlaceContext});
      }

      class_1750 originalBlockPlaceContext = (class_1750)original.call(new Object[]{instance, blockPlaceContext});
      return originalBlockPlaceContext == null && SpecialPlace.isForcePlacing(blockPlaceContext.method_8045()) ? blockPlaceContext : originalBlockPlaceContext;
   }

   @WrapOperation(
      method = "method_7712",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1747;method_7707(Lnet/minecraft/class_1750;)Lnet/minecraft/class_2680;")
   )
   public class_2680 place$getPlacementState(class_1747 instance, class_1750 blockPlaceContext, Operation<class_2680> original) {
      if (!SpecialPlace.isSpecialPlacing(blockPlaceContext.method_8045())) {
         return (class_2680)original.call(new Object[]{instance, blockPlaceContext});
      }

      class_2680 ret = (class_2680)original.call(new Object[]{instance, blockPlaceContext});
      if (ret == null && SpecialPlace.isForcePlacing(blockPlaceContext.method_8045())) {
         ret = this.method_7711().method_9564();
         if (ret.method_28498(class_2741.field_12508)) {
            class_3610 fluidState = blockPlaceContext.method_8045().method_8316(blockPlaceContext.method_8037());
            ret = (class_2680)ret.method_11657(class_2741.field_12508, fluidState.method_15772() == class_3612.field_15910);
         }
      }

      class_1799 itemStack = blockPlaceContext.method_8041();
      if (itemStack.method_7960()) {
         return ret;
      }

      String customBlockPlacer = ItemStackDataHelper.getCustomBlockPlacer(itemStack);
      if (customBlockPlacer == null) {
         return ret;
      }

      CustomBlock customBlock = ServerCustomBlocks.getCustomBlock(class_2960.method_60654(customBlockPlacer));
      if (customBlock == null) {
         ChatUtils.error("Unknown custom block: " + customBlockPlacer);
         return ret;
      }

      CustomBlockState placedState = customBlock.getCustomStateForPlacement(blockPlaceContext, Capability.FORCE_PLACE.isEnabled());
      class_2680 vanillaState = placedState == null ? null : placedState.getVanillaState();
      if (vanillaState != null && !this.method_7709(blockPlaceContext, vanillaState)) {
         vanillaState = null;
      }

      if (vanillaState == null) {
         if (ret != null) {
            SpecialPlace.markCustomPlacement(blockPlaceContext.method_8045());
            return null;
         }
      } else if (ret != vanillaState) {
         SpecialPlace.markCustomPlacement(blockPlaceContext.method_8045());
         return vanillaState;
      }

      return ret;
   }

   @ModifyReturnValue(method = "method_7709", at = @At("RETURN"))
   public boolean canPlace(boolean canPlace, @Local(argsOnly = true) class_1750 blockPlaceContext) {
      return !canPlace && SpecialPlace.isForcePlacing(blockPlaceContext.method_8045()) ? true : canPlace;
   }
}
