package com.moulberry.axiom.mixin.render;

import net.minecraft.class_638;
import net.minecraft.class_761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(class_761.class)
public class MixinLevelExtractor {
   @Shadow
   private class_638 field_4085;
}
