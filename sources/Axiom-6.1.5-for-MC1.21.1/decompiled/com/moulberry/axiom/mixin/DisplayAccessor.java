package com.moulberry.axiom.mixin;

import net.minecraft.class_2940;
import net.minecraft.class_8113;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_8113.class)
public interface DisplayAccessor {
   @Accessor("field_45113")
   static class_2940<Integer> getDataTransformationInterpolationDurationId() {
      throw new AssertionError();
   }

   @Accessor("field_45114")
   static class_2940<Integer> getDataPosRotInterpolationId() {
      throw new AssertionError();
   }
}
