package com.moulberry.axiom.mixin;

import net.minecraft.class_636;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_636.class)
public interface MultiPlayerGameModeAccessor {
   @Accessor("field_3716")
   void setDestroyDelay(int var1);

   @Accessor("field_3716")
   int getDestroyDelay();
}
