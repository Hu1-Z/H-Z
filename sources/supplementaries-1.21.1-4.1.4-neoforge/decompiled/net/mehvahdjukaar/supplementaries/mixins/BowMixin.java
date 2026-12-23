package net.mehvahdjukaar.supplementaries.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.function.Predicate;
import net.mehvahdjukaar.supplementaries.common.items.RopeArrowItem;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BowItem.class)
public abstract class BowMixin {
   @ModifyReturnValue(method = "getAllSupportedProjectiles", at = @At("RETURN"))
   public Predicate<ItemStack> supp$getAllSupportedProjectiles(Predicate<ItemStack> original) {
      return CommonConfigs.Tools.ROPE_ARROW_CROSSBOW.get() ? s -> s.getItem() instanceof RopeArrowItem ? false : original.test(s) : original;
   }
}
