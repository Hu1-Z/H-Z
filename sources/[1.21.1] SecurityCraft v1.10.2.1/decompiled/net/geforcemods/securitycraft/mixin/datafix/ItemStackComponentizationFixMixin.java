package net.geforcemods.securitycraft.mixin.datafix;

import com.mojang.serialization.Dynamic;
import net.geforcemods.securitycraft.components.DataFixHandler;
import net.minecraft.util.datafix.fixes.ItemStackComponentizationFix;
import net.minecraft.util.datafix.fixes.ItemStackComponentizationFix.ItemStackData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStackComponentizationFix.class)
public class ItemStackComponentizationFixMixin {
   @Inject(method = "fixItemStack", at = @At("TAIL"))
   private static void securitycraft$fixItemStacks(ItemStackData itemStackData, Dynamic<?> dynamic, CallbackInfo ci) {
      DataFixHandler.fix(itemStackData, dynamic);
   }
}
