package bin.cnpcplus.mixin.smelting;

import bin.cnpcplus.smelting.SmeltingFuelRules;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlastFurnaceBlockEntity.class)
public abstract class MixinBlastFurnaceBurnDuration {
   @Inject(method = "getBurnDuration", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
   private void cnpcplus$blastBurnDuration(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
      Integer custom = SmeltingFuelRules.customBurnTime((AbstractFurnaceBlockEntity)this, stack, true);
      if (custom != null) {
         cir.setReturnValue(custom);
      }
   }
}
