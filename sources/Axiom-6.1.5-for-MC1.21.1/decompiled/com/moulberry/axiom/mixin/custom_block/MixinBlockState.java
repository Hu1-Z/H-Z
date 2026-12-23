package com.moulberry.axiom.mixin.custom_block;

import com.moulberry.axiom.custom_blocks.CustomBlock;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_4970.class_4971;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(class_2680.class)
public abstract class MixinBlockState extends class_4971 implements CustomBlockState {
   protected MixinBlockState() {
      super(null, null, null);
   }

   @Override
   public class_2680 getVanillaState() {
      return (class_2680)this;
   }

   @Override
   public CustomBlock getCustomBlock() {
      return (CustomBlock)this.method_26204();
   }

   @Override
   public <T extends Comparable<T>> T getProperty(class_2769<T> property) {
      return (T)this.method_11654(property);
   }

   @Override
   public <T extends Comparable<T>> boolean axiomHasProperty(class_2769<T> property) {
      return this.method_28498(property);
   }

   @Override
   public <T extends Comparable<T>> CustomBlockState setPropertyUnsafe(class_2769<T> property, Comparable<?> value) {
      return (CustomBlockState)this.method_11657(property, value);
   }
}
