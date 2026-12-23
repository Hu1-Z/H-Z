package com.moulberry.axiom.mixin.render;

import com.moulberry.axiom.hooks.BufferBuilderExt;
import net.minecraft.class_287;
import net.minecraft.class_9799;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(class_287.class)
public abstract class MixinBufferBuilder implements BufferBuilderExt {
   @Shadow
   private long field_52072;
   @Shadow
   @Final
   private class_9799 field_52071;

   @Override
   public long axiom$getVertexPointer() {
      return this.field_52072;
   }

   @Override
   public long axiom$reserve(int bytes) {
      this.field_52072 = this.field_52071.method_60808(bytes);
      return this.field_52072;
   }

   @Override
   public class_9799 axiom$getByteBufferBuilder() {
      return this.field_52071;
   }
}
