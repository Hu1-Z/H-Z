package com.moulberry.axiom.custom_blocks;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.class_2680;
import net.minecraft.class_2688;
import net.minecraft.class_2769;

public class CustomBlockStateImplementation extends class_2688<CustomBlock, CustomBlockStateImplementation> implements CustomBlockState {
   private final class_2680 vanillaState;
   private final CustomBlock block;

   public CustomBlockStateImplementation(
      CustomBlock block,
      class_2680 vanillaState,
      Reference2ObjectArrayMap<class_2769<?>, Comparable<?>> immutableMap,
      MapCodec<CustomBlockStateImplementation> mapCodec
   ) {
      super(block, immutableMap, mapCodec);
      this.vanillaState = vanillaState;
      this.block = block;
   }

   @Override
   public class_2680 getVanillaState() {
      return this.vanillaState;
   }

   @Override
   public CustomBlock getCustomBlock() {
      return this.block;
   }

   @Override
   public <T extends Comparable<T>> boolean axiomHasProperty(class_2769<T> property) {
      return this.method_28498(property);
   }

   @Override
   public <T extends Comparable<T>> T getProperty(class_2769<T> property) {
      return (T)this.method_11654(property);
   }

   @Override
   public <T extends Comparable<T>> CustomBlockState setPropertyUnsafe(class_2769<T> property, Comparable<?> value) {
      return (CustomBlockState)this.method_11657(property, value);
   }
}
