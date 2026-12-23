package com.concorddeco.platform;

import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;

public final class Reg<T> implements Supplier<T> {
   private final ResourceLocation id;
   private final Supplier<? extends T> holder;

   Reg(ResourceLocation id, Supplier<? extends T> holder) {
      this.id = id;
      this.holder = holder;
   }

   @Override
   public T get() {
      return (T)this.holder.get();
   }

   public Holder<T> holder() {
      return (Holder<T>)this.holder;
   }

   public ResourceLocation getId() {
      return this.id;
   }
}
