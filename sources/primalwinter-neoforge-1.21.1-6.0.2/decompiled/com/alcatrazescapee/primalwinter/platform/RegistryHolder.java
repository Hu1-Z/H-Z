package com.alcatrazescapee.primalwinter.platform;

import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;

public interface RegistryHolder<T> extends Supplier<T> {
   @Override
   T get();

   ResourceLocation id();
}
